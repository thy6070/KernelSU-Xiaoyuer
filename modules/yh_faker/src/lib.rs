#[cfg(target_os = "android")]
mod atexit;
mod companion;
mod config;
mod cow_props;
#[cfg(target_os = "android")]
mod file_logger;
mod hooks;
mod integrity;
mod namespace;
mod subprocess_props;

use std::{
    collections::HashMap,
    fs,
    path::Path,
    time::Duration,
    sync::{Mutex, OnceLock},
};

use anyhow::Context;
use companion::{
    handle_companion_request, schedule_app_namespace,
    spoof_system_props_via_companion,
};
use config::Config;
use hooks::hook_build_fields;
use jni::{EnvUnowned, errors::ThrowRuntimeExAndDefault};
use log::{LevelFilter, error, info};
use subprocess_props::BridgeEnvironment;
use zygisk_api::{
    ZygiskModule,
    api::{V4, ZygiskApi, v4::ZygiskOption},
    raw::ZygiskRaw,
};

const CONFIG_PATH: &str = "/data/adb/YH/YHGames/config/spoof.json";

unsafe extern "C" {
    fn hook_cpuinfo(fake_path: *const std::os::raw::c_char) -> i32;
    fn hook_gpu() -> i32;
    fn set_gpu_spoof(
        vendor: *const std::os::raw::c_char,
        renderer: *const std::os::raw::c_char,
        version: *const std::os::raw::c_char,
    );
}

// GPU 伪装参数（pre 存，post hook 时用）
static PENDING_GPU: std::sync::Mutex<Option<(String, String, String)>> =
    std::sync::Mutex::new(None);

// 目标应用自己的 cpuinfo 假文件路径（pre 阶段复制过去，post 里 hook 到它）
static PENDING_CPUINFO_FAKE: std::sync::Mutex<Option<String>> = std::sync::Mutex::new(None);

fn companion_read_file(api: &mut ZygiskApi<V4>, path: &str) -> String {
    let req = companion::CompanionRequest::ReadFile {
        path: path.to_string(),
    };
    match companion::send_companion_command(api, &req) {
        Ok(resp) if resp.status == 0 => resp.content.unwrap_or_default(),
        _ => String::new(),
    }
}



// 直接写 logcat（不经 log crate，避免被文件 logger 吞掉），排查用
#[cfg(target_os = "android")]
pub mod alog {
    use std::ffi::CString;
    unsafe extern "C" {
        fn __android_log_print(prio: i32, tag: *const std::ffi::c_char, fmt: *const std::ffi::c_char, ...) -> i32;
    }
    pub fn log(msg: &str) {
        let tag = CString::new("yh_faker").unwrap_or_default();
        let fmt = CString::new("%s").unwrap_or_default();
        let m = CString::new(msg.replace('\0', " ")).unwrap_or_default();
        unsafe {
            __android_log_print(4, tag.as_ptr(), fmt.as_ptr(), m.as_ptr());
        }
    }
}
#[cfg(not(target_os = "android"))]
pub mod alog {
    pub fn log(_msg: &str) {}
}
static INTEGRITY_OK: OnceLock<bool> = OnceLock::new();
static PENDING_GETPROP_BRIDGE: Mutex<Option<PendingGetpropBridge>> =
    Mutex::new(None);
// cpuinfo 挂载的 watcher 也需要 post 阶段改名 signal（不依赖 bridge）
static PENDING_CPUINFO_SIGNAL: Mutex<Option<String>> = Mutex::new(None);

struct PendingGetpropBridge {
    package_name: String,
    post_signal: String,
    proxy_identity: namespace::FileIdentity,
    environment: BridgeEnvironment,
}

#[derive(Default)]
struct MyModule;

impl ZygiskModule for MyModule {
    type Api = V4;

    fn on_load(&self, mut api: ZygiskApi<V4>, _env: EnvUnowned) {
        let integrity_ok = *INTEGRITY_OK.get_or_init(|| integrity::verify(api.get_module_dir()));
        #[cfg(target_os = "android")]
        file_logger::init_buffer_only();
        if let Err(err) = companion::report_zygisk_status(&mut api, integrity_ok) {
            error!("Failed to report Zygisk runtime status: {err:?}");
        }
    }

