package com.tencent.THY.ui.screen

/**
 * 伪终端执行（openpty + fork/exec），和 MT 管理器同款：
 *  - 脚本的 stdin/stdout 都是真实终端 → read 能等输入、提示行实时显示
 *  - 支持 TERM / 窗口尺寸 / Ctrl+C（通过写 \u0003）
 */
object PtyExec {
    init {
        try {
            System.loadLibrary("ptyexec")
        } catch (t: Throwable) {
            android.util.Log.e("PtyExec", "load ptyexec failed: ${t.message}")
        }
    }

    // 缓存结果（避免每次执行都 fork 一个测试进程）
    private val availCache: Boolean by lazy {
        runCatching { open("true") >= 0 }.getOrDefault(false)
    }
    fun isAvailable(): Boolean = availCache

    private external fun nativeOpenPty(cmd: String, rows: Int, cols: Int): Int
    private external fun nativeRead(fd: Int, buf: ByteArray): Int
    private external fun nativeWrite(fd: Int, buf: ByteArray): Int
    private external fun nativeClose(fd: Int)

    /** 打开伪终端并执行命令；返回 master fd，失败返回 -1 */
    fun open(cmd: String, rows: Int = 24, cols: Int = 80): Int =
        runCatching { nativeOpenPty(cmd, rows, cols) }.getOrDefault(-1)

    fun read(fd: Int, buf: ByteArray): Int =
        runCatching { nativeRead(fd, buf) }.getOrDefault(-1)

    fun write(fd: Int, data: String): Int =
        runCatching { nativeWrite(fd, data.toByteArray()) }.getOrDefault(-1)

    fun close(fd: Int) {
        runCatching { nativeClose(fd) }
    }
}
