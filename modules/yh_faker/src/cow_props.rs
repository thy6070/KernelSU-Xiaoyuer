//! COW 属性伪造引擎。
//!
//! - 已有属性：bionic `__system_property_find()` + COW remap + 原地 patch
//! - 不存在属性：按 Android property_info 上下文路由，在 COW 私有区创建 trie 节点
//! - 不依赖 companion resetprop，per-process 隔离零驻留

use std::{cell::RefCell, collections::HashMap, ffi::CStr};

use anyhow::Context;
use log::{info, warn};
use prop_rs::PropertyContext;
use prop_rs_android::mmap_prop_area::MmapPropArea;

// ── bionic 类型定义 ────────────────────────────────────────────────────────

type FnSystemPropertyFind = unsafe extern "C" fn(*const libc::c_char) -> *const libc::c_void;
type FnSystemPropertyGet =
    unsafe extern "C" fn(*const libc::c_char, *mut libc::c_char) -> libc::c_int;
type PropertyReadCallback = unsafe extern "C" fn(
    *mut libc::c_void,
    *const libc::c_char,
    *const libc::c_char,
    u32,
);
type FnSystemPropertyReadCallback = unsafe extern "C" fn(
    *const libc::c_void,
    PropertyReadCallback,
    *mut libc::c_void,
);

const PROP_VALUE_MAX: usize = 92;
const MAX_READ_ONLY_PROP_VALUE: usize = 4096;

#[derive(Debug)]
pub struct CowPropertyFailure {
    pub key: String,
    pub reason: String,
}

impl CowPropertyFailure {
    pub fn is_missing_property(&self) -> bool {
        self.reason.starts_with("property context area is not mapped")
    }
}

#[derive(Debug, Default)]
pub struct CowSpoofReport {
    /// 成功应用的属性总数（包含修改已有属性和创建缺失属性）。
    pub patched: usize,
    /// 其中在当前进程私有属性区新创建的属性数量。
    pub created: usize,
    pub patched_keys: Vec<String>,
    pub created_keys: Vec<String>,
    pub failures: Vec<CowPropertyFailure>,
}

impl CowSpoofReport {
    pub fn applied(&self) -> usize {
        self.patched
    }
}

// ── COW 范围缓存（per-thread，避免重复 remap 同一区域）────────────────────

struct PropRange {
    start: usize,
    end: usize,
}

thread_local! {
    static COW_RANGES: RefCell<Vec<PropRange>> = const { RefCell::new(Vec::new()) };
}

// ── bionic 符号加载 ────────────────────────────────────────────────────────

fn sys_prop_find() -> Option<FnSystemPropertyFind> {
    let sym = unsafe { libc::dlsym(libc::RTLD_DEFAULT, c"__system_property_find".as_ptr()) };
    if sym.is_null() {
        None
    } else {
        Some(unsafe { std::mem::transmute::<*mut libc::c_void, FnSystemPropertyFind>(sym) })
    }
}

fn sys_prop_get() -> Option<FnSystemPropertyGet> {
    let sym = unsafe { libc::dlsym(libc::RTLD_DEFAULT, c"__system_property_get".as_ptr()) };
    if sym.is_null() {
        None
    } else {
        Some(unsafe { std::mem::transmute::<*mut libc::c_void, FnSystemPropertyGet>(sym) })
    }
}

fn sys_prop_read_callback() -> Option<FnSystemPropertyReadCallback> {
    let sym =
        unsafe { libc::dlsym(libc::RTLD_DEFAULT, c"__system_property_read_callback".as_ptr()) };
    if sym.is_null() {
        None
    } else {
        Some(unsafe {
            std::mem::transmute::<*mut libc::c_void, FnSystemPropertyReadCallback>(sym)
        })
    }
}

// ── 入口 ───────────────────────────────────────────────────────────────────

