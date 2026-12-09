fn main() {
    // 纯 Rust 模块：不再编译 C++（DoppId 的 C++ 会引入 libc++_shared.so 依赖，
    // Zygisk Next 加载模块时找不到它 → preload failed → 整个模块失效）
}
