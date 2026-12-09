use std::{
    ffi::CString,
    fs,
    mem::MaybeUninit,
    os::fd::{AsRawFd, FromRawFd, OwnedFd},
    thread,
    time::{Duration, Instant},
};

use anyhow::Context;
use log::{error, info};
use serde::{Deserialize, Serialize};

const INSTALLED_PROXY_PATH: &str = "/data/adb/modules/YHGames/YHGames";
const UPDATE_PROXY_PATH: &str = "/data/adb/modules_update/YHGames/YHGames";
const GETPROP_PATH: &str = "/system/bin/getprop";
const AT_EMPTY_PATH: libc::c_uint = 0x1000;
const OPEN_TREE_CLONE: libc::c_uint = 0x0000_0001;
const OPEN_TREE_CLOEXEC: libc::c_uint = libc::O_CLOEXEC as libc::c_uint;
const MOVE_MOUNT_F_EMPTY_PATH: libc::c_uint = 0x0000_0004;
const SPECIALIZATION_TIMEOUT: Duration = Duration::from_secs(3);
const SPECIALIZATION_POLL_INTERVAL: Duration = Duration::from_millis(5);

#[derive(Clone, Serialize, Deserialize, Debug)]
pub struct AppNamespaceRequest {
    pub pid: u32,
    pub parent_pid: u32,
    pub target_uid: i32,
    pub post_signal: String,
    pub package_name: String,
    pub bridge_getprop: bool,
    pub debug: bool,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct FileIdentity {
    device: libc::dev_t,
    inode: libc::ino_t,
}

pub struct ProcessNameGuard {
    original: [libc::c_char; 16],
}

impl Drop for ProcessNameGuard {
    fn drop(&mut self) {
        unsafe {
            libc::prctl(
                libc::PR_SET_NAME,
                self.original.as_ptr() as libc::c_ulong,
                0,
                0,
                0,
            );
        }
    }
}

struct ProxyBinary {
    fd: OwnedFd,
    path: &'static str,
}

enum MountedAttemptFailure {
    RolledBack(anyhow::Error),
    RollbackFailed(anyhow::Error),
}

/// 在 Zygisk pre-specialize（仍具有 mount namespace 权限）阶段创建目标应用
/// 专属的命名空间。后续 companion 的 bind/umount 因而不会传播到 Zygote、
/// 其他应用或全局系统。
pub fn isolate_current_mount_namespace() -> anyhow::Result<()> {
    if unsafe { libc::unshare(libc::CLONE_NEWNS) } != 0 {
        return Err(std::io::Error::last_os_error()).context("unshare(CLONE_NEWNS) failed");
    }

    // 使用 slave 而不是 private：阻止修改向父命名空间传播，同时保留正常
    // Android mountinfo 中的 master 传播标记，避免破坏系统挂载更新语义。
    let root = c"/";
    if unsafe {
        libc::mount(
            std::ptr::null(),
            root.as_ptr(),
            std::ptr::null(),
            (libc::MS_REC | libc::MS_SLAVE) as libc::c_ulong,
            std::ptr::null(),
        )
    } != 0
    {
        return Err(std::io::Error::last_os_error())
            .context("failed to mark isolated namespace as slave");
    }

    Ok(())
}

/// 在普通 pre-specialize companion 会话中调度一个短生命周期 root helper。
/// helper 不继承请求 socket，也不依赖 exemptFd；它等待目标进程完成 UID
/// 降权后，才进入最终 mount namespace 执行挂载。
pub fn spawn_namespace_watcher(
    request: AppNamespaceRequest,
    inherited_socket_fd: libc::c_int,
) -> anyhow::Result<()> {
    if request.pid == 0 {
        anyhow::bail!("invalid target pid");
    }
    if request.target_uid <= 0 {
        anyhow::bail!("invalid target uid {}", request.target_uid);
    }
    validate_post_signal(&request.post_signal)?;

    crate::alog::log(&format!("watcher: spawn for {} pid={} uid={}", request.package_name, request.pid, request.target_uid));
    let start_time = read_process_start_time(request.pid)
        .context("capture target process identity before scheduling namespace helper")?;
    let first_child = unsafe { libc::fork() };
    if first_child < 0 {
        return Err(std::io::Error::last_os_error())
            .context("namespace watcher first fork failed");
    }
    if first_child == 0 {
        if inherited_socket_fd >= 0 {
            unsafe {
                libc::close(inherited_socket_fd);
            }
        }

        let worker = unsafe { libc::fork() };
        if worker < 0 {
            unsafe {
                libc::_exit(111);
            }
        }
        if worker > 0 {
            unsafe {
                libc::_exit(0);
            }
        }

        unsafe {
            libc::setsid();
        }
        let package_name = request.package_name.clone();
        let result = wait_for_specialization(&request, start_time)
            .and_then(|()| prepare_target_namespace(&request));
        match &result {
            Ok(method) => {
                crate::alog::log(&format!("watcher: done for {} pid={} via {}", package_name, request.pid, method.as_deref().unwrap_or("no action")));
                if request.debug {
                    info!(
                        "Deferred getprop bridge completed via {} for {package_name} (pid {})",
                        method.as_deref().unwrap_or("no mount action"),
                        request.pid,
                    );
                }
            }
            Err(err) => {
                crate::alog::log(&format!("watcher: FAILED for {package_name} pid={}: {err:#}", request.pid));
                error!(
                    "Deferred getprop bridge failed for {package_name} (pid {}): {err:#}; original getprop remains active",
                    request.pid
                )
            }
        }
        unsafe {
            libc::_exit(if result.is_ok() { 0 } else { 1 });
        }
    }

    let mut status = 0;
    if unsafe { libc::waitpid(first_child, &mut status, 0) } < 0 {
        return Err(std::io::Error::last_os_error())
            .context("namespace watcher first-child waitpid failed");
    }
    if !libc::WIFEXITED(status) || libc::WEXITSTATUS(status) != 0 {
        anyhow::bail!("namespace watcher worker could not be started (status {status})");
    }
    Ok(())
}

fn wait_for_specialization(
    request: &AppNamespaceRequest,
    expected_start_time: u64,
) -> anyhow::Result<()> {
    let deadline = Instant::now() + SPECIALIZATION_TIMEOUT;
    loop {
        let current_start_time = read_process_start_time(request.pid)
            .context("target process disappeared while waiting for specialization")?;
        if current_start_time != expected_start_time {
            anyhow::bail!(
                "target pid {} was reused while waiting for specialization",
                request.pid
            );
        }

        let uids = read_process_uids(request.pid)?;
        // 不依赖进程改名（prctl 改的名字会被 AMS 覆盖，实测永远匹配不上）：
        // UID 已降到目标 uid = specialize 完成、mount namespace 已定，直接尝试挂载
        if uids
            .iter()
            .all(|uid| *uid == request.target_uid as u32)
        {
            // UID 已降权：等 300ms 让 Zygisk 把 mount namespace 处理完，再确认身份后挂载
            thread::sleep(Duration::from_millis(300));
            if read_process_start_time(request.pid)? == expected_start_time
            {
                return Ok(());
            }
        }

        if Instant::now() >= deadline {
            anyhow::bail!(
                "timed out waiting {:?} for pid {} to reach post-specialize (uid {}, signal {})",
                SPECIALIZATION_TIMEOUT,
                request.pid,
                request.target_uid,
                request.post_signal
            );
        }
        thread::sleep(SPECIALIZATION_POLL_INTERVAL);
    }
}

fn any_thread_comm_matches(pid: u32, expected: &str) -> bool {
    let dir = match fs::read_dir(format!("/proc/{pid}/task")) {
        Ok(d) => d,
        Err(_) => return false,
    };
    for entry in dir.flatten() {
        if let Ok(name) = fs::read_to_string(entry.path().join("comm")) {
            if name.trim_end_matches(['\n', '\r']) == expected {
                return true;
            }
        }
    }
    false
}

fn read_process_comm(pid: u32) -> anyhow::Result<String> {
    Ok(fs::read_to_string(format!("/proc/{pid}/task/{pid}/comm"))
        .with_context(|| format!("read /proc/{pid}/task/{pid}/comm"))?
        .trim_end_matches(['\n', '\r'])
        .to_string())
}

fn read_process_uids(pid: u32) -> anyhow::Result<[u32; 4]> {
    let status = fs::read_to_string(format!("/proc/{pid}/status"))
        .with_context(|| format!("read /proc/{pid}/status"))?;
    let line = status
        .lines()
        .find(|line| line.starts_with("Uid:"))
        .context("Uid line is missing from process status")?;
    let mut values = line.split_ascii_whitespace().skip(1);
    let mut uids = [0_u32; 4];
    for uid in &mut uids {
        *uid = values
            .next()
            .context("incomplete Uid line in process status")?
            .parse()
            .context("invalid uid in process status")?;
    }
    Ok(uids)
}

fn read_process_start_time(pid: u32) -> anyhow::Result<u64> {
    let stat = fs::read_to_string(format!("/proc/{pid}/stat"))
        .with_context(|| format!("read /proc/{pid}/stat"))?;
    let command_end = stat
        .rfind(')')
        .context("invalid process stat command field")?;
    stat[command_end + 1..]
        .split_ascii_whitespace()
        .nth(19)
        .context("process start time is missing from stat")?
        .parse()
        .context("invalid process start time in stat")
}

pub fn get_proxy_identity() -> anyhow::Result<FileIdentity> {
    let proxy = open_proxy_binary()?;
    file_identity(proxy.fd.as_raw_fd()).context("read getprop proxy identity")
}

pub fn make_post_signal(pid: u32) -> String {
    format!("yhg{pid:08x}")
}

pub fn signal_post_specialize(
    signal: &str,
) -> anyhow::Result<ProcessNameGuard> {
    validate_post_signal(signal)?;
    let signal = CString::new(signal)?;
    let mut original = [0 as libc::c_char; 16];
    if unsafe {
        libc::prctl(
            libc::PR_GET_NAME,
            original.as_mut_ptr() as libc::c_ulong,
            0,
            0,
            0,
        )
    } != 0
    {
        return Err(std::io::Error::last_os_error())
            .context("prctl(PR_GET_NAME) failed");
    }
    if unsafe {
        libc::prctl(
            libc::PR_SET_NAME,
            signal.as_ptr() as libc::c_ulong,
            0,
            0,
            0,
        )
    } != 0
    {
        return Err(std::io::Error::last_os_error())
            .context("prctl(PR_SET_NAME) failed");
    }
    Ok(ProcessNameGuard { original })
}

fn validate_post_signal(signal: &str) -> anyhow::Result<()> {
    if signal.is_empty() || signal.len() > 15 {
        anyhow::bail!(
            "post-specialize signal length {} is outside 1..=15",
            signal.len()
        );
    }
    if !signal.bytes().all(|byte| byte.is_ascii_alphanumeric()) {
        anyhow::bail!("post-specialize signal contains invalid characters");
    }
    Ok(())
}

pub fn wait_for_getprop_proxy(
    expected: FileIdentity,
    timeout: Duration,
) -> anyhow::Result<()> {
    let deadline = Instant::now() + timeout;
    loop {
        if let Ok(current) = path_identity(GETPROP_PATH)
            && current == expected
        {
            return Ok(());
        }
        if Instant::now() >= deadline {
            anyhow::bail!(
                "timed out after {:?} waiting for the root helper to mount the getprop proxy",
                timeout
            );
        }
        thread::sleep(SPECIALIZATION_POLL_INTERVAL);
    }
}

/// 当前进程已经是脱离 companion 的短生命周期 worker，可以直接 setns；
/// 完成挂载后 worker 立即退出，不需要再 fork 一层并通过 pipe 回传结果。
const CPUINFO_SPOOF: &str = "/data/adb/YH/YHGames/cpuinfo.spoof";
const CPUINFO_TARGET: &str = "/proc/cpuinfo";

/// 在目标应用命名空间里把假 cpuinfo bind mount 到 /proc/cpuinfo
fn bind_cpuinfo(source_fd: libc::c_int) -> anyhow::Result<()> {
    let src = CString::new(format!("/proc/self/fd/{source_fd}"))?;
    let tgt = CString::new(CPUINFO_TARGET)?;
    if unsafe {
        libc::mount(
            src.as_ptr(),
            tgt.as_ptr(),
            std::ptr::null(),
            libc::MS_BIND as libc::c_ulong,
            std::ptr::null(),
        )
    } != 0
    {
        return Err(std::io::Error::last_os_error()).context("bind mount cpuinfo failed");
    }
    Ok(())
}

/// 在目标应用里屏蔽 CPU 型号：/sys/devices/soc0/machine 等挂到 /dev/null（读空）
fn hide_soc_info() {
    let null = CString::new("/dev/null").unwrap_or_default();
    for target in [
        "/sys/devices/soc0/machine",
        "/sys/devices/soc0/soc_id",
        "/sys/devices/soc0/platform",
        "/sys/devices/soc0/family",
    ] {
        let tgt = match CString::new(target) {
            Ok(c) => c,
            Err(_) => continue,
        };
        let r = unsafe {
            libc::mount(
                null.as_ptr(),
                tgt.as_ptr(),
                std::ptr::null(),
                libc::MS_BIND as libc::c_ulong,
                std::ptr::null(),
            )
        };
        if r == 0 {
            crate::alog::log(&format!("soc info hidden: {target}"));
        } else {
            crate::alog::log(&format!("soc info hide failed: {target}: {}", std::io::Error::last_os_error()));
        }
    }
}

fn prepare_target_namespace(
    request: &AppNamespaceRequest,
) -> anyhow::Result<Option<String>> {
    if request.pid == 0 {
        anyhow::bail!("invalid target pid");
    }

    // 代理源必须在 setns 前打开：目标应用命名空间可能无法遍历 /data/adb，
    // 但打开的 fd 仍可作为 bind mount 源。
    let proxy = if request.bridge_getprop {
        Some(open_proxy_binary()?)
    } else {
        None
    };
    // open_tree 也必须在 setns 前执行。它把代理文件变成一个脱离挂载树的
    // mount fd，进入目标 namespace 后可由 move_mount 原子挂接，不依赖
    // /proc/self/fd 路径能否作为传统 bind mount 源。
    let detached_mount = proxy
        .as_ref()
        .map(|proxy| clone_proxy_mount(proxy.fd.as_raw_fd()));

    // cpuinfo 源也必须在 setns 前打开（目标 ns 可能遍历不到 /data/adb）
    let cpuinfo_fd = {
        let p = CString::new(CPUINFO_SPOOF)?;
        let fd = unsafe { libc::open(p.as_ptr(), libc::O_RDONLY | libc::O_CLOEXEC) };
        fd
    };

    let namespace_path = format!("/proc/{}/ns/mnt", request.pid);
    let namespace = open_owned(&namespace_path, libc::O_RDONLY | libc::O_CLOEXEC)?;
    ensure_target_namespace_is_private(
        namespace.as_raw_fd(),
        request.parent_pid,
    )?;
    if unsafe { libc::setns(namespace.as_raw_fd(), libc::CLONE_NEWNS) } != 0 {
        return Err(std::io::Error::last_os_error()).context("setns(target mount namespace) failed");
    }

    if cpuinfo_fd < 0 {
        crate::alog::log(&format!("cpuinfo spoof: open source failed for pid {}", request.pid));
    }
    // 顺便屏蔽 /sys 里的 CPU 型号
    hide_soc_info();
    if cpuinfo_fd >= 0 {
        let r = bind_cpuinfo(cpuinfo_fd);
        unsafe { libc::close(cpuinfo_fd) };
        if let Err(e) = r {
            error!("cpuinfo spoof mount failed: {e:#}");
            crate::alog::log(&format!("cpuinfo spoof mount failed (pid {}): {e:#}", request.pid));
        } else {
            info!("cpuinfo spoof mounted for pid {}", request.pid);
            crate::alog::log(&format!("cpuinfo spoof mounted for pid {}", request.pid));
        }
    }

    if let Some(proxy) = proxy {
        let method = bind_getprop_proxy(
            &proxy,
            detached_mount.expect("detached mount result must exist with proxy"),
        )?;
        return Ok(Some(method));
    }

    Ok(None)
}

fn ensure_target_namespace_is_private(
    target_namespace_fd: libc::c_int,
    parent_pid: u32,
) -> anyhow::Result<()> {
    if parent_pid == 0 {
        anyhow::bail!("invalid target parent pid");
    }

    let target = namespace_identity(target_namespace_fd)?;
    for (label, path) in [
        ("init", "/proc/1/ns/mnt".to_string()),
        (
            "parent zygote",
            format!("/proc/{parent_pid}/ns/mnt"),
        ),
    ] {
        let namespace = open_owned(&path, libc::O_RDONLY | libc::O_CLOEXEC)
            .with_context(|| format!("open {label} mount namespace for isolation check"))?;
        let other = namespace_identity(namespace.as_raw_fd())
            .with_context(|| format!("stat {label} mount namespace"))?;
        if target == other {
            anyhow::bail!(
                "refusing getprop mount: target still shares the {label} mount namespace"
            );
        }
    }
    Ok(())
}

#[derive(Clone, Copy, PartialEq, Eq)]
struct NamespaceIdentity {
    device: libc::dev_t,
    inode: libc::ino_t,
}

fn namespace_identity(fd: libc::c_int) -> anyhow::Result<NamespaceIdentity> {
    let mut stat = MaybeUninit::<libc::stat>::zeroed();
    if unsafe { libc::fstat(fd, stat.as_mut_ptr()) } != 0 {
        return Err(std::io::Error::last_os_error())
            .context("fstat(mount namespace) failed");
    }
    let stat = unsafe { stat.assume_init() };
    Ok(NamespaceIdentity {
        device: stat.st_dev,
        inode: stat.st_ino,
    })
}

fn file_identity(fd: libc::c_int) -> anyhow::Result<FileIdentity> {
    let mut stat = MaybeUninit::<libc::stat>::zeroed();
    if unsafe { libc::fstat(fd, stat.as_mut_ptr()) } != 0 {
        return Err(std::io::Error::last_os_error()).context("fstat failed");
    }
    let stat = unsafe { stat.assume_init() };
    Ok(FileIdentity {
        device: stat.st_dev,
        inode: stat.st_ino,
    })
}

fn path_identity(path: &str) -> anyhow::Result<FileIdentity> {
    let path = CString::new(path)?;
    let mut stat = MaybeUninit::<libc::stat>::zeroed();
    if unsafe { libc::stat(path.as_ptr(), stat.as_mut_ptr()) } != 0 {
        return Err(std::io::Error::last_os_error())
            .with_context(|| format!("stat({path:?})"));
    }
    let stat = unsafe { stat.assume_init() };
    Ok(FileIdentity {
        device: stat.st_dev,
        inode: stat.st_ino,
    })
}

fn open_proxy_binary() -> anyhow::Result<ProxyBinary> {
    for path in [INSTALLED_PROXY_PATH, UPDATE_PROXY_PATH] {
        if let Ok(fd) = open_owned(path, libc::O_RDONLY | libc::O_CLOEXEC) {
            best_effort_relabel_system_file(fd.as_raw_fd());
            return Ok(ProxyBinary { fd, path });
        }
    }
    anyhow::bail!("YHGames proxy binary is unavailable")
}

fn best_effort_relabel_system_file(fd: libc::c_int) {
    let name = c"security.selinux";
    let value = b"u:object_r:system_file:s0\0";
    unsafe {
        libc::fsetxattr(
            fd,
            name.as_ptr(),
            value.as_ptr().cast(),
            value.len(),
            0,
        );
    }
}

fn clone_proxy_mount(proxy_fd: libc::c_int) -> anyhow::Result<OwnedFd> {
    let flags = AT_EMPTY_PATH | OPEN_TREE_CLONE | OPEN_TREE_CLOEXEC;
    let fd = unsafe {
        libc::syscall(
            libc::SYS_open_tree,
            proxy_fd,
            c"".as_ptr(),
            flags,
        )
    } as libc::c_int;
    if fd < 0 {
        return Err(std::io::Error::last_os_error())
            .context("open_tree(getprop proxy fd, AT_EMPTY_PATH | OPEN_TREE_CLONE) failed");
    }
    Ok(unsafe { OwnedFd::from_raw_fd(fd) })
}

fn bind_getprop_proxy(
    proxy: &ProxyBinary,
    detached_mount: anyhow::Result<OwnedFd>,
) -> anyhow::Result<String> {
    let target = CString::new(GETPROP_PATH)?;
    let mut failures = Vec::new();

    match detached_mount {
        Ok(detached_mount) => {
            let moved = unsafe {
                libc::syscall(
                    libc::SYS_move_mount,
                    detached_mount.as_raw_fd(),
                    c"".as_ptr(),
                    libc::AT_FDCWD,
                    target.as_ptr(),
                    MOVE_MOUNT_F_EMPTY_PATH,
                )
            };
            if moved == 0 {
                if let Some(outcome) = finish_mount_attempt(
                    "open_tree+move_mount",
                    proxy.fd.as_raw_fd(),
                    &target,
                    &mut failures,
                )? {
                    return Ok(outcome);
                }
            } else {
                failures.push(format!(
                    "open_tree+move_mount attach failed: {}",
                    std::io::Error::last_os_error()
                ));
            }
        }
        Err(err) => failures.push(format!("open_tree clone failed: {err:#}")),
    }

    let direct_source = CString::new(proxy.path)?;
    if unsafe {
        libc::mount(
            direct_source.as_ptr(),
            target.as_ptr(),
            std::ptr::null(),
            libc::MS_BIND as libc::c_ulong,
            std::ptr::null(),
        )
    } == 0
    {
        if let Some(outcome) = finish_mount_attempt(
            "direct-path bind fallback",
            proxy.fd.as_raw_fd(),
            &target,
            &mut failures,
        )? {
            return Ok(outcome);
        }
    } else {
        failures.push(format!(
            "direct-path bind fallback failed: {}",
            std::io::Error::last_os_error()
        ));
    }

    let proc_source = CString::new(format!("/proc/self/fd/{}", proxy.fd.as_raw_fd()))?;
    if unsafe {
        libc::mount(
            proc_source.as_ptr(),
            target.as_ptr(),
            std::ptr::null(),
            libc::MS_BIND as libc::c_ulong,
            std::ptr::null(),
        )
    } == 0
    {
        if let Some(outcome) = finish_mount_attempt(
            "proc-fd bind fallback",
            proxy.fd.as_raw_fd(),
            &target,
            &mut failures,
        )? {
            return Ok(outcome);
        }
    } else {
        failures.push(format!(
            "proc-fd bind fallback failed: {}",
            std::io::Error::last_os_error()
        ));
    }

    anyhow::bail!(
        "all getprop bridge mount methods failed; original /system/bin/getprop preserved: {}",
        failures.join(" | ")
    )
}

fn finish_mount_attempt(
    method: &'static str,
    proxy_fd: libc::c_int,
    target: &CString,
    failures: &mut Vec<String>,
) -> anyhow::Result<Option<String>> {
    let remount_warning = remount_getprop_read_only(target).err();

    match verify_getprop_mount(proxy_fd, target) {
        Ok(()) => {
            let outcome = if let Some(warning) = remount_warning {
                format!("{method} (read-only remount warning: {warning})")
            } else {
                method.to_string()
            };
            Ok(Some(outcome))
        }
        Err(MountedAttemptFailure::RolledBack(err)) => {
            failures.push(format!("{method} verification failed: {err:#}"));
            Ok(None)
        }
        Err(MountedAttemptFailure::RollbackFailed(err)) => Err(err).with_context(|| {
            format!(
                "{method} verification failed and original /system/bin/getprop could not be restored"
            )
        }),
    }
}

fn remount_getprop_read_only(target: &CString) -> std::io::Result<()> {
    if unsafe {
        libc::mount(
            std::ptr::null(),
            target.as_ptr(),
            std::ptr::null(),
            (libc::MS_BIND
                | libc::MS_REMOUNT
                | libc::MS_RDONLY
                | libc::MS_NOSUID
                | libc::MS_NODEV) as libc::c_ulong,
            std::ptr::null(),
        )
    } == 0
    {
        Ok(())
    } else {
        Err(std::io::Error::last_os_error())
    }
}

fn verify_getprop_mount(
    proxy_fd: libc::c_int,
    target: &CString,
) -> Result<(), MountedAttemptFailure> {
    let mut source_stat = MaybeUninit::<libc::stat>::zeroed();
    if unsafe { libc::fstat(proxy_fd, source_stat.as_mut_ptr()) } != 0 {
        let error = anyhow::Error::new(std::io::Error::last_os_error())
            .context("fstat(getprop proxy source) failed after mount");
        return Err(rollback_mounted_attempt(target, error));
    }
    let mut target_stat = MaybeUninit::<libc::stat>::zeroed();
    if unsafe { libc::stat(target.as_ptr(), target_stat.as_mut_ptr()) } != 0 {
        let error = anyhow::Error::new(std::io::Error::last_os_error())
            .context("stat(/system/bin/getprop) failed after mount");
        return Err(rollback_mounted_attempt(target, error));
    }

    let source_stat = unsafe { source_stat.assume_init() };
    let target_stat = unsafe { target_stat.assume_init() };
    if source_stat.st_dev != target_stat.st_dev || source_stat.st_ino != target_stat.st_ino {
        return Err(rollback_mounted_attempt(
            target,
            anyhow::anyhow!(
                "device/inode mismatch (source {}:{}, target {}:{})",
                source_stat.st_dev,
                source_stat.st_ino,
                target_stat.st_dev,
                target_stat.st_ino
            ),
        ));
    }
    Ok(())
}

fn rollback_mounted_attempt(
    target: &CString,
    error: anyhow::Error,
) -> MountedAttemptFailure {
    if let Some(rollback_error) = rollback_getprop_bind(target) {
        MountedAttemptFailure::RollbackFailed(anyhow::anyhow!(
            "{error:#}; rollback failed: {rollback_error}"
        ))
    } else {
        MountedAttemptFailure::RolledBack(error)
    }
}

fn rollback_getprop_bind(target: &CString) -> Option<std::io::Error> {
    if unsafe { libc::umount2(target.as_ptr(), libc::MNT_DETACH) } == 0 {
        None
    } else {
        Some(std::io::Error::last_os_error())
    }
}

fn open_owned(path: &str, flags: libc::c_int) -> anyhow::Result<OwnedFd> {
    let path = CString::new(path)?;
    let fd = unsafe { libc::open(path.as_ptr(), flags) };
    if fd < 0 {
        return Err(std::io::Error::last_os_error()).with_context(|| format!("open({path:?})"));
    }
    Ok(unsafe { OwnedFd::from_raw_fd(fd) })
}