    fn pre_app_specialize(
        &self,
        mut api: ZygiskApi<V4>,
        mut env: EnvUnowned,
        args: &mut <V4 as ZygiskRaw>::AppSpecializeArgs,
    ) {
        if let Err(err) = self.handle_app_specialize(&mut api, &mut env, args) {
            error!("pre_app_specialize failed: {err:?}");
        }
    }

    fn post_app_specialize(
        &self,
        mut api: ZygiskApi<V4>,
        _env: EnvUnowned,
        _args: &<V4 as ZygiskRaw>::AppSpecializeArgs,
    ) {
        // cpuinfo watcher（无 bridge）也要 signal
        let cpu_signal = PENDING_CPUINFO_SIGNAL
            .lock()
            .ok()
            .and_then(|mut p| p.take());
        if let Some(sig) = cpu_signal {
            if let Err(e) = namespace::signal_post_specialize(&sig) {
                error!("Failed to signal cpuinfo namespace: {e:#}");
            } else {
                crate::alog::log(&format!("cpuinfo post signal sent: {sig}"));
            }
            // 关键：PLT hook 必须在 app 自己的进程里做（pre 阶段是 zygote，改了会传染所有应用）
            let fake_path = PENDING_CPUINFO_FAKE
                .lock()
                .ok()
                .and_then(|g| g.clone())
                .unwrap_or_else(|| "/data/adb/YH/YHGames/cpuinfo.spoof".to_string());
            let c_path = std::ffi::CString::new(fake_path.clone()).unwrap_or_default();
            let r = unsafe { hook_cpuinfo(c_path.as_ptr()) };
            crate::alog::log(&format!("cpuinfo open hook (post): {} path={}", if r == 0 { "ok" } else { "failed" }, fake_path));

            // GPU 伪装：在应用自己的进程里 hook glGetString（只改主模块 GOT）
            if let Some((vendor, renderer, version)) = PENDING_GPU.lock().ok().and_then(|g| g.clone()) {
                let cv = std::ffi::CString::new(vendor.clone()).unwrap_or_default();
                let cr = std::ffi::CString::new(renderer.clone()).unwrap_or_default();
                let cver = std::ffi::CString::new(version.clone()).unwrap_or_default();
                unsafe { set_gpu_spoof(cv.as_ptr(), cr.as_ptr(), cver.as_ptr()) };
                let rg = unsafe { hook_gpu() };
                crate::alog::log(&format!(
                    "gpu hook (post): {} vendor={} renderer={}",
                    if rg == 0 { "ok" } else { "failed" }, vendor, renderer
                ));
            }
            // hook 之后不能卸载模块（GOT 指向模块内的函数），保留常驻
        }

        let pending = PENDING_GETPROP_BRIDGE
            .lock()
            .ok()
            .and_then(|mut pending| pending.take());
        if let Some(pending) = pending {
            let package_name = pending.package_name;
            match namespace::signal_post_specialize(&pending.post_signal) {
                Ok(_signal_guard) => match namespace::wait_for_getprop_proxy(
                    pending.proxy_identity,
                    Duration::from_millis(3200),
                ) {
                    Ok(()) => pending.environment.commit(),
                    Err(err) => {
                        pending.environment.rollback();
                        error!(
                            "Post-specialize getprop bridge failed for {package_name}: {err:#}; original getprop remains active"
                        );
                    }
                },
                Err(err) => {
                    pending.environment.rollback();
                    error!(
                        "Failed to signal post-specialize for {package_name}: {err:#}; original getprop remains active"
                    );
                }
            }
        }

        // root helper 的最终结果由 companion 直接记录；丢弃应用侧剩余缓冲，
        // 避免模块卸载后残留。
        #[cfg(target_os = "android")]
        let _ = file_logger::drain_lines();
        api.set_option(ZygiskOption::DlCloseModuleLibrary);
    }