/// 对目标进程的所有属性应用 COW 伪造。
///
/// - 已有属性：COW remap + 原地 patch
/// - 不存在属性：由 Android property_info 精确解析所属上下文，并在私有区创建
///
/// 返回逐属性处理报告。所有写入均发生在 MAP_PRIVATE 映射，调用方不得把失败项
/// 降级为全局 resetprop。
pub fn apply_cow_spoof(
    prop_map: &HashMap<String, String>,
) -> anyhow::Result<CowSpoofReport> {
    let mut report = CowSpoofReport::default();
    if prop_map.is_empty() {
        return Ok(report);
    }

    let find_fn = match sys_prop_find() {
        Some(f) => f,
        None => {
            for key in prop_map.keys() {
                report.failures.push(CowPropertyFailure {
                    key: key.clone(),
                    reason: "__system_property_find unavailable".to_string(),
                });
            }
            return Ok(report);
        }
    };
    let get_fn = match sys_prop_get() {
        Some(f) => f,
        None => {
            for key in prop_map.keys() {
                report.failures.push(CowPropertyFailure {
                    key: key.clone(),
                    reason: "__system_property_get unavailable; strict readback is required"
                        .to_string(),
                });
            }
            return Ok(report);
        }
    };

    let filtered: Vec<(&str, &str)> = prop_map
        .iter()
        .filter(|(key, value)| {
            if key.is_empty() {
                report.failures.push(CowPropertyFailure {
                    key: "<empty>".to_string(),
                    reason: "property name is empty".to_string(),
                });
                return false;
            }
            if value.len() > MAX_READ_ONLY_PROP_VALUE {
                report.failures.push(CowPropertyFailure {
                    key: (*key).clone(),
                    reason: format!(
                        "value is {} bytes; strict COW safety limit is {}",
                        value.len(),
                        MAX_READ_ONLY_PROP_VALUE
                    ),
                });
                return false;
            }
            if value.len() >= PROP_VALUE_MAX && !key.starts_with("ro.") {
                report.failures.push(CowPropertyFailure {
                    key: (*key).clone(),
                    reason: format!(
                        "mutable property value is {} bytes; Android limit is {}",
                        value.len(),
                        PROP_VALUE_MAX - 1
                    ),
                });
                return false;
            }
            true
        })
        .map(|(k, v)| (k.as_str(), v.as_str()))
        .collect();

    if filtered.is_empty() {
        return Ok(report);
    }

    let mappings = collect_prop_area_mappings();
    if mappings.is_empty() {
        for (key, _) in filtered {
            report.failures.push(CowPropertyFailure {
                key: key.to_string(),
                reason: "no /dev/__properties__ mappings found".to_string(),
            });
        }
        return Ok(report);
    }

    // property_info 是 bionic 自己使用的属性名 -> SELinux 上下文路由表。
    // 只读取该表来定位缺失属性应该进入哪个私有 prop_area，不猜测路径。
    let property_context = match PropertyContext::for_android() {
        Ok(context) => Some(context),
        Err(err) => {
            warn!("Failed to load Android property context routing: {err}");
            None
        }
    };

    // 预初始化 serial area（供所有 update() 调用共享）
    let mut serial_pa = match cow_serial_area(&mappings) {
        Ok(pa) => Some(pa),
        Err(e) => {
            warn!("Failed to COW serial area: {e}, patches will use fallback");
            None
        }
    };

    for (key, value) in &filtered {
        let apply_result = match cow_patch_existing(
            find_fn,
            key,
            value,
            &mappings,
            serial_pa.as_deref_mut(),
        ) {
            Ok(true) => Ok(false),
            Ok(false) => match property_context.as_ref() {
                Some(context) => cow_add_missing(
                    context,
                    key,
                    value,
                    &mappings,
                    serial_pa.as_deref_mut(),
                )
                .map(|()| true),
                None => Err(anyhow::anyhow!(
                    "property does not exist and Android property context routing is unavailable"
                )),
            },
            Err(err) => Err(err),
        };

        match apply_result {
            Ok(created) => match read_property(find_fn, get_fn, key) {
                Ok(actual) if actual.as_bytes() == value.as_bytes() => {
                    report.patched += 1;
                    report.patched_keys.push(key.to_string());
                    if created {
                        report.created += 1;
                        report.created_keys.push(key.to_string());
                        info!("COW created + readback verified: '{key}'='{actual}'");
                    } else {
                        info!("COW patched + readback verified: '{key}'='{actual}'");
                    }
                }
                Ok(actual) => {
                    report.failures.push(CowPropertyFailure {
                        key: key.to_string(),
                        reason: format!(
                            "same-process readback mismatch: expected '{value}', got '{actual}'"
                        ),
                    });
                }
                Err(e) => {
                    report.failures.push(CowPropertyFailure {
                        key: key.to_string(),
                        reason: format!("same-process readback failed: {e:#}"),
                    });
                }
            },
            Err(e) => {
                warn!("COW apply failed for '{key}': {e}");
                report.failures.push(CowPropertyFailure {
                    key: key.to_string(),
                    reason: format!("private apply failed: {e:#}"),
                });
            }
        }
    }

    if report.applied() > 0 {
        info!(
            "COW spoof: {} properties applied ({} created), {} failed, {} total",
            report.patched,
            report.created,
            report.failures.len(),
            filtered.len()
        );
    }

    COW_RANGES.with(|r| r.borrow_mut().clear());
    Ok(report)
}

