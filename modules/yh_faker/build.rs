fn main() {
    cc::Build::new()
        .cpp(true)
        .file("jni/doppid_engine.cpp")
        .flag("-std=c++17")
        .flag("-fexceptions")
        .include("jni")
        .compile("doppid_engine");
    // 关键：C++ 运行库（libc++_shared.so）随模块一起打包到 zygisk/ 目录，
    // 用 rpath $ORIGIN 让加载器从 .so 同目录找它（Zygisk Next 不会搜模块目录）
    println!("cargo:rustc-link-arg=-Wl,-rpath,$ORIGIN");
    println!("cargo:rerun-if-changed=jni/doppid_engine.cpp");
}