    fn pre_server_specialize(
        &self,
        mut api: ZygiskApi<V4>,
        _env: EnvUnowned,
        _args: &mut <V4 as ZygiskRaw>::ServerSpecializeArgs,
    ) {
        api.set_option(ZygiskOption::DlCloseModuleLibrary);
    }
}

impl MyModule {
    fn handle_app_specialize(
        &self,
        api: &mut ZygiskApi<V4>,
        env: &mut EnvUnowned,
        args: &mut <V4 as ZygiskRaw>::AppSpecializeArgs,
    ) -> anyhow::Result<()> {
        alog::log("pre_app_specialize entered");
        let result = self.do_handle_app_specialize(api, env, args);
        alog::log(&format!("do_handle result={:?}", result.as_ref().map(|_| "ok")));

        if let Err(e) = flush_log_buffer_to_companion(api) {
            // 这里不能用 error!，否则会产生新的日志又无法 flush。
            // 静默失败，日志将丢失。
            let _ = e;
        }

        result
    }

    fn do_handle_app_specialize(
        &self,
        api: &mut ZygiskApi<V4>,
        env: &mut EnvUnowned,
        args: &mut <V4 as ZygiskRaw>::AppSpecializeArgs,
    ) -> anyhow::Result<()> {
        if !INTEGRITY_OK.get().copied().unwrap_or(false) {
            alog::log("integrity check failed");
            api.set_option(ZygiskOption::DlCloseModuleLibrary);
            return Ok(());
        }
        alog::log("integrity ok");

        let package_name = Self::extract_package_name(env, args)?;
        alog::log(&format!("package={package_name}"));

        // companion 侧现在自己管理会话状态和恢复逻辑；
        // Zygisk 模块侧不再需要跨应用恢复（ACTIVE_RESET_SESSION 已移除）。

        let config_content = match load_config_content(api) {
            Ok(Some(content)) => {
                alog::log("config read ok");
                content
            }
            Ok(None) => {
                alog::log("config file missing");
                api.set_option(ZygiskOption::DlCloseModuleLibrary);
                return Ok(());
            }
            Err(err) => {
                alog::log(&format!("config read error: {err:#}"));
                error!("Failed to load config: {err:#}");
                api.set_option(ZygiskOption::DlCloseModuleLibrary);
                return Ok(());
            }
        };

        if !Config::may_target_package(&config_content, &package_name) {
            alog::log(&format!("{package_name} prefilter rejected"));
            configure_log_level(false);
            api.set_option(ZygiskOption::DlCloseModuleLibrary);
            return Ok(());
        }

        let config = match Config::from_json(&config_content) {
            Ok(config) => {
                alog::log(&format!("config parsed ok: {} apps, {} templates", config.apps.len(), config.templates.len()));
                config
            }
            Err(err) => {
                alog::log(&format!("config parse error: {err:#}"));
                error!("Failed to parse full config for {package_name}: {err:#}");
                api.set_option(ZygiskOption::DlCloseModuleLibrary);
                return Ok(());
            }
        };
        configure_log_level(config.debug);

        if config.debug {
            info!(
                "Config loaded with {} apps and {} templates",
                config.apps.len(),
                config.templates.len()
            );
        }

        let merged = config.get_merged_config(&package_name);

        let Some(merged) = merged else {
            alog::log(&format!("{package_name} not in config"));
            if config.debug {
                info!("App {package_name} not in config, unloading module");
            }
            api.set_option(ZygiskOption::DlCloseModuleLibrary);
            return Ok(());
        };

        let prop_map = Config::build_merged_property_map(&merged);
        alog::log(&format!("prop_map has {} entries, companion_resetprop={}", prop_map.len(), merged.companion_resetprop));
        let wants_property_bridge = !merged.companion_resetprop
            && merged.subprocess_prop_bridge
            && !prop_map.is_empty();
        // cpuinfo 挂载开关：配置里写了 hardware（要伪装 CPU）就补挂 /proc/cpuinfo。
        // 不读文件（zygote 读不到 /data/adb，companion 读文件又会卡住 preAppSpecialize）
        let has_cpuinfo = merged.hardware.as_ref().is_some_and(|h| !h.is_empty());
        let wants_ns = wants_property_bridge || has_cpuinfo;
        let namespace_isolated = if wants_ns {
            match namespace::isolate_current_mount_namespace() {
                Ok(()) => true,
                Err(err) => {
                    alog::log(&format!("namespace isolate error: {err:#}"));
                    error!(
                        "Failed to isolate mount namespace for {package_name}: {err:#}; getprop bridge disabled"
                    );
                    false
                }
            }
        } else {
            false
        };

        // ── 统一执行流（按需调度）──────────────────────────────────────────
        // ① JNI 字段覆写（始终执行）
        alog::log(&format!("hooking build fields for {package_name}"));
        hook_build_fields(env, &merged)?;
        alog::log(&format!("build fields hooked for {package_name}"));

        // GPU 伪装参数（有任一字段就启用）
        if merged.gpu_vendor.is_some() || merged.gpu_renderer.is_some() {
            if let Ok(mut g) = PENDING_GPU.lock() {
                *g = Some((
                    merged.gpu_vendor.clone().unwrap_or_default(),
                    merged.gpu_renderer.clone().unwrap_or_default(),
                    merged.gpu_version.clone().unwrap_or_default(),
                ));
            }
            alog::log(&format!(
                "gpu spoof queued: vendor={} renderer={}",
                merged.gpu_vendor.as_deref().unwrap_or("-"),
                merged.gpu_renderer.as_deref().unwrap_or("-")
            ));
        }

        // 把假 cpuinfo 复制到目标应用自己的数据目录（/data/adb 对应用进程不可读）
        if merged.hardware.as_ref().is_some_and(|h| !h.is_empty()) {
            let app_dir = args.app_data_dir.to_string();
            if !app_dir.is_empty() {
                let dst = format!("{app_dir}/cpuinfo.spoof");
                let copied = std::fs::read("/data/adb/YH/YHGames/cpuinfo.spoof")
                    .ok()
                    .and_then(|data| std::fs::write(&dst, data).ok())
                    .is_some();
                if copied {
                    if let Ok(mut g) = PENDING_CPUINFO_FAKE.lock() {
                        *g = Some(dst.clone());
                    }
                    alog::log(&format!("cpuinfo fake copied to {dst}"));
                } else {
                    alog::log("cpuinfo fake copy failed (keep /data/adb fallback)");
                }
            }
        }

        if config.debug {
            info!("Build fields faked successfully");
        }

        // ①-bis 清除 /proc/self/maps 中匹配模式的属性映射（anti-detection）
        if !merged.hide_maps.is_empty() {
            cow_props::unmap_prop_areas(&merged.hide_maps);
        }

        // ② COW 属性伪造（per-process，覆盖 native 读取，零模块驻留）
        //    companion_resetprop = true 时跳过 COW，全部交给 companion resetprop（全局生效）
        if config.debug {
            info!("Property map: {} entries", prop_map.len());
        }

        let mut bridge_prop_map = HashMap::new();
        if merged.companion_resetprop {
            // 全属性走 companion resetprop（getprop 和进程内读取一致）
            let delete_props = Config::build_delete_props_list(&merged);
            if !prop_map.is_empty() || !delete_props.is_empty() {
                if let Err(e) =
                    spoof_system_props_via_companion(api, &prop_map, &delete_props, &package_name)
                {
                    error!("Companion resetprop (full) failed: {e:?}");
                } else if config.debug {
                    info!(
                        "Companion resetprop (full): {} set + {} delete for {package_name}",
                        prop_map.len(),
                        delete_props.len()
                    );
                }
            }
        } else {
            // 严格进程内模式：只允许 COW，不得把失败项自动降级为全局 resetprop。
            let report = match cow_props::apply_cow_spoof(&prop_map) {
                Ok(report) => {
                    alog::log(&format!("COW ok, patched {} keys", report.patched_keys.len()));
                    report
                }
                Err(e) => {
                    alog::log(&format!("COW failed: {e:#}"));
                    error!(
                        "Strict COW initialization failed for {package_name}: {e:#}; no global properties were changed"
                    );
                    cow_props::CowSpoofReport::default()
                }
            };
            for key in &report.patched_keys {
                if let Some(value) = prop_map.get(key) {
                    bridge_prop_map.insert(key.clone(), value.clone());
                }
            }

            let delete_props = Config::build_delete_props_list(&merged);
            for failure in &report.failures {
                // 自动展开属性族时，设备上不存在某些分区副本是正常情况。
                // 严格 COW 本来就只修改已存在属性，不应在关闭调试时逐条写 ERROR。
                if !failure.is_missing_property() {
                    error!(
                        "Strict COW rejected property '{}' for {package_name}: {}; no global fallback was used",
                        failure.key, failure.reason
                    );
                }
            }
            for key in &delete_props {
                error!(
                    "Strict COW cannot delete property '{key}' for {package_name}; enable global property mode explicitly to use __DELETE__"
                );
            }
            alog::log(&format!(
                "COW result for {package_name}: {} applied ({} created), {} failed",
                report.patched, report.created, report.failures.len()
            ));
            if config.debug {
                info!(
                    "Strict COW result for {package_name}: {} properties applied ({} created), {} failed, {} deletes rejected",
                    report.patched,
                    report.created,
                    report.failures.len(),
                    delete_props.len()
                );
            }
        }

        let bridge_getprop = if namespace_isolated
            && wants_property_bridge
            && !bridge_prop_map.is_empty()
        {
            match subprocess_props::install_environment(&bridge_prop_map) {
                Ok(environment) => {
                    // 当前自定义 Zygisk 不实现 exemptFd。pre 阶段只调度一个独立的
                    // root helper；helper 等 UID 降权完成后再进入最终命名空间挂载。
                    let request = namespace::AppNamespaceRequest {
                        pid: std::process::id(),
                        parent_pid: unsafe { libc::getppid() } as u32,
                        target_uid: *args.uid,
                        post_signal: namespace::make_post_signal(std::process::id()),
                        package_name: package_name.clone(),
                        bridge_getprop: true,
                        debug: config.debug,
                    };
                    match schedule_getprop_bridge(api, request, environment) {
                        Ok(()) => true,
                        Err(err) => {
                            error!(
                                "Failed to schedule getprop bridge for {package_name}: {err:#}; original getprop remains active"
                            );
                            false
                        }
                    }
                }
                Err(err) => {
                    error!(
                        "Failed to install getprop bridge environment for {package_name}: {err:#}"
                    );
                    false
                }
            }
        } else {
            false
        };
        alog::log(&format!(
            "cpuinfo: ns={namespace_isolated} has={has_cpuinfo} bridge={bridge_getprop} for {package_name}"
        ));
        if namespace_isolated && has_cpuinfo && !bridge_getprop {
            let request = namespace::AppNamespaceRequest {
                pid: std::process::id(),
                parent_pid: unsafe { libc::getppid() } as u32,
                target_uid: *args.uid,
                post_signal: namespace::make_post_signal(std::process::id()),
                package_name: package_name.clone(),
                bridge_getprop: false,
                debug: config.debug,
            };
            let cpu_signal = request.post_signal.clone();
            match schedule_app_namespace(api, request) {
                Ok(()) => {
                    if let Ok(mut p) = PENDING_CPUINFO_SIGNAL.lock() {
                        *p = Some(cpu_signal);
                    }
                    if config.debug {
                        info!("cpuinfo namespace scheduled for {package_name}");
                    }
                }
                Err(err) => {
                    alog::log(&format!("cpuinfo namespace schedule failed: {err:#}"));
                    error!("Failed to schedule cpuinfo namespace for {package_name}: {err:#}");
                }
            }
        }
        if config.debug {
            info!(
                "Namespace actions for {package_name}: isolated={namespace_isolated}, getprop_bridge_scheduled={bridge_getprop}, cpuinfo={has_cpuinfo}"
            );
        }

        // 无待处理桥接时立即请求卸载；桥接/cpuinfo 场景要等 post 发完 signal 再卸载，
        // 否则 post 回调不执行 → watcher 等 specialize 超时 → cpuinfo 补挂永远失败
        let cpuinfo_pending = namespace_isolated && has_cpuinfo;
        if !bridge_getprop && !cpuinfo_pending {
            api.set_option(ZygiskOption::DlCloseModuleLibrary);
        }
        Ok(())
    }

