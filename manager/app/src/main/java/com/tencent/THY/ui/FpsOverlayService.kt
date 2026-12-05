package com.tencent.THY.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * 悬浮窗帧率显示
 *
 * 数据源按可靠性四级降级（参考莫言花 / SceneBox / 帧率悬浮增强版）：
 *   1. /sys/class/drm/sde-crtc-0/measured_fps —— 内核算好的帧率，读一个文件即可
 *   2. dumpsys SurfaceFlinger --timestats -dump 的 averageFPS
 *   3. dumpsys gfxinfo <前台包名> 的累计帧数差值
 *   4. dumpsys SurfaceFlinger --latency —— Android 16 上多半只有刷新周期，仅兜底
 *
 * 全部在 App 侧每秒执行一次，不起常驻 root 进程。
 * 每次采样都会写日志：数据源、帧率、耗时、失败原因（filesDir/帧率日志.txt + logcat 标签 FPS-OVERLAY）。
 */
class FpsOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var fpsView: TextView? = null
    private var executor: ScheduledExecutorService? = null

    // gfxinfo 用：上一次累计帧数
    private var lastFrames = -1L
    private var lastFramesAt = 0L
    private var lastPkg = ""
    // 采样序号 / 上次命中的数据源（用于日志降噪）
    private var seq = 0L
    private var lastSource = ""

    private val tsFmt = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        addOverlay()
        log("服务创建，开始探测数据源")
        executor = Executors.newSingleThreadScheduledExecutor()
        executor?.scheduleAtFixedRate({ tickFps() }, 300, 1000, TimeUnit.MILLISECONDS)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        log("服务销毁（帧率显示关闭）")
        try { executor?.shutdownNow() } catch (t: Throwable) {}
        executor = null
        try { fpsView?.let { windowManager.removeView(it) } } catch (t: Throwable) {}
        fpsView = null
        super.onDestroy()
    }

    // ---------------- 日志 ----------------

    /** 同时写 App 私有日志文件和 logcat，方便用户导出 / adb 查看 */
    private fun log(msg: String) {
        try {
            Log.i(TAG, msg)
        } catch (t: Throwable) {}
        try {
            val f = File(filesDir, "帧率日志.txt")
            if (f.length() > 512 * 1024) f.writeText("")
            f.appendText(tsFmt.format(Date()) + " [服务] " + msg + "\n")
        } catch (t: Throwable) {}
    }

    // ---------------- 悬浮窗 ----------------

    private fun startForegroundCompat() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    "fps_overlay", "帧率悬浮窗", NotificationManager.IMPORTANCE_MIN
                )
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                    .createNotificationChannel(ch)
                val n = Notification.Builder(this, "fps_overlay")
                    .setContentTitle("帧率悬浮窗运行中")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .build()
                startForeground(9527, n)
            }
        } catch (t: Throwable) {
            log("前台通知创建失败: " + (t.message ?: ""))
        }
    }

    private fun addOverlay() {
        try {
            val tv = TextView(this)
            tv.text = "-- FPS"
            tv.setTextColor(Color.WHITE)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            tv.setBackgroundColor(Color.parseColor("#AA000000"))
            tv.setPadding(16, 6, 16, 6)

            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.TOP or Gravity.START
            lp.x = 20
            lp.y = 120
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            tv.setOnTouchListener { _, ev ->
                when (ev.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        downX = ev.rawX; downY = ev.rawY
                        startX = lp.x; startY = lp.y
                        true
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        lp.x = startX + (ev.rawX - downX).toInt()
                        lp.y = startY + (ev.rawY - downY).toInt()
                        try { windowManager.updateViewLayout(tv, lp) } catch (t: Throwable) {}
                        true
                    }
                    else -> true
                }
            }
            windowManager.addView(tv, lp)
            fpsView = tv
            log("悬浮窗添加成功")
        } catch (t: Throwable) {
            log("悬浮窗添加失败（检查悬浮窗权限）: " + (t.message ?: ""))
            stopSelf()
        }
    }

    // ---------------- 采样 ----------------

    private fun tickFps() {
        val t0 = System.currentTimeMillis()
        seq++
        var fps: Double? = null
        var src = "-"
        try {
            val r = readFps()
            fps = r.first
            src = r.second
        } catch (t: Throwable) {
            log("采样异常: " + (t.message ?: ""))
        }
        val cost = System.currentTimeMillis() - t0

        // 数据源变化、每 10 秒、或失败时才写详细日志，避免一秒一条刷屏
        if (fps == null) {
            if (seq % 5 == 0L) log("采样失败：四级数据源均无有效值，耗时 ${cost}ms，详见上方各级日志")
        } else if (src != lastSource || seq % 10 == 0L) {
            log("采样成功 src=$src fps=" + String.format(Locale.US, "%.1f", fps) + " cost=${cost}ms")
        }
        lastSource = src

        fpsView?.post {
            try {
                fpsView?.text = if (fps != null && fps > 0) {
                    String.format(Locale.US, "%.0f FPS", fps)
                } else {
                    "-- FPS"
                }
            } catch (t: Throwable) {}
        }
    }

    /** 返回 (帧率, 命中的数据源) */
    private fun readFps(): Pair<Double?, String> {
        // 1) measured_fps
        val m = readMeasuredFps()
        if (m != null) return m to "measured_fps"

        // 2) timestats
        val t = readTimestats()
        if (t != null) return t to "timestats"

        // 3) gfxinfo（需要前台包名）
        val pkg = foregroundPackage()
        if (pkg != null) {
            val g = readGfxinfo(pkg)
            if (g != null) return g to "gfxinfo($pkg)"
        }

        // 4) latency 兜底
        val l = readLatency()
        if (l != null) return l to "latency"

        return null to "-"
    }

    /** 内核直接给出的帧率，高通在 /sys/class/drm，老设备在 fb0 */
    private fun readMeasuredFps(): Double? {
        for (p in arrayOf(
            "/sys/class/drm/sde-crtc-0/measured_fps",
            "/sys/class/graphics/fb0/measured_fps"
        )) {
            val raw = sh("cat $p 2>/dev/null").trim()
            if (raw.isEmpty()) continue
            val v = raw.toDoubleOrNull()
            if (v == null) {
                log("measured_fps 解析失败: $p -> '$raw'")
                continue
            }
            if (v <= 0) continue
            return if (v > 500) v / 1000.0 else v
        }
        return null
    }

    /** averageFPS 直接给平均帧率，不用解析时间戳；读完重置统计窗口 */
    private fun readTimestats(): Double? {
        val out = sh("dumpsys SurfaceFlinger --timestats -dump 2>/dev/null | grep -m1 averageFPS", 4000)
        if (out.isBlank()) {
            if (seq % 30 == 0L) log("timestats 无输出（可能 SF 不支持 --timestats）")
            return null
        }
        val v = Regex("averageFPS\\s*=\\s*([\\d.]+)").find(out)
            ?.groupValues?.get(1)?.toDoubleOrNull()
        if (v == null) {
            if (seq % 30 == 0L) log("timestats 解析失败: " + out.trim().take(80))
            return null
        }
        if (v <= 0) return null
        // 重置窗口（失败无所谓）
        sh("dumpsys SurfaceFlinger --timestats -clear -enable 2>/dev/null", 2000)
        return v
    }

    /** 累计帧数差值：按应用统计，能反映游戏真实渲染帧率 */
    private fun readGfxinfo(pkg: String): Double? {
        val out = sh("dumpsys gfxinfo $pkg framestats 2>/dev/null | grep -m1 'Total frames rendered'", 3500)
        val frames = Regex("Total frames rendered:\\s*(\\d+)").find(out)
            ?.groupValues?.get(1)?.toLongOrNull()
        if (frames == null) {
            if (seq % 30 == 0L) log("gfxinfo 读不到累计帧数: pkg=$pkg out=" + out.trim().take(60))
            return null
        }
        val now = System.currentTimeMillis()
        val fps = if (lastPkg == pkg && lastFrames >= 0 && now > lastFramesAt) {
            (frames - lastFrames).toDouble() * 1000.0 / (now - lastFramesAt)
        } else null
        lastPkg = pkg
        lastFrames = frames
        lastFramesAt = now
        return fps?.takeIf { it in 0.5..300.0 }
    }

    /** 兜底：旧版 --latency 解析，Android 16 上可能只有刷新周期 */
    private fun readLatency(): Double? {
        val layer = sh("dumpsys SurfaceFlinger --list 2>/dev/null | grep -m1 SurfaceView", 2000)
            .trim()
        if (layer.isBlank()) {
            if (seq % 30 == 0L) log("latency 找不到 SurfaceView 层")
            return null
        }
        val dump = sh("dumpsys SurfaceFlinger --latency \"$layer\" 2>/dev/null", 2500)
        val lines = dump.lines().filter { it.isNotBlank() }
        if (lines.size < 2) {
            if (seq % 30 == 0L) log("latency 输出不足: layer=$layer 行数=${lines.size}")
            return null
        }
        val times = mutableListOf<Long>()
        for (i in 1 until lines.size) {
            val parts = lines[i].trim().split('\t', ' ')
            if (parts.size >= 2) {
                val t = parts[1].toLongOrNull() ?: continue
                if (t > 0) times.add(t)
            }
        }
        if (times.size < 2) return null
        val span = (times.maxOrNull() ?: return null) - (times.minOrNull() ?: return null)
        if (span <= 0) return null
        return ((times.size - 1).toDouble() / (span.toDouble() / 1_000_000_000.0))
            .takeIf { it in 1.0..240.0 }
    }

    // ---------------- 工具 ----------------

    private fun foregroundPackage(): String? {
        val out = sh(
            "dumpsys window windows 2>/dev/null | grep -E 'mCurrentFocus|mFocusedApp' | head -1",
            2000
        )
        return Regex("([a-zA-Z][a-zA-Z0-9_]*(?:\\.[a-zA-Z0-9_]+)+)/")
            .find(out)?.groupValues?.get(1)
    }

    /** 走 root 执行；超时直接 destroy，不留进程 */
    private fun sh(cmd: String, timeoutMs: Long = 3000): String {
        var pr: Process? = null
        return try {
            pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
            val out = pr.inputStream.bufferedReader().readText()
            if (!pr.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                pr.destroy()
                ""
            } else {
                out
            }
        } catch (t: Throwable) {
            try { pr?.destroy() } catch (_: Throwable) {}
            ""
        }
    }

    private fun suBin(): String {
        val p = File("/data/adb/ksu/bin/su")
        return if (p.exists()) p.absolutePath else "su"
    }

    companion object {
        private const val TAG = "FPS-OVERLAY"
    }
}