/// 在当前进程的 COW 私有属性区创建原本不存在的属性。
///
/// `PropertyContext` 解析 `/dev/__properties__/property_info`，因此目标 area 与
/// bionic 的 `__system_property_find()` 路由完全一致。`ensure_prop_area_private()`
/// 会先把对应映射替换成 MAP_PRIVATE，同名属性不会写回系统或影响其他进程。
fn cow_add_missing(
    property_context: &PropertyContext,
    key: &str,
    value: &str,
    mappings: &[PropAreaMapping],
    serial_pa: Option<&mut MmapPropArea>,
) -> anyhow::Result<()> {
    use memmap2::MmapMut;

    let context = property_context.get_context_for_name(key);
    let area_path = property_context.context_file_path(context);
    let area_path = area_path.to_string_lossy();
    let mapping = mappings
        .iter()
        .find(|mapping| mapping.path == area_path && mapping.offset == 0)
        .ok_or_else(|| {
            anyhow::anyhow!(
                "property context area is not mapped for '{key}': {area_path}"
            )
        })?;

    ensure_prop_area_private(mapping.start as *const u8, mappings).with_context(|| {
        format!("failed to create private context area for missing property '{key}'")
    })?;

    let serial_pa = serial_pa
        .ok_or_else(|| anyhow::anyhow!("serial area not available for missing property '{key}'"))?;
    let size = mapping.end - mapping.start;
    let ptr = mapping.start as *mut u8;
    let mmap_mut = unsafe { std::mem::transmute::<(*mut u8, usize), MmapMut>((ptr, size)) };
    let mut area = std::mem::ManuallyDrop::new(MmapPropArea::new(mmap_mut)?);

    area.add(key, value, serial_pa)
        .with_context(|| format!("failed to add '{key}' to private context {context}"))?;
    Ok(())
}

struct PropertyReadCapture {
    value: Vec<u8>,
    called: bool,
}

unsafe extern "C" fn capture_property_value(
    cookie: *mut libc::c_void,
    _name: *const libc::c_char,
    value: *const libc::c_char,
    _serial: u32,
) {
    if cookie.is_null() || value.is_null() {
        return;
    }

    let capture = unsafe { &mut *cookie.cast::<PropertyReadCapture>() };
    capture.value = unsafe { CStr::from_ptr(value) }.to_bytes().to_vec();
    capture.called = true;
}