    fn extract_package_name(
        env: &mut EnvUnowned,
        args: &<V4 as ZygiskRaw>::AppSpecializeArgs,
    ) -> anyhow::Result<String> {
        let result: String = env
            .with_env(|_jenv| -> Result<String, jni::errors::Error> {
                let app_data_dir = args.app_data_dir.to_string();

                if let Some(package) = app_data_dir.rsplit('/').next()
                    && !package.is_empty()
                {
                    return Ok(package.to_string());
                }

                let nice_name = args.nice_name.to_string();

                let mut nice_name: String = nice_name;
                if let Some(idx) = nice_name.find(':') {
                    nice_name.truncate(idx);
                }

                Ok(nice_name)
            })
            .resolve::<ThrowRuntimeExAndDefault>();
        Ok(result)
    }
}

fn schedule_getprop_bridge(
    api: &mut ZygiskApi<V4>,
    request: namespace::AppNamespaceRequest,
    environment: BridgeEnvironment,
) -> anyhow::Result<()> {
    let proxy_identity = match namespace::get_proxy_identity() {
        Ok(identity) => identity,
        Err(err) => {
            environment.rollback();
            return Err(err);
        }
    };
    if let Err(err) = schedule_app_namespace(api, request.clone()) {
        environment.rollback();
        return Err(err);
    }

    let mut pending = match PENDING_GETPROP_BRIDGE.lock() {
        Ok(pending) => pending,
        Err(_) => {
            environment.rollback();
            anyhow::bail!("pending getprop bridge state is poisoned");
        }
    };
    if let Some(stale) = pending.take() {
        stale.environment.rollback();
    }
    *pending = Some(PendingGetpropBridge {
        package_name: request.package_name,
        post_signal: request.post_signal,
        proxy_identity,
        environment,
    });
    Ok(())
}

