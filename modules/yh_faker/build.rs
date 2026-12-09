fn main() {
    cc::Build::new()
        .cpp(true)
        .file("jni/doppid_engine.cpp")
        .flag("-std=c++17")
        .flag("-fexceptions")
        // 关键：静态链接 C++ 标准库，否则生成的 .so 会依赖 libc++_shared.so，
        // Zygisk Next 加载模块时找不到它 → preload failed → 整个模块不生效
        .flag("-static-libstdc++")
        .include("jni")
        .compile("doppid_engine");
    // Rust 最终链接时也静态链 C++ 标准库
    println!("cargo:rustc-link-arg=-static-libstdc++");
    println!("cargo:rerun-if-changed=jni/doppid_engine.cpp");
}