fn read_property(
    find_fn: FnSystemPropertyFind,
    get_fn: FnSystemPropertyGet,
    key: &str,
) -> anyhow::Result<String> {
    let ckey =
        std::ffi::CString::new(key).map_err(|_| anyhow::anyhow!("invalid property name: {key}"))?;
    let prop_info = unsafe { find_fn(ckey.as_ptr()) };
    if prop_info.is_null() {
        anyhow::bail!("property disappeared during readback");
    }

    // Android 8+ 的只读属性允许超过 PROP_VALUE_MAX。callback API 才能完整读取长指纹；
    // 旧 __system_property_get 只作为短属性和旧系统的兼容回退。
    if let Some(read_callback) = sys_prop_read_callback() {
        let mut capture = PropertyReadCapture {
            value: Vec::new(),
            called: false,
        };
        unsafe {
            read_callback(
                prop_info,
                capture_property_value,
                (&mut capture as *mut PropertyReadCapture).cast(),
            );
        }
        if !capture.called {
            anyhow::bail!("__system_property_read_callback did not invoke callback");
        }
        return String::from_utf8(capture.value).context("property value is not valid UTF-8");
    }

    let mut buffer = [0 as libc::c_char; PROP_VALUE_MAX];
    let length = unsafe { get_fn(ckey.as_ptr(), buffer.as_mut_ptr()) };
    if length < 0 {
        anyhow::bail!("__system_property_get returned {length}");
    }

    let length = length as usize;
    if length >= PROP_VALUE_MAX {
        anyhow::bail!("__system_property_get returned invalid length {length}");
    }

    let bytes =
        unsafe { std::slice::from_raw_parts(buffer.as_ptr().cast::<u8>(), length) }.to_vec();
    String::from_utf8(bytes).context("property value is not valid UTF-8")
}

// ── 已有属性：COW patch ────────────────────────────────────────────────────

/// 判断路径是否为 build 相关的 prop_area。
fn is_build_area(path: &str) -> bool {
    path.contains("build_prop")
        || path.contains("build_odm_prop")
        || path.contains("build_vendor_prop")
        || path.contains("default_prop")
}

fn cow_patch_existing(
    find_fn: FnSystemPropertyFind,
    key: &str,
    value: &str,
    mappings: &[PropAreaMapping],
    mut serial_pa: Option<&mut MmapPropArea>,
) -> anyhow::Result<bool> {
    use memmap2::MmapMut;

    let ckey =
        std::ffi::CString::new(key).map_err(|_| anyhow::anyhow!("invalid property name: {key}"))?;
    let prop_ptr = unsafe { find_fn(ckey.as_ptr()) };
    if prop_ptr.is_null() {
        return Ok(false);
    }

    // ── Phase 1: patch __system_property_find 返回的 area ────────────────
    ensure_prop_area_private(prop_ptr as *const u8, mappings)
        .with_context(|| format!("failed to create private area for existing property '{key}'"))?;

    let primary_mapping = mappings
        .iter()
        .find(|m| {
            let addr = prop_ptr as usize;
            addr >= m.start && addr < m.end
        })
        .ok_or_else(|| anyhow::anyhow!("mapping not found for prop_ptr"))?;

    let size = primary_mapping.end - primary_mapping.start;
    let ptr = primary_mapping.start as *mut u8;
    let mmap_mut = unsafe { std::mem::transmute::<(*mut u8, usize), MmapMut>((ptr, size)) };
    let mut area = std::mem::ManuallyDrop::new(MmapPropArea::new(mmap_mut)?);

    let data_off = match area.find(key)? {
        Some(off) => off,
        None => {
            let prop_offset = (prop_ptr as usize) - primary_mapping.start;
            anyhow::bail!(
                "existing property '{key}' was not found in private area {} (offset={prop_offset:#x})",
                primary_mapping.path
            );
        }
    };

    info!(
        "COW Phase1: '{key}' found at offset={data_off:#x} in {path}, prop_ptr@{pp:#x}",
        path = primary_mapping.path,
        pp = prop_ptr as usize
    );

    let pa = serial_pa
        .as_deref_mut()
        .ok_or_else(|| anyhow::anyhow!("serial area not available"))?;
    area.update(data_off, value, pa)?;

    // ── Phase 2: 扫描其他 build area，patch bionic prefix routing 可能命中的区域 ──
    // OnePlus/OPPO 设备上 __system_property_find 返回 build_prop 指针，但 bionic 的
    // __system_property_get 按 prefix routing 读 build_odm_prop。需要 patch 所有包含
    // 该属性的 build area。
    let primary_addr = prop_ptr as usize;
    let mut cross_patched = 0usize;

    for mapping in mappings {
        if !is_build_area(&mapping.path) {
            continue;
        }
        // 跳过 Phase 1 已 patch 的 area
        if primary_addr >= mapping.start && primary_addr < mapping.end {
            continue;
        }
        let msize = mapping.end - mapping.start;
        if msize < 128 {
            continue;
        }
        if ensure_prop_area_private(mapping.start as *const u8, mappings).is_err() {
            info!(
                "COW cross-area: skip {p} (COW remap failed)",
                p = mapping.path
            );
            continue;
        }
        let mptr = mapping.start as *mut u8;
        let mmap_mut = unsafe { std::mem::transmute::<(*mut u8, usize), MmapMut>((mptr, msize)) };
        let mut cross_area = match MmapPropArea::new(mmap_mut) {
            Ok(a) => std::mem::ManuallyDrop::new(a),
            Err(e) => {
                info!(
                    "COW cross-area: skip {p} (MmapPropArea::new failed: {e})",
                    p = mapping.path
                );
                continue;
            }
        };
        match cross_area.find(key) {
            Ok(Some(off)) => {
                if let Some(pa) = serial_pa.as_deref_mut() {
                    if cross_area.update(off, value, pa).is_ok() {
                        cross_patched += 1;
                        info!("COW cross-area: '{key}' patched in {p}", p = mapping.path);
                    } else {
                        info!(
                            "COW cross-area: '{key}' update failed in {p}",
                            p = mapping.path
                        );
                    }
                }
            }
            Ok(None) => {
                info!("COW cross-area: '{key}' not found in {p}", p = mapping.path);
            }
            Err(e) => {
                info!(
                    "COW cross-area: '{key}' find error in {p}: {e}",
                    p = mapping.path
                );
            }
        }
    }

    if cross_patched > 0 {
        info!(
            "COW cross-area: '{key}' patched in {n} additional area(s)",
            n = cross_patched
        );
    }

    Ok(true)
}

