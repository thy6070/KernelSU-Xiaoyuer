fn main() {
    // 纯 C（不引 libc++）：plthook + cpuinfo hook
    cc::Build::new()
        .file("jni/plthook_elf.c")
        .file("jni/hook_cpuinfo.c")
        .file("jni/hook_gpu.c")
        .include("jni")
        .flag("-O2")
        .flag_if_supported("-fno-exceptions")
        .compile("cpuinfo_hook");
    println!("cargo:rerun-if-changed=jni/plthook_elf.c");
    println!("cargo:rerun-if-changed=jni/hook_cpuinfo.c");
    println!("cargo:rerun-if-changed=jni/hook_gpu.c");
}
