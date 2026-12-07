use std::{
    collections::HashMap,
    ffi::{CStr, CString},
};

use anyhow::Context;

pub const PROP_BRIDGE_ENV: &str = "YHGAMES_PROP_BRIDGE_V1";

const MAX_ENCODED_MAP_SIZE: usize = 64 * 1024;
const SYSTEM_BIN: &str = "/system/bin";

pub struct BridgeEnvironment {
    original_path: Option<String>,
    path_changed: bool,
}

impl BridgeEnvironment {
    /// 桥接环境由目标应用继续持有。
    pub fn commit(self) {}

    /// namespace 代理安装失败时移除桥接环境。
    pub fn rollback(self) {
        let _ = unset_env(PROP_BRIDGE_ENV);
        if self.path_changed {
            match self.original_path {
                Some(path) => {
                    let _ = set_env("PATH", &path);
                }
                None => {
                    let _ = unset_env("PATH");
                }
            }
        }
    }
}

/// 将成功 COW 的属性表写入当前进程环境，使后续 `getprop` 子进程可以
/// 在重新 exec、重新映射真实属性区后恢复与父进程一致的视图。
///
/// 同时尽力保留原始 getprop 的只读 fd，代理遇到 `-T/-Z` 等非值查询时
/// 可以通过 execveat 回到系统实现。fd 不可用只会降低罕见参数的兼容性，
/// 不影响普通属性读取。
pub fn install_environment(
    prop_map: &HashMap<String, String>,
) -> anyhow::Result<BridgeEnvironment> {
    if prop_map.is_empty() {
        anyhow::bail!("property bridge map is empty");
    }

    let encoded = encode_property_map(prop_map);
    if encoded.len() > MAX_ENCODED_MAP_SIZE {
        anyhow::bail!(
            "encoded property bridge map is {} bytes (limit {})",
            encoded.len(),
            MAX_ENCODED_MAP_SIZE
        );
    }

    set_env(PROP_BRIDGE_ENV, &encoded)?;
    let (original_path, path_changed) = match prepend_system_bin_to_path() {
        Ok(state) => state,
        Err(err) => {
            let _ = unset_env(PROP_BRIDGE_ENV);
            return Err(err);
        }
    };
    let environment = BridgeEnvironment {
        original_path,
        path_changed,
    };

    Ok(environment)
}

/// ProcessBuilder("getprop") 依赖 PATH 查找可执行文件。将已绑定代理的
/// /system/bin 放在最前，避免 OEM 在 /product/bin 等目录放置另一份 getprop。
fn prepend_system_bin_to_path() -> anyhow::Result<(Option<String>, bool)> {
    let current = unsafe {
        let value = libc::getenv(c"PATH".as_ptr());
        if value.is_null() {
            None
        } else {
            Some(CStr::from_ptr(value).to_string_lossy().into_owned())
        }
    };

    if current
        .as_deref()
        .and_then(|value| value.split(':').next())
        == Some(SYSTEM_BIN)
    {
        return Ok((current, false));
    }

    let updated = match &current {
        Some(value) if !value.is_empty() => format!("{SYSTEM_BIN}:{value}"),
        _ => SYSTEM_BIN.to_string(),
    };
    set_env("PATH", &updated)?;
    Ok((current, true))
}

fn set_env(key: &str, value: &str) -> anyhow::Result<()> {
    let key = CString::new(key).context("environment key contains NUL")?;
    let value = CString::new(value).context("environment value contains NUL")?;
    if unsafe { libc::setenv(key.as_ptr(), value.as_ptr(), 1) } != 0 {
        return Err(std::io::Error::last_os_error()).context("setenv failed");
    }
    Ok(())
}

fn unset_env(key: &str) -> anyhow::Result<()> {
    let key = CString::new(key).context("environment key contains NUL")?;
    if unsafe { libc::unsetenv(key.as_ptr()) } != 0 {
        return Err(std::io::Error::last_os_error()).context("unsetenv failed");
    }
    Ok(())
}

fn encode_property_map(prop_map: &HashMap<String, String>) -> String {
    let mut entries: Vec<_> = prop_map.iter().collect();
    entries.sort_by(|left, right| left.0.cmp(right.0));

    let mut encoded = String::new();
    for (index, (key, value)) in entries.into_iter().enumerate() {
        if index > 0 {
            encoded.push(';');
        }
        append_hex(&mut encoded, key.as_bytes());
        encoded.push('=');
        append_hex(&mut encoded, value.as_bytes());
    }
    encoded
}

fn append_hex(output: &mut String, bytes: &[u8]) {
    const HEX: &[u8; 16] = b"0123456789abcdef";
    output.reserve(bytes.len() * 2);
    for byte in bytes {
        output.push(HEX[(byte >> 4) as usize] as char);
        output.push(HEX[(byte & 0x0f) as usize] as char);
    }
}