/// munmap `/dev/__properties__/*` 中路径匹配指定模式的映射。
/// 这些属性值为空，munmap 不影响任何功能。
pub fn unmap_prop_areas(patterns: &[String]) {
    if patterns.is_empty() {
        return;
    }

    let Ok(maps) = std::fs::read_to_string("/proc/self/maps") else {
        return;
    };

    for line in maps.lines() {
        if !line.contains("/dev/__properties__/") {
            continue;
        }
        if !patterns.iter().any(|p| line.contains(p.as_str())) {
            continue;
        }

        let mut ws = line.split_whitespace();
        let Some(range) = ws.next() else { continue };

        let Some((start_s, end_s)) = range.split_once('-') else {
            continue;
        };
        let Ok(start) = usize::from_str_radix(start_s, 16) else {
            continue;
        };
        let Ok(end) = usize::from_str_radix(end_s, 16) else {
            continue;
        };

        let size = end - start;
        let ret = unsafe { libc::munmap(start as *mut libc::c_void, size) };
        if ret == 0 {
            info!("Unmapped prop area: {range}");
        }
    }
}

// ── 映射收集 ───────────────────────────────────────────────────────────────

struct PropAreaMapping {
    start: usize,
    end: usize,
    path: String,
    offset: u64,
}

fn collect_prop_area_mappings() -> Vec<PropAreaMapping> {
    let Ok(maps) = std::fs::read_to_string("/proc/self/maps") else {
        return vec![];
    };

    let mut result = vec![];
    for line in maps.lines() {
        let mut ws = line.split_whitespace();
        let Some(range) = ws.next() else { continue };
        let Some(_perms) = ws.next() else { continue };
        let Some(off_str) = ws.next() else { continue };
        let Some(_dev) = ws.next() else { continue };
        let Some(_inode) = ws.next() else { continue };
        let Some(path) = ws.next() else { continue };

        if !path.starts_with("/dev/__properties__/") {
            continue;
        }

        let Some((start_s, end_s)) = range.split_once('-') else {
            continue;
        };
        let Ok(start) = usize::from_str_radix(start_s, 16) else {
            continue;
        };
        let Ok(end) = usize::from_str_radix(end_s, 16) else {
            continue;
        };
        let Ok(offset) = u64::from_str_radix(off_str, 16) else {
            continue;
        };

        result.push(PropAreaMapping {
            start,
            end,
            path: path.to_string(),
            offset,
        });
    }
    result
}