fn load_config_content(api: &mut ZygiskApi<V4>) -> anyhow::Result<Option<String>> {
    // Zygisk Next 1.5.3 起 sepolicy 调整，应用进程读不到 /data/adb → 交给 companion(root) 读
    let response = companion::send_companion_command(api, &companion::CompanionRequest::ReadConfig)?;
    if response.status != 0 {
        alog::log("companion read config failed");
        return Ok(None);
    }
    let content = response.content.filter(|c| !c.trim().is_empty());
    if content.is_some() {
        alog::log("config read via companion");
    } else {
        alog::log("config empty via companion");
    }
    Ok(content)
}

fn configure_log_level(debug_enabled: bool) {
    let level = if debug_enabled {
        LevelFilter::Info
    } else {
        LevelFilter::Error
    };
    log::set_max_level(level);
}

fn flush_log_buffer_to_companion(api: &mut ZygiskApi<V4>) -> anyhow::Result<()> {
    let lines = file_logger::drain_lines();
    if lines.is_empty() {
        return Ok(());
    }

    let request = companion::CompanionRequest::WriteLog(companion::WriteLogRequest { lines });
    let response = companion::send_companion_command(api, &request)?;
    if response.status != 0 {
        anyhow::bail!(
            response
                .message
                .unwrap_or_else(|| "companion write log failed".to_string())
        );
    }
    Ok(())
}

// Note: The register_module macro should handle the EnvUnowned properly
// The unwrap_unchecked issue is a macro expansion problem in jni 0.22
// We'll let the macro handle this internally
zygisk_api::register_module!(MyModule);
zygisk_api::register_companion!(handle_companion_request);
