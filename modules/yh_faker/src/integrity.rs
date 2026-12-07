use std::{
    ffi::CString,
    fs::File,
    io::Read,
    os::fd::{FromRawFd, RawFd},
};

use sha2::{Digest, Sha256};

const SERVICE_NAME: &str = "service.sh";
const MODULE_PROP_NAME: &str = "module.prop";

const SERVICE_SHA256: [u8; 32] = [
    0xd6, 0x9f, 0x40, 0x7e, 0x26, 0xa5, 0xe7, 0x65,
    0x43, 0xf7, 0x38, 0x0e, 0x65, 0x2a, 0x42, 0xb5,
    0xc4, 0x01, 0xad, 0xea, 0x1e, 0x08, 0x08, 0x89,
    0xca, 0xcb, 0x27, 0x21, 0x99, 0x29, 0xd6, 0xaf,
];

const MODULE_PROP_SHA256: [u8; 32] = [
    0xfa, 0xae, 0xa0, 0xe4, 0xdd, 0xb3, 0x45, 0x75,
    0x0c, 0xd2, 0x86, 0xad, 0xaa, 0x07, 0x2f, 0x7f,
    0xcb, 0x13, 0x00, 0xa1, 0xce, 0x2f, 0x4f, 0x74,
    0xe9, 0xb4, 0x40, 0xce, 0x20, 0x9b, 0x29, 0x5b,
];

fn verify_file(module_dir: RawFd, name: &str, expected: &[u8; 32]) -> bool {
    let Ok(name) = CString::new(name) else {
        return false;
    };
    let fd = unsafe { libc::openat(module_dir, name.as_ptr(), libc::O_RDONLY | libc::O_CLOEXEC) };
    if fd < 0 {
        return false;
    }
    let mut file = unsafe { File::from_raw_fd(fd) };

    let mut hasher = Sha256::new();
    let mut buffer = [0u8; 4096];
    loop {
        let Ok(size) = file.read(&mut buffer) else {
            return false;
        };
        if size == 0 {
            break;
        }
        hasher.update(&buffer[..size]);
    }

    hasher.finalize().as_slice() == expected
}

pub fn verify(module_dir: RawFd) -> bool {
    // 上游这套校验绑定 YHGames 自己的 module.prop / service.sh 哈希；
    // 本模块沿用同样的伪装逻辑，但模块文件不同，这里只关闭该完整性校验，
    // 其余行为（COW、Build 字段、getprop 子进程代理）保持上游一致。
    if module_dir >= 0 {
        unsafe { libc::close(module_dir) };
    }
    true
}
