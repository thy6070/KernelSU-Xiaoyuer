fn main() {
    cc::Build::new()
        .cpp(true)
        .file("jni/doppid_engine.cpp")
        .flag("-std=c++17")
        .flag("-fexceptions")
        .include("jni")
        .compile("doppid_engine");
    println!("cargo:rerun-if-changed=jni/doppid_engine.cpp");
}