// ── COW remap ──────────────────────────────────────────────────────────────

/// 确保 `prop_ptr` 所在的 `/dev/__properties__/*` 映射已被 COW remap。
fn ensure_prop_area_private(
    prop_ptr: *const u8,
    mappings: &[PropAreaMapping],
) -> anyhow::Result<()> {
    let addr = prop_ptr as usize;

    // 缓存命中检查
    let cached = COW_RANGES.with(|r| {
        r.borrow()
            .iter()
            .any(|range| addr >= range.start && addr < range.end)
    });
    if cached {
        return Ok(());
    }

    // 找到包含 prop_ptr 的映射
    let mapping = mappings
        .iter()
        .find(|m| addr >= m.start && addr < m.end)
        .ok_or_else(|| {
            anyhow::anyhow!("prop_info at {addr:#x} not in any /dev/__properties__ mapping")
        })?;

    let size = mapping.end - mapping.start;

    let cpath = std::ffi::CString::new(mapping.path.as_str())
        .map_err(|_| anyhow::anyhow!("invalid path: {path}", path = mapping.path))?;
    let fd = unsafe { libc::open(cpath.as_ptr(), libc::O_RDONLY) };
    if fd < 0 {
        anyhow::bail!(
            "open({path}): {err}",
            path = mapping.path,
            err = std::io::Error::last_os_error()
        );
    }

    let ret = unsafe {
        libc::mmap(
            mapping.start as *mut libc::c_void,
            size,
            libc::PROT_READ | libc::PROT_WRITE,
            libc::MAP_PRIVATE | libc::MAP_FIXED,
            fd,
            mapping.offset as libc::off_t,
        )
    };
    unsafe { libc::close(fd) };

    if ret == libc::MAP_FAILED {
        anyhow::bail!(
            "mmap COW remap failed for {path}: {err}",
            path = mapping.path,
            err = std::io::Error::last_os_error()
        );
    }

    COW_RANGES.with(|r| {
        r.borrow_mut().push(PropRange {
            start: mapping.start,
            end: mapping.end,
        });
    });

    info!(
        "COW remapped {path} [{start:#x}-{end:#x}]",
        path = mapping.path,
        start = mapping.start,
        end = mapping.end
    );
    Ok(())
}

// ── Serial area COW ──────────────────────────────────────────────────────

/// 找到 `properties_serial` mapping 并 COW remap，构造 `MmapPropArea`。
///
/// `MmapPropArea::update()` 需要 `serial_pa` 来 bump global area serial + futex wake。
/// COW-remap 后 bump 只影响当前进程的私有副本，不会错误通知其他进程。
fn cow_serial_area(
    mappings: &[PropAreaMapping],
) -> anyhow::Result<std::mem::ManuallyDrop<MmapPropArea>> {
    use memmap2::MmapMut;

    let serial_mapping = mappings
        .iter()
        .find(|m| m.path.ends_with("/properties_serial"))
        .ok_or_else(|| anyhow::anyhow!("properties_serial mapping not found"))?;

    ensure_prop_area_private(serial_mapping.start as *const u8, mappings)?;

    let size = serial_mapping.end - serial_mapping.start;
    let ptr = serial_mapping.start as *mut u8;
    let mmap_mut = unsafe { std::mem::transmute::<(*mut u8, usize), MmapMut>((ptr, size)) };
    let area = MmapPropArea::new(mmap_mut)?;
    Ok(std::mem::ManuallyDrop::new(area))
}
