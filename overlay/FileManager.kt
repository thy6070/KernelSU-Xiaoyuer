package me.weishu.kernelsu.ui.screen

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.foundation.layout.imePadding
import android.os.Build
import android.graphics.Typeface
import android.view.MotionEvent
import android.util.TypedValue
import android.view.Gravity
import android.graphics.PixelFormat
import android.app.NotificationManager
import android.app.NotificationChannel
import android.app.Notification
import android.os.IBinder
import java.util.concurrent.TimeUnit
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import android.widget.TextView
import android.view.WindowManager
import android.app.Service
import android.app.Activity
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import me.weishu.kernelsu.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.zIndex
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextSnippet
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.ArrowCircleUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.sin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val BG_COLOR = 0xFF2B2B2B.toInt()
private const val TILE_COLOR = 0xFF3A3A3A.toInt()
private const val TEXT_COLOR = 0xFF1C1C1E.toInt()
private const val FOLDER_ICON = 0xFF007AFF.toInt()
private const val FILE_ICON = 0xFF9A9A9A.toInt()

// /data/local/tmp 只用于「必须可执行」的文件（exec 受 W^X 限制，只有这里能跑）；
// 回收站/解压/临时 HOME 这些数据文件放到 App 私有目录，避免积少成多。
var xyFlagRoot: String = "/data/local/tmp"
// 性能模式固定 CPU 最高频的百分比
const val PERF_MODE_PERCENT = 90
var xyWorkRoot: String = "/data/local/tmp"
// 回收站统一放 App 私有目录（/data/user/0/<包名>/files/回收站）
var xyTrashRoot: String = "/data/local/tmp/xy_trash"
var xyArchRoot: String = "/data/local/tmp/yx_arch"

private val apkIconCache = ConcurrentHashMap<String, ImageBitmap?>()
// 包名目录图标缓存（/data/user/0/<pkg>、Android/data/<pkg>）
private val pkgIconCache = ConcurrentHashMap<String, ImageBitmap?>()
private val apkIconMutex = Mutex()

data class ModItem(
    val id: String,
    val name: String,
    val version: String,
    val desc: String,
    val disabled: Boolean,
    val author: String = "",
    // 云更新（对应 module.prop 的 updateJson / versionCode）
    val updateJson: String = "",
    val versionCode: Int = 0,
    // 模块横幅（module.prop 的 banner=，KSU/SukiSU 同款）
    val banner: String = "",
    // 官方模块状态（ksud module list JSON 里的字段）
    val updatePending: Boolean = false,   // 待更新（update 标记）
    val remove: Boolean = false,          // 待卸载（remove 标记）
    val hasWebUi: Boolean = false,        // 有 webroot
    val hasAction: Boolean = false,       // 有 action.sh
    val metamodule: Boolean = false,      // meta 模块
    val preinit: String = "",             // preinit 状态
    // 检查结果（远端 versionCode 更大时填充）
    val updateVer: String = "",
    val updateZip: String = "",
    val updateChangelog: String = ""
)

// 模块列表：解析 ksud module list 的 JSON（与官方 ModuleRepositoryImpl 同源）
private fun parseModulesJson(raw: String): List<ModItem>? {
    if (raw.isBlank()) return null
    val json = raw.trim().let { s ->
        // 容忍 su 在 JSON 前后输出的提示/警告：只取最外层数组
        val a = s.indexOf('[')
        val b = s.lastIndexOf(']')
        if (a >= 0 && b > a) s.substring(a, b + 1) else s
    }
    val arr = runCatching { org.json.JSONArray(json) }.getOrNull() ?: return null
    return (0 until arr.length()).mapNotNull { i ->
        val o = arr.optJSONObject(i) ?: return@mapNotNull null
        val id = o.optString("id")
        if (id.isBlank() || id == "*") return@mapNotNull null
        ModItem(
            id = id,
            name = o.optString("name").ifBlank { id },
            version = o.optString("version"),
            desc = o.optString("description"),
            disabled = !o.optBoolean("enabled", true),
            author = o.optString("author"),
            updateJson = o.optString("updateJson"),
            versionCode = o.optString("versionCode").toIntOrNull() ?: 0,
            banner = o.optString("banner"),
            updatePending = o.optBoolean("update", false),
            remove = o.optBoolean("remove", false),
            hasWebUi = o.optBoolean("web", false),
            hasAction = o.optBoolean("action", false),
            metamodule = o.optInt("metamodule", 0) != 0 || o.optBoolean("metamodule", false),
            preinit = o.optString("preinit")
        )
    }
}

// ksud 不可用时的兜底：一条 shell 扫 /data/adb/modules
// 注意 [ -d "$d" ] || continue：没有模块时通配符会原样保留成 "*"，否则会造出一个叫 "*" 的假模块
private val MODULE_DUMP_CMD = "for d in /data/adb/modules/*/; do " +
    "[ -d \"\$d\" ] || continue; " +
    "id=\${d%/}; id=\${id##*/}; " +
    "dis=0; [ -e \"\$d/disable\" ] && dis=1; " +
    "upd=0; [ -e \"\$d/update\" ] && upd=1; " +
    "rem=0; [ -e \"\$d/remove\" ] && rem=1; " +
    "act=0; [ -f \"\$d/action.sh\" ] && act=1; " +
    "web=0; [ -d \"\$d/webroot\" ] && web=1; " +
    "p=\$(cat \"\$d/module.prop\" 2>/dev/null | tr '\\n' '\\001'); " +
    "echo \"@@@\$id@@@\$dis@@@\$upd@@@\$rem@@@\$act@@@\$web@@@\$p\"; done"

private fun parseModulesDump(lines: List<String>): List<ModItem> =
    lines.filter { it.startsWith("@@@") }.mapNotNull { line ->
        val parts = line.split("@@@")
        if (parts.size < 8) return@mapNotNull null
        val id = parts[1].trim()
        if (id.isEmpty() || id == "*") return@mapNotNull null
        val disabled = parts[2].trim() == "1"
        val pendingUpdate = parts[3].trim() == "1"
        val remove = parts[4].trim() == "1"
        val hasAction = parts[5].trim() == "1"
        val hasWeb = parts[6].trim() == "1"
        val prop = parts[7].replace('\u0001', '\n')
        val map = prop.lines().mapNotNull { l ->
            val i = l.indexOf('=')
            if (i > 0) l.substring(0, i).trim() to l.substring(i + 1).trim() else null
        }.toMap()
        val mm = map["metamodule"]?.trim()?.lowercase()
        ModItem(
            id = id,
            name = map["name"] ?: id,
            version = map["version"] ?: "",
            desc = map["description"] ?: "",
            disabled = disabled,
            author = map["author"] ?: "",
            updateJson = map["updateJson"] ?: "",
            versionCode = (map["versionCode"] ?: "0").toIntOrNull() ?: 0,
            banner = map["banner"] ?: "",
            updatePending = pendingUpdate,
            remove = remove,
            hasWebUi = hasWeb,
            hasAction = hasAction,
            metamodule = mm == "1" || mm == "true",
            preinit = map["preinit"] ?: ""
        )
    }

// 与官方 ModuleViewModel.moduleComparator 一致的排序（默认同为只按 id 排序）
private fun sortModulesForDisplay(ctx: android.content.Context, list: List<ModItem>): List<ModItem> {
    val sp = ctx.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
    val enabledFirst = sp.getBoolean("module_sort_enabled_first", false)
    val actionFirst = sp.getBoolean("module_sort_action_first", false)
    return list.sortedWith(
        compareBy<ModItem>(
            {
                val executable = it.hasWebUi || it.hasAction
                val enabled = !it.disabled
                when {
                    it.metamodule && enabled -> 0
                    enabledFirst && actionFirst -> when {
                        enabled && executable -> 1
                        enabled -> 2
                        executable -> 3
                        else -> 4
                    }
                    enabledFirst && !actionFirst -> if (enabled) 1 else 2
                    !enabledFirst && actionFirst -> if (executable) 1 else 2
                    else -> 1
                }
            },
            { if (enabledFirst) if (it.disabled) 1 else 0 else 0 },
            { if (actionFirst) if (it.hasWebUi || it.hasAction) 0 else 1 else 0 },
        ).thenBy(java.text.Collator.getInstance(java.util.Locale.getDefault()), ModItem::id)
    )
}

data class SuApp(val pkg: String, val label: String, val uid: Int, val allowed: Boolean, val icon: android.graphics.Bitmap? = null)

data class FsEntry(val name: String, val isDir: Boolean, val sizeText: String = "", val timeText: String = "")

// 弹窗颜色：昨天早上的纯白卡片
private val IosAlertCardColor: androidx.compose.ui.graphics.Color =
    androidx.compose.ui.graphics.Color.White

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FileManagerScreen(onBack: () -> Unit = {}, onNavigate: (String) -> Unit = {}) {
    androidx.compose.material3.MaterialTheme(typography = AppTypography) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalTextStyle provides
            androidx.compose.material3.LocalTextStyle.current.copy(
                fontFamily = AppFontFamily,
                // iOS 风格：数字等宽 + 轻微负字距（SF Pro/PingFang 都有这个收紧）
                fontFeatureSettings = "tnum",
                letterSpacing = (-0.2).sp
            )
    ) {
    val appCtx = LocalContext.current
    // iOS 那种"关键节点给一下"的触感；系统关掉触感时自动静默
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    fun hp(type: androidx.compose.ui.hapticfeedback.HapticFeedbackType) {
        runCatching { haptics.performHapticFeedback(type) }
    }
    val view = LocalView.current
    // 工作目录：回收站/临时 HOME 放 App 缓存，解压目录放 files（root 与 App 都可访问）
    runCatching {
        xyFlagRoot = appCtx.cacheDir.absolutePath
        xyWorkRoot = appCtx.cacheDir.absolutePath + "/xy"
        xyArchRoot = appCtx.filesDir.absolutePath + "/解压"
        xyTrashRoot = appCtx.filesDir.absolutePath + "/回收站"
        java.io.File(xyWorkRoot).mkdirs()
        java.io.File(xyArchRoot).mkdirs()
    }
    // 字体：全局 MiSans（res/font，见文件末尾 AppFontFamily），不再有运行时切换/兜底
    // 首次启动：检查「所有文件访问」权限（和 MT 一样能直接定位原文件）
    LaunchedEffect(Unit) {
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                if (!android.os.Environment.isExternalStorageManager()) {
                    val sp = appCtx.getSharedPreferences("settings", 0)
                    if (!sp.getBoolean("asked_all_files", false)) {
                        sp.edit().putBoolean("asked_all_files", true).apply()
                        android.widget.Toast.makeText(
                            appCtx,
                            "建议开启「所有文件访问」：否则从其他应用打开的文件只能复制副本",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        val it2 = android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            android.net.Uri.parse("package:" + appCtx.packageName)
                        )
                        it2.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        appCtx.startActivity(it2)
                    }
                }
            }
        }
    }
    // 卡密登录：底部半屏面板（未激活时首次自动弹出，之后从胶囊导航可再次打开）
    var showCardSheet by remember { mutableStateOf(false) }
    // 关于弹窗 + 四个开关
    var showAboutDialog by remember { mutableStateOf(false) }
    var selinuxHideOn by remember { mutableStateOf(false) }
    var kernelUmountOn by remember { mutableStateOf(false) }
    var softRebootOn by remember { mutableStateOf(false) }
    var drmHideOn by remember { mutableStateOf(false) }
    var susfsOn by remember { mutableStateOf(false) }
    // 版本/接口匹配检测（照 KSU 官方的逻辑）
    var ksuIsManager by remember { mutableStateOf(false) }
    var ksuKernelVer by remember { mutableStateOf(0) }
    var ksuKernelUapi by remember { mutableStateOf(0) }
    var ksuManagerUapi by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching {
                softRebootOn = appCtx.getSharedPreferences("settings", 0).getBoolean("soft_reboot", false)
                drmHideOn = appCtx.getSharedPreferences("settings", 0).getBoolean("drm_hide", false)
                val suM = { c: String ->
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                    val o = pr.inputStream.bufferedReader().readText()
                    pr.waitFor()
                    o
                }
                selinuxHideOn = suM("/data/adb/ksud feature get selinux_hide 2>/dev/null").contains("Value: 1")
                kernelUmountOn = suM("/data/adb/ksud feature get kernel_umount 2>/dev/null").contains("Value: 1")
                susfsOn = suNow("([ -e /proc/susfs_path ] || [ -d /sys/module/susfs_guard_lkm ]) && echo y || echo n").trim() == "y"
                ksuIsManager = runCatching { me.weishu.kernelsu.Natives.isManager }.getOrDefault(false)
                ksuKernelVer = runCatching { me.weishu.kernelsu.Natives.version }.getOrDefault(0)
                ksuKernelUapi = runCatching { me.weishu.kernelsu.Natives.kernelUAPIVersion }.getOrDefault(0)
                ksuManagerUapi = runCatching { me.weishu.kernelsu.Natives.managerUAPIVersion }.getOrDefault(0)
            }
        }
    }
    // 启动清理：撤销回收站里超过 1 天的备份（避免占用空间）
    LaunchedEffect(Unit) {
        // 先让首屏渲染完再清理（之前一启动就排 su，容易和首屏抢 → 看起来卡死）
        kotlinx.coroutines.delay(5000)
        withContext(Dispatchers.IO) {
            try {
                // ① 回收站：只留 1 天
                ProcessBuilder(
                    suBin(), "--mount-master", "-c",
                    "find " + xyTrashRoot + " -mindepth 1 -mtime +1 -exec rm -rf {} + 2>/dev/null || true"
                ).redirectErrorStream(true).start().waitFor()
                // ② App 缓存：单个日志超过 256KB 就清空，避免无限增长
                runCatching {
                    appCtx.cacheDir.listFiles()?.forEach { f ->
                        if (f.isFile && f.length() > 262144 && (f.name.endsWith(".txt") || f.name.endsWith(".log"))) {
                            f.writeText("")
                        }
                    }
                }
                // ③ 解压临时目录：超过 1 天没动的直接清掉（用户多半已经看完了）
                runCatching {
                    val archDir = java.io.File(appCtx.filesDir, "解压")
                    val deadline = System.currentTimeMillis() - 24L * 3600 * 1000
                    archDir.listFiles()?.forEach { f ->
                        if (f.lastModified() < deadline) runCatching { f.deleteRecursively() }
                    }
                }
                // ③b 压缩包虚拟浏览临时解出来的单文件：超过 1 天清掉
                runCatching {
                    val zv = java.io.File(appCtx.cacheDir, "zipview")
                    val deadline = System.currentTimeMillis() - 24L * 3600 * 1000
                    zv.listFiles()?.forEach { f ->
                        if (f.lastModified() < deadline) runCatching { f.deleteRecursively() }
                    }
                }
                // ③c /data/local/tmp 下我们留下的临时文件：超过 1 天清掉
                runCatching {
                    suNow("find /data/local/tmp -maxdepth 1 -name 'xy_*' -mtime +1 -exec rm -rf {} + 2>/dev/null; " +
                        "find /data/local/tmp -maxdepth 1 -name 'yx_*' -mtime +1 -exec rm -rf {} + 2>/dev/null")
                }
                // ④ 缓存目录总量超过 100MB：按修改时间清掉最旧的一批文件
                runCatching {
                    val all = appCtx.cacheDir.walkTopDown().filter { it.isFile }.toList()
                    var total = all.sumOf { it.length() }
                    if (total > 100L * 1024 * 1024) {
                        all.sortedBy { it.lastModified() }.forEach { f ->
                            if (total > 80L * 1024 * 1024) {
                                total -= f.length()
                                runCatching { f.delete() }
                            }
                        }
                    }
                }
            } catch (t: Throwable) {}
        }
    }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        // 每次打开都显示卡密验证
        showCardSheet = true
    }

    DisposableEffect(Unit) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // 卡密底部半屏面板：不可下滑关闭，验证成功才自动收起
    if (showCardSheet) {
        // 卡密登录：改成 iOS Alert 风格弹窗（不再是底部抽屉）
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { /* 必须验证，不能点外面关闭 */ },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            CardLoginSheet(appCtx) {
                showCardSheet = false
            }
        
            }
        }
    }

    // 关于弹窗：第一行「修改开机动画」+ iOS 药丸开关
    if (showAboutDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAboutDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val aboutView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(aboutView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { showAboutDialog = false },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .width(240.dp)
                        .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                        .clip(SmoothCornerShape(14.dp))
                        .background(IosAlertCardColor)
                                .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { }
                ) {
                    Text(
                        "关于",
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C1C1E),
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("隐藏 SELinux 修改", modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF1C1C1E))
                        IosSwitch(checked = selinuxHideOn, onCheckedChange = { v ->
                            scope.launch {
                                // 和上个月老版本一致：/data/adb/ksud + su --mount-master + feature set/save
                                selinuxHideOn = v
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                            "/data/adb/ksud feature set selinux_hide " + (if (v) 1 else 0) + "; /data/adb/ksud feature save"))
                                        pr.waitFor()
                                    }
                                }
                            }
                        })
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("卸载模块（内核级）", modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF1C1C1E))
                        IosSwitch(checked = kernelUmountOn, onCheckedChange = { v ->
                            scope.launch {
                                // 老版本同款：/data/adb/ksud + su --mount-master + feature set/save
                                kernelUmountOn = v
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                            "/data/adb/ksud feature set kernel_umount " + (if (v) 1 else 0) + "; /data/adb/ksud feature save"))
                                        pr.waitFor()
                                    }
                                }
                            }
                        })
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("使用软重启代替重启", modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF1C1C1E))
                        IosSwitch(checked = softRebootOn, onCheckedChange = { v ->
                            softRebootOn = v
                            runCatching { appCtx.getSharedPreferences("settings", 0).edit().putBoolean("soft_reboot", v).apply() }
                        })
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("防止设备标记", modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color(0xFF1C1C1E))
                        IosSwitch(checked = drmHideOn, onCheckedChange = { v ->
                            drmHideOn = v
                            runCatching { appCtx.getSharedPreferences("settings", 0).edit().putBoolean("drm_hide", v).apply() }
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        suNow(if (v)
                                            "echo 1 > /data/adb/.xy_drm_hide; mkdir -p /data/adb/service.d; printf '#!/system/bin/sh\\n[ -f /data/adb/.xy_drm_hide ] || exit 0\\nmount | grep -q \" /data/vendor/mediadrm \" || { mount -t tmpfs -o mode=000 tmpfs /data/vendor/mediadrm 2>/dev/null; setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; setprop ctl.restart drm 2>/dev/null; }\\n' > /data/adb/service.d/xy_drm_hide.sh; chmod 755 /data/adb/service.d/xy_drm_hide.sh; mount -t tmpfs -o mode=000 tmpfs /data/vendor/mediadrm 2>/dev/null; setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; setprop ctl.restart drm 2>/dev/null"
                                        else
                                            "rm -f /data/adb/.xy_drm_hide /data/adb/service.d/xy_drm_hide.sh; umount /data/vendor/mediadrm 2>/dev/null; setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; setprop ctl.restart drm 2>/dev/null")
                                    }
                                }
                            }
                        })
                    }
                }
            }
        }
    }

    var leftPath by remember { mutableStateOf("/storage/emulated/0") }
    var rightPath by remember { mutableStateOf("/data") }

    // 尝试提高刷新率（默认可能锁 60Hz）
    val refreshCtx = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        try {
            val act = refreshCtx as? android.app.Activity
            act?.window?.let { w ->
                val lp = w.attributes
                lp.preferredRefreshRate = 120f
                w.attributes = lp
            }
        } catch (t: Throwable) {}
    }

    // App 启动时：如果之前开着帧率，自动拉起 Service（避免重启后消失）
    val autoFpsCtx = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        try {
            val sp = autoFpsCtx.getSharedPreferences("settings", 0)
            if (sp.getBoolean("fps_show", false) &&
                android.provider.Settings.canDrawOverlays(autoFpsCtx)) {
                autoFpsCtx.startForegroundService(
                    android.content.Intent(autoFpsCtx, FpsOverlayService::class.java)
                )
            }
            // 性能模式完全独立：自己的服务，不依赖显示帧率/FPS+
            if (sp.getBoolean("perf_mode", false)) {
                autoFpsCtx.startForegroundService(
                    android.content.Intent(autoFpsCtx, PerfModeService::class.java)
                )
            } else if (java.io.File(autoFpsCtx.cacheDir, "perf_mode_orig").exists() ||
                java.io.File(autoFpsCtx.cacheDir, "perf_mode_gov").exists() ||
                java.io.File(autoFpsCtx.cacheDir, "perf_mode_ppm_max").exists() ||
                java.io.File(autoFpsCtx.cacheDir, "perf_mode_ppm_min").exists() ||
                java.io.File(autoFpsCtx.cacheDir, "perf_mode_frozen").exists()
            ) {
                // 服务曾被系统回收/强停：下次打开应用时按备份补做恢复
                try {
                    autoFpsCtx.startService(
                        android.content.Intent(autoFpsCtx, PerfModeService::class.java)
                            .setAction("com.tencent.THY.PERF_STOP")
                    )
                } catch (t: Throwable) {}
            }
        } catch (t: Throwable) {}
    }

    // 处理外部应用传来的文件/目录（ACTION_VIEW）
    val navCtx0 = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        try {
            val act = navCtx0 as? android.app.Activity
            val uri = act?.intent?.data
            android.util.Log.e("FPSD", "intent uri=" + uri + " act=" + (act != null))
            if (uri != null) {
                // 不用 MediaStore（可能返回同名错误文件），直接按来源 App 目录搜
                var fp = if (uri.scheme == "file") uri.path else null
                // 真实路径拿不到时，按来源 App 的目录搜索
                if (fp.isNullOrBlank() || !java.io.File(fp).exists()) {
                    val name = queryDisplayName(navCtx0, uri) ?: uri.lastPathSegment
                    if (!name.isNullOrBlank()) {
                        val pkg = try {
                            act?.referrer?.host ?: act?.intent?.`package` ?: ""
                        } catch (t: Throwable) { "" }
                        val roots = when {
                            pkg.contains("mobileqq") -> listOf(
                                "/storage/emulated/0/tencent/QQfile_recv",
                                "/storage/emulated/0/tencent/QQ_Images",
                                "/storage/emulated/0/Android/data/com.tencent.mobileqq")
                            pkg.contains("weixin") || pkg.contains("tencent.mm") -> listOf(
                                "/storage/emulated/0/tencent/MicroMsg/Download",
                                "/storage/emulated/0/tencent/MicroMsg/WeiXin",
                                "/storage/emulated/0/Android/data/com.tencent.mm")
                            pkg.contains("baidu") -> listOf("/storage/emulated/0/BaiduNetdisk")
                            pkg.contains("taobao") || pkg.contains("alibaba") -> listOf("/storage/emulated/0/Android/data/com.taobao.taobao")
                            pkg.contains("ucmobile") -> listOf("/storage/emulated/0/UCDownloads")
                            pkg.contains("browser") || pkg.contains("chrome") -> listOf("/storage/emulated/0/Download")
                            else -> listOf("/storage/emulated/0/Download", "/storage/emulated/0")
                        }
                        val found = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            for (root in roots) {
                                val hit = suNow("find '" + root + "' -maxdepth 4 -name '" + name.replace("'", "'\\''") + "' 2>/dev/null | head -1").trim()
                                if (hit.isNotEmpty()) return@withContext hit
                            }
                            ""
                        }
                        if (found.isNotEmpty()) {
                            fp = found
                        } else {
                            // 回退：全盘按文件名搜
                            val global = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                suNow("find /storage/emulated/0 -maxdepth 6 -name '" + name.replace("'", "'\\''") + "' 2>/dev/null | head -1").trim()
                            }
                            if (global.isNotEmpty()) fp = global
                        }
                    }
                }
                if (!fp.isNullOrBlank()) {
                    // 交给统一的 FileLocate 消费：根据当前活跃面板决定左/右，不再固定左边
                    FileLocate.side = FileLocate.currentActiveSide()
                    FileLocate.path = fp
                    FileLocate.tick += 1
                }
            }
        } catch (t: Throwable) {}
    }

    var panel by remember { mutableStateOf(false) }
    var showTerminal by remember { mutableStateOf(false) }
    var previewPath by remember { mutableStateOf<String?>(null) }
    var archiveReturnPath by remember { mutableStateOf<String?>(null) }
    var termFull by remember { mutableStateOf(false) }
    var termInput by remember { mutableStateOf("") }
    var termText by remember { mutableStateOf("") }
    var selectedFile by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableStateOf(0) }
    // 撤回完成后（pendingUndo 被清空）刷新列表
    var lastUndoSeen by remember { mutableStateOf<UndoOp?>(null) }
    LaunchedEffect(pendingUndo) {
        val cur = pendingUndo
        if (cur == null && lastUndoSeen != null) refreshTick += 1
        lastUndoSeen = cur
    }
    var leftHighlight by remember { mutableStateOf<String?>(null) }
    var rightHighlight by remember { mutableStateOf<String?>(null) }
    var leftHighlights by remember { mutableStateOf<Set<String>>(emptySet()) }
    var rightHighlights by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQ by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<String>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchDone by remember { mutableStateOf(false) }
    var searchReady by remember { mutableStateOf(false) }
    var searchProgress by remember { mutableStateOf(0f) }
    var searchIslandActive by remember { mutableStateOf(false) }
    var searchDeep by remember { mutableStateOf(false) }
    var searchCount by remember { mutableStateOf(0) }
    var updateVer by remember { mutableStateOf<String?>(null) }
    var updateUrl by remember { mutableStateOf("") }
    var updateProgress by remember { mutableStateOf(-1) }
    var updateStarted by remember { mutableStateOf(false) }
    var fileOpRunning by remember { mutableStateOf(false) }
    var fileOpProgress by remember { mutableStateOf(0f) }
    var moduleInstalling by remember { mutableStateOf(false) }
    var idResetRunning by remember { mutableStateOf(false) }
    var idResetProgress by remember { mutableStateOf(0f) }
    var termDrawerMinimized by remember { mutableStateOf(false) }
    var leftMultiSel by remember { mutableStateOf<Set<String>>(emptySet()) }
    var rightMultiSel by remember { mutableStateOf<Set<String>>(emptySet()) }
    var longPressPath by remember { mutableStateOf<String?>(null) }
    var longPressIsDir by remember { mutableStateOf(false) }
    var longPressTick by remember { mutableStateOf(0) }
    // iOS 风格长按上下文菜单（记录长按位置决定展开方向）
    var ctxMenuPath by remember { mutableStateOf<String?>(null) }
    var ctxMenuRight by remember { mutableStateOf(false) }
    var ctxMenuClosing by remember { mutableStateOf(false) }
    // 长按菜单：重命名输入
    var cmRenamePath by remember { mutableStateOf<String?>(null) }
    // 超级用户：点图标直接开抽屉（不激活灵动岛）
    var suOpenTick by remember { mutableStateOf(0) }
    var suAppsGlobal by remember { mutableStateOf<List<SuApp>>(emptyList()) }
    // 抽屉终端：非空时显示输出
    var termDrawer by remember { mutableStateOf<String?>(null) }
    // 安装内核成功后弹「重启生效？」
    var pendingKernelRestart by remember { mutableStateOf(false) }
    // assets/lkm 里我们能选的内核 ko
    val kernelKoList = remember {
        appCtx.assets.list("lkm")?.filter { it.endsWith(".ko") }?.sorted() ?: emptyList()
    }
    // 安装内核弹窗流程
    var kernelChoice by remember { mutableStateOf(false) }
    var kernelConfirm by remember { mutableStateOf(false) }
    var kernelInactiveConfirm by remember { mutableStateOf(false) }
    var kernelKoPick by remember { mutableStateOf(false) }
    var kernelPathOpen by remember { mutableStateOf(false) }
    var kernelKoName by remember { mutableStateOf("") }
    var kernelPathText by remember { mutableStateOf("") }
    // 安装内核的日志终端：背景用 Dopamine 按钮同款半透明黑
    var termDrawerTitle by remember { mutableStateOf("终端输出") }
    // 抽屉首行图标（文件/应用图标）
    var termDrawerIcon by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    // 右上「确定」动作（非空时显示确定按钮）
    var termDrawerConfirm by remember { mutableStateOf<(() -> Unit)?>(null) }
    // 抽屉终端输入模式（模式面板里的「终端」按钮打开）
    var termDrawerInput by remember { mutableStateOf(false) }
    var termDrawerCmd by remember { mutableStateOf("") }
    var cmRenameText by remember { mutableStateOf("") }
    // 提取：抽屉选择应用 → 应用操作菜单
    var appMenuPkg by remember { mutableStateOf<String?>(null) }
    var appMenuLabel by remember { mutableStateOf("") }
    // 超级用户菜单：该应用是否已签名
    var appMenuSigned by remember { mutableStateOf(false) }
    // 「更多」ID 可视化弹窗
    var idMorePkg by remember { mutableStateOf<String?>(null) }
    var idMoreAppSsaid by remember { mutableStateOf("读取中…") }
    var idMoreOurId by remember { mutableStateOf("读取中…") }
    var idMoreAdId by remember { mutableStateOf("读取中…") }
    // 打开底部面板/Dialog 时重设沉浸式（否则系统栏会被唤出）
    val immersiveView = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.LaunchedEffect(uiPicker != null, showSearch, appMenuPkg != null) {
        // 面板打开时系统可能重新显示栏：立即 + 延迟各重设一次（sheet 动画期间也会重置）
        reapplyImmersiveActivity(immersiveView)
        kotlinx.coroutines.delay(120)
        reapplyImmersiveActivity(immersiveView)
        kotlinx.coroutines.delay(220)
        reapplyImmersiveActivity(immersiveView)
    }
    // 长按行在列表中的序号（菜单贴在那一行分割线附近展开）
    var ctxMenuRow by remember { mutableStateOf(-1) }
    // 各行在屏幕上的真实 y（px），长按时取目标行
    val rowYs = remember { mutableStateMapOf<String, Float>() }
    val rowHs = remember { mutableStateMapOf<String, Float>() }
    val rowXs = remember { mutableStateMapOf<String, Float>() }
    // 长按背景截图（模拟 iOS 背景模糊）
    var ctxBlurBmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val ctxMenuView = androidx.compose.ui.platform.LocalView.current
    var forceSoPanelTick by remember { mutableStateOf(0) }
    var shareFailTick by remember { mutableStateOf(0) }
    var longPressFromRight by remember {
        // 进程重启后也沿用上次滑动的面板（默认左边）
        mutableStateOf(
            appCtx.getSharedPreferences("yx_mode", 0).getString("active_side", "L") == "R"
        )
    }
    // 记住用户最近滑动/点击的面板：外部应用打开文件时定位跟随这边
    LaunchedEffect(longPressFromRight) {
        val side = if (longPressFromRight) "R" else "L"
        FileLocate.activeSide = side
        runCatching { appCtx.getSharedPreferences("yx_mode", 0).edit().putString("active_side", side).apply() }
    }
    var editPath by remember { mutableStateOf<String?>(null) }
    var editText by remember { mutableStateOf("") }
    LaunchedEffect(FileLocate.tick) {
        val target = FileLocate.path ?: return@LaunchedEffect
        val dir = parentOf(target)
        val multi = if (target in FileLocate.paths) FileLocate.paths.toSet() else emptySet()
        FileLocate.paths = emptyList()
        if (FileLocate.side == "R") {
            if (rightPath == dir) refreshTick += 1 else rightPath = dir
            rightHighlight = target
            rightHighlights = if (multi.isNotEmpty()) multi else setOf(target)
            longPressFromRight = true
        } else {
            if (leftPath == dir) refreshTick += 1 else leftPath = dir
            leftHighlight = target
            leftHighlights = if (multi.isNotEmpty()) multi else setOf(target)
            longPressFromRight = false
        }
    }

    var runMessage by remember { mutableStateOf<String?>(null) }
    var runOk by remember { mutableStateOf(true) }
    var running by remember { mutableStateOf(false) }
    var activeProc by remember { mutableStateOf<Process?>(null) }
    var activePtyFd by remember { mutableStateOf(-1) }
    val panelP = remember { Animatable(0f) }
    val uiScope = rememberCoroutineScope()
    // SUSFS 隐藏目录列表：SukiSU 的方法 —— 读 susfs config 的 sus_paths（; 分隔）
    fun openSusfsPicker() {
        val pickSession = ++uiPickerSession
        uiPickerTitle = "SUSFS"
        uiPickerIcons = null
        uiPickerSelected = null
        uiPicker = listOf("加载中…")
        uiPickerAction = null
        uiScope.launch {
            val out = withContext(Dispatchers.IO) {
                runCatching {
                    val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                    val pr = ProcessBuilder(suBin(), "-c", ksud + " susfs config get sus_paths").redirectErrorStream(true).start()
                    val o = pr.inputStream.bufferedReader().readText(); pr.waitFor()
                    o.trim()
                }.getOrDefault("")
            }
            if (uiPickerSession != pickSession || uiPicker == null || uiPickerTitle != "SUSFS") return@launch
            val paths = out.split(";").map { it.trim() }.filter { it.isNotEmpty() }
            // 没有隐藏目录时就是空列表（不再显示占位那一栏）
            uiPicker = paths
        }
    }
    // 日志逐行输出（每条之间留一点间隔，避免一下全冒出来）
    suspend fun appendLineTyped(line: String) {
        termDrawer = (termDrawer ?: "") + line + "\n"
        kotlinx.coroutines.delay(90)
    }

    // 重置（游戏清理）：先进抽屉展示，点右上确定/电源键开始
    fun runResetFor(label: String) {
        pickConfirm = null
        termDrawerConfirm = null
        pickCancelClosesDrawer = false
        termDrawerTitle = label
        // 关键：先给抽屉放初始内容，否则 termDrawer 为 null → 抽屉根本不出现，只有弹窗
        termDrawer = "重置 " + label + "\n准备中…\n"
        uiScope.launch {

            // label 是应用名不是包名 → 逐级兜底查包名
            val idxInPicker = uiPicker?.indexOf(label) ?: -1
            val pkgOf = runCatching {
                suAppsGlobal.firstOrNull { it.label == label }?.pkg
            }.getOrNull()?.takeIf { it.isNotEmpty() }
                ?: runCatching {
                    if (idxInPicker >= 0) suAppsGlobal.getOrNull(idxInPicker)?.pkg else null
                }.getOrNull()?.takeIf { it.isNotEmpty() }
                ?: runCatching {
                    // 遍历已安装应用，按应用名精确匹配（suAppsGlobal 为空时兜底）
                    appCtx.packageManager.getInstalledApplications(0)
                        .firstOrNull { it.loadLabel(appCtx.packageManager).toString() == label }
                        ?.packageName
                }.getOrNull()
                ?: ""
            // 列表里的图标优先（最稳），没有再按包名加载
            val iconFromList = runCatching {
                if (idxInPicker >= 0) uiPickerIcons?.getOrNull(idxInPicker) else null
            }.getOrNull()
            val info = withContext(Dispatchers.IO) {
                runCatching {
                    val pm = appCtx.packageManager
                    val ver = if (pkgOf.isNotEmpty()) {
                        runCatching { pm.getPackageInfo(pkgOf, 0).versionName ?: "" }.getOrDefault("")
                    } else ""
                    val bmp = iconFromList ?: if (pkgOf.isNotEmpty()) {
                        val d = pm.getApplicationIcon(pkgOf)
                        val w = d.intrinsicWidth.coerceAtLeast(48); val h = d.intrinsicHeight.coerceAtLeast(48)
                        val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                        val cv = android.graphics.Canvas(b); d.setBounds(0, 0, w, h); d.draw(cv)
                        b.asImageBitmap()
                    } else null
                    bmp to ver
                }.getOrNull()
            }
            termDrawerIcon = info?.first
            val verText = info?.second ?: ""
            termDrawer = "应用：" + label + (if (verText.isNotEmpty()) "  v" + verText else "") +
                (if (pkgOf.isNotEmpty()) "  " + pkgOf else "") + "\n"
            val doReset: () -> Unit = {
                resetLineSink = { line -> termDrawer = (termDrawer ?: "") + line + "\n" }
                uiScope.launch {
                    kotlinx.coroutines.delay(500)
                    // 直接用 root 清理并重置安卓 ID/SSAID，不依赖模块
                    idResetRunning = true
                    idResetProgress = 0f
                    // 直接执行清理（不经过列表 action，也不需要重新读应用列表）
                    val appsNow = runCatching { suAppsGlobal }.getOrNull() ?: emptyList()
                    val resetOk = withContext(Dispatchers.IO) {
                        runCatching {
                            performGameReset(appCtx, label, appsNow, resetLineSink) { p ->
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    idResetProgress = p.coerceIn(0f, 1f)
                                }
                            }
                        }.getOrDefault(false)
                    }
                    // 等输出稳定：连续 1.2s 没有新行才算结束（清理一般 2-5s）
                    var lastLen = -1
                    var stableTicks = 0
                    var waited = 0
                    while (waited < 15000) {
                        kotlinx.coroutines.delay(200)
                        waited += 200
                        val curLen = (termDrawer ?: "").length
                        if (curLen == lastLen) {
                            stableTicks += 1
                            if (stableTicks >= 6) break      // 1.2s 没变化 → 结束
                        } else {
                            stableTicks = 0
                            lastLen = curLen
                        }
                    }
                    resetLineSink = null
                    idResetProgress = 1f
                    idResetRunning = false
                    termDrawer = (termDrawer ?: "") + (if (resetOk) "重置 " + label + " .OK\n已完成 .OK\n" else "重置 " + label + " .NO\n已完成 .NO\n")
                    // 最后总结：删除成功 / 未删除 / ID 未修改成功；最后一行带对号或叉号供抽屉判断结束
                    val summaryAll = termDrawer ?: ""
                    val summaryLines = summaryAll.split("\n")
                    val delOkN = summaryLines.count { it.trim().startsWith("删除 ") && it.trim().endsWith(".OK") }
                    val delNoN = summaryLines.count { it.trim().startsWith("删除 ") && it.trim().endsWith(".NO") } +
                        summaryLines.count { it.trim().startsWith("清空 ") && it.trim().endsWith(".NO") }
                    var idNoN = summaryLines.count {
                        (it.trim().startsWith("SSAID:") || it.trim().startsWith("安卓 ID:")) && it.trim().endsWith(".NO")
                    }
                    if (idNoN == 0 && summaryAll.contains("结果: .NO")) idNoN = 1
                    val summaryOk = resetOk && delNoN == 0 && idNoN == 0
                    termDrawer = summaryAll + "总结：删除成功 " + delOkN + " 个，未删除 " + delNoN +
                        " 个，未修改成功 " + idNoN + " 个 " + (if (summaryOk) ".OK" else ".NO") + "\n"
                    // 把每一项的成败落到操作日志（.OK / .NO 计数 + 完整输出）
                    runCatching {
                        val all = termDrawer ?: ""
                        val okN = all.lines().count { it.contains(".OK") }
                        val noN = all.lines().count { it.contains(".NO") }
                        writeOpLog(appCtx, "重置 " + label + "：成功 " + okN + " 项，失败 " + noN + " 项\n" + all.take(1200))
                    }
                    val askResetReboot: () -> Unit = {
                        runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                        pickConfirmOk = "重启"; pickConfirmAccentWord = null; pickConfirmAccentColor = 0xFF007AFF
                        pickConfirmSingle = false
                        pickConfirm = ("完成\u0001所有文件已经清理完成，重启后生效") to {
                            uiScope.launch { withContext(Dispatchers.IO) { rebootMaybeSoft(appCtx) } }
                        }
                    }
                    termDrawerConfirm = {
                        termDrawerConfirm = null
                        askResetReboot()
                    }
                    // 重置完成 → 弹「重启完全生效」
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        runCatching { askResetReboot() }
                    }, 600)
                }
            }
            termDrawerConfirm = {
                termDrawerConfirm = null
                pickConfirmOk = "重置"; pickConfirmAccentWord = null
                pickConfirmSingle = false
                pickConfirm = ("重置\u0001将对 " + label + " 进行清理并修改 ID") to { doReset() }
            }
            // 进入即自动弹「重置 X ？」（取消时连抽屉一起收）
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching {
                    pickCancelClosesDrawer = true
                    pickConfirmOk = "重置"; pickConfirmAccentWord = null
                    pickConfirmSingle = false
                    pickConfirm = ("重置\u0001将对 " + label + " 进行清理并修改 ID") to { doReset() }
                }
            }, 700)

        }
    }

    val appMenuExtract: (String, String) -> Unit = { pkg, label ->
        uiScope.launch {
            val safe = label.replace("/", "_").replace("\"", "_")
            // 和 onExtractApp 一致：提取到独立子目录 files/提取/
            val outDir = java.io.File(appCtx.filesDir, "提取")
            if (!outDir.exists()) outDir.mkdirs()
            val dstFile = java.io.File(outDir, safe + ".apk")
            termDrawerTitle = label
            termDrawerIcon = runCatching {
                val d = appCtx.packageManager.getApplicationIcon(pkg)
                val w = d.intrinsicWidth.coerceAtLeast(48); val h = d.intrinsicHeight.coerceAtLeast(48)
                val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                val cv = android.graphics.Canvas(b); d.setBounds(0, 0, w, h); d.draw(cv)
                b.asImageBitmap()
            }.getOrNull()
            val verA = runCatching { appCtx.packageManager.getPackageInfo(pkg, 0).versionName ?: "" }.getOrDefault("")
            termDrawer = "应用：" + label + (if (verA.isNotEmpty()) "  v" + verA else "") + "  " + pkg + "\n" +
                "目标：" + dstFile.absolutePath + "\n" +
                "方式：pm path 定位 → su cp -f → chmod 644\n"
            withContext(Dispatchers.IO) {
                try {
                    fun q(x: String) = "'" + x.replace("'", "'\\''") + "'"
                    val cmd = "P=\$(pm path " + q(pkg) + " | head -1 | sed 's/package://'); " +
                        "[ -n \"\$P\" ] && cp -f \"\$P\" " + q(dstFile.absolutePath) + " && " +
                        "chmod 644 " + q(dstFile.absolutePath)
                    ProcessBuilder(suBin(), "--mount-master", "-c", cmd).redirectErrorStream(true).start().waitFor()
                } catch (t: Throwable) {}
            }
            // 严格：看提取出来的文件是否真的存在且非空
            val extractOk1 = dstFile.exists() && dstFile.length() > 0
            termDrawer = (termDrawer ?: "") + (if (extractOk1) "提取完成 .OK\n已完成 .OK\n" else "提取失败 .NO\n已完成 .NO\n")
            try {
                FileLocate.side = if (longPressFromRight) "R" else "L"
                FileLocate.path = dstFile.absolutePath
                FileLocate.tick += 1
            } catch (t: Throwable) {}
            refreshTick += 1
            // 提取完成 → 自动弹「已完成」（单按钮「好」，点它只关弹窗）
            pickConfirmOk = "好"
            pickConfirmAccentWord = "已完成"
            pickConfirmAccentColor = 0xFF007AFF
            pickConfirmSingle = true
            pickConfirm = "已完成" to {
                pickConfirmSingle = false
            }
        }
    }


    // 执行命令（岛内和全屏共用）
    fun termRun() {
        val cmd = termInput
        termInput = ""
        // 入口日志：确认输入有没有走到执行器
        runCatching { java.io.File(appCtx.filesDir, "执行日志.txt").appendText(
            java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                " termRun 入口 cmd=" + cmd + " activePtyFd=" + activePtyFd + " execPty=" + ExecSession.ptyFd + "\n") }
        // 已有 PTY 在跑：输入写进伪终端（su/vi 交互可用）
        val pfd = if (activePtyFd >= 0) activePtyFd else ExecSession.ptyFd
        if (pfd >= 0) {
            val wr = runCatching { PtyExec.write(pfd, cmd + "\n") }.getOrDefault(-1)
            runCatching { java.io.File(appCtx.filesDir, "执行日志.txt").appendText(
                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                    " termrun 写入 fd=" + pfd + " ret=" + wr + " cmd=" + cmd + "\n") }
            termText = termText + cmd + "\n"
            return
        }
        runCatching { java.io.File(appCtx.filesDir, "执行日志.txt").appendText(
            java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                " termrun 无PTY activePtyFd=" + pfd + " cmd=" + cmd + "\n") }
        val alive = activeProc
        if (alive != null && alive.isAlive) {
            try {
                alive.outputStream.write((cmd + "\n").toByteArray())
                alive.outputStream.flush()
                termText = termText + cmd + "\n"
            } catch (t: Throwable) {
                termText = termText + "写入失败: " + (t.message ?: "") + "\n"
            }
        } else {
            termText = termText + "\n$ " + cmd + "\n"
            // 新命令优先真 PTY；不可用再退回 libsu
            if (PtyExec.isAvailable()) {
                uiScope.launch {
                    // 交互式 su（不带 -c）：命令写进 PTY，输出不会被 su -c 那层吞掉；
                    // 之后输入框里继续发的命令也写进同一个 root shell
                    val fd = PtyExec.open(suBin())
                    if (fd >= 0) {
                        activePtyFd = fd
                        withContext(Dispatchers.IO) {
                            try {
                                kotlinx.coroutines.delay(250)
                                PtyExec.write(fd, cmd + "\n")
                                val b = ByteArray(4096)
                                while (true) {
                                    val n = PtyExec.read(fd, b)
                                    if (n > 0) {
                                        val chunk = String(b, 0, n)
                                        withContext(Dispatchers.Main) { termText = termText + chunk }
                                    } else if (n == 0) break
                                    else {
                                        kotlinx.coroutines.delay(30)
                                        // 唯一判据：子进程退出（无超时兜底）
                                        if (!PtyExec.isAlive()) break
                                    }
                                }
                            } finally {
                                activePtyFd = -1
                                PtyExec.close(fd)
                            }
                        }
                        return@launch
                    }
                    val out = withContext(Dispatchers.IO) { Shell.cmd(cmd).exec() }
                    termText = termText + out.out.joinToString("\n") + out.err.joinToString("\n") + "\n"
                }
            } else {
                uiScope.launch {
                    val out = withContext(Dispatchers.IO) { Shell.cmd(cmd).exec() }
                    termText = termText + out.out.joinToString("\n") + out.err.joinToString("\n") + "\n"
                }
            }
        }
    }

    // iOS zoom：记住点的那一行（左/右各自独立）
    var zoomLeft by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var zoomRight by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    // 仿 Dopamine 首页（点胶囊左边的 App 图标进入）
    var showDopamine by remember { mutableStateOf(false) }
    // 目录滚动位置（根层共享，避免 key 重建丢状态）
    val dirScroll = remember { mutableStateMapOf<String, Int>() }
    // 左右栏各自的目录缓存：转场时新旧两个 BrowserPane 实例共用，返回不会先闪空再加载
    val leftDirCache = remember { mutableStateOf<Map<String, List<FsEntry>>>(emptyMap()) }
    val rightDirCache = remember { mutableStateOf<Map<String, List<FsEntry>>>(emptyMap()) }
    val dirScrollOff = remember { mutableStateMapOf<String, Int>() }

    val doInstallKernel: (Boolean) -> Unit = { inactive ->
                // 直接安装：刷入内核，日志进抽屉（不关 Dopamine 页，日志抽屉盖在它上面）
                termDrawerTitle = "刷入内核"
                termDrawer = "刷入内核…\n"
                val ilog = { s: String ->
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        termDrawer = (termDrawer ?: "") + s + "\n"
                    }
                }
                uiScope.launch {
                    // 检查阶段（详细日志：哪一步出问题）
                    ilog("── 安装内核 开始 ──")
                    val ksudPath = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                    val ksudFile = java.io.File(ksudPath)
                    ilog("ksud: " + ksudPath + "  exists=" + ksudFile.exists() + " execute=" + ksudFile.canExecute())
                    ilog("kernel: " + (System.getProperty("os.version") ?: "?"))
                    val kmi = runCatching { me.weishu.kernelsu.ui.util.getCurrentKmi() }.getOrNull()
                    ilog("kmi: " + kmi)
                    val part = runCatching { me.weishu.kernelsu.ui.util.getDefaultPartition() }.getOrNull()
                    ilog("默认分区: " + part)
                    ilog("开始刷入…")
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val res = me.weishu.kernelsu.ui.screen.flash.flashIt(
                                me.weishu.kernelsu.ui.screen.flash.FlashIt.FlashBoot(
                                    boot = null,
                                    lkm = me.weishu.kernelsu.ui.util.LkmSelection.KmiNone,
                                    ota = inactive,
                                    partition = part?.takeIf { it.isNotBlank() },
                                    allowShell = false,
                                    enableAdb = false,
                                    backup = false
                                ),
                                onStdout = { line -> ilog(line) },
                                onStderr = { line -> ilog("[err] " + line) }
                            )
                            ilog("返回 code=" + res.code + (if (res.err.isNotBlank()) " err=" + res.err else ""))
                            ilog(if (res.code == 0) "已完成 .OK" else "失败 .NO")
                            if (res.code == 0) {
                                android.os.Handler(android.os.Looper.getMainLooper()).post { pendingKernelRestart = true }
                            }
                        } catch (t: Throwable) {
                            ilog("异常：" + t.javaClass.simpleName + ": " + (t.message ?: ""))
                        }
                    }
                }
    }
    // 选择修补：把选中的 ko 从 APK 抽到缓存，再用它 boot-patch 指定文件，输出到 /storage/emulated/0
    val doPatchKernel: (String, String) -> Unit = { koName, bootPath ->
        termDrawerTitle = "修补内核"
        termDrawer = "内核：" + koName + "\n文件：" + bootPath + "\n"
        val ilog = { str: String ->
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                termDrawer = (termDrawer ?: "") + str + "\n"
            }
        }
        uiScope.launch {
            withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val ksudPath = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                    val koFile = java.io.File(appCtx.cacheDir, koName)
                    appCtx.assets.open("lkm/" + koName).use { inp ->
                        koFile.outputStream().use { out -> inp.copyTo(out) }
                    }
                    val q = { x: String -> "'" + x.replace("'", "'\\''") + "'" }
                    val cmd = q(ksudPath) + " boot-patch -b " + q(bootPath) + " -m " + q(koFile.absolutePath) + " -o /storage/emulated/0"
                    ilog("执行：" + cmd)
                    val pr = ProcessBuilder(suBin(), "-c", cmd).redirectErrorStream(true).start()
                    val o = pr.inputStream.bufferedReader().readText()
                    pr.waitFor()
                    o.lines().filter { it.isNotBlank() }.forEach { ilog(it) }
                    ilog(if (pr.exitValue() == 0) "已完成 .OK" else "失败 .NO")
                } catch (t: Throwable) {
                    ilog("异常：" + t.javaClass.simpleName + ": " + (t.message ?: ""))
                }
            }
        }
    }
    // 重启方式弹窗（重启用户空间/重启）
    var rebootMenu by remember { mutableStateOf(false) }
    var rebootConfirm by remember { mutableStateOf<Pair<String, String>?>(null) }
    // 仿 Dopamine 首页盖在最上层
    if (showDopamine) {
        DopamineScreen(
            onClose = { showDopamine = false },
            onReboot = { rebootMenu = true },
            onOpenSettings = {
                // SUSFS → 隐藏目录列表（SukiSU 的方法：susfs config 的 sus_paths）
                // 不关 Dopamine 页：抽屉要盖在它上面，而不是退回文件列表
                openSusfsPicker()
            },
            onOpenAbout = { showAboutDialog = true },
            onFlashKernel = { kernelChoice = true }
        )
    }
    // 重启方式菜单（以前那套 RebootMenuDialog）
    if (rebootMenu) {
        RebootMenuDialog(
            entries = listOf(
                "重启" to "reboot",
                "软重启" to "setprop ctl.restart zygote",
                "重启到 Recovery" to "reboot recovery",
                "重启到 Bootloader" to "reboot bootloader",
                "重启到 Download" to "reboot download",
                "重启到 EDL" to "reboot edl"
            ),
            onDismiss = { rebootMenu = false },
            onPick = { entry ->
                rebootMenu = false
                rebootConfirm = entry
            }
        )
    }
    // 选择重启方式后 → 「重启至 xxx？」确认弹窗（取消/确定）
    rebootConfirm?.let { entry ->
        val label = entry.first
        val cmd = entry.second
        AppConfirmDialog(
            title = "重启至" + label + "？",
            okText = "确定",
            onCancel = { rebootConfirm = null },
            onOk = {
                rebootConfirm = null
                uiScope.launch {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd)).waitFor() }
                    }
                }
            }
        )
    }
    // 安装内核成功 → 弹重启确认
    if (pendingKernelRestart) {
        AppConfirmDialog(
            title = "安装完成，重启生效？",
            okText = "重启",
            body = KERNEL_RISK_WARNING,
            onCancel = { pendingKernelRestart = false },
            onOk = {
                pendingKernelRestart = false
                uiScope.launch {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        rebootMaybeSoft(appCtx)
                    }
                }
            }
        )
    }
    // 安装内核：先选 直接安装 / 选择修补
    if (kernelChoice) {
        KernelChoiceDialog(
            onDismiss = { kernelChoice = false },
            onDirect = { kernelChoice = false; kernelConfirm = true },
            onPatch = { kernelChoice = false; kernelKoPick = true },
            onInactiveSlot = { kernelChoice = false; kernelInactiveConfirm = true }
        )
    }
    if (kernelConfirm) {
        AppConfirmDialog(
            title = "内核",
            okText = "确定",
            body = "为设备加载新的内核，没有解 BL不要点。",
            stacked = true,
            onCancel = { kernelConfirm = false },
            onOk = { kernelConfirm = false; doInstallKernel(false) }
        )
    }
    if (kernelInactiveConfirm) {
        AppConfirmDialog(
            title = "内核",
            okText = "确定",
            body = "会将内核加载至没有使用的槽位，适用于 保root 更新。",
            stacked = true,
            onCancel = { kernelInactiveConfirm = false },
            onOk = { kernelInactiveConfirm = false; doInstallKernel(true) }
        )
    }
    // 选择修补：先选内核 ko
    if (kernelKoPick) {
        KernelKoDialog(
            names = kernelKoList,
            onDismiss = { kernelKoPick = false },
            onPick = { n ->
                kernelKoName = n
                kernelKoPick = false
                kernelPathText = ""
                kernelPathOpen = true
            }
        )
    }
    // 再输入要修补的文件路径
    if (kernelPathOpen) {
        KernelPathDialog(
            path = kernelPathText,
            onPathChange = { kernelPathText = it },
            onDismiss = { kernelPathOpen = false },
            onOk = {
                kernelPathOpen = false
                doPatchKernel(kernelKoName, kernelPathText.trim())
            }
        )
    }
    // KSU 同款模糊：自己建 LayerBackdrop（不用 KSU 那个 helper，它依赖 MiuixTheme 主题色）
    val blurBackdrop = if (top.yukonga.miuix.kmp.shader.isRenderEffectSupported()) {
        top.yukonga.miuix.kmp.blur.rememberLayerBackdrop {
            drawRect(Color(0xFFF2F2F7))
            drawContent()
        }
    } else null
    // 进入全屏终端时背景模糊渐入/渐出；不再瞬间切 0↔15dp
    val termBlur by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (termFull) 15.dp else 0.dp,
        animationSpec = tween(420, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "termBlur"
    )
    // 背景：iOS 设置那种干净的浅灰白
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF2F2F7))) {
        IosToastHost()                    // iOS 风格轻提示

        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(
                    // 面板/编辑/预览：背景模糊 15dp；终端用渐入模糊
                    if (panel || editPath != null || previewPath != null) 15.dp else termBlur
                )
        ) {
    // 粒子和灵动岛放在同一个父布局里，否则 island 的 zIndex 管不到它
    DustLayer(rowXs, rowYs, rowHs)   // 全局粒子层：行消失后粒子继续飘、继续淡化（位置实时取）
    Row(modifier = Modifier.fillMaxSize()) {
        // 不再 key(path) 包裹：那会强制重建面板，AnimatedContent 永远没有转场
        SlidingPane(current = leftPath, fromLeft = false, zoomFrom = zoomLeft, modifier = Modifier.weight(1f).fillMaxHeight()) { panePath ->
            BrowserPane(
                blurBackdrop = blurBackdrop,
                onRowZoom = { zoomLeft = it },
                path = panePath,
                dirScroll = dirScroll,
                dirScrollOff = dirScrollOff,
                dirCacheState = leftDirCache,
                pathAlignRight = false,
                pressedPath = ctxMenuPath ?: longPressPath,
                onLongPressRow = { _, idx -> ctxMenuRow = idx },
                onRowPos = { p, y -> rowYs[p] = y },
                onRowH = { p, h -> rowHs[p] = h },
                onRowX = { p, x -> rowXs[p] = x },
                onNavigate = { np ->
                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.ContextClick) }
                    longPressFromRight = false
                    // 切目录：清残留选中（防解压旧包/操作错文件）
                    selectedFile = null
                    longPressPath = null
                    leftHighlight = null
                    // 从压缩包临时目录返回 → 回到压缩包原目录
                    // 只有离开压缩包目录才返回原目录；包内子目录正常进入
                    if (leftPath.startsWith(xyArchRoot) && !np.startsWith(xyArchRoot)) {
                        leftPath = archiveReturnPath ?: np
                    } else {
                        leftPath = np
                    }
                },
                onLongPress = { lp, dirFlag ->
                    // 与图标同源：直接用列表里的 isDir
                    longPressIsDir = dirFlag
                    longPressFromRight = false
                    // 长按新目标时先收起终端，避免叠在一起
                    showTerminal = false
                    termText = ""
                    // 只开菜单；音效/振动与弹窗动画同时
                    playPopupFx(appCtx)
                    ctxMenuRight = false
                    ctxMenuClosing = false
                    ctxMenuPath = lp
                    // 截图背景（供菜单弹层做 iOS 式模糊）
                    try {
                        val v = (ctxMenuView.parent as? android.view.View) ?: ctxMenuView
                        val wv = ctxMenuView.rootView
                        if (wv.width > 0 && wv.height > 0) {
                            val full = android.graphics.Bitmap.createBitmap(wv.width, wv.height, android.graphics.Bitmap.Config.ARGB_8888)
                            val cv = android.graphics.Canvas(full)
                            wv.draw(cv)
                            val small = android.graphics.Bitmap.createScaledBitmap(
                                full, (wv.width / 12).coerceAtLeast(1), (wv.height / 12).coerceAtLeast(1), true
                            )
                            full.recycle()
                        }
                    } catch (t: Throwable) {}
                },
                onFileClick = { picked ->
                    longPressFromRight = false
                    if (longPressPath != null) longPressPath = null
                    // 立即生效：之前有 280ms 空窗，点了新文件马上点安装会用到旧路径（装错包）
                    selectedFile = picked
                },
                refreshTick = refreshTick,
                onRefresh = { refreshTick += 1 },
                selectedPath = selectedFile,
                highlightName = leftHighlight,
                highlightNames = leftHighlights,
                onSetHighlight = { leftHighlight = it },
                multiSel = leftMultiSel,
                onMultiSelect = { p6 -> leftMultiSel = leftMultiSel + p6 },
                onMultiDeselect = { p6 -> leftMultiSel = leftMultiSel - p6 },
                onActivate = { longPressFromRight = false },
                onZipExtractTo = { vp ->
                    val (zip, innerRaw) = ZipView.parse(vp)
                    val inner = innerRaw.trimEnd('/')
                    val name = inner.substringAfterLast('/')
                    // 判断是目录还是文件：优先看是否有精确文件条目，避免同名文件+文件夹误判
                    val isDir = !ZipView.entries.contains(inner) &&
                        (ZipView.entries.contains(inner + "/") || ZipView.entries.any { it.startsWith(inner + "/") })
                    val target = if (longPressFromRight) leftPath else rightPath
                    uiScope.launch {
                        termDrawerTitle = name
                        termDrawerIcon = null
                        termDrawer = "解压：" + name + (if (isDir) "/（整个目录）" else "") + "\n" +
                            "源压缩包：" + zip + "\n" +
                            "目标目录：" + target + "\n"
                        val out = withContext(Dispatchers.IO) {
                            runCatching {
                                val qz = "'" + zip.replace("'", "'\\''") + "'"
                                val qt = "'" + target.replace("'", "'\\''") + "'"
                                val pat = if (isDir) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                suNow("cd " + qt + " && unzip -o " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                            }.getOrDefault("")
                        }
                        out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { ln ->
                            termDrawer = (termDrawer ?: "") + ln + "\n"
                        }
                        val needPwd = out.contains("password", true) || out.contains("encrypted", true) ||
                            out.contains("Bad password", true) || out.contains("incorrect", true)
                        if (needPwd) {
                            zipPwdName = name
                            zipPwdText = ""
                            zipPwdOnOk = {
                                val pwd = zipPwdText
                                if (pwd.isNotEmpty()) {
                                    uiScope.launch {
                                        termDrawer = (termDrawer ?: "") + "用密码重试…\n"
                                        val out2 = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val qz = "'" + zip.replace("'", "'\\''") + "'"
                                                val qt = "'" + target.replace("'", "'\\''") + "'"
                                                val qp = "'" + pwd.replace("'", "'\\''") + "'"
                                                val pat = if (isDir) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                                suNow("cd " + qt + " && unzip -o -P " + qp + " " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                                            }.getOrDefault("")
                                        }
                                        out2.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { ln ->
                                            termDrawer = (termDrawer ?: "") + ln + "\n"
                                        }
                                        val ok2 = xyrcOf(out2) == 0
                                        termDrawer = (termDrawer ?: "") + (if (ok2) "解压完成 .OK\n已完成 .OK\n" else "密码错误 .NO\n已完成 .NO\n")
                                        refreshTick += 1
                                    }
                                }
                            }
                            zipPwdVisible = true
                            return@launch
                        }
                        termDrawer = (termDrawer ?: "") + (if (xyrcOf(out) == 0) "解压完成 .OK\n已完成 .OK\n" else "解压失败 .NO\n已完成 .NO\n")
                        termDrawerConfirm = { termDrawerConfirm = null }
                        refreshTick += 1
                    }
                },
                modifier = Modifier.weight(1f),

            )
        }
        Column(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF4A4A4A))) {}
        SlidingPane(current = rightPath, fromLeft = true, zoomFrom = zoomRight, modifier = Modifier.weight(1f).fillMaxHeight()) { panePath ->
            BrowserPane(
                blurBackdrop = blurBackdrop,
                onRowZoom = { zoomRight = it },
                path = panePath,
                dirScroll = dirScroll,
                dirScrollOff = dirScrollOff,
                dirCacheState = rightDirCache,
                pathAlignRight = true,
                pressedPath = ctxMenuPath ?: longPressPath,
                onLongPressRow = { _, idx -> ctxMenuRow = idx },
                onRowPos = { p, y -> rowYs[p] = y },
                onRowH = { p, h -> rowHs[p] = h },
                onRowX = { p, x -> rowXs[p] = x },
                onNavigate = { np2 ->
                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.ContextClick) }
                    longPressFromRight = true
                    selectedFile = null
                    longPressPath = null
                    rightHighlight = null
                    // 从压缩包临时目录返回 → 回到压缩包原目录
                    if (rightPath.startsWith(xyArchRoot) && !np2.startsWith(xyArchRoot)) {
                        rightPath = archiveReturnPath ?: np2
                    } else {
                        rightPath = np2
                    }
                },
                onLongPress = { lp, dirFlag ->
                    // 与图标同源：直接用列表里的 isDir
                    longPressIsDir = dirFlag
                    longPressFromRight = true
                    // 长按新目标时先收起终端，避免叠在一起
                    showTerminal = false
                    termText = ""
                    // 只开菜单；音效/振动与弹窗动画同时
                    playPopupFx(appCtx)
                    ctxMenuRight = true
                    ctxMenuClosing = false
                    ctxMenuPath = lp
                    // 截图背景（供菜单弹层做 iOS 式模糊）
                    try {
                        val v = (ctxMenuView.parent as? android.view.View) ?: ctxMenuView
                        val wv = ctxMenuView.rootView
                        if (wv.width > 0 && wv.height > 0) {
                            val full = android.graphics.Bitmap.createBitmap(wv.width, wv.height, android.graphics.Bitmap.Config.ARGB_8888)
                            val cv = android.graphics.Canvas(full)
                            wv.draw(cv)
                            val small = android.graphics.Bitmap.createScaledBitmap(
                                full, (wv.width / 12).coerceAtLeast(1), (wv.height / 12).coerceAtLeast(1), true
                            )
                            full.recycle()
                        }
                    } catch (t: Throwable) {}
                },
                onFileClick = { picked ->
                    longPressFromRight = true
                    if (longPressPath != null) longPressPath = null
                    // 立即生效：之前有 280ms 空窗，点了新文件马上点安装会用到旧路径（装错包）
                    selectedFile = picked
                },
                refreshTick = refreshTick,
                onRefresh = { refreshTick += 1 },
                selectedPath = selectedFile,
                highlightName = rightHighlight,
                highlightNames = rightHighlights,
                onSetHighlight = { rightHighlight = it },
                multiSel = rightMultiSel,
                onMultiSelect = { p6 -> rightMultiSel = rightMultiSel + p6 },
                onMultiDeselect = { p6 -> rightMultiSel = rightMultiSel - p6 },
                onActivate = { longPressFromRight = true },
                onZipExtractTo = { vp ->
                    val (zip, innerRaw) = ZipView.parse(vp)
                    val inner = innerRaw.trimEnd('/')
                    val name = inner.substringAfterLast('/')
                    // 判断是目录还是文件：优先看是否有精确文件条目，避免同名文件+文件夹误判
                    val isDir = !ZipView.entries.contains(inner) &&
                        (ZipView.entries.contains(inner + "/") || ZipView.entries.any { it.startsWith(inner + "/") })
                    val target = if (longPressFromRight) leftPath else rightPath
                    uiScope.launch {
                        termDrawerTitle = name
                        termDrawerIcon = null
                        termDrawer = "解压：" + name + (if (isDir) "/（整个目录）" else "") + "\n" +
                            "源压缩包：" + zip + "\n" +
                            "目标目录：" + target + "\n"
                        val out = withContext(Dispatchers.IO) {
                            runCatching {
                                val qz = "'" + zip.replace("'", "'\\''") + "'"
                                val qt = "'" + target.replace("'", "'\\''") + "'"
                                val pat = if (isDir) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                suNow("cd " + qt + " && unzip -o " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                            }.getOrDefault("")
                        }
                        out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { ln ->
                            termDrawer = (termDrawer ?: "") + ln + "\n"
                        }
                        val needPwd = out.contains("password", true) || out.contains("encrypted", true) ||
                            out.contains("Bad password", true) || out.contains("incorrect", true)
                        if (needPwd) {
                            zipPwdName = name
                            zipPwdText = ""
                            zipPwdOnOk = {
                                val pwd = zipPwdText
                                if (pwd.isNotEmpty()) {
                                    uiScope.launch {
                                        termDrawer = (termDrawer ?: "") + "用密码重试…\n"
                                        val out2 = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val qz = "'" + zip.replace("'", "'\\''") + "'"
                                                val qt = "'" + target.replace("'", "'\\''") + "'"
                                                val qp = "'" + pwd.replace("'", "'\\''") + "'"
                                                val pat = if (isDir) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                                suNow("cd " + qt + " && unzip -o -P " + qp + " " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                                            }.getOrDefault("")
                                        }
                                        out2.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { ln ->
                                            termDrawer = (termDrawer ?: "") + ln + "\n"
                                        }
                                        val ok2 = xyrcOf(out2) == 0
                                        termDrawer = (termDrawer ?: "") + (if (ok2) "解压完成 .OK\n已完成 .OK\n" else "密码错误 .NO\n已完成 .NO\n")
                                        refreshTick += 1
                                    }
                                }
                            }
                            zipPwdVisible = true
                            return@launch
                        }
                        termDrawer = (termDrawer ?: "") + (if (xyrcOf(out) == 0) "解压完成 .OK\n已完成 .OK\n" else "解压失败 .NO\n已完成 .NO\n")
                        termDrawerConfirm = { termDrawerConfirm = null }
                        refreshTick += 1
                    }
                },
                modifier = Modifier.weight(1f),

            )
        }
    }

    val uiCtx = androidx.compose.ui.platform.LocalContext.current
        val doActionFile: (String) -> Unit = { soKey ->
            // 每次进入都重置确认状态（否则上一次点过「确定」后，这次可能直接执行不弹窗）
            pickConfirm = null
            termDrawerConfirm = null
            pickCancelClosesDrawer = false
            // zip 内的 APK 是虚拟路径（zipview://…），cp 必然失败 →
            // 先解压到 cache 换成真实路径，再走原有安装流程
            val p0 = longPressPath ?: selectedFile
            val p = if (p0 != null && ZipView.isZipPath(p0) && isApk(p0)) {
                runCatching {
                    val (zip, inner) = ZipView.parse(p0)
                    val out = java.io.File(appCtx.cacheDir, "zip_install.apk")
                    val ok = ProcessBuilder(suBin(), "--mount-master", "-c",
                        "unzip -p " + "'" + zip.replace("'", "'\''") + "' " +
                        "'" + inner.replace("'", "'\''") + "' > " +
                        "'" + out.absolutePath + "' 2>/dev/null ; " +
                        "chmod 644 '" + out.absolutePath + "'").redirectErrorStream(true).start().waitFor()
                    if (out.exists() && out.length() > 0) out.absolutePath else p0
                }.getOrDefault(p0)
            } else p0
            val apkName = p?.substringAfterLast('/') ?: ""
            if (p != null) {
                val lower = p.lowercase()
                uiScope.launch {
                    running = true
                    termText = ""
                    runMessage = null
                    try {
                    withContext(Dispatchers.IO) {
                        try {
                            val dir = p.substringBeforeLast('/', "/")
                            val file = p.substringAfterLast('/')
                            // APK：走结构化安装报告（抽屉终端 5 行）
                            if (isApk(p)) {
                                termDrawerTitle = file
                                termDrawerIcon = null
                                // /data 下 App 读不到 → 先 root 复制到 cache 再解析（拿图标/版本/包名）
                                // 用按路径区分的临时文件名：固定名会在连续安装时复用到上一个 apk，导致解析失败/图标错
                                val readable = java.io.File(p).canRead()
                                val probeApk = java.io.File(appCtx.cacheDir, "apk_probe_" + Math.abs(p.hashCode()) + ".apk")
                                if (!readable) {
                                    runCatching {
                                        if (probeApk.exists()) probeApk.delete()
                                        suNow("cp -f '" + p.replace("'", "'\\''") + "' '" + probeApk.absolutePath + "' ; chmod 644 '" + probeApk.absolutePath + "'")
                                    }
                                }
                                val readPath = if (readable) p else probeApk.absolutePath
                                // 先展示信息，抽屉右上「确定」后再安装
                                val info0 = runCatching { appCtx.packageManager.getPackageArchiveInfo(readPath, 0) }.getOrNull()
                                val nm0 = info0?.applicationInfo?.let { ai -> runCatching { ai.loadLabel(appCtx.packageManager).toString() }.getOrDefault(file) } ?: file.removeSuffix(".apk")
                                termDrawerIcon = runCatching {
                                    val ai0 = info0?.applicationInfo
                                    if (ai0 != null) {
                                        ai0.sourceDir = readPath
                                        ai0.publicSourceDir = readPath
                                        val d = ai0.loadIcon(appCtx.packageManager)
                                        val w0 = d.intrinsicWidth.coerceAtLeast(1)
                                        val h0 = d.intrinsicHeight.coerceAtLeast(1)
                                        val bmp0 = android.graphics.Bitmap.createBitmap(w0, h0, android.graphics.Bitmap.Config.ARGB_8888)
                                        val cv0 = android.graphics.Canvas(bmp0)
                                        d.setBounds(0, 0, w0, h0)
                                        d.draw(cv0)
                                        bmp0.asImageBitmap()
                                    } else null
                                }.getOrNull() ?: runCatching { loadApkIcon(appCtx, readPath) }.getOrNull()
                                termDrawer = nm0 + "  v" + (info0?.versionName ?: "") + "  " + (info0?.packageName ?: "") + "\n准备将此程序加载至桌面\n"
                                val askInstallApk: () -> Unit = {
                                    pickConfirmOk = "安装"
                                    pickConfirmAccentWord = null
                                    pickConfirm = "安装 " + nm0 + " 至用户空间" to {
                                    // 立即给反馈（不然用户以为没反应）
                                    termDrawer = (termDrawer ?: "") + "开始安装 " + nm0 + " …\n"
                                    termDrawerTitle = file
                                    installApkReport(appCtx, p,
                                    { line, okLine ->
                                        // 子线程回调 → 必须切主线程更新 Compose 状态
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            termDrawer = (termDrawer ?: "") + line + (if (okLine) " .OK" else " .NO") + "\n"
                                        }
                                    },
                                    { doneOk ->
                                        val nm = file.removeSuffix(".apk")
                                        val pkgNow = runCatching {
                                            appCtx.packageManager.getPackageArchiveInfo(p, 0)?.packageName ?: ""
                                        }.getOrDefault("")
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            runCatching {
                                                hp(if (doneOk) androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm
                                                   else androidx.compose.ui.hapticfeedback.HapticFeedbackType.Reject)
                                            }
                                            if (doneOk) {
                                                pickConfirmOk = "好"
                                                pickConfirmSingle = true
                                                pickConfirmAccentWord = null
                                                pickConfirm = ("已完成\u0001已将" + nm0 + "加载至桌面") to {
                                                    pickConfirmSingle = false
                                                }
                                            } else {
                                                pickConfirmOk = "重试"
                                                pickConfirmAccentWord = "失败"
                                                pickConfirmAccentColor = 0xFFFF3B30
                                                pickConfirm = nm + " 失败" to {
                                                    pickConfirm = null
                                                }
                                            }
                                        }
                                    })
                                    }
                                }
                                termDrawerConfirm = {
                                    termDrawerConfirm = null
                                    askInstallApk()
                                }
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    pickCancelClosesDrawer = true
                    runCatching { askInstallApk() }
                }, 700)
                                return@withContext
                            }
                            // 模块 zip 也走抽屉终端；只有脚本/so 才用全屏终端
                            if (lower.endsWith(".zip")) {
                                val zipId = runCatching {
                                    ProcessBuilder(suBin(), "-c",
                                        "unzip -p " + shq(p) + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\\r'")
                                        .redirectErrorStream(true).start().let { pr ->
                                            val o = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor(); o
                                        }
                                }.getOrDefault("")
                                // 抽屉第一行用模块自己的图标（module.prop 的 icon=），没有就置空而不是留着旧图标
                                val zipIcon = runCatching { repoReadModuleIcon(java.io.File(p)) }.getOrNull()
                                withContext(Dispatchers.Main) {
                                    termDrawerTitle = file
                                    termDrawerIcon = zipIcon
                                    termDrawer = file + "\n" +
                                        "安装包：".padEnd(0) + p + "\n" +
                                        "模块 id：" + (zipId.ifEmpty { "（无法读取 module.prop）" }) + "\n" +
                                        "方式：ksud module install（/data/adb/ksud 优先，回退 libthyk.so）\n" +
                                        "清理残留：/data/adb/modules/" + zipId + " 与 modules_update/" + zipId + "\n"
                                }
                            } else {
                                withContext(Dispatchers.Main) { showTerminal = true }
                            }
                            val cmd = when {
                                isApk(p) ->
                                    // 我们的安装方式：-r 覆盖 + -d 允许降级 + -g 授予权限
                                    "cp -f " + shq(p) + " /data/local/tmp/xy_install.apk ; " +
                                        "chmod 644 /data/local/tmp/xy_install.apk ; " +
                                        "pm install -r -d -g --user 0 /data/local/tmp/xy_install.apk 2>&1 ; " +
                                        "rm -f /data/local/tmp/xy_install.apk"
                                lower.endsWith(".sh") || lower.endsWith(".rc") ->
                                    // 和 MT 管理器一致：不绑核、只切目录 + 按内容执行
                                    // ELF 直接跑（/sdcard noexec 先拷到 /data/local/tmp）；有 shebang 用解释器；纯文本才 sh
                                    "cd " + shq(dir) + " 2>/dev/null ; " +
                                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; export TERM=xterm-256color ; " +
                                        "if head -c 4 " + shq(p) + " 2>/dev/null | grep -q ELF ; then " +
                                        (if (p.startsWith("/storage") || p.startsWith("/sdcard"))
                                            "cp -f " + shq(p) + " /data/local/tmp/xy_exec.bin 2>/dev/null ; " +
                                                "chmod 777 /data/local/tmp/xy_exec.bin 2>/dev/null ; " +
                                                "/data/local/tmp/xy_exec.bin 2>&1 ; rm -f /data/local/tmp/xy_exec.bin"
                                        else
                                            "chmod 777 " + shq(p) + " 2>/dev/null ; " + shq(p) + " 2>&1") +
                                        " ; elif head -c 2 " + shq(p) + " 2>/dev/null | grep -q '#!' ; then " +
                                        "SHEB=\$(head -1 " + shq(p) + " | sed 's/^#!//;s/^[ ]*//') ; \$SHEB " + shq(p) + " 2>&1 ; " +
                                        "else sh " + shq(p) + " 2>&1 ; fi"
                                lower.endsWith(".zip") -> {
                                    // 模块 zip：走官方 ksud（/data/adb/ksud 优先）
                                    // 用 shell 判断（root 能查 /data/adb）；app 的 canExecute 会误判
                                    val libKsud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                    val ksudZip = "/data/adb/ksud"
                                    // 1) 从 zip 读模块 id → 清理残留（防残缺安装）2) ksud 安装 3) 验证
                                    "ZID=$(unzip -p " + shq(p) + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\r') ; " +
                                        "[ -n \"\$ZID\" ] && { rm -rf \"/data/adb/modules/\$ZID\" \"/data/adb/modules_update/\$ZID\" ; } ; " +
                                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; " +
                                        "KSUD=" + shq(libKsud) + " ; [ -x \"\$KSUD\" ] || KSUD=/data/adb/ksud ; " +
                                        "\"\$KSUD\" module install " + shq(p) + " 2>&1 ; " +
                                        "echo '--- verify:' ; " +
                                        "if [ -f \"/data/adb/modules/\$ZID/module.prop\" ] || [ -f \"/data/adb/modules_update/\$ZID/module.prop\" ]; then " +
                                        "echo \"[OK] \$ZID installed\" ; else echo \"[FAIL] \$ZID incomplete\" ; fi"
                                }
                                lower.endsWith(".so") -> {
                                    // /data 下就地执行；/sdcard 是 noexec，只能先拷到 /data/local/tmp
                                    val key = soKey.trim()
                                    val kArg = if (key.isEmpty()) "" else " -k " + shq(key)
                                    val env = "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; export TERM=xterm-256color ; "
                                    if (p.startsWith("/storage") || p.startsWith("/sdcard")) {
                                        "cp -f " + shq(p) + " /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                            "chmod 777 /data/local/tmp/xy_exec.so 2>/dev/null ; " + env +
                                            "/data/local/tmp/xy_exec.so --sf-stop >/dev/null 2>&1 ; " +
                                            "/data/local/tmp/xy_exec.so" + kArg + " 2>&1 ; " +
                                            "rm -f /data/local/tmp/xy_exec.so"
                                    } else {
                                        "cd " + shq(dir) + " 2>/dev/null ; " + env +
                                            "chmod 777 " + shq(p) + " 2>/dev/null ; " +
                                            "" + shq(p) + " --sf-stop >/dev/null 2>&1 ; " +
                                            "" + shq(p) + kArg + " 2>&1"
                                    }
                                }
                                else -> {
                                    // /data 等 app 读不到 → 先 root 复制到缓存，检测副本是否 ELF
                                    val dst2 = java.io.File(appCtx.cacheDir, "xy_probe.bin")
                                    try {
                                        val cp = ProcessBuilder(suBin(), "--mount-master", "-c",
                                            "cp -f " + shq(p) + " " + shq(dst2.absolutePath) + " ; chmod 644 " + shq(dst2.absolutePath))
                                        cp.redirectErrorStream(true); cp.start().waitFor()
                                    } catch (e: Throwable) { }
                                    val elfMagic = try {
                                        val b = ByteArray(4)
                                        java.io.FileInputStream(dst2).use { it.read(b) }
                                        b[0] == 0x7F.toByte() && b[1] == 'E'.code.toByte() && b[2] == 'L'.code.toByte() && b[3] == 'F'.code.toByte()
                                    } catch (e: Throwable) { false }
                                    // 顺带读首行 shebang（python/perl 之类的脚本用声明的解释器）
                                    val firstLine = runCatching {
                                        java.io.FileInputStream(dst2).bufferedReader().use { it.readLine() ?: "" }
                                    }.getOrDefault("")
                                    val shebang = if (firstLine.startsWith("#!")) firstLine.removePrefix("#!").trim() else ""
                                    // 内容是文本吗：ELF/shebang 都不匹配时，纯二进制不该丢给 sh 乱跑
                                    val looksText = runCatching {
                                        val b = ByteArray(512)
                                        val n = java.io.FileInputStream(dst2).use { it.read(b) }
                                        if (n <= 0) false else {
                                            var printable = 0
                                            for (i in 0 until n) {
                                                val c = b[i].toInt() and 0xff
                                                if (c == 9 || c == 10 || c == 13 || (c in 32..126) || c >= 128) printable++
                                            }
                                            printable.toDouble() / n > 0.85
                                        }
                                    }.getOrDefault(false)
                                    if (elfMagic) {
                                        "cp -f " + shq(p) + " /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                            "chmod 777 /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                            "export TERM=xterm-256color ; /data/local/tmp/xy_exec.so 2>&1 ; " +
                                            "rm -f /data/local/tmp/xy_exec.so"
                                    } else if (shebang.isNotEmpty()) {
                                        "cp -f " + shq(p) + " /data/local/tmp/xy_exec.sh 2>/dev/null ; " +
                                            "chmod 777 /data/local/tmp/xy_exec.sh 2>/dev/null ; " +
                                            "export TERM=xterm-256color ; " + shebang + " /data/local/tmp/xy_exec.sh 2>&1 ; " +
                                            "rm -f /data/local/tmp/xy_exec.sh"
                                    } else if (!looksText) {
                                        // 非 ELF、无 shebang、又不是文本 → 明确提示，不要当 sh 跑出一堆乱码
                                        "echo '不是可执行文件（不是 ELF，也没有 #! 解释器声明）' ; " +
                                            "echo '文件头：' ; head -c 32 " + shq(p) + " 2>/dev/null | od -An -tx1 | head -2"
                                    } else {
                                        "cp -f " + shq(p) + " /data/local/tmp/xy_exec.sh 2>/dev/null ; " +
                                            "chmod 777 /data/local/tmp/xy_exec.sh 2>/dev/null ; " +
                                            "export TERM=xterm-256color ; sh /data/local/tmp/xy_exec.sh 2>&1 ; " +
                                            "rm -f /data/local/tmp/xy_exec.sh"
                                    }
                                }
                            }
                            // ── 详细诊断日志（每步写 fps 日志，定位卡在哪）──
                            fun xlog(m: String) {
                                android.util.Log.i("XY-EXEC", m)
                                runCatching { java.io.File(appCtx.filesDir, "执行日志.txt").appendText(
                                    java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) + " " + m + "\n") }
                            }
                            xlog("开始执行: " + p)
                            xlog("PTY库加载=" + PtyExec.libLoaded() + " PTY可用=" + PtyExec.isAvailable() + " isZip=" + lower.endsWith(".zip") + " isApk=" + isApk(p))
                            xlog("cmd长度=" + cmd.length + " cmd=" + cmd.take(300))
                            xlog("执行策略: 不绑核、不调优先级，直接执行（ELF/shebang/sh）")
                            // 脚本优先走真 PTY（openpty，和 MT 同款交互环境）
                            // 脚本执行走普通管道（和 MT 一致）：PTY 的 stdin 行为会和脚本里的 gzip 等命令冲突
                            if (!lower.endsWith(".zip") && !isApk(p) && PtyExec.isAvailable()) {
                                // 照 MT 的做法：forkpty 直接执行脚本（真终端，无命令回显）。
                                // 命令先落成 app 缓存里的一个脚本文件，PTY 里只跑 `su -c "sh 文件"`：
                                // 1) 命令短，不会因为引号/长度让 su -c 解析失败
                                // 2) 脚本的 stdin 就是 PTY，read/[y/n] 能收到输入
                                val runFile = java.io.File(appCtx.cacheDir, "xy_run.sh")
                                runCatching { runFile.writeText(cmd) }
                                val suCmd = "su -c " + shq("sh " + runFile.absolutePath)
                                val ptyFd = PtyExec.open(suCmd)
                                xlog("PTY open 结果 fd=" + ptyFd + " 方式=su -c sh 文件(" + runFile.absolutePath + ")")
                                if (ptyFd >= 0) {
                                    activePtyFd = ptyFd
                                    ExecSession.ptyFd = ptyFd
                                    ExecSession.alive = true
                                    try {
                                        val pbuf = ByteArray(4096)
                                        while (true) {
                                            val n = PtyExec.read(ptyFd, pbuf)
                                            if (n > 0) {
                                                val chunk = String(pbuf, 0, n)
                                                withContext(Dispatchers.Main) { termText = termText + chunk }
                                            } else if (n == 0) {
                                                // su -c 退出 → slave 关闭 → EOF，收尾
                                                break
                                            } else {
                                                kotlinx.coroutines.delay(30)
                                                // 唯一判据：su -c 子进程退出（等价 waitpid），没有任何超时兜底
                                                if (!PtyExec.isAlive()) break
                                            }
                                        }
                                    } finally {
                                        activePtyFd = -1
                                        ExecSession.ptyFd = -1
                                        ExecSession.alive = false
                                        PtyExec.close(ptyFd)
                                    }
                                    xlog("PTY 读取结束，输出长度=" + termText.length)
                                    xlog("输出内容=" + termText.take(500).replace("\n", " ⏎ "))
                                    refreshTick += 1
                                } else {
                            xlog("走 ProcessBuilder: suBin=" + suBin())
                            val pb = if (lower.endsWith(".sh") || lower.endsWith(".rc"))
                                ProcessBuilder(suBin(), "-c", cmd)
                            else
                                ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                            pb.redirectErrorStream(true)
                            // 必须用 /data/local/tmp：App（uid 10xxx）无权访问 /data/科技强国 这类目录，
                            // directory() 指向无权限目录会导致 start() 抛异常 → 命令根本不执行（这就是"没反应"）
                            pb.directory(java.io.File("/data/local/tmp"))
                            pb.environment()["PATH"] = "/system/bin:/system/xbin:/sbin:/vendor/bin"
                            pb.environment()["HOME"] = "/data"
                            pb.environment()["TMPDIR"] = "/data/local/tmp"
                            val proc = pb.start()
                            withContext(Dispatchers.Main) { activeProc = proc }
                            val inp = proc.inputStream
                            val buf = ByteArray(4096)
                            while (true) {
                                val n = inp.read(buf)
                                if (n < 0) break
                                if (n > 0) {
                                    val chunk = String(buf, 0, n)
                                    withContext(Dispatchers.Main) {
                                        termText = termText + chunk
                                        if (lower.endsWith(".zip")) {
                                            // 模块安装：输出进抽屉终端
                                            termDrawer = ((termDrawer ?: "") + chunk).takeLast(40000)
                                        }
                                    }
                                }
                            }
                            proc.waitFor()
                            }   // end else (ProcessBuilder 分支)
                            }   // end if (PTY 可用)
                        } catch (t: Throwable) {
                            withContext(Dispatchers.Main) {
                                termText = termText + "执行失败: " + (t.message ?: "") + "\n"
                            }
                        }
                    }
                    } finally {
                        running = false
                    }
                    refreshTick += 1
                }
            }
        }
    // 文件操作（原面板逻辑，菜单与面板共用）
    val fileOp: (String, String) -> Unit = fileOp@{ op, arg ->
    // 多选批量：delete/copy/move 对选中列表一起执行
    val multi = leftMultiSel + rightMultiSel
    // 压缩包内条目：支持删除、移动到同包/异包/真实目录（MT 式）
    val arcSrcs = if (multi.isNotEmpty()) multi.toList() else listOfNotNull(longPressPath ?: selectedFile)
    if (arcSrcs.isNotEmpty() && arcSrcs.all { ZipView.isZipPath(it) } &&
        (op == "delete" || op == "move" || op == "rename")) {
        val moveDestVirtual = op == "move" && ZipView.isZipPath(arg)
        val (destZip, destDirInner) = if (moveDestVirtual) ZipView.parse(arg) else ("" to "")
        val targetVps = ArrayList<String>()
        if (op == "move") {
            for (srcVp in arcSrcs) {
                val (_, srcInnerRaw) = ZipView.parse(srcVp)
                val nm = srcInnerRaw.trim('/').substringAfterLast('/')
                if (moveDestVirtual) {
                    val ti = if (destDirInner.trim('/').isEmpty()) nm else destDirInner.trim('/') + "/" + nm
                    targetVps.add(ZipView.makePath(destZip, ti))
                } else {
                    targetVps.add(arg.trimEnd('/') + "/" + nm)
                }
            }
        } else if (op == "rename") {
            for (srcVp in arcSrcs) {
                val (srcZip, srcInnerRaw) = ZipView.parse(srcVp)
                val srcInner = srcInnerRaw.trim('/')
                val parent = srcInner.substringBeforeLast('/', "")
                val ti = if (parent.isEmpty()) arg.trim('/') else parent + "/" + arg.trim('/')
                targetVps.add(ZipView.makePath(srcZip, ti))
            }
        }
        val showDrawer = true
        val archiveLogTitle = if (op == "delete") "删除压缩包条目" else "移动压缩包条目"
        val archiveLogHeader = (if (op == "delete") "删除：" else "移动：") + arcSrcs.size + " 项\n"
        uiScope.launch {
            withContext(Dispatchers.Main) { DustState.paths = DustState.paths + arcSrcs.toSet() }
            var ok = true
            var msg = ""
            var currentZip = ZipView.zipPath
            withContext(Dispatchers.IO) {
                try {
                    fun editableArchive(p: String): Boolean {
                        val l = p.lowercase()
                        return l.endsWith(".zip") || l.endsWith(".jar") || l.endsWith(".apks") ||
                            archiveTarWriteFlags(l) != null
                    }
                    fun targetIsInsideSource(srcInner: String, targetInner: String): Boolean {
                        val s = srcInner.trim('/')
                        val t = targetInner.trim('/')
                        return s.isNotEmpty() && t.startsWith(s + "/")
                    }
                    if (op == "delete") {
                        for ((zip, list) in arcSrcs.groupBy { ZipView.parse(it).first }) {
                            if (!editableArchive(zip)) {
                                ok = false; msg = "操作失败：当前压缩格式暂不支持删除"; break
                            }
                            val inners = list.map { ZipView.parse(it).second.trim('/') }.filter { it.isNotEmpty() }
                            val r = deleteArchiveEntries(zip, inners, appCtx.cacheDir)
                            if (!r.startsWith("OK")) { ok = false; msg = r; break }
                        }
                    } else if (op == "rename") {
                        for ((zip, list) in arcSrcs.groupBy { ZipView.parse(it).first }) {
                            if (!editableArchive(zip)) {
                                ok = false; msg = "操作失败：当前压缩格式暂不支持重命名"; break
                            }
                            val existing = readArchiveListing(zip).entries
                            val moves = list.map { vp ->
                                val (_, raw) = ZipView.parse(vp)
                                val inner = raw.trim('/')
                                val parent = inner.substringBeforeLast('/', "")
                                val dst = if (parent.isEmpty()) arg.trim('/') else parent + "/" + arg.trim('/')
                                inner to dst
                            }
                            if (moves.any { (src, dst) ->
                                    src != dst && existing.any { it == dst || it.startsWith(dst + "/") }
                                }) {
                                ok = false; msg = "操作失败：目标已存在"; break
                            }
                            val r = moveArchiveEntriesInPlace(zip, moves, appCtx.cacheDir)
                            if (!r.startsWith("OK")) { ok = false; msg = r; break }
                        }
                    } else if (moveDestVirtual) {
                        // 同包：直接重写条目；异包：先取出，再写入目标包，最后删源
                        val sameZip = arcSrcs.filter { ZipView.parse(it).first == destZip }
                        if (sameZip.isNotEmpty()) {
                            if (!editableArchive(destZip)) { ok = false; msg = "操作失败：目标压缩格式暂不支持写入" }
                            else {
                                val moves = ArrayList<Pair<String, String>>()
                                for (vp in sameZip) {
                                    val (_, raw) = ZipView.parse(vp)
                                    val src = raw.trim('/')
                                    val nm = src.substringAfterLast('/')
                                    val dst = if (destDirInner.trim('/').isEmpty()) nm else destDirInner.trim('/') + "/" + nm
                                    if (targetIsInsideSource(src, dst) || src == dst) continue
                                    val existing = readArchiveListing(destZip).entries
                                    if (existing.any { it == dst || it.startsWith(dst + "/") }) {
                                        ok = false; msg = "操作失败：目标已存在 $nm"; break
                                    }
                                    moves.add(src to dst)
                                }
                                if (ok && moves.isNotEmpty()) {
                                    val r = moveArchiveEntriesInPlace(destZip, moves, appCtx.cacheDir)
                                    if (!r.startsWith("OK")) { ok = false; msg = r }
                                }
                            }
                        }
                        val other = arcSrcs.filter { ZipView.parse(it).first != destZip }
                        for (vp in other) {
                            if (!ok) break
                            val (srcZip, srcRaw) = ZipView.parse(vp)
                            if (!editableArchive(srcZip)) { ok = false; msg = "操作失败：源压缩格式暂不支持移动"; break }
                            val srcInner = srcRaw.trim('/')
                            val nm = srcInner.substringAfterLast('/')
                            val ti = if (destDirInner.trim('/').isEmpty()) nm else destDirInner.trim('/') + "/" + nm
                            val tempRoot = java.io.File(appCtx.cacheDir, ".xy_armove_" + System.nanoTime())
                            runCatching { tempRoot.mkdirs() }
                            val ex = extractArchiveEntries(srcZip, listOf(srcInner), tempRoot.absolutePath)
                            val extracted = java.io.File(tempRoot, nm)
                            if (!extracted.exists()) {
                                ok = false; msg = "操作失败：提取源条目失败"; runCatching { tempRoot.deleteRecursively() }; break
                            }
                            runCatching { suNow("chmod -R 777 " + shq(tempRoot.absolutePath), 10000L) }
                            val add = addSourcesToArchive(destZip, destDirInner, listOf(extracted.absolutePath), appCtx.cacheDir)
                            if (!add.startsWith("已添加")) {
                                ok = false; msg = add; runCatching { tempRoot.deleteRecursively() }; break
                            }
                            val del = deleteArchiveEntries(srcZip, listOf(srcInner), appCtx.cacheDir)
                            if (!del.startsWith("OK")) {
                                ok = false; msg = del; runCatching { tempRoot.deleteRecursively() }; break
                            }
                            runCatching { tempRoot.deleteRecursively() }
                        }
                        if (ok) currentZip = destZip
                    } else {
                        // 移动到真实目录
                        for (vp in arcSrcs) {
                            if (!ok) break
                            val (srcZip, srcRaw) = ZipView.parse(vp)
                            if (!editableArchive(srcZip)) { ok = false; msg = "操作失败：源压缩格式暂不支持移动"; break }
                            val srcInner = srcRaw.trim('/')
                            val nm = srcInner.substringAfterLast('/')
                            val target = arg.trimEnd('/') + "/" + nm
                            val ex = extractArchiveEntries(srcZip, listOf(srcInner), arg)
                            val exists = suNow("test -e " + shq(target) + " && echo __XY_EX_OK__", 10000L).contains("__XY_EX_OK__")
                            if (!exists) { ok = false; msg = "操作失败：提取失败"; break }
                            val del = deleteArchiveEntries(srcZip, listOf(srcInner), appCtx.cacheDir)
                            if (!del.startsWith("OK")) { ok = false; msg = del; break }
                        }
                    }
                } catch (t: Throwable) {
                    ok = false; msg = "操作失败：" + (t.message ?: t.javaClass.simpleName)
                }
            }
            if (ok) {
                val listingZip = when {
                    op == "delete" -> ZipView.zipPath
                    moveDestVirtual -> destZip
                    else -> ZipView.zipPath
                }
                if (listingZip.isNotEmpty()) {
                    val after = withContext(Dispatchers.IO) { runCatching { readArchiveListing(listingZip) }.getOrNull() }
                    if (after != null) {
                        ZipView.entries = after.entries
                        ZipView.sizes = after.sizes
                        ZipView.tick += 1
                    }
                }
                if (targetVps.isNotEmpty()) {
                    withContext(Dispatchers.Main) { DustState.condense = DustState.condense + targetVps.toSet() }
                    FileLocate.side = when {
                        op == "rename" -> if (longPressFromRight) "R" else "L"
                        arg.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                        arg.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                        else -> if (longPressFromRight) "L" else "R"
                    }
                    FileLocate.path = targetVps.first()
                    FileLocate.paths = targetVps
                    FileLocate.tick += 1
                }
                val doneLabel = when (op) { "delete" -> "已删除"; "rename" -> "已重命名"; else -> "已移动" }
                showIosToast(doneLabel)
                refreshTick += 1
                pendingUndo = null
                kotlinx.coroutines.delay(2600)
                withContext(Dispatchers.Main) {
                    DustState.condense = DustState.condense - targetVps.toSet()
                    DustState.paths = DustState.paths - arcSrcs.toSet()
                    refreshTick += 1
                }
            } else {
                withContext(Dispatchers.Main) {
                    DustState.paths = DustState.paths - arcSrcs.toSet()
                }
                if (showDrawer) {
                    termDrawerTitle = archiveLogTitle
                    termDrawer = archiveLogHeader + (msg.ifBlank { "操作失败" }) + "\n"
                    termDrawerConfirm = { termDrawerConfirm = null }
                }
                showIosToast(msg.ifBlank { "操作失败" })
                refreshTick += 1
            }
            leftMultiSel = emptySet()
            rightMultiSel = emptySet()
            selectedFile = null
            longPressPath = null
        }
        return@fileOp
    }
    // 往虚拟压缩包复制/移动：直接写进 zip，而不是当成一个普通目录
    if ((op == "copy" || op == "move") && ZipView.isZipPath(arg)) {
        val srcs = if (multi.isNotEmpty()) multi.toList() else listOfNotNull(longPressPath ?: selectedFile)
        if (srcs.isEmpty()) return@fileOp
        val (zipP, innerP) = ZipView.parse(arg)
        val cleanInner = innerP.trim('/')
        val targetVps = srcs.map { s ->
            val n = s.substringAfterLast('/').trimEnd('/')
            ZipView.makePath(zipP, if (cleanInner.isEmpty()) n else "$cleanInner/$n")
        }
        val showDrawer = srcs.size > 1
        val archiveAddHeader = "添加到压缩包：" + zipP + "\n"
        uiScope.launch {
            if (op == "move" || op == "copy") {
                withContext(Dispatchers.Main) { DustState.paths = DustState.paths + srcs.toSet() }
            }
            val staged = withContext(Dispatchers.IO) { stageArchiveSources(srcs, appCtx.cacheDir) }
            val result = if (staged == null) {
                "添加失败：无法读取源文件（权限不足）"
            } else {
                withContext(Dispatchers.IO) { addSourcesToArchive(zipP, innerP, staged.sources, appCtx.cacheDir) }
            }
            runCatching { staged?.tempDir?.deleteRecursively() }
            if (result.startsWith("已添加")) {
                val listingAfter = withContext(Dispatchers.IO) { readArchiveListing(zipP) }
                ZipView.entries = listingAfter.entries
                ZipView.sizes = listingAfter.sizes
                ZipView.tick += 1
                var archiveBackups: List<String> = emptyList()
                if (op == "move") {
                    withContext(Dispatchers.IO) {
                        val backupRoot = java.io.File(xyTrashRoot, "archmove_" + System.nanoTime())
                        runCatching { backupRoot.mkdirs() }
                        val bps = ArrayList<String>()
                        for ((idx, src) in srcs.withIndex()) {
                            val nm = src.substringAfterLast('/').trimEnd('/')
                            val bp = java.io.File(backupRoot, idx.toString() + "_" + nm)
                            val out = runCatching {
                                suNow("mkdir -p " + shq(backupRoot.absolutePath) +
                                    " && if [ -e " + shq(src) + " ]; then rm -rf " + shq(bp.absolutePath) +
                                    " ; mv -f " + shq(src) + " " + shq(bp.absolutePath) +
                                    " 2>/dev/null || { cp -a " + shq(src) + " " + shq(bp.absolutePath) +
                                    " && rm -rf " + shq(src) + " ; }; fi; test -e " + shq(bp.absolutePath) +
                                    " && echo __XY_BACKUP_OK__", 120000L)
                            }.getOrDefault("")
                            if (out.contains("__XY_BACKUP_OK__")) bps.add(bp.absolutePath)
                        }
                        archiveBackups = bps
                    }
                }
                if (op == "move" && archiveBackups.size == srcs.size) {
                    pendingUndo = UndoOp("archiveMove", srcs, targetVps, archiveBackups)
                }
                val condenseSet = targetVps.toSet() + (if (op == "copy") srcs.toSet() else emptySet())
                withContext(Dispatchers.Main) {
                    DustState.condense = DustState.condense + condenseSet
                }
                if (targetVps.isNotEmpty()) {
                    FileLocate.side = when {
                        arg.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                        arg.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                        else -> if (longPressFromRight) "L" else "R"
                    }
                    FileLocate.path = targetVps.first()
                    FileLocate.paths = targetVps
                    FileLocate.tick += 1
                }
                refreshTick += 1
                showIosToast(if (showDrawer) "已添加到压缩包" else result)
                kotlinx.coroutines.delay(2600)
                withContext(Dispatchers.Main) {
                    DustState.condense = DustState.condense - condenseSet
                    DustState.paths = DustState.paths - srcs.toSet()
                }
            } else {
                withContext(Dispatchers.Main) { DustState.paths = DustState.paths - srcs.toSet() }
                if (showDrawer) {
                    termDrawerTitle = "添加到压缩包"
                    termDrawer = archiveAddHeader + result + "\n"
                    termDrawerConfirm = { termDrawerConfirm = null }
                }
                showIosToast(if (showDrawer) "添加失败" else result)
            }
            leftMultiSel = emptySet()
            rightMultiSel = emptySet()
            selectedFile = null
            longPressPath = null
            refreshTick += 1
        }
        return@fileOp
    }
    // >= 1 都走批量（多选模式只选 1 个时，selectedFile 是 null，走 else 分支会什么都不做）
    if (multi.isNotEmpty()) {
        val paths = multi.toList()
        // 多选确认后立即清掉选中显示，避免又冒出一行选中
        selectedFile = null
        longPressPath = null
        leftMultiSel = emptySet()
        rightMultiSel = emptySet()
        fileOpRunning = true
        fileOpProgress = 0f
        uiScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                    val list = paths.joinToString(" ") { q(it) }
                    val cmd = when (op) {
                        "delete" -> if (arg.isNotEmpty() || arg.isEmpty())
                            "for f in " + list + "; do n=\$(basename \"\$f\"); rm -rf \"\$f\" 2>/dev/null && echo \"删除 \$n .OK\" || echo \"删除 \$n .NO\"; done"
                        else ""
                        // 多选解压：每个包解压到对面目录下自己的子目录（避免同名冲突）
                        "unzip" -> if (arg.isNotEmpty()) {
                            val base = arg.trimEnd('/')
                            "for f in " + list + "; do " +
                                "n=\$(basename \"\$f\"); n=\${n%.tar.gz}; n=\${n%.tgz}; n=\${n%.tar.xz}; n=\${n%.txz}; n=\${n%.tar.bz2}; n=\${n%.tbz2}; n=\${n%.tbz}; n=\${n%.tar.zst}; n=\${n%.zip}; n=\${n%.7z}; n=\${n%.rar}; n=\${n%.tar}; " +
                                "fl=\$(printf '%s' \"\$f\" | tr 'A-Z' 'a-z'); " +
                                "dst=" + q(base) + "/\"\$n\"; " +
                                "echo \"-- 解压 \$n --\"; " +
                                "mkdir -p \"\$dst\" 2>/dev/null; " +
                                "case \"\$fl\" in " +
                                "*.tar.gz|*.tgz) out=\$(tar -xzf \"\$f\" -C \"\$dst\" 2>&1); rc=\$?;; " +
                                "*.tar.xz|*.txz) out=\$(tar -xJf \"\$f\" -C \"\$dst\" 2>&1); rc=\$?;; " +
                                "*.tar.bz2|*.tbz2|*.tbz) out=\$(tar -xjf \"\$f\" -C \"\$dst\" 2>&1); rc=\$?;; " +
                                "*.tar.zst) out=\$(tar --zstd -xf \"\$f\" -C \"\$dst\" 2>&1); rc=\$?;; " +
                                "*.tar) out=\$(tar -xf \"\$f\" -C \"\$dst\" 2>&1); rc=\$?;; " +
                                "*.7z) out=\$(7z x -y -o\"\$dst\" \"\$f\" 2>&1); rc=\$?;; " +
                                "*.rar) out=\$(unrar x -o+ \"\$f\" \"\$dst/\" 2>&1); rc=\$?;; " +
                                "*) out=\$(unzip -o \"\$f\" -d \"\$dst\" 2>&1); rc=\$?;; esac; " +
                                "printf '%s\\n' \"\$out\" | sed 's/^/  /'; " +
                                "if [ \$rc -eq 0 ]; then echo \"解压 \$n .OK\"; else echo \"解压 \$n .NO\"; fi; done"
                        } else ""
                        "copy" -> if (arg.isNotEmpty())
                            "for f in " + list + "; do n=\$(basename \"\$f\"); cp -rf \"\$f\" " + q(arg.trimEnd('/') + "/") +
                                " 2>/dev/null && echo \"复制 \$n .OK\" || echo \"复制 \$n .NO\"; done"
                        else ""
                        "move" -> if (arg.isNotEmpty()) {
                            val dstQ = q(arg.trimEnd('/') + "/")
                            "for f in " + list + "; do n=\$(basename \"\$f\"); " +
                                "LST=\"\"; [ -d \"\$f\" ] && LST=\$(find \"\$f\" -type f 2>/dev/null); " +
                                "if mv -f \"\$f\" " + dstQ + " 2>/dev/null; then " +
                                "echo \"移动 \$n .OK\"; " +
                                "if [ -n \"\$LST\" ]; then " +
                                "for p in \$LST; do r=\${p#\"\$f\"/}; " +
                                "if [ -e " + dstQ + "\"\$n/\$r\" ]; then echo \"  移动 \$r .OK\"; else echo \"  移动 \$r .NO\"; fi; done; " +
                                "fi; " +
                                "else echo \"移动 \$n .NO\"; fi; done"
                        } else ""
                        else -> ""
                    }
                    if (cmd.isNotEmpty()) {
                        if (op == "delete") {
                            // 备份走 App 自己的 IO：app 进程能读 /sdcard、能写私有 cache，
                            // 而 su --mount-master 的命名空间里看不到 App 私有目录（之前备份一直失败）
                            // App 私有目录 root 写不进去（SELinux），App 自己写 /sdcard 又没权限；
                            // 所以回收站放 /sdcard，全程用 su 读写
                            val trash = java.io.File(xyTrashRoot)
                            val prepLog = StringBuilder()
                            // 用 su 备份：App 自己读 /sdcard 需要「所有文件访问」权限，没授权就静默失败；
                            // su 既能读 /sdcard，也能写 App 私有目录（不带 --mount-master，命名空间一致）
                            runCatching {
                                fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                                // 先建回收站目录（之前漏了，cp 直接失败 → 撤回永远无备份）
                                val sb = StringBuilder("mkdir -p ").append(q(trash.absolutePath)).append("; rm -rf ")
                                    .append(q(trash.absolutePath)).append("; mkdir -p ").append(q(trash.absolutePath)).append("; i=0; ")
                                paths.forEach { sp ->
                                    sb.append("i=\$((i+1)); n=\$(basename ").append(q(sp)).append("); ")
                                        .append("if [ -f ").append(q(sp)).append(" ] && [ \"\$(stat -c %s ").append(q(sp))
                                        .append(" 2>/dev/null || echo 0)\" -gt 2147483647 ]; then echo \"跳过备份 \$n（超过2G）\"; else ")
                                        .append("cp -a ").append(q(sp)).append(" ").append(q(trash.absolutePath + "/"))
                                        .append("\"\$i\"_\"\$n\" 2>/dev/null && echo \"备份 \$n .OK\" || echo \"备份 \$n .NO\"; fi; ")
                                }
                                val pr = ProcessBuilder(suBin(), "-c", sb.toString())
                                    .redirectErrorStream(true).start()
                                prepLog.append(pr.inputStream.bufferedReader().readText().replace("\n", " | "))
                                pr.waitFor()
                                android.util.Log.e("FPSD", "backup cmd=" + sb + " -> " + prepLog)
                            }
                            runCatching {
                                java.io.File("/sdcard/撤回日志.txt").appendText(
                                    java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                                    " 备份(" + paths.size + "项): " + prepLog + "\n")
                            }
                        }
                        // 删除不弹抽屉（撤回靠胶囊图标）；其他操作才显示日志
                        val opName = when (op) {
                            "delete" -> "删除"; "move" -> "移动"; "copy" -> "复制"; "unzip" -> "解压"; else -> op
                        }
                        // 不自动弹抽屉；进度用灵动岛显示，失败先弹错误确认，点“展开”才看日志
                        val multiLogTitle = opName + " " + paths.size + " 项"
                        val multiLogHeader = opName + " " + paths.size + " 项 → " + arg + "\n"
                        // 复制/移动/解压：一开始就播源行消散（不用等操作完成，否则太慢）
                        if (op == "move" || op == "copy" || op == "unzip") {
                            withContext(Dispatchers.Main) { DustState.paths = DustState.paths + paths.toSet() }
                        }
                        // 不用 --mount-master：它每次都要进 mount master 命名空间，启动慢 300~500ms，
                        // 删文件根本不需要（这就是多选删除"延迟高"的原因）
                        val proc = ProcessBuilder(suBin(), "-c", cmd)
                            .redirectErrorStream(true).start()
                        // 逐行读：每个条目立即出现 .OK / .NO
                        val sbAll = StringBuilder()
                        proc.inputStream.bufferedReader().useLines { lines ->
                            lines.forEach { ln ->
                                if (ln.isNotBlank()) {
                                    sbAll.append(ln).append("\n")
                                }
                            }
                        }
                        proc.waitFor()
                        if (op != "delete") {
                            // 统计失败数（输出里的 .NO 行数）
                            val failN = sbAll.lines().count { it.contains(".NO") }
                            kotlinx.coroutines.delay(400)
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                val opLabel = when (op) { "move" -> "移动"; "copy" -> "复制"; "unzip" -> "解压"; else -> op }
                                if (failN == 0) {
                                    // 全部成功 → 「已完成」（单按钮）
                                    pickConfirmOk = "好"
                                    pickConfirmAccentWord = "已完成"
                                    pickConfirmAccentColor = 0xFF007AFF
                                    pickConfirmSingle = true
                                    pickConfirm = (opLabel + " 已完成") to { pickConfirmSingle = false }
                                } else {
                                    // 有失败 → 先弹「错误」，取消 / 展开；展开后才打开日志抽屉
                                    val failNames = sbAll.lines()
                                        .filter { it.contains(".NO") }
                                        .map { it.substringBefore(" .NO").trim() }
                                        .filter { it.isNotEmpty() }
                                        .distinct()
                                    val failBody = when {
                                        failNames.isEmpty() -> "操作失败"
                                        failNames.size <= 3 -> "失败：" + failNames.joinToString("、")
                                        else -> "失败：" + failNames.take(3).joinToString("、") + " 等 " + failNames.size + " 项"
                                    }
                                    pickConfirmOk = "展开"
                                    pickConfirmAccentWord = null
                                    pickConfirmSingle = false
                                    pickConfirm = ("错误\u0001" + failBody) to {
                                        termDrawerTitle = multiLogTitle
                                        termDrawer = multiLogHeader + sbAll.toString()
                                        termDrawerMinimized = false
                                    }
                                }
                            }
                        }
                        when (op) {
                            "delete" -> pendingUndo = UndoOp("delete", paths)
                            "move" -> pendingUndo = UndoOp("move", paths, listOf(arg))
                            "copy" -> pendingUndo = UndoOp("copy", paths, listOf(arg))
                            "unzip" -> {
                                // 解压撤回 = 删除刚解出来的子目录
                                pendingUndo = UndoOp("unzip", paths.map {
                                    arg.trimEnd('/') + "/" + archiveExtractDirName(it.substringAfterLast('/'))
                                })
                            }
                            else -> pendingUndo = null
                        }
                    }
                } catch (t: Throwable) {}
            }
            // 删除：先播「灰飞消散」，让行留在原地飞散完（0.9 秒）再刷新列表
            if (op == "delete") {
                withContext(Dispatchers.Main) {
                    DustState.paths = DustState.paths + paths.toSet()
                }
                android.util.Log.e("FPSD", "dust mark " + paths.size + " -> " + DustState.paths.size)
                // 同时写进 App 自己的操作日志（操作日志.txt），不用 logcat 也能看到
                runCatching { writeOpLog(appCtx, "dust: 标记消散 " + paths.size + " 项（共 " + DustState.paths.size + "）") }
                kotlinx.coroutines.delay(900)
            }
            // 移动 / 复制 / 解压：源行已在操作开始消散 → 刷新 → 目标（解压产物）凝聚；复制/解压的源自身也回到凝聚（重新出现）
            val animSrcs: Set<String> = if (op == "move" || op == "unzip" || op == "copy") paths.toSet() else emptySet()
            val animDsts: Set<String> = when (op) {
                "move" -> if (arg.isNotEmpty()) paths.map { arg.trimEnd('/') + "/" + it.substringAfterLast('/') }.toSet() else emptySet()
                "unzip" -> if (arg.isNotEmpty()) paths.map { arg.trimEnd('/') + "/" + archiveExtractDirName(it.substringAfterLast('/')) }.toSet() else emptySet()
                "copy" -> if (arg.isNotEmpty()) paths.map { arg.trimEnd('/') + "/" + it.substringAfterLast('/') }.toSet() else emptySet()
                else -> emptySet()
            }
            // 移动/复制/解压完成后高亮目标并滚动到它
            if ((op == "move" || op == "copy" || op == "unzip") && animDsts.isNotEmpty()) {
                FileLocate.side = when {
                    arg.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                    arg.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                    else -> if (longPressFromRight) "L" else "R"
                }
                FileLocate.path = animDsts.first()
                FileLocate.paths = animDsts.toList()
                FileLocate.tick += 1
            }
            var animCond: Set<String> = emptySet()
            if (animSrcs.isNotEmpty()) {
                animCond = animDsts + (if (op == "unzip" || op == "copy") animSrcs else emptySet())
                DustState.condense = DustState.condense + animCond
                if (op == "unzip" || op == "copy") DustState.paths = DustState.paths - animSrcs
            }
            leftMultiSel = emptySet()
            rightMultiSel = emptySet()
            // 多选批量结束后：清掉单击选中/长按态，否则会残留一行看着像"自动选中一个"
            selectedFile = null
            longPressPath = null
            fileOpProgress = 1f
            fileOpRunning = false
            refreshTick += 1
            if (op == "delete") {
                // 等列表刷新把行移除后再清「消散」标记；提前清会让行淡回 1，闪一下
                kotlinx.coroutines.delay(500)
                withContext(Dispatchers.Main) { DustState.paths = DustState.paths - paths.toSet() }
            }
            if (animSrcs.isNotEmpty()) {
                kotlinx.coroutines.delay(2600)
                DustState.condense = DustState.condense - animCond
                DustState.paths = DustState.paths - animSrcs
            }
        }
    } else run {
    val srcPath = longPressPath ?: selectedFile
    if (srcPath != null) {
        if (op == "delete" || op == "move" || op == "copy" || op == "unzip") {
            fileOpRunning = true
            fileOpProgress = 0f
        }
        if (op == "delete" || op == "move" || op == "copy" || op == "unzip") {
            // 操作期间清掉选中/长按态，避免文件行又显示一次，也露出灵动岛加载动画
            selectedFile = null
            longPressPath = null
        }
        uiScope.launch {
            // 复制/移动/解压：一开始就播源行消散（不用等操作完成）
            if (op == "move" || op == "copy" || op == "unzip") {
                withContext(Dispatchers.Main) { DustState.paths = DustState.paths + setOf(srcPath) }
            }
            // 移动 / 解压动画：源行消散，目标行凝聚
            var movedDstPath = ""
            val unzipNewPaths = ArrayList<String>()
            withContext(Dispatchers.IO) {
                try {
                    fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                    val dir = srcPath.substringBeforeLast('/', "/")
                    val name = srcPath.substringAfterLast('/')
                    val unzipDstDir = if (arg.isBlank()) dir else arg
                    // 解压前记录目标目录已有项
                    val unzipBefore: Set<String> = if (op == "unzip") {
                        runCatching {
                            val prb = ProcessBuilder(suBin(), "-c", "ls -1 " + q(unzipDstDir) + " 2>/dev/null").redirectErrorStream(true).start()
                            val ob = prb.inputStream.bufferedReader().readText(); prb.waitFor()
                            ob.lines().filter { it.isNotBlank() }.toSet()
                        }.getOrDefault(emptySet())
                    } else emptySet()
                    val cmd = when (op) {
                        "move" -> "c=1; [ -d " + q(srcPath) + " ] && c=\$(find " + q(srcPath) + " -mindepth 1 | wc -l); " +
                            "if mv -f " + q(srcPath) + " " + q(arg.trimEnd('/') + "/") +
                            " 2>/dev/null; then echo \"移动 " + name.replace("\\", "\\\\").replace("\"", "\\\"") + "（\$c 项）.OK\"; else echo \"移动 " +
                            name.replace("\\", "\\\\").replace("\"", "\\\"") + " .NO\"; fi"
                        "copy" -> "c=1; [ -d " + q(srcPath) + " ] && c=\$(find " + q(srcPath) + " -mindepth 1 | wc -l); " +
                            "if cp -rf " + q(srcPath) + " " + q(arg.trimEnd('/') + "/") +
                            " 2>/dev/null; then echo \"复制 " + name.replace("\\", "\\\\").replace("\"", "\\\"") + "（\$c 项）.OK\"; else echo \"复制 " +
                            name.replace("\\", "\\\\").replace("\"", "\\\"") + " .NO\"; fi"
                        "zip" -> "cd " + q(dir) + " && tar -czf " + q(name + ".tar.gz") + " " + q(name)
                        "unzip" -> {
                            val lp2 = srcPath.lowercase()
                            val dst = if (arg.isBlank()) srcPath.substringBeforeLast('/', "/") else arg
                            when {
                                lp2.endsWith(".tar.gz") || lp2.endsWith(".tgz") -> "tar -xzf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".tar.xz") || lp2.endsWith(".txz") -> "tar -xJf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".tar.bz2") || lp2.endsWith(".tbz2") || lp2.endsWith(".tbz") -> "tar -xjf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".tar.zst") -> "tar --zstd -xf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".tar") -> "tar -xf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".7z") -> "7z x -y -o" + q(dst) + " " + q(srcPath)
                                lp2.endsWith(".rar") -> "unrar x -o+ " + q(srcPath) + " " + q(dst)
                                else -> "unzip -o " + q(srcPath) + " -d " + q(dst)
                            }
                        }
                        "rename" -> "mv -f " + q(srcPath) + " " + q(dir + "/" + arg)
                        // 备份 + 删除合并到同一条 su -c 里（原来分两次启动 su，延迟 400ms+）
                        "delete" -> "rm -rf " + q(xyTrashRoot) + " ; mkdir -p " + q(xyTrashRoot) + " ; " +
                            "n=\$(basename " + q(srcPath) + "); " +
                            "if [ -f " + q(srcPath) + " ] && [ \"\$(stat -c %s " + q(srcPath) + " 2>/dev/null || echo 0)\" -gt 2147483647 ]; then " +
                            "echo \"跳过备份 \$n（超过2G）\"; " +
                            "else cp -a " + q(srcPath) + " " + q(xyTrashRoot + "/") + "\"1_\$n\" 2>/dev/null; fi ; rm -rf " + q(srcPath)
                        "install" -> "cp -f " + q(srcPath) + " /data/local/tmp/xy_install.apk && chmod 644 /data/local/tmp/xy_install.apk && pm install -r -d -g --user 0 /data/local/tmp/xy_install.apk 2>&1 | tail -n 5 ; rm -f /data/local/tmp/xy_install.apk"
                        "edit" -> "chmod 644 " + q(srcPath)
                        else -> ""
                    }
                    var ok = true
                    val opLog = StringBuilder()
                    if (cmd.isNotEmpty()) {
                        if (op == "delete") {
                            // 备份已在 delete 命令里合并完成，这里不再单独启动 su
                        }
                        // 移动/复制：iOS 弹窗进度（真进度：先统计源条目数，执行中轮询目标条目数）
                        val isMoveLike = op == "move" || op == "copy"
                        // 解压也要逐行显示（unzip 会输出每个 inflating:）
                        val isVerbose = isMoveLike || op == "unzip"
                        var showDrawer = false
                        val dstPath = if (isMoveLike) (arg.trimEnd('/') + "/" + name) else ""
                        var pollJob: kotlinx.coroutines.Job? = null
                        if (isMoveLike) {
                            // 源条目总数（单文件=1）
                            val total = withContext(Dispatchers.IO) {
                                runCatching {
                                    val r = ProcessBuilder(suBin(), "--mount-master", "-c",
                                        "if [ -d " + q(srcPath) + " ]; then find " + q(srcPath) + " -mindepth 1 | wc -l; else echo 1; fi")
                                        .redirectErrorStream(true).start()
                                    val o = r.inputStream.bufferedReader().readText().trim(); r.waitFor()
                                    o.toIntOrNull() ?: 1
                                }.getOrDefault(1)
                            }
                            // 只有移动的是文件夹（里面有内容）才弹抽屉；单个文件不弹
                            val srcIsDir = withContext(Dispatchers.IO) {
                                runCatching {
                                    val r = ProcessBuilder(suBin(), "--mount-master", "-c",
                                        "[ -d " + q(srcPath) + " ] && echo D || echo F")
                                        .redirectErrorStream(true).start()
                                    val o = r.inputStream.bufferedReader().readText().trim(); r.waitFor()
                                    o == "D"
                                }.getOrDefault(false)
                            }
                            showDrawer = true
                            if (showDrawer) {
                                opLog.append((if (op == "move") "移动：" else "复制：") + srcPath + "\n" +
                                    "目标：" + arg + "\n" +
                                    "共 " + total + " 项\n")
                            }
                        }
                        if (op == "unzip") {
                            // zip 里只有 1 个条目（单文件）不弹抽屉；多个/文件夹继续弹
                            val entryCount = withContext(Dispatchers.IO) {
                                runCatching {
                                    val r = ProcessBuilder(suBin(), "--mount-master", "-c",
                                        "unzip -Z1 " + q(srcPath) + " 2>/dev/null | wc -l")
                                        .redirectErrorStream(true).start()
                                    val o = r.inputStream.bufferedReader().readText().trim(); r.waitFor()
                                    o.toIntOrNull() ?: -1
                                }.getOrDefault(-1)
                            }
                            showDrawer = true
                            if (showDrawer) {
                                opLog.append("解压：" + srcPath + " → " + arg + "\n")
                            }
                        }
                        // delete 不能带 --mount-master：那个命名空间里看不到 App 私有目录（files/回收站），
                        // 备份的 cp 会静默失败 → 单选删除撤回时「无备份」
                        val pb = if (op == "delete") ProcessBuilder(suBin(), "-c", cmd)
                        else ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                        val proc = pb.redirectErrorStream(true).start()
                        val txt: String
                        if (isVerbose) {
                            // 逐行读：每个条目立即出现在抽屉里
                            val sbTxt = StringBuilder()
                            proc.inputStream.bufferedReader().useLines { lines ->
                                lines.forEach { ln ->
                                    if (ln.isNotBlank()) {
                                        sbTxt.append(ln).append("\n")
                                    }
                                }
                            }
                            proc.waitFor()
                            txt = sbTxt.toString()
                        } else {
                            txt = proc.inputStream.bufferedReader().readText()
                            proc.waitFor()
                        }
                        ok = true
                        if (op == "install") ok = txt.contains("Success")
                        if (op == "unzip") ok = proc.exitValue() == 0
                        if (op == "unzip" && !ok && showDrawer) {
                            val failLog = opLog.toString() + txt
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                termDrawerTitle = name
                                termDrawer = failLog
                                termDrawerConfirm = { termDrawerConfirm = null }
                            }
                        }
                        if (op == "delete") {
                            val stillThere = withContext(Dispatchers.IO) {
                                runCatching { suNow("test -e " + q(srcPath) + " && echo __XY_EXISTS__", 12000L).contains("__XY_EXISTS__") }.getOrDefault(false)
                            }
                            if (stillThere) {
                                ok = false
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    termDrawerTitle = name
                                    termDrawer = "删除：" + srcPath + "\n删除失败 .NO\n已完成 .NO\n"
                                    termDrawerConfirm = { termDrawerConfirm = null }
                                }
                            }
                        }
                        if (isMoveLike) {
                            // 校验目标是否存在（大目录用 find 统计条目数）
                            val verifyCmd = "if [ -e " + q(dstPath) + " ]; then " +
                                "echo \"到达 \$( [ -d " + q(dstPath) + " ] && find " + q(dstPath) + " -mindepth 1 | wc -l || echo 1 ) 项\"; " +
                                "else echo MISSING; fi"
                            val vr = ProcessBuilder(suBin(), "--mount-master", "-c", verifyCmd)
                                .redirectErrorStream(true).start()
                            val vOut = vr.inputStream.bufferedReader().readText().trim()
                            vr.waitFor()
                            val arrived = !vOut.contains("MISSING")
                            pollJob?.cancel()
                            if (!arrived) ok = false
                            if (!arrived && showDrawer) {
                                val failLog = opLog.toString() + txt + "目标不存在 .NO\n已完成 .NO\n"
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    termDrawerTitle = name
                                    termDrawer = failLog
                                    termDrawerConfirm = { termDrawerConfirm = null }
                                }
                            }
                        }
                        when (op) {
                            "delete" -> pendingUndo = UndoOp("delete", listOf(srcPath))
                            "move" -> pendingUndo = UndoOp("move", listOf(srcPath), listOf(arg))
                            "copy" -> pendingUndo = UndoOp("copy", listOf(srcPath), listOf(arg))
                            "rename" -> pendingUndo = UndoOp("rename", listOf(srcPath), listOf(dir + "/" + arg))
                            "unzip" -> pendingUndo = UndoOp("unzip", unzipNewPaths.toList())
                            else -> pendingUndo = null
                        }
                        // 单文件/文件夹删除也要灰飞消散（之前只有多选批量那条分支有）
                        if (op == "delete") {
                            withContext(Dispatchers.Main) {
                                DustState.paths = DustState.paths + setOf(srcPath)
                            }
                            android.util.Log.e("FPSD", "dust mark single " + srcPath)
                            runCatching { writeOpLog(appCtx, "dust: 标记消散 1 项（单删）") }
                            kotlinx.coroutines.delay(900)
                        }
                    }
                    if (op == "share") {
                        // verbatim from the ZySU source: private cache dir works with FileProvider
                        val shareDir = java.io.File(appCtx.cacheDir, "share")
                        shareDir.mkdirs()
                        val dest = java.io.File(shareDir, java.io.File(srcPath).name)
                        try {
                            dest.delete()
                        } catch (t: Throwable) {
                        }
                        runCatching {
                            ProcessBuilder(
                                suBin(), "--mount-master", "-c",
                                "cp " + q(srcPath) + " " + q(dest.absolutePath) +
                                    " ; chmod 644 " + q(dest.absolutePath)
                            ).redirectErrorStream(true).start().waitFor()
                        }
                        var note: String? = null
                        if (!dest.exists()) {
                            note = "提取失败"
                        } else {
                            val candidates = listOf(appCtx.packageName + ".fileprovider")
                            var launched = false
                            for (authority in candidates) {
                                if (launched) break
                                try {
                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                        appCtx, authority, dest
                                    )
                                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "application/octet-stream"
                                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                        putExtra(android.content.Intent.EXTRA_TITLE, java.io.File(srcPath).name)
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        val chooser = android.content.Intent.createChooser(send, "分享")
                                        chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        appCtx.startActivity(chooser)
                                    }
                                    launched = true
                                } catch (t: Throwable) {
                                    note = t.message
                                }
                            }
                        }
                        if (note != null) {
                            withContext(kotlinx.coroutines.Dispatchers.Main) {
                                runMessage = "分享失败：" + note
                            }
                        }
                    }
                    if (op == "unzip") {
                        runCatching {
                            val pra = ProcessBuilder(suBin(), "-c", "ls -1 " + q(unzipDstDir) + " 2>/dev/null").redirectErrorStream(true).start()
                            val oa = pra.inputStream.bufferedReader().readText(); pra.waitFor()
                            oa.lines().filter { it.isNotBlank() && it !in unzipBefore }.forEach {
                                unzipNewPaths.add(unzipDstDir.trimEnd('/') + "/" + it)
                            }
                        }
                    }
                    if (op == "move") {
                        movedDstPath = arg.trimEnd('/') + "/" + name
                    }
                    if (op == "edit") {
                        val content = try {
                            java.io.File(srcPath).readText()
                        } catch (t1: Throwable) {
                            try {
                                Shell.cmd("cat " + q(srcPath)).exec().out.joinToString("\n")
                            } catch (t: Throwable) {
                                ""
                            }
                        }
                        withContext(Dispatchers.Main) {
                            editPath = srcPath
                            editText = content
                        }
                    }
                } catch (t: Throwable) {
                }
            }
            try {
                Shell.getShell().close()
            } catch (t: Throwable) {
            }
            // 移动/复制完成后：只高亮目标文件，不选中（否则会展开灵动岛）
            // 移动 / 复制 / 解压：源行已在操作开始消散 → 刷新 → 目标行凝聚；复制/解压的源自身也回到凝聚（重新出现）
            val animSrc: String? = if (op == "move" || op == "unzip" || op == "copy") srcPath else null
            val animDsts: Set<String> = when (op) {
                "move" -> if (movedDstPath.isNotEmpty()) setOf(movedDstPath) else emptySet()
                "unzip" -> unzipNewPaths.toSet()
                "copy" -> if (arg.isNotBlank()) setOf(arg.trimEnd('/') + "/" + srcPath.substringAfterLast('/')) else emptySet()
                else -> emptySet()
            }
            // 移动/复制/解压完成后，在目标栏高亮并自动滚动到第一个产物
            if ((op == "move" || op == "copy" || op == "unzip") && animDsts.isNotEmpty()) {
                FileLocate.side = when {
                    arg.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                    arg.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                    else -> if (longPressFromRight) "L" else "R"
                }
                FileLocate.path = animDsts.first()
                FileLocate.paths = animDsts.toList()
                FileLocate.tick += 1
            }
            var animCond: Set<String> = emptySet()
            if (animSrc != null) {
                animCond = animDsts + (if (op == "unzip" || op == "copy") setOf(animSrc) else emptySet())
                DustState.condense = DustState.condense + animCond
                if (op == "unzip" || op == "copy") DustState.paths = DustState.paths - animSrc
            }
            refreshTick += 1
            longPressPath = null
            if (op == "delete") selectedFile = null   // 删除后清掉选中，否则快捷条还挂着
            if (animSrc != null) {
                kotlinx.coroutines.delay(2600)
                DustState.condense = DustState.condense - animCond
                DustState.paths = DustState.paths - animSrc
            }
            if (op == "delete") {
                // 等列表刷新把行移除后再清「消散」标记；提前清会让行淡回 1，闪一下
                kotlinx.coroutines.delay(500)
                DustState.paths = DustState.paths - setOf(srcPath)
            }
            if (op == "delete" || op == "move" || op == "copy" || op == "unzip") {
                fileOpProgress = 1f
                fileOpRunning = false
            }
            runOk = true
            runMessage = if (op == "share") null else ("已完成")

        }
    }
    }
}

    androidx.compose.material3.MaterialTheme(typography = AppTypography) {
    ProMaxIsland(
        onOpenDopamine = { showDopamine = true },
        onRefresh = { refreshTick += 1 },
        onNavigate = onNavigate,
        panelOpen = panel,
        selectedFile = selectedFile,
        onClearSelection = { selectedFile = null },
        onGoLeft = { pth ->
            // 从胶囊面板跳转左栏时，左栏就是当前活跃栏
            longPressFromRight = false
            // App 读不到 /data 等路径，isFile 恒为 false；用 su 判断是文件还是目录
            val pthQ = "'" + pth.replace("'", "'\\''") + "'"
            val isFile = runCatching {
                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "test -f " + pthQ + " && echo F || echo D"))
                val s = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor()
                s == "F"
            }.getOrDefault(false)
            if (isFile) {
                leftPath = pth.substringBeforeLast('/', "/")
                leftHighlight = pth
                refreshTick += 1
            } else {
                if (leftPath == pth) refreshTick += 1 else leftPath = pth
                leftHighlight = null
            }
        },
        onGoRight = { pth ->
            // 从胶囊面板跳转右栏时，右栏就是当前活跃栏
            longPressFromRight = true
            val pthQ = "'" + pth.replace("'", "'\\''") + "'"
            val isFile = runCatching {
                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "test -f " + pthQ + " && echo F || echo D"))
                val s = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor()
                s == "F"
            }.getOrDefault(false)
            if (isFile) {
                rightPath = pth.substringBeforeLast('/', "/")
                rightHighlight = pth
                refreshTick += 1
            } else {
                if (rightPath == pth) refreshTick += 1 else rightPath = pth
                rightHighlight = null
            }
        },
        onExtractPick = {
            // 打开抽屉选应用（后台加载列表）
            uiPickerTitle = "选择要提取的应用"
            uiPickerSelected = null
            uiPicker = emptyList()
            uiPickerLoading = true
            uiPickerIcons = null
            uiPickerMarks = emptyMap()   // 提取不显示「已签名」
            Thread {
                try {
                    val pm = appCtx.packageManager
                    // 与游戏清理同款：优先超级用户列表（KSU 授权列表）
                    val suList = try {
                        val repo = me.weishu.kernelsu.data.repository.SuperUserRepositoryImpl()
                        kotlinx.coroutines.runBlocking { repo.getAppList() }.getOrNull()?.first ?: emptyList()
                    } catch (t: Throwable) { emptyList() }
                    val pairs: List<Pair<String, String>> = if (suList.isNotEmpty()) {
                        suList.filter { ai ->
                            val aiInfo = ai.packageInfo.applicationInfo
                            val isSystem = aiInfo != null && (aiInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                            !isSystem && ai.packageName != "android"
                        }.sortedBy { it.label }.map { it.packageName to it.label }
                    } else {
                        pm.getInstalledApplications(0)
                            .filter {
                                val isSystem = (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                                val hasCode = (it.flags and android.content.pm.ApplicationInfo.FLAG_HAS_CODE) != 0
                                !isSystem && hasCode && it.packageName != "android"
                            }
                            .sortedBy { it.loadLabel(pm).toString() }
                            .map { it.packageName to it.loadLabel(pm).toString() }
                    }
                    val labels = pairs.map { it.second }
                    val icons = pairs.map { (pkg, _) ->
                        try {
                            val d = pm.getApplicationIcon(pkg)
                            val bmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
                            val cv = android.graphics.Canvas(bmp)
                            d.setBounds(0, 0, 64, 64)
                            d.draw(cv)
                            bmp.asImageBitmap()
                        } catch (t: Throwable) { null }
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        uiPicker = labels
                        uiPickerIcons = icons
                        uiPickerLoading = false
                    }
                    uiPickerAction = { label ->
                        val pkg = pairs.firstOrNull { it.second == label }?.first ?: ""
                        appMenuLabel = label
                        appMenuPkg = pkg
                        // 抽屉保持打开，操作菜单叠在上面
                    }
                } catch (t: Throwable) {
                    android.os.Handler(android.os.Looper.getMainLooper()).post { uiPickerLoading = false }
                }
            }.start()
        },
        suOpenTick = suOpenTick,
        onSuOpen = { loadSuperUserPicker(appCtx) },
        onShowTermDrawer = { txt ->
            termDrawer = txt
            termDrawerInput = txt.trim() == "终端"
        },
        onShowSuConfirm = { pkg, uid, label, signed ->
            // 每次进入都重置确认状态，保证这次一定会重新弹「签名 X？」
            // 阶段1：打开抽屉只展示信息 + 绿色提示；点右上「确定」后才真正执行
            val doExec: () -> Unit = {
                uiScope.launch {
                    val before = withContext(Dispatchers.IO) {
                        runCatching {
                            me.weishu.kernelsu.Natives.getAppProfile(pkg, uid)?.allowSu == true
                        }.getOrDefault(false)
                    }
                    val hasProfile = withContext(Dispatchers.IO) {
                        runCatching { me.weishu.kernelsu.Natives.getAppProfile(pkg, uid) != null }.getOrDefault(false)
                    }
                    val act0 = if (signed) "取消签名" else "签名"
                    termDrawer = (termDrawer ?: "") + "读取授权信息：" + (if (hasProfile) "已存在 " + pkg + " 的 profile" else "无 profile，将新建 " + pkg + " 的 profile") + "\n"
                    termDrawer = (termDrawer ?: "") + "当前授权：allowSu=" + before + "，目标：allowSu=" + (!signed) + "\n"
                    termDrawer = (termDrawer ?: "") + "构造 Profile(name=" + pkg + ", currentUid=" + uid + ", allowSu=" + (!signed) + ")\n"
                    termDrawer = (termDrawer ?: "") + "写入位置：/data/adb/ksu/profile 对应包名 " + pkg + "\n"
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            val cur = me.weishu.kernelsu.Natives.getAppProfile(pkg, uid)
                            val next = cur?.copy(allowSu = !signed)
                                ?: me.weishu.kernelsu.Natives.Profile(name = pkg, currentUid = uid, allowSu = !signed)
                            me.weishu.kernelsu.Natives.setAppProfile(next)
                        }.getOrDefault(false)
                    }
                    val act = if (signed) "取消签名" else "签名"
                    termDrawer = (termDrawer ?: "") + "写入 setAppProfile(Profile) " + (if (ok) " .OK" else " .NO") + "\n"
                    termDrawer = (termDrawer ?: "") + act + " " + label + (if (ok) " .OK" else " .NO") + "\n"
                    // 列表状态就地刷新（不用退出重进抽屉）：直接改全局标记表
                    if (ok) {
                        runCatching {
                            val cur = uiPickerMarks
                            uiPickerMarks = if (signed) cur - label else cur + (label to "已签名")
                        }
                    }
                    termDrawer = (termDrawer ?: "") + "已完成 " + (if (ok) ".OK" else ".NO") + "\n"
                    // 签名/取消签名完成 → 自动弹结果窗（不用再点抽屉「确定」）
                    val showResult: () -> Unit = {
                        runCatching {
                            hp(if (ok) androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm
                               else androidx.compose.ui.hapticfeedback.HapticFeedbackType.Reject)
                        }
                        if (ok) {
                            pickConfirmOk = "打开"
                            pickConfirmAccentWord = "完成"
                            pickConfirmAccentColor = 0xFF007AFF
                            pickConfirm = label + "\u0001已对应用进行修改权限" to {
                                // 用 root 打开（普通权限可能被冻结/后台限制挡住）
                                uiScope.launch { withContext(Dispatchers.IO) { openAppRooted(appCtx, pkg) } }
                            }
                        } else {
                            pickConfirmOk = "重试"
                            pickConfirmAccentWord = "失败"
                            pickConfirmAccentColor = 0xFFFF3B30
                            pickConfirm = label + " 失败" to {
                                pickConfirm = null
                            }
                        }
                    }
                    termDrawerConfirm = {
                        termDrawerConfirm = null
                        showResult()
                    }
                    // 自动弹出：日志写完 0.8s 后弹结果
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        runCatching { showResult() }
                    }, 800)
                }
            }
            uiScope.launch {
                val ver = runCatching { appCtx.packageManager.getPackageInfo(pkg, 0).versionName ?: "" }.getOrDefault("")
                termDrawerTitle = label
                termDrawerIcon = runCatching {
                    val d = appCtx.packageManager.getApplicationIcon(pkg)
                    val w0 = d.intrinsicWidth.coerceAtLeast(48)
                    val h0 = d.intrinsicHeight.coerceAtLeast(48)
                    val b = android.graphics.Bitmap.createBitmap(w0, h0, android.graphics.Bitmap.Config.ARGB_8888)
                    val cv = android.graphics.Canvas(b)
                    d.setBounds(0, 0, w0, h0); d.draw(cv)
                    b.asImageBitmap()
                }.getOrNull()
                termDrawer = label + "  v" + ver + "  " + pkg + "\n"
                // 点「确定」/ 双击电源键 → 先弹确认弹窗，确定后才开始
                val askStart: () -> Unit = {
                        pickConfirmOk = "确定"
                    pickConfirmAccentWord = null
                    pickConfirm = ((if (signed) "卸载签名" else "签名") + "\u0001" +
                        (if (signed) "将彻底去除此软件的完整权限" else "签名的软件将获得手机完整权限")) to {
                        doExec()
                    }
                }
                termDrawerConfirm = {
                    termDrawerConfirm = null
                    askStart()
                }
                // 进入即自动弹「签名 X ？」（不用点抽屉确定）
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    pickCancelClosesDrawer = true
                    runCatching { askStart() }
                }, 700)
            }
        },
        onExtractApp = { pkg, label ->
            termDrawerTitle = label
            termDrawerIcon = runCatching {
                val d = appCtx.packageManager.getApplicationIcon(pkg)
                val w = d.intrinsicWidth.coerceAtLeast(48); val h = d.intrinsicHeight.coerceAtLeast(48)
                val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                val cv = android.graphics.Canvas(b); d.setBounds(0, 0, w, h); d.draw(cv)
                b.asImageBitmap()
            }.getOrNull()
            val verB = runCatching { appCtx.packageManager.getPackageInfo(pkg, 0).versionName ?: "" }.getOrDefault("")
            termDrawer = "应用：" + label + (if (verB.isNotEmpty()) "  v" + verB else "") + "  " + pkg + "\n"
            uiScope.launch {
                withContext(Dispatchers.IO) {
                    try {
                        val safe = label.replace("/", "_").replace("\"", "_")
                        // 提取到单独目录：<app files>/提取（App 自己创建，权限没问题）
                        val outDir = java.io.File(appCtx.filesDir, "提取")
                        if (!outDir.exists()) outDir.mkdirs()
                        val dstFile = java.io.File(outDir, safe + ".apk")
                        val cmd = "P=\$(pm path " + pkg + " | head -1 | sed 's/package://'); " +
                            "[ -n \"\$P\" ] && cp -f \"\$P\" '" + dstFile.absolutePath.replace("'", "'\\''") + "' && " +
                            "chmod 644 '" + dstFile.absolutePath.replace("'", "'\\''") + "' ; " +
                            "ls -l '" + dstFile.absolutePath.replace("'", "'\\''") + "' 2>&1"
                        val pr = ProcessBuilder(suBin(), "--mount-master", "-c", cmd).redirectErrorStream(true).start()
                        val outTxt = pr.inputStream.bufferedReader().readText()
                        pr.waitFor()
                        runCatching {
                            java.io.File(appCtx.cacheDir, "xy_extract_log.txt").appendText(
                                "extract " + pkg + " -> " + dstFile.absolutePath + " out=" + outTxt.take(200) + "\n"
                            )
                        }
                    } catch (t: Throwable) {
                    }
                }
                // 提取成功 → 按活动区域定位高亮
                try {
                    val safe = label.replace("/", "_").replace("\"", "_")
                    FileLocate.side = if (longPressFromRight) "R" else "L"
                    FileLocate.path = "/data/user/0/com.tencent.THY/files/提取/" + safe + ".apk"
                    FileLocate.tick += 1
                } catch (t: Throwable) {}
                refreshTick += 1
                // 提取完成 → 自动弹「已完成」（单按钮「好」，点它只关弹窗）
                val extractOk2 = java.io.File(
                    appCtx.filesDir, "提取/" + label.replace("/", "_").replace("\"", "_") + ".apk"
                ).let { it.exists() && it.length() > 0 }
                termDrawer = (termDrawer ?: "") + (if (extractOk2) "提取完成 .OK\n已完成 .OK\n" else "提取失败 .NO\n已完成 .NO\n")
                pickConfirmOk = "好"
                pickConfirmAccentWord = "已完成"
                pickConfirmAccentColor = 0xFF007AFF
                pickConfirmSingle = true
                pickConfirm = "已完成" to {
                    pickConfirmSingle = false
                }
            }
        },
        onOpenStorage = { leftPath = "/storage/emulated/0" },
        onOpenData = { rightPath = "/data" },
        onExtract = {
            val from = selectedFile
            if (from != null) {
                uiScope.launch {
                    withContext(Dispatchers.IO) {
                        try {
                            Shell.cmd("cp -rf \"$from\" \"$leftPath/\" 2>/dev/null").exec()
                        } catch (t: Throwable) {
                        }
                    }
                    refreshTick += 1
                }
            }
        },
        onDelete = {
            val p = selectedFile
            if (p != null) uiScope.launch {
                withContext(Dispatchers.IO) { Shell.cmd("rm -rf \"$p\"").exec() }
                selectedFile = null
                refreshTick += 1
            }
        },
        runMessage = runMessage,
        runOk = runOk,
        running = running,
        terminalMode = showTerminal,
        onOpenTerminal = { termFull = true },
        onPreview = { previewPath = it },
        onOpen = {
            // 分岛点击：打开模式面板（FPS+/性能模式/执行此文件）
            uiScope.launch {
                panelP.snapTo(0f)
                panel = true
                panelP.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
        },
        termText = termText,
        termInput = termInput,
        onTermInput = { termInput = it },
        onTermRun = { termRun() },
        onAction = doActionFile,
        onTermClose = {
            // 岛内终端关闭：岛收起 + 摇摆（expanded 在这个作用域不可见，用 swayTick 驱动）
            showTerminal = false
            termDrawer = null
            termHideTick += 1
            swayTick += 1
        },
        onSearch = { showSearch = true },
        searchRunning = searchIslandActive,
        searchProgressProvider = { searchProgress },
        updateRunning = updateStarted,
        updateProgressProvider = { updateProgress / 100f },
        fileOpRunning = fileOpRunning,
        fileOpProgressProvider = { fileOpProgress },
        moduleInstalling = moduleInstalling,
        idResetRunning = idResetRunning,
        // 和搜索一致：抽屉打开时不显示岛加载，离开抽屉后才显示
        idResetDrawerClosed = (termDrawer == null || termDrawerMinimized),
        idResetProgressProvider = { idResetProgress },
        onOpenTermDrawer = { termDrawerMinimized = false },
        onClearModuleInstalling = { moduleInstalling = false },
        onClearSearchFinished = { searchReady = false },
        fromRight = longPressFromRight,
        onArchiveEnter = {
            // 定位（高亮）时没有选中态，回退用 leftHighlight 路径
            val p0 = longPressPath ?: selectedFile ?: leftHighlight
            // 校验：必须真实存在（用 root 判断，App 读不到 Android/data 下文件但 root 能）
            val p = if (p0 != null && runCatching {
                    suNow("test -f '" + p0.replace("'", "'\\''") + "' && echo ok 2>/dev/null").contains("ok")
                }.getOrDefault(false)) p0 else null
            if (p != null) {
                // 进入压缩包后清掉选中，避免收起岛后选择条又弹一次
                selectedFile = null
                longPressPath = null
                // 各种压缩包：MT 式虚拟浏览（只列条目，点文件才解压那一个）
                val lpArc = p.lowercase()
                val isTarLike = lpArc.endsWith(".tar") || lpArc.endsWith(".tar.gz") || lpArc.endsWith(".tgz") ||
                    lpArc.endsWith(".tar.xz") || lpArc.endsWith(".txz") || lpArc.endsWith(".tar.bz2") || lpArc.endsWith(".tbz2") || lpArc.endsWith(".tbz") || lpArc.endsWith(".tar.zst")
                val isZipView = lpArc.endsWith(".zip") || lpArc.endsWith(".jar") || lpArc.endsWith(".apks") ||
                    isTarLike || lpArc.endsWith(".7z") || lpArc.endsWith(".rar")
                if (isZipView) {
                    uiScope.launch {
                        val listing = withContext(Dispatchers.IO) { readArchiveListing(p) }
                        ZipView.sizes = listing.sizes
                        val list = listing.entries
                        if (list.isNotEmpty()) {
                            ZipView.zipPath = p
                            ZipView.inner = ""
                            ZipView.entries = list
                            ZipView.tick += 1
                            val vp = ZipView.makePath(p, "")
                            archiveReturnPath = if (longPressFromRight) rightPath else leftPath
                            dirScroll.remove(vp)
                            if (longPressFromRight) rightPath = vp else leftPath = vp
                        } else {
                            android.widget.Toast.makeText(appCtx, "无法读取压缩包目录（可能已加密或损坏）", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                uiScope.launch {
                    running = true
                    showTerminal = true
                    termText = ""
                    runMessage = null
                    withContext(Dispatchers.IO) {
                        try {
                            val q = "'" + p.replace("'", "'\''") + "'"
                            val lp2 = p.lowercase()
                            // 按格式选解压命令（tar.gz 必须 -xzf）
                            val extract = when {
                                lp2.endsWith(".tar.gz") || lp2.endsWith(".tgz") -> "tar -xzf " + q
                                lp2.endsWith(".tar.xz") || lp2.endsWith(".txz") -> "tar -xJf " + q
                                lp2.endsWith(".tar.bz2") || lp2.endsWith(".tbz2") || lp2.endsWith(".tbz") -> "tar -xjf " + q
                                lp2.endsWith(".tar.zst") -> "tar --zstd -xf " + q
                                lp2.endsWith(".tar") -> "tar -xf " + q
                                lp2.endsWith(".7z") -> "7z x -y -o" + xyArchRoot + " " + q
                                lp2.endsWith(".rar") -> "unrar x -o+ " + q + " " + xyArchRoot + "/"
                                else -> "unzip -o " + q + " -d " + xyArchRoot
                            }
                            suNow("rm -rf " + xyArchRoot + " && mkdir -p " + xyArchRoot + " && cd " + xyArchRoot + " && " + extract + " 2>&1", 60000L)
                        } catch (t: Throwable) {
                        }
                    }
                    running = false
                    showTerminal = false
                    // 解压后校验：目录非空才进入（否则提示失败）
                    val arch = java.io.File(xyArchRoot)
                    val hasContent = runCatching { arch.listFiles()?.isNotEmpty() == true }.getOrDefault(false)
                    if (hasContent) {
                        // 只刷新触发「进入」的那一侧，并从头显示（不恢复旧滚动位置）
                        archiveReturnPath = if (longPressFromRight) rightPath else leftPath
                        dirScroll.remove(xyArchRoot)
                        if (longPressFromRight) rightPath = xyArchRoot
                        else leftPath = xyArchRoot
                    } else {
                        runMessage = "解压失败或无内容"
                    }
                    refreshTick += 1
                }
                }
            }
        },
        longPressPath = longPressPath,
        longPressIsDir = longPressIsDir,
        longPressTick = longPressTick,
        forceSoPanelTick = forceSoPanelTick,
        shareFailTick = shareFailTick,
        onClearLongPress = { longPressPath = null },
        oppositePath = if (longPressFromRight) leftPath else rightPath,
        currentPath = if (longPressFromRight) rightPath else leftPath,
        leftPath = leftPath,
        rightPath = rightPath,
        onFileOp = fileOp,
        onArchiveMount = {
            pickConfirm = null
            termDrawerConfirm = null
            pickCancelClosesDrawer = false
            val p = selectedFile
            if (p != null) {
                // 挂载后清掉选中，避免岛收起后选择条又弹一次
                selectedFile = null
                longPressPath = null
                // 模块真实名称优先读 module.prop，读不到再用文件名
                val moduleName = runCatching {
                    repoReadModuleProp(java.io.File(p))?.first
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: p.substringAfterLast('/')
                // 先展示模块信息，点抽屉右上「确定」再安装
                termDrawerTitle = p.substringAfterLast('/')
                termDrawerIcon = null
                termDrawerIcon = runCatching {
                    val d = androidx.core.content.ContextCompat.getDrawable(appCtx, me.weishu.kernelsu.R.mipmap.ic_modules_foreground)
                    if (d != null) {
                        val w0 = d.intrinsicWidth.coerceAtLeast(48)
                        val h0 = d.intrinsicHeight.coerceAtLeast(48)
                        val bmp0 = android.graphics.Bitmap.createBitmap(w0, h0, android.graphics.Bitmap.Config.ARGB_8888)
                        val cv0 = android.graphics.Canvas(bmp0)
                        d.setBounds(0, 0, w0, h0)
                        d.draw(cv0)
                        bmp0.asImageBitmap()
                    } else null
                }.getOrNull()
                termDrawer = p.substringAfterLast('/') + "\n准备挂载此模块\n"
                val doMountModule: () -> Unit = {
                    termDrawerConfirm = null
                uiScope.launch {
                    running = true
                    moduleInstalling = true
                    termDrawerMinimized = false
                    runMessage = null
                    
                    // 和 KSU 管理器一致：读 id → 清理残留 → ksud 原版安装 → 验证
                    termDrawer = (termDrawer ?: "") + "读取模块信息：" + p.substringAfterLast('/') + "\n"
                    val q = "'" + p.replace("'", "'\''") + "'"
                    val cmd = "ZID=$(unzip -p " + q + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\r') ; " +
                        "[ -n \"\$ZID\" ] && { rm -rf \"/data/adb/modules/\$ZID\" \"/data/adb/modules_update/\$ZID\" ; } ; " +
                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; " +
                        "KSUD=" + shq(appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so") + " ; [ -x \"\$KSUD\" ] || KSUD=/data/adb/ksud ; " +
                        "\"\$KSUD\" module install " + q + " 2>&1 ; " +
                        "echo '--- verify:' ; " +
                        "if [ -f \"/data/adb/modules/\$ZID/module.prop\" ] || [ -f \"/data/adb/modules_update/\$ZID/module.prop\" ]; then " +
                        "echo \"[OK] \$ZID installed\" ; else echo \"[FAIL] \$ZID incomplete\" ; fi"
                    kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                    termDrawer = (termDrawer ?: "") + "清理旧版本残留并调用 ksud 执行安装\n"
                    try {
                        val bb = listOf(
                            "/data/adb/ksu/bin/busybox",
                            "/data/adb/magisk/busybox",
                            "/system/bin/busybox",
                            "/system/xbin/busybox",
                            "/data/adb/modules/busybox-ndk/system/bin/busybox"
                        ).firstOrNull { java.io.File(it).isFile }
                        // 用数组形式（不经过 shell 引号拼接，避免嵌套单引号破坏）
                        withContext(Dispatchers.IO) {
                            val pb = ProcessBuilder(suBin(), "--mount-master", "-c", cmd + " 2>&1")
                            pb.redirectErrorStream(true)
                            val proc = pb.start()
                            activeProc = proc
                            val allOut = StringBuilder()
                            proc.inputStream.bufferedReader().useLines { lines ->
                                lines.forEach { line ->
                                    allOut.append(line).append('\n')
                                    withContext(Dispatchers.Main) {
                                        termDrawer = ((termDrawer ?: "") + line + "\n")
                                    }
                                }
                            }
                            proc.waitFor()
                            // 严格：以 ksud 校验输出为准（[OK] 且没有 [FAIL]）
                            val installOk = allOut.contains("[OK]") && !allOut.contains("[FAIL]")
                            withContext(Dispatchers.Main) {
                                termDrawer = ((termDrawer ?: "") + "已结束\n")
                                termDrawer = ((termDrawer ?: "") + (if (installOk) "已完成 .OK\n" else "已完成 .NO\n"))
                                // 只有真的装上了才弹「重启完全生效」
                                if (installOk) {
                                val askRebootMod: () -> Unit = {
                                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                                    pickConfirmOk = "重启"
                                    pickConfirmAccentWord = null
                                    pickConfirmSingle = false
                                    pickConfirm = ("完成\u0001" + moduleName + " 已挂载完成，重启后生效") to {
                                        uiScope.launch {
                                            withContext(Dispatchers.IO) {
                                                rebootMaybeSoft(appCtx)
                                            }
                                        }
                                    }
                                }
                                termDrawerConfirm = {
                                    termDrawerConfirm = null
                                    askRebootMod()
                                }
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    runCatching { askRebootMod() }
                                }, 800)
                                }
                            }
                        }
                    } catch (t: Throwable) {
                        termDrawer = ((termDrawer ?: "") + "挂载失败: " + (t.message ?: "") + "\n已结束 .NO\n")
                    }
                    activeProc = null
                    running = false
                    moduleInstalling = false
                    try {
                        Shell.getShell().close()
                    } catch (t: Throwable) {
                    }
                }
            }
                // 模块安装：进入等待界面后自动弹确认
                val askMountModule: () -> Unit = {
                    pickConfirmOk = "安装"
                    pickConfirmAccentWord = null
                    pickConfirmSingle = false
                    pickConfirm = ("模块\u0001挂载 " + moduleName + "，此模块可对系统进行修改") to { doMountModule() }
                }
                termDrawerConfirm = {
                    termDrawerConfirm = null
                    askMountModule()
                }
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    pickCancelClosesDrawer = true
                    runCatching { askMountModule() }
                }, 700)
                }   // doMountModule + 自动确认 结束
        },
    )
    }

    // 加密压缩包：密码输入（与重命名同款 iOS 弹窗）
    if (zipPwdVisible) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            val zipPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                zipPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .then(
                        if (zipPop.value < 0.995f) Modifier.blur(((1f - zipPop.value) * 30f).coerceIn(0f, 4f).dp)
                        else Modifier
                    )
                    .graphicsLayer {
                        scaleX = zipPop.value
                        scaleY = zipPop.value
                        alpha = ((zipPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "压缩包密码",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                if (zipPwdName.isNotEmpty()) {
                    Text(
                        zipPwdName,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        fontSize = 11.sp,
                        color = Color(0x99000000),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = zipPwdText,
                        onValueChange = { zipPwdText = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .clickable { zipPwdVisible = false; zipPwdOnOk = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .clickable {
                                zipPwdVisible = false
                                val cb = zipPwdOnOk
                                zipPwdOnOk = null
                                cb?.invoke()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("解压", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                }
            }
        
            }
        }
    }

    // 重命名输入弹窗（与「重置应用」确认弹窗同款：尺寸/变暗/动画/分割线/按钮）
    val rnP = cmRenamePath
    if (rnP != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { cmRenamePath = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            val rnPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                rnPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .then(
                        if (rnPop.value < 0.995f) Modifier.blur(((1f - rnPop.value) * 30f).coerceIn(0f, 4f).dp)
                        else Modifier
                    )
                    .graphicsLayer {
                        scaleX = rnPop.value
                        scaleY = rnPop.value
                        alpha = ((rnPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    text = "重命名",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = cmRenameText,
                        onValueChange = { cmRenameText = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { cmRenamePath = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                val np = cmRenameText.trim()
                                if (np.isNotEmpty()) {
                                    val old = rnP
                                    val dir = old.substringBeforeLast('/', "/")
                                    val target = dir + "/" + np
                                    cmRenamePath = null
                                    if (ZipView.isZipPath(old)) {
                                        longPressPath = old
                                        longPressIsDir = ZipView.entries.any {
                                            val inner = ZipView.parse(old).second.trim('/')
                                            it == inner || it.startsWith(inner + "/")
                                        } && ZipView.entries.none { it == ZipView.parse(old).second.trim('/') }
                                        fileOp("rename", np)
                                        return@clickable
                                    }
                                    uiScope.launch {
                                        val okRename = withContext(Dispatchers.IO) {
                                            runCatching {
                                                fun q(x: String) = "'" + x.replace("'", "'\\''") + "'"
                                                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                    "mv -f " + q(old) + " " + q(target) + " 2>&1 ; test -e " + q(target) + " && echo OK"))
                                                val out = pr.inputStream.bufferedReader().readText()
                                                pr.waitFor()
                                                out.contains("OK")
                                            }.getOrDefault(false)
                                        }
                                        if (!okRename) {
                                            android.widget.Toast.makeText(appCtx, "重命名失败（权限或同名）", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                        refreshTick += 1
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("确定", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                }
            }
        
            }
        }
    }

    // 未激活 SUSFS → 「激活 SUSFS？」
    if (susfsAskActivate) {
        AppConfirmDialog(
            title = "激活 SUSFS？",
            okText = "确定",
            onCancel = { susfsAskActivate = false },
            onOk = {
                susfsAskActivate = false
                uiScope.launch {
                    withContext(Dispatchers.IO) {
                        val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                        fun sh(c: String) {
                            runCatching {
                                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", c))
                                pr.inputStream.bufferedReader().readText()
                                pr.waitFor()
                            }
                        }
                        fun shOut(c: String): String = runCatching {
                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", c))
                            val o = pr.inputStream.bufferedReader().readText()
                            pr.waitFor()
                            o.trim()
                        }.getOrDefault("")
                        // 1) SUSFS LKM：没有就按 KMI 从下载目录复制到 /data/adb/loader
                        if (!shOut("test -f /data/adb/loader/susfs_guard_lkm.ko && echo Y").contains("Y")) {
                            val rel = shOut("uname -r")
                            val and = Regex("-?(android\\d+)-").find(rel)?.groupValues?.get(1) ?: ""
                            val mm = rel.split(".").take(2).joinToString(".")
                            val kmi = if (and.isNotEmpty()) and + "-" + mm else ""
                            if (kmi.isNotEmpty()) {
                                sh("mkdir -p /data/adb/loader; cp -f '/sdcard/Download/DSH-Go/susfs_guard_lkm-" + kmi + ".ko' /data/adb/loader/susfs_guard_lkm.ko 2>/dev/null; chmod 644 /data/adb/loader/susfs_guard_lkm.ko 2>/dev/null")
                            }
                        }
                        // 2) 开机自动加载 LKM（post-fs-data.d 脚本，原版 LKM 的加载方式）
                        val bootScript = susfsBootScriptText()
                        sh("mkdir -p /data/adb/post-fs-data.d; printf '%s' '" + bootScript.replace("'", "'\\''") + "' > /data/adb/post-fs-data.d/99-susfs-guard-lkm.sh; chmod 755 /data/adb/post-fs-data.d/99-susfs-guard-lkm.sh")
                        // 3) 现在就加载（没有激活的话）
                        if (!shOut(ksud + " susfs status").equals("true", ignoreCase = true)) {
                            sh(ksud + " insmod /data/adb/loader/susfs_guard_lkm.ko")
                        }
                        // 4) 不生成模块：只保留 LKM + post-fs-data 脚本；顺便清掉旧的 susfs_manager 模块
                        sh(ksud + " susfs module remove")
                    }
                    // 装完继续：打开隐藏目录输入弹窗
                    susfsAddText = ""
                    susfsAddOpen = true
                }
            }
        )
    }

    // 隐藏目录输入弹窗（重命名同款）
    if (susfsAddOpen) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { susfsAddOpen = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            Column(
                modifier = Modifier
                    .width(240.dp)
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    text = "隐藏目录",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = susfsAddText,
                        onValueChange = { susfsAddText = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { susfsAddOpen = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                val np = susfsAddText.trim()
                                if (np.isNotEmpty()) {
                                    susfsAddOpen = false
                                    uiScope.launch {
                                        withContext(Dispatchers.IO) {
                                            val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                            val q = { x: String -> "'" + x.replace("'", "'\\''") + "'" }
                                            fun sh(c: String) {
                                                runCatching {
                                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", c))
                                                    pr.inputStream.bufferedReader().readText()
                                                    pr.waitFor()
                                                }
                                            }
                                            fun shOut(c: String): String = runCatching {
                                                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", c))
                                                val o = pr.inputStream.bufferedReader().readText()
                                                pr.waitFor()
                                                o.trim()
                                            }.getOrDefault("")
                                            sh(ksud + " susfs add-sus-path " + q(np))
                                            val cur = shOut(ksud + " susfs config get sus_paths")
                                            val list = cur.split(";").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                                            if (np !in list) list.add(np)
                                            sh(ksud + " susfs config set sus_paths " + q(list.joinToString(";")))
                                            // 不开模块：开机脚本会读 sus_paths 自己应用
                                        }
                                        openSusfsPicker()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("确定", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                }
            }
        
            }
        }
    }

    // 超级用户点应用 → 复用应用菜单
    LaunchedEffect(Unit) {
        suMenuHandler = { pkg, label, allowed ->
            appMenuLabel = label
            appMenuPkg = pkg
            appMenuSigned = allowed
        }
    }

    // 应用操作菜单（提取抽屉确认后）：提取此应用 / 普通目录 / 根目录 / 取消（超级用户也复用）
    val amPkg = appMenuPkg
    if (amPkg != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { appMenuPkg = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            // 与长按菜单同款：背景变暗 + 左下角向右上弹出 + 丝滑弹簧
            val amView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { applyImmersiveToDialog(amView) }
            val amScale = remember { androidx.compose.animation.core.Animatable(0.84f) }
            val amAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(Unit) {
                amScale.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 380f))
            }
            LaunchedEffect(Unit) { amAlpha.animateTo(1f, tween(140)) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { appMenuPkg = null },
                contentAlignment = Alignment.Center
            ) {
            Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = amScale.value
                        scaleY = amScale.value
                        alpha = amAlpha.value
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f)
                    }
                    .then(
                        // 和长按菜单完全一致：弹出时模糊 → 清晰
                        if (amAlpha.value < 0.995f) Modifier.blur(((1f - amAlpha.value) * 4f).dp)
                        else Modifier
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { }
                    .width(240.dp)
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                // 标题：应用名（居中，与长按菜单同字号）
                Text(
                    text = appMenuLabel,
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                val amItems = listOf(
                    (if (appMenuSigned) "卸载签名" else "签名") to {
                        val pkgTmp = amPkg
                        val labelTmp = appMenuLabel
                        val signedTmp = appMenuSigned
                        appMenuPkg = null
                        // 复用签名流程（日志抽屉 + 结果弹窗）
                        uiScope.launch {
                            val uidTmp = withContext(Dispatchers.IO) {
                                runCatching { appCtx.packageManager.getApplicationInfo(pkgTmp, 0).uid }.getOrDefault(-1)
                            }
                            suConfirmHandler?.invoke(pkgTmp, uidTmp, labelTmp, signedTmp)
                        }
                    },
                    "提取" to { appMenuPkg = null; appMenuExtract(amPkg, appMenuLabel) },
                    "普通目录" to {
                        appMenuPkg = null
                        // 跟随上一次操作的区域（长按/选中的是哪一栏就打开哪一栏）
                        val p6 = "/storage/emulated/0/Android/data/" + amPkg
                        if (longPressFromRight) rightPath = p6 else leftPath = p6
                        refreshTick += 1
                    },
                    "根目录" to {
                        appMenuPkg = null
                        val p6 = "/data/user/0/" + amPkg
                        if (longPressFromRight) rightPath = p6 else leftPath = p6
                        refreshTick += 1
                    },
                    "重置" to {
                        val labelTmp = appMenuLabel
                        appMenuPkg = null
                        runResetFor(labelTmp)
                    },
                    "分享" to {
                        val pkgTmp = amPkg
                        val labelTmp = appMenuLabel
                        appMenuPkg = null
                        uiScope.launch {
                            val apkPath = withContext(Dispatchers.IO) {
                                runCatching {
                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", "pm path " + pkgTmp))
                                    val out = pr.inputStream.bufferedReader().readText(); pr.waitFor()
                                    out.lines().firstOrNull { it.startsWith("package:") }?.removePrefix("package:")
                                }.getOrNull()
                            }
                            if (apkPath == null) {
                                android.widget.Toast.makeText(appCtx, "找不到 APK 路径", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                val dst = java.io.File(appCtx.cacheDir, labelTmp.replace("/", "_") + ".apk")
                                val okCopy = withContext(Dispatchers.IO) {
                                    runCatching {
                                        suNow("cp -f '" + apkPath.replace("'", "'\''") + "' '" + dst.absolutePath + "' ; chmod 644 '" + dst.absolutePath + "'")
                                        dst.exists() && dst.length() > 0
                                    }.getOrDefault(false)
                                }
                                if (okCopy) {
                                    try {
                                        val uri = androidx.core.content.FileProvider.getUriForFile(appCtx, appCtx.packageName + ".fileprovider", dst)
                                        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "application/vnd.android.package-archive"
                                            putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        appCtx.startActivity(android.content.Intent.createChooser(send, "分享 " + labelTmp).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                                    } catch (t: Throwable) {
                                        android.widget.Toast.makeText(appCtx, "分享失败", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    android.widget.Toast.makeText(appCtx, "复制 APK 失败", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                )
                amItems.forEachIndexed { i, (label, act) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clickable { act() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(label, fontSize = 16.sp, color = Color(0xFF1C1C1E), textAlign = TextAlign.Center)
                    }
                    if (i < amItems.size - 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    }
                }
            }
            }
        }
    }

    // 「更多」：iOS 风格弹窗，展示三个 ID
    val morePkg = idMorePkg
    if (morePkg != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { idMorePkg = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val moreView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(moreView) } }
            LaunchedEffect(morePkg) {
                val (appSsaid, ourId, adId) = withContext(Dispatchers.IO) {
                    val own = runCatching {
                        android.provider.Settings.Secure.getString(
                            appCtx.contentResolver,
                            android.provider.Settings.Secure.ANDROID_ID
                        )
                    }.getOrNull().orEmpty()
                    var ad = runCatching {
                        android.provider.Settings.Secure.getString(appCtx.contentResolver, "advertising_id")
                    }.getOrNull().orEmpty()
                    if (ad.isBlank()) {
                        // 有的系统普通应用读不到 advertising_id，用 root 再兜底一次
                        val rootAd = runCatching {
                            suNow("settings get secure advertising_id 2>/dev/null", 3000L).trim()
                        }.getOrNull().orEmpty()
                        if (rootAd.isNotBlank() && rootAd != "null") ad = rootAd
                    }
                    val ssaid = runCatching { readSsaidForPackage(appCtx, morePkg) }.getOrNull().orEmpty()
                    Triple(ssaid, own, ad)
                }
                idMoreAppSsaid = appSsaid.ifBlank { "未找到" }
                idMoreOurId = ourId.ifBlank { "未设置" }
                idMoreAdId = adId.ifBlank { "未设置" }
            }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { idMorePkg = null },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .width(240.dp)
                        .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                        .clip(SmoothCornerShape(14.dp))
                        .background(IosAlertCardColor)
                                .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { }
                ) {
                    Text(
                        "更多",
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C1C1E),
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    val idRows = listOf(
                        "应用的 SSAID" to idMoreAppSsaid,
                        "我们的安卓 ID" to idMoreOurId,
                        "广告 ID" to idMoreAdId
                    )
                    idRows.forEachIndexed { idx, (label, value) ->
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(label, fontSize = 12.sp, color = Color(0xFF8E8E93))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                value,
                                fontSize = 13.sp,
                                color = Color(0xFF1C1C1E),
                                fontFamily = FontFamily.Monospace,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx < idRows.size - 1) {
                            Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                        }
                    }
                }
            }
        }
    }

    // iOS 风格长按菜单（白色圆角卡片 + 选项行 + 图标）
    val cmPath = ctxMenuPath
    if (cmPath != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { ctxMenuPath = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                // 全屏窗口：为了铺一层很轻的背景压暗（苹果长按菜单那种）
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val cmView = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.LaunchedEffect(Unit) {
                applyImmersiveToDialog(cmView)
                // 去掉系统变暗遮罩（背景由模糊呈现，不再压暗）
                try {
                    val win = (cmView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                    win?.setDimAmount(0f)
                } catch (t: Throwable) {}
            }
            val isDirCm = longPressIsDir
            val cmName = cmPath.substringAfterLast('/')
            val densCm = androidx.compose.ui.platform.LocalDensity.current
            // 打开/关闭动画量提到 Box 外面：遮罩也按它淡入淡出（取消时原地渐隐，不突兀、不跳动）
            val cmScale = remember { androidx.compose.animation.core.Animatable(0.45f) }
            val cmAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
            Box(modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // 压暗除「被长按的那一行」以外的区域（那一行保持原样、不变暗）
                    val dim = Color(0x33000000).copy(alpha = 0.2f * cmAlpha.value)
                    val rY = rowYs[cmPath]
                    val rH = rowHs[cmPath]
                    val loc = IntArray(2)
                    runCatching { cmView.getLocationOnScreen(loc) }
                    val offX = loc[0].toFloat()
                    val offY = loc[1].toFloat()
                    if (rY != null && rH != null && rH > 0f) {
                        // 只避开这一行自己的区域：不放大、不含列表左右各 10dp 的空白边
                        val y0 = rY - offY
                        val y1 = y0 + rH
                        val leftPane = !ctxMenuRight
                        val paneL = (if (leftPane) 0f else size.width / 2f) - offX
                        val paneR = (if (leftPane) size.width / 2f else size.width) - offX
                        val padPx = with(densCm) { 10.dp.toPx() }
                        val rx0c = ((rowXs[cmPath] ?: (paneL + offX + padPx)) - offX).coerceAtLeast(paneL)
                        val rx1c = (paneR - padPx).coerceAtMost(paneR)
                        if (y0 > 0f) drawRect(dim, size = androidx.compose.ui.geometry.Size(size.width, y0))
                        if (y1 < size.height) drawRect(
                            dim,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, y1),
                            size = androidx.compose.ui.geometry.Size(size.width, size.height - y1)
                        )
                        // 同一栏内该行左右两侧的空白也压暗
                        if (rx0c > paneL) drawRect(
                            dim,
                            topLeft = androidx.compose.ui.geometry.Offset(paneL, y0),
                            size = androidx.compose.ui.geometry.Size(rx0c - paneL, rH)
                        )
                        if (rx1c < paneR) drawRect(
                            dim,
                            topLeft = androidx.compose.ui.geometry.Offset(rx1c, y0),
                            size = androidx.compose.ui.geometry.Size(paneR - rx1c, rH)
                        )
                        // 另一栏整条压暗
                        if (paneL > 0f) drawRect(
                            dim,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, y0),
                            size = androidx.compose.ui.geometry.Size(paneL, rH)
                        )
                        if (paneR < size.width) drawRect(
                            dim,
                            topLeft = androidx.compose.ui.geometry.Offset(paneR, y0),
                            size = androidx.compose.ui.geometry.Size(size.width - paneR, rH)
                        )
                    } else {
                        drawRect(dim, size = size)
                    }
                }
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) { ctxMenuClosing = true }
            ) {
            // 不铺截图/不压暗（长按时只放大那一行，背景保持原样清晰）
            // 菜单贴在长按行的分割线附近：优先下方，空间不够则上方，避免遮住放大的行
            // 从长按位置（右下角）展开：scale 0.86 → 1 + 淡入
            // 不做缩放动画（之前会先闪在角落再回中间）：只做淡入，窗口位置稳定后出现
            LaunchedEffect(Unit) {
                // 等窗口布局稳定再播（否则会闪一下）
                kotlinx.coroutines.delay(32)
                kotlinx.coroutines.coroutineScope {
                    launch {
                        cmAlpha.animateTo(1f, tween(130, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                    }
                    // iOS 长按菜单：从行边角"长出来"（0.45 → 1，带一点弹性的 spring）
                    cmScale.animateTo(
                        1f,
                        androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 420f)
                    )
                }
            }
            // 关闭：缩小回长按行角落 + 淡出（和打开时的 0.45→1 反向），遮罩跟着一起淡
            LaunchedEffect(ctxMenuClosing) {
                if (ctxMenuClosing) {
                    kotlinx.coroutines.coroutineScope {
                        launch {
                            cmAlpha.animateTo(
                                0f,
                                tween(160, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                            )
                        }
                        cmScale.animateTo(
                            0.45f,
                            tween(160, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        )
                    }
                    ctxMenuClosing = false
                    ctxMenuPath = null
                }
            }
            // iOS 长按：菜单贴在长按那一行上方（放不下就下方），水平居中于所在栏
            val cfg = androidx.compose.ui.platform.LocalConfiguration.current
            val dens = androidx.compose.ui.platform.LocalDensity.current
            val rowY = rowYs[cmPath] ?: 0f
            val rowH = rowHs[cmPath] ?: 0f
            val inLeftPane = !longPressFromRight
            val rowX = rowXs[cmPath] ?: 0f
            val menuWpx = 270f * dens.density
            var cmMenuH by remember { mutableStateOf(0) }
            val mh = if (cmMenuH > 0) cmMenuH.toFloat() else 300f * dens.density
            // 弹窗左边沿对齐「长按行的图标」x（行左边缘 + 图标前 16dp 内边距）
            val iconX = rowX + 16f * dens.density
            val menuX = iconX.coerceIn(0f, (cfg.screenWidthDp * dens.density - menuWpx).coerceAtLeast(0f)).toInt()
            // 紧贴长按行：优先放上方（底边贴行的上边），放不下就放下方（顶边贴行的下边）
            val aboveY = rowY - mh
            val above = aboveY >= 0f
            val menuY = (if (above) aboveY else rowY + rowH).toInt()
            Column(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { }
                    // 贴行（不再居中）
                    .offset { androidx.compose.ui.unit.IntOffset(menuX, menuY) }
                    .onGloballyPositioned { cmMenuH = it.size.height }
                    .padding(horizontal = 16.dp)
                    .width(240.dp)
                    .graphicsLayer {
                        scaleX = cmScale.value
                        scaleY = cmScale.value
                        alpha = cmAlpha.value
                        // 从贴着长按行的那一角长出来（菜单在上方 → 左下角；在下方 → 左上角）
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, if (above) 1f else 0f)
                    }
                    .then(
                        if (cmAlpha.value < 0.995f) Modifier.blur(((1f - cmAlpha.value) * 4f).dp)
                        else Modifier
                    )
                    .shadow(
                        20.dp, SmoothCornerShape(14.dp), clip = false,
                        ambientColor = Color(0x8C000000), spotColor = Color(0x8C000000)
                    )
                    .clip(SmoothCornerShape(14.dp))
                    // 不透明的 iOS 浅灰（不做玻璃）
                    .background(IosAlertCardColor)
            ) {
                // 操作行（不显示文件名标题）
                data class CmItem(val label: String, val red: Boolean = false, val act: () -> Unit)
                val items = ArrayList<CmItem>()
                // 菜单项：复用原面板的 fileOp 实现
                fun cmPanel() { longPressPath = cmPath; longPressIsDir = isDirCm; ctxMenuPath = null; longPressTick += 1 }
                fun cmFile(op: String, arg: String = "") {
                    longPressPath = cmPath
                    longPressIsDir = isDirCm
                    ctxMenuClosing = true
                    if (op == "execute") {
                        // 长按「执行」不再静默：走和灵动岛「执行」完全相同的 doActionFile 流程，
                        // 输出进灵动岛终端，running/摆动状态一致
                        swayTick += 1
                        doActionFile("")
                    } else {
                        fileOp(op, arg)
                    }
                }
                fun cmAct(op: String) {
                    val p = cmPath
                    ctxMenuClosing = true
                    when (op) {
                        "delete" -> uiScope.launch {
                            withContext(Dispatchers.IO) { runCatching { com.topjohnwu.superuser.Shell.cmd("rm -rf " + "'" + p.replace("'", "'\\''") + "'").exec() } }
                            refreshTick += 1
                        }
                        "share" -> uiScope.launch {
                            try {
                                val uri = androidx.core.content.FileProvider.getUriForFile(appCtx, appCtx.packageName + ".fileprovider", java.io.File(p))
                                val i2 = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "*/*"; putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                appCtx.startActivity(android.content.Intent.createChooser(i2, "分享").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (t: Throwable) { android.widget.Toast.makeText(appCtx, "分享失败", android.widget.Toast.LENGTH_SHORT).show() }
                        }
                        "copypath" -> try {
                            val cbm = appCtx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            cbm.setPrimaryClip(android.content.ClipData.newPlainText("path", p))
                            android.widget.Toast.makeText(appCtx, "路径已复制", android.widget.Toast.LENGTH_SHORT).show()
                        } catch (t: Throwable) {}
                        "edit" -> uiScope.launch {
                            val content = withContext(Dispatchers.IO) {
                                runCatching { com.topjohnwu.superuser.Shell.cmd("cat '" + p.replace("'", "'\\''") + "'").exec().out.joinToString("\n") }.getOrDefault("")
                            }
                            editPath = p; editText = content
                        }
                        "install" -> uiScope.launch {
                            try {
                                appCtx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                    setDataAndType(androidx.core.content.FileProvider.getUriForFile(appCtx, appCtx.packageName + ".fileprovider", java.io.File(p)), "application/vnd.android.package-archive")
                                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                })
                            } catch (t: Throwable) { android.widget.Toast.makeText(appCtx, "安装失败", android.widget.Toast.LENGTH_SHORT).show() }
                        }
                        "exec" -> uiScope.launch {
                            withContext(Dispatchers.IO) {
                                runCatching {
                                    // 不绑核、不调 nice，直接执行
                                    val qp = "'" + p.replace("'", "'\\''") + "'"
                                    Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", "sh " + qp + " 2>&1")).waitFor()
                                }
                            }
                        }
                        else -> cmPanel()
                    }
                }
                fun shOp(cmd: String) {
                    uiScope.launch {
                        withContext(Dispatchers.IO) { runCatching { com.topjohnwu.superuser.Shell.cmd(cmd).exec() } }
                        refreshTick += 1
                    }
                }
                fun quote(p: String) = "'" + p.replace("'", "'\''") + "'"
                val cmLower = cmPath.lowercase()
                val cmIsArchive = isArchiveName(cmPath)
                val cmIsApk = cmLower.endsWith(".apk")
                val cmIsExec = cmLower.endsWith(".sh") || cmLower.endsWith(".so") || cmLower.endsWith(".rc")
                // 文件特殊动作（安装/进入/编辑/执行）
                if (!isDirCm) {
                    // apk/压缩包不再显示 安装/进入（安装走灵动岛点击）
                    if (!cmIsApk && !cmIsArchive) {
                        items.add(CmItem(if (cmIsExec) "编辑" else "执行") {
                            cmFile(if (cmIsExec) "edit" else "execute")
                        })
                    }
                }
                // 参照目录：另一侧当前目录
                // 对面目录必须按「长按来自哪一栏」判断；
                // 不能用路径前缀：左栏是右栏的父目录时，会把右栏文件误判成左栏，移动又移回右栏
                val otherDir = if (longPressFromRight) leftPath else rightPath
                // 移动/复制（直接移到/复制到另一侧目录）
                // 压缩包内：既支持解压，也支持像 MT 一样移动到另一侧（同包/跨包）
                if (ZipView.isZipPath(cmPath)) {
                    items.add(CmItem("解压") cmZip@{
                        // 压缩包内多选解压：当前长按菜单之前只处理 cmPath，导致一次只出来一个
                        val selectedZipPaths = (leftMultiSel + rightMultiSel).filter { ZipView.isZipPath(it) }
                        if (selectedZipPaths.size > 1) {
                            fun bq(x: String) = "'" + x.replace("'", "'\\''") + "'"
                            val targets = selectedZipPaths.mapNotNull { zvp ->
                                val (zipP0, innerRaw0) = ZipView.parse(zvp)
                                val inner0 = innerRaw0.trimEnd('/')
                                if (inner0.isEmpty()) return@mapNotNull null
                                val isDir0 = !ZipView.entries.contains(inner0) &&
                                    (ZipView.entries.contains(inner0 + "/") || ZipView.entries.any { it.startsWith(inner0 + "/") })
                                val nm0 = inner0.substringAfterLast('/')
                                ZipBatchTarget(
                                    zvp, zipP0, inner0, isDir0, nm0,
                                    if (isDir0) inner0 + "/*" else inner0,
                                    if (isDir0) "" else "-j "
                                )
                            }
                            if (targets.isEmpty()) return@cmZip
                            val dstDir0 = otherDir
                            val srcDust0 = selectedZipPaths.toSet()
                            val dstTop0 = targets.flatMap { t ->
                                if (t.isDir) {
                                    ZipView.entries.filter { it.startsWith(t.inner + "/") }
                                        .map { dstDir0.trimEnd('/') + "/" + it.substringBefore('/') }
                                } else {
                                    listOf(dstDir0.trimEnd('/') + "/" + t.nm)
                                }
                            }.toSet()
                            val batchLogHeader = "解压：" + targets.size + " 项\n" +
                                "源压缩包：" + targets.map { it.zipP }.distinct().joinToString(", ") + "\n" +
                                "目标目录：" + dstDir0 + "\n"
                            ctxMenuPath = null
                            uiScope.launch {
                                DustState.paths = DustState.paths + srcDust0
                                suspend fun finishDust0(success: Boolean) {
                                    val cond = (if (success) dstTop0 else emptySet()) + srcDust0
                                    DustState.condense = DustState.condense + cond
                                    DustState.paths = DustState.paths - srcDust0
                                    if (success && dstTop0.isNotEmpty()) {
                                        pendingUndo = UndoOp("unzip", dstTop0.toList())
                                        FileLocate.side = when {
                                            dstDir0.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                                            dstDir0.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                                            else -> if (longPressFromRight) "L" else "R"
                                        }
                                        FileLocate.path = dstTop0.first()
                                        FileLocate.paths = dstTop0.toList()
                                        FileLocate.tick += 1
                                    }
                                    refreshTick += 1
                                    leftMultiSel = emptySet()
                                    rightMultiSel = emptySet()
                                    kotlinx.coroutines.delay(2600)
                                    DustState.condense = DustState.condense - cond
                                    DustState.paths = DustState.paths - srcDust0
                                }
                                fun batchCmd(pwd: String?): String {
                                    val cmds = targets.joinToString(" ; ") { t ->
                                        val pass = if (pwd != null) "-P " + bq(pwd) + " " else ""
                                        "unzip " + t.junk + "-o " + pass + bq(t.zipP) + " " + bq(t.pat) + " 2>&1"
                                    }
                                    return "cd " + bq(dstDir0) + " && " + cmds + "; echo __XYRC=$?"
                                }
                                var out0 = withContext(Dispatchers.IO) {
                                    runCatching { suNow(batchCmd(null), 120000L) }.getOrDefault("")
                                }
                                var needPwd0 = out0.contains("password", true) || out0.contains("encrypted", true) || out0.contains("incorrect", true)
                                if (needPwd0) {
                                    zipPwdName = if (targets.size == 1) targets.first().nm else "多个压缩文件"
                                    zipPwdText = ""
                                    zipPwdOnOk = {
                                        val pwd0 = zipPwdText
                                        if (pwd0.isNotEmpty()) {
                                            uiScope.launch {
                                                DustState.paths = DustState.paths + srcDust0
                                                out0 = withContext(Dispatchers.IO) {
                                                    runCatching { suNow(batchCmd(pwd0), 120000L) }.getOrDefault("")
                                                }
                                                needPwd0 = out0.contains("password", true) || out0.contains("incorrect", true)
                                                if (xyrcOf(out0) != 0) {
                                                    termDrawerTitle = "解压 " + targets.size + " 项"
                                                    termDrawerIcon = null
                                                    termDrawer = batchLogHeader + out0.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.joinToString("\n") + "\n解压失败/密码错误 .NO\n已完成 .NO\n"
                                                    termDrawerConfirm = { termDrawerConfirm = null }
                                                }
                                                finishDust0(xyrcOf(out0) == 0)
                                            }
                                        }
                                    }
                                    finishDust0(false)
                                    return@launch
                                }
                                if (xyrcOf(out0) != 0) {
                                    termDrawerTitle = "解压 " + targets.size + " 项"
                                    termDrawerIcon = null
                                    termDrawer = batchLogHeader + out0.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.joinToString("\n") + "\n解压失败 .NO\n已完成 .NO\n"
                                    termDrawerConfirm = { termDrawerConfirm = null }
                                }
                                finishDust0(xyrcOf(out0) == 0)
                            }
                            return@cmZip
                        }
                        val vp = cmPath
                        val (zipP, innerRaw) = ZipView.parse(vp)
                        val inner = innerRaw.trimEnd('/')
                        val nm = inner.substringAfterLast('/')
                        // 用长按行自己的 isDir，避免压缩包里存在同名文件+文件夹时把文件误判成文件夹
                        val isDirE = isDirCm
                        val rels = if (isDirE) {
                            ZipView.entries.filter { it.startsWith(inner + "/") }
                        } else listOf(inner)
                        val extractCount = rels.size.coerceAtLeast(1)
                        // 和普通列表解压同一规则：只有 1 条不展开抽屉，>1 才展开
                        val showDrawer = true
                        val dstDir = otherDir
                        val extractLogHeader = "解压：" + nm + (if (isDirE) "/（整个目录）" else "") + "\n" +
                            "源压缩包：" + zipP + "\n" +
                            "目标目录：" + dstDir + "\n"
                        // 目标行（另一侧）会新出现的顶层路径，用于凝聚动画；
                        // 单文件解压用 -j 只取出文件本身，不再重建它原来的父文件夹
                        val dstTop = if (isDirE) {
                            (rels.map { dstDir.trimEnd('/') + "/" + it.substringBefore('/') } +
                                listOf(dstDir.trimEnd('/') + "/" + inner.substringBefore('/'))).toSet()
                        } else {
                            setOf(dstDir.trimEnd('/') + "/" + nm)
                        }
                        val srcDust = setOf(vp)
                        ctxMenuPath = null
                        uiScope.launch {
                            // 源行消散；完成后源行和对面目标行一起凝聚（和普通列表解压一致）
                            DustState.paths = DustState.paths + srcDust
                            suspend fun finishDust(success: Boolean) {
                                val cond = (if (success) dstTop else emptySet()) + srcDust
                                DustState.condense = DustState.condense + cond
                                DustState.paths = DustState.paths - srcDust
                                if (success && dstTop.isNotEmpty()) {
                                    pendingUndo = UndoOp("unzip", dstTop.toList())
                                    // 解压出的文件/文件夹：在目标栏高亮并滚动到它
                                    FileLocate.side = when {
                                        dstDir.trimEnd('/') == leftPath.trimEnd('/') -> "L"
                                        dstDir.trimEnd('/') == rightPath.trimEnd('/') -> "R"
                                        else -> if (longPressFromRight) "L" else "R"
                                    }
                                    FileLocate.path = dstTop.first()
                                    FileLocate.paths = dstTop.toList()
                                    FileLocate.tick += 1
                                }
                                refreshTick += 1
                                kotlinx.coroutines.delay(2600)
                                DustState.condense = DustState.condense - cond
                                DustState.paths = DustState.paths - srcDust
                            }
                            var out = withContext(Dispatchers.IO) {
                                runCatching {
                                    val qz = "'" + zipP.replace("'", "'\\''") + "'"
                                    val qt = "'" + dstDir.replace("'", "'\\''") + "'"
                                    val pat = if (isDirE) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                    val junk = if (isDirE) "" else "-j "
                                    suNow("cd " + qt + " && unzip " + junk + "-o " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                                }.getOrDefault("")
                            }
                            var needPwd = out.contains("password", true) || out.contains("encrypted", true) || out.contains("incorrect", true)
                            if (needPwd) {
                                zipPwdName = nm
                                zipPwdText = ""
                                zipPwdOnOk = {
                                    val pwd = zipPwdText
                                    if (pwd.isNotEmpty()) {
                                        uiScope.launch {
                                            DustState.paths = DustState.paths + srcDust
                                            out = withContext(Dispatchers.IO) {
                                                runCatching {
                                                    val qz = "'" + zipP.replace("'", "'\\''") + "'"
                                                    val qt = "'" + dstDir.replace("'", "'\\''") + "'"
                                                    val qp = "'" + pwd.replace("'", "'\\''") + "'"
                                                    val pat = if (isDirE) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                                    val junk = if (isDirE) "" else "-j "
                                                    suNow("cd " + qt + " && unzip " + junk + "-o -P " + qp + " " + qz + " " + pat + " 2>&1; echo __XYRC=\$?", 120000L)
                                                }.getOrDefault("")
                                            }
                                            needPwd = out.contains("password", true) || out.contains("incorrect", true)
                                            if (showDrawer && xyrcOf(out) != 0) {
                                                termDrawerTitle = nm
                                                termDrawerIcon = null
                                                val failLog = extractLogHeader + out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.joinToString("\n") + "\n解压失败/密码错误 .NO\n已完成 .NO\n"
                                                termDrawer = failLog
                                                termDrawerConfirm = { termDrawerConfirm = null }
                                            }
                                            finishDust(xyrcOf(out) == 0)
                                        }
                                    }
                                }
                                finishDust(false)
                                return@launch
                            }
                            if (showDrawer && xyrcOf(out) != 0) {
                                termDrawerTitle = nm
                                termDrawerIcon = null
                                val failLog = extractLogHeader + out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.joinToString("\n") + "\n解压失败 .NO\n已完成 .NO\n"
                                termDrawer = failLog
                                termDrawerConfirm = { termDrawerConfirm = null }
                            }
                            finishDust(xyrcOf(out) == 0)
                        }
                    })
                } else {
                    items.add(CmItem("移动") { cmFile("move", otherDir) })
                }
                if (ZipView.isZipPath(cmPath)) {
                    items.add(CmItem("移动") { cmFile("move", otherDir) })
                }
                items.add(CmItem("重命名") {
                    cmRenameText = cmPath.substringAfterLast('/')
                    cmRenamePath = cmPath
                    ctxMenuClosing = true
                })
                // 解压 / 压缩（直接执行）
                items.add(CmItem(if (cmIsArchive) "解压" else "压缩") {
                    // 解压到对面目录，不跳转；完成后高亮对面新解压出来的文件/目录
                    val archSrc = cmPath
                    val archDst = otherDir
                    val fromLeft = !longPressFromRight
                    cmFile(if (cmIsArchive) "unzip" else "zip", if (cmIsArchive) otherDir else "")
                    if (cmIsArchive) {
                        Thread {
                            try {
                                // 等解压完成，再找对面目录里最新的一项
                                Thread.sleep(1500)
                                val d = java.io.File(archDst)
                                val newest = d.listFiles()?.maxByOrNull { it.lastModified() }
                                val target = newest?.absolutePath ?: archDst
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    if (fromLeft) rightHighlight = target else leftHighlight = target
                                    refreshTick += 1
                                }
                            } catch (t: Throwable) {}
                        }.start()
                    }
                })
                // 复制路径
                items.add(CmItem("复制路径") {
                    try {
                        val cbm = appCtx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cbm.setPrimaryClip(android.content.ClipData.newPlainText("path", cmPath))
                    } catch (t: Throwable) {}
                    ctxMenuClosing = true
                })
                // 删除 / 分享
                if (isDirCm || ZipView.isZipPath(cmPath)) {
                    items.add(CmItem("删除", red = true) {
                        val p = cmPath
                        val nm = cmPath.substringAfterLast('/')
                        ctxMenuClosing = true
                        // 与"重置应用"同款确认弹窗；按钮文案必须显式重置，否则会残留上一个弹窗的「打开」
                        pickConfirmOk = "删除"
                        pickConfirmAccentWord = null
                        pickConfirmSingle = false
                        pickCancelClosesDrawer = false
                        pickConfirm = ("删除\u0001确定删除 " + nm + " 吗，误删可在右上角撤回") to {
                            longPressPath = p
                            longPressIsDir = isDirCm
                            fileOp("delete", "")
                        }
                    })
                } else {
                    items.add(CmItem("分享") { cmFile("share") })
                }
                items.forEachIndexed { i, it ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clickable { it.act() }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            it.label,
                            modifier = Modifier.weight(1f),
                            fontSize = 17.sp,
                            color = if (it.red) Color(0xFFFF3B30) else Color(0xFF1C1C1E),
                            textAlign = TextAlign.Start
                        )
                        // iOS 那种：图标在右侧
                        androidx.compose.material3.Icon(
                            imageVector = if (it.red) Icons.Rounded.Delete else Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = if (it.red) Color(0xFFFF3B30) else Color(0x66000000),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (i < items.size - 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    }
                }
            }
            }
        }
    }


        }

    // 搜索中划掉抽屉后，等抽屉收起再启动岛的延伸/双环动画，避免被抽屉遮住像突然出现
    androidx.compose.runtime.LaunchedEffect(showSearch, searching) {
        if (showSearch || !searching) {
            searchIslandActive = false
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(220)
        if (!showSearch && searching) searchIslandActive = true
    }
    // 文件操作期间实时推进进度条：逼近 95%，操作结束再收回
    androidx.compose.runtime.LaunchedEffect(fileOpRunning) {
        if (!fileOpRunning) return@LaunchedEffect
        val startedAt = android.os.SystemClock.uptimeMillis()
        while (fileOpRunning) {
            val seconds = (android.os.SystemClock.uptimeMillis() - startedAt) / 1000f
            val target = 0.95f * (1f - kotlin.math.exp(-seconds / 1.8f))
            if (target > fileOpProgress) fileOpProgress = target
            kotlinx.coroutines.delay(80)
        }
    }
    // 搜索期间实时推进进度条：先快后慢逼近 95%，真正结束时再补到 100%
    androidx.compose.runtime.LaunchedEffect(searching) {
        if (!searching) return@LaunchedEffect
        val startedAt = android.os.SystemClock.uptimeMillis()
        while (searching) {
            val seconds = (android.os.SystemClock.uptimeMillis() - startedAt) / 1000f
            val target = 0.95f * (1f - kotlin.math.exp(-seconds / 2.2f))
            if (target > searchProgress) searchProgress = target
            kotlinx.coroutines.delay(80)
        }
    }
    // ===== 搜索文件 =====
    fun startSearch(deep: Boolean) {
        if (searchQ.isNotBlank() && !searching) {
            val queryShown = searchQ
            searching = true
            searchReady = false
            searchProgress = 0f
            // 搜索时抽屉保持打开；用户划掉抽屉后，灵动岛才显示后台加载动画
            searchDone = false
            searchDeep = deep
            searchResults = emptyList()
            searchCount = 0
            uiScope.launch {
                val q = searchQ.replace("'", "'\''")
                withContext(Dispatchers.IO) {
                    try {
                        suspend fun scan(cmd: String) {
                            val pb = ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                            pb.redirectErrorStream(true)
                            val pr = pb.start()
                            pr.inputStream.bufferedReader().useLines { lines ->
                                lines.forEach { line ->
                                    if (line.isNotBlank()) {
                                        withContext(Dispatchers.Main) {
                                            searchCount += 1
                                            if (searchResults.size < 300) {
                                                searchResults = searchResults + line
                                            }
                                        }
                                    }
                                }
                            }
                            pr.waitFor()
                        }
                        if (deep) {
                            // 继续：扫全部真实文件系统，包括 system/vendor/product 等安卓系统目录
                            scan("find / -iname '*" + q + "*' -type f 2>/dev/null")
                        } else {
                            scan("find /storage/emulated/0 -maxdepth 8 -iname '*" + q + "*' -type f 2>/dev/null; " +
                                "find /data -maxdepth 6 -iname '*" + q + "*' -type f 2>/dev/null")
                        }
                    } catch (t: Throwable) {}
                }
                searching = false
                searchDone = true
                searchReady = true
                searchProgress = 1f
                // 即使搜索抽屉已经被划掉，搜索完成的弹窗也要出现
                if (deep) {
                    pickConfirmOk = "展开"
                    pickConfirmAccentWord = null
                    pickConfirmSingle = false
                    pickConfirm = ("搜索\u0001深度搜索已完成，找到 " + searchCount + " 个") to { showSearch = true }
                } else {
                    val body = if (searchCount > 0) {
                        "已找到 " + searchCount + " 个“" + queryShown + "”"
                    } else {
                        "没有找到文件，是否深度寻找？"
                    }
                    pickConfirmOk = "继续"
                    pickConfirmAccentWord = null
                    pickConfirmSingle = false
                    pickConfirm = ("搜索\u0001" + body) to { startSearch(true) }
                }
            }
        }
    }
    if (showSearch) {
        val searchSheetState = androidx.compose.material3.rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        androidx.compose.runtime.LaunchedEffect(searchSheetState) {
            runCatching { searchSheetState.show() }
        }
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showSearch = false },
            sheetState = searchSheetState,
            scrimColor = Color(0x33000000),
            containerColor = Color.White,
            // 保持原来的底部搜索面板样式
            shape = SmoothCornerShape(12.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            dragHandle = null
        ) {
            val sheetView = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(sheetView) } }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = searchQ,
                    onValueChange = {
                        searchQ = it
                        if (!searching) {
                            searchDone = false
                            searchReady = false
                            searchDeep = false
                            searchResults = emptyList()
                            searchCount = 0
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .shadow(
                            elevation = 8.dp,
                            shape = SmoothCornerShape(12.dp),
                            clip = false,
                            ambientColor = Color(0x44000000),
                            spotColor = Color(0x44000000)
                        )
                        .clip(SmoothCornerShape(12.dp))
                        .background(Color(0xFFFAFAFC))
                        .border(
                            width = 0.5.dp,
                            color = Color(0x1F000000),
                            shape = SmoothCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color.Black)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0xFF0A84FF))
                        .clickable { startSearch(false) },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = when { searching -> 0; searchDone -> 1; else -> 2 },
                        transitionSpec = {
                            (androidx.compose.animation.fadeIn(tween(150)) + androidx.compose.animation.scaleIn(tween(180), initialScale = 0.4f)) togetherWith
                                (androidx.compose.animation.fadeOut(tween(120)) + androidx.compose.animation.scaleOut(tween(120), targetScale = 0.4f))
                        },
                        label = "searchBtn"
                    ) { st ->
                        when (st) {
                            0 -> androidx.compose.material3.CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            1 -> androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            else -> androidx.compose.material3.Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(searchResults.size) { i ->
                        val r = searchResults[i]
                        // 和文件管理器同款入场：从小到大(0.90→1) + 淡入 + 模糊(3dp→0)，逐条错开
                        val rowAlpha = remember(r) { androidx.compose.animation.core.Animatable(0f) }
                        val rowScale = remember(r) { androidx.compose.animation.core.Animatable(0.90f) }
                        LaunchedEffect(r) {
                            kotlinx.coroutines.delay((i % 8) * 28L)
                            kotlinx.coroutines.coroutineScope {
                                val ease = androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
                                launch { rowScale.animateTo(1f, tween(480, easing = ease)) }
                                rowAlpha.animateTo(1f, tween(400, easing = ease))
                            }
                        }
                        Column(
                            modifier = Modifier
                                .then(
                                    if (rowAlpha.value < 0.98f) Modifier.blur(((1f - rowAlpha.value) * 3f).dp)
                                    else Modifier
                                )
                                .graphicsLayer {
                                    alpha = rowAlpha.value
                                    val sc = rowScale.value
                                    scaleX = sc; scaleY = sc
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        FileLocate.side = if (longPressFromRight) "R" else "L"
                                        FileLocate.path = r
                                        FileLocate.tick += 1
                                        showSearch = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        r.substringAfterLast('/'),
                                        fontSize = 13.sp,
                                        color = Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        r.substringBeforeLast('/', ""),
                                        fontSize = 9.sp,
                                        color = Color(0x88000000),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (i < searchResults.size - 1) {
                                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(0.33.dp).background(Color(0x22000000)))
                            }
                        }
                    }
                }
            }
        }
    }
    // ===== 云更新 =====
    val updCtx = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // 拉全部 release，按版本号数值取最大（不依赖 GitHub 的 latest 标记，避免发布顺序错乱推荐旧版）
                val conn = (java.net.URL("https://api.github.com/repos/thy6070/KernelSU-Xiaoyuer/releases?per_page=30").openConnection() as java.net.HttpURLConnection)
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.setRequestProperty("User-Agent", "dsh")
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val body = conn.inputStream.bufferedReader().readText()
                val localVer = try { com.tencent.THY.BuildConfig.VERSION_NAME } catch (t: Throwable) { "" }
                val localNum = localVer.removePrefix("1.0.").toIntOrNull() ?: 0
                var bestNum = -1
                var bestTag = ""
                var bestUrl = ""
                try {
                    val arr = org.json.JSONArray(body)
                    for (i in 0 until arr.length()) {
                        val rel = arr.getJSONObject(i)
                        val tag = rel.optString("tag_name")
                        val num = tag.removePrefix("1.0.").toIntOrNull() ?: continue
                        if (num <= bestNum || num <= localNum) continue
                        val assets = rel.optJSONArray("assets") ?: continue
                        var apkUrl = ""
                        for (j in 0 until assets.length()) {
                            val a = assets.getJSONObject(j)
                            if (a.optString("name").endsWith(".apk")) {
                                apkUrl = a.optString("browser_download_url")
                                break
                            }
                        }
                        if (apkUrl.isNotEmpty()) {
                            bestNum = num
                            bestTag = tag
                            bestUrl = apkUrl
                        }
                    }
                } catch (t: Throwable) {}
                if (bestTag.isNotEmpty() && bestNum > localNum) {
                    updateVer = bestTag
                    updateUrl = bestUrl
                }
            } catch (t: Throwable) {}
        }
    }
    if (updateVer != null && !updateStarted) {
        // 苹果 AlertDialog：标题/分割线/内容/实线进度条/蓝字按钮
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { if (updateProgress < 0) updateVer = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            val upPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                upPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { if (updateProgress < 0) updateVer = null },
                contentAlignment = Alignment.Center
            ) {
            Column(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {}
                    .width(240.dp)
                    .then(
                        if (upPop.value < 0.995f) Modifier.blur(((1f - upPop.value) * 30f).coerceIn(0f, 4f).dp)
                        else Modifier
                    )
                    .graphicsLayer {
                        scaleX = upPop.value
                        scaleY = upPop.value
                        alpha = ((upPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
                    // 描边与长按弹窗同款：1dp 深/浅双描边
            ) {
                // 内容：只保留「发现新版本」（删掉「提示」标题和版本号小字）
                Text(
                    text = "发现新版本",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "新版本 " + (updateVer ?: ""),
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                    fontSize = 13.sp,
                    color = Color(0xFF3C3C43),
                    textAlign = TextAlign.Center
                )
                if (updateProgress >= 0) {
                    // 实线进度条：轨道 + 填充（直接覆盖过去，无虚线/缩短）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(4.dp)
                            .clip(SmoothCornerShape(2.dp))
                            .background(Color(0xFFE5E5EA))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((updateProgress / 100f).coerceIn(0f, 1f))
                                .background(Color(0xFF0A84FF))
                        )
                    }
                    Text(
                        text = updateProgress.toString() + "%",
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
                        fontSize = 12.sp,
                        color = Color(0xFF8E8E93),
                        textAlign = TextAlign.Center
                    )
                }
                // 内容下分割线
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.33.dp)
                        .background(Color(0x33000000))
                )
                // 左红取消 / 右蓝更新（进度中隐藏整行）
                if (updateProgress < 0) {
                    Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {

                    if (updateProgress < 0) {
                        updateProgress = 0
                        updateStarted = true
                        uiScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val dlDir = updCtx.getExternalFilesDir(null) ?: updCtx.cacheDir
                                val verSafe = (updateVer ?: "update").replace(Regex("[^A-Za-z0-9._-]"), "_")
                                val dst = java.io.File(dlDir, "update_" + verSafe + ".apk")
                                var done = if (dst.isFile) dst.length() else 0L
                                var total = -1L
                                var attempts = 0
                                fun openUpdateConn(rangeStart: Long): java.net.HttpURLConnection {
                                    var current = updateUrl
                                    var redirects = 0
                                    while (true) {
                                        val c = (java.net.URL(current).openConnection() as java.net.HttpURLConnection)
                                        c.instanceFollowRedirects = false
                                        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)")
                                        c.setRequestProperty("Accept", "application/octet-stream")
                                        if (rangeStart > 0) c.setRequestProperty("Range", "bytes=" + rangeStart + "-")
                                        c.connectTimeout = 10000
                                        c.readTimeout = 15000
                                        c.connect()
                                        val code = c.responseCode
                                        if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                                            val loc = c.getHeaderField("Location")
                                            c.disconnect()
                                            if (loc.isNullOrEmpty() || redirects >= 8) return c
                                            current = java.net.URL(java.net.URL(current), loc).toString()
                                            redirects += 1
                                        } else {
                                            return c
                                        }
                                    }
                                }
                                // 网络切换/断流时不从头下：从 dst.length() 处用 Range 续传
                                while (true) {
                                    try {
                                        val conn = openUpdateConn(done)
                                        val code = conn.responseCode
                                        if (code == 416 && done > 0) {
                                            conn.disconnect()
                                            dst.delete()
                                            done = 0L
                                            throw java.io.IOException("续传位置失效，重新开始")
                                        }
                                        if (code >= 400) {
                                            conn.disconnect()
                                            throw java.io.IOException("HTTP " + code)
                                        }
                                        val len = conn.contentLengthLong
                                        val append = code == 206 && done > 0
                                        if (!append && done > 0) {
                                            // 服务器不支持 Range，只能从零写入
                                            dst.delete()
                                            done = 0L
                                        }
                                        total = if (append) done + len else len
                                        if (total > 0) {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                updateProgress = ((done * 100) / total).toInt().coerceIn(0, 100)
                                            }
                                        }
                                        conn.inputStream.use { ins ->
                                            java.io.FileOutputStream(dst, append).use { out ->
                                                val buf = ByteArray(65536)
                                                var n = ins.read(buf)
                                                while (n > 0) {
                                                    out.write(buf, 0, n)
                                                    done += n
                                                    if (total > 0) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        updateProgress = ((done * 100) / total).toInt().coerceIn(0, 100)
                                                    }
                                                    n = ins.read(buf)
                                                }
                                            }
                                        }
                                        if (total > 0 && dst.length() < total) {
                                            throw java.io.IOException("下载未完成")
                                        }
                                        break
                                    } catch (t: Throwable) {
                                        attempts += 1
                                        if (attempts > 8) throw t
                                        kotlinx.coroutines.delay(1000L * attempts.coerceAtMost(3))
                                    }
                                }
                                // 下载完成：复制到 Download（版本号命名）+ 定位（不自动安装）
                                val verName = (updateVer ?: "update") + ".apk"
                                val dlPath = "/storage/emulated/0/Download/" + verName
                                try {
                                    ProcessBuilder("su", "-c", "cp -f '" + dst.absolutePath + "' '" + dlPath + "' && chmod 644 '" + dlPath + "'").redirectErrorStream(true).start().waitFor()
                                } catch (t: Throwable) {}
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    updateProgress = -1
                                    updateStarted = false
                                    updateVer = null
                                    runMessage = "已下载: " + dlPath + "（请手动安装）"
                                    try {
                                        // 定位到 Download 目录并高亮下载的 APK
                                        FileLocate.path = dlPath
                                        FileLocate.tick += 1
                                    } catch (t: Throwable) {}
                                }
                            } catch (t: Throwable) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    updateProgress = -1
                                    updateStarted = false
                                    updateVer = null
                                    runMessage = "下载失败: " + t
                                }
                            }
                        }
                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("更新", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                    }
                }
            }
            }
        }
    }

    // iOS 风格选择框
    val pickList = uiPicker
    val pickTitle = uiPickerTitle
    if (pickList != null) {
        val pickSheetState = androidx.compose.material3.rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        val pickScope = androidx.compose.runtime.rememberCoroutineScope()
        val closePick: () -> Unit = {
            // 先作废异步加载，再播放收起动画；否则加载完成会把抽屉重新撑开
            uiPickerSession += 1
            // 播放下滑收起动画（和点空白一致）
            pickScope.launch {
                try { pickSheetState.hide() } catch (t: Throwable) {}
                uiPicker = null
                uiPickerSelected = null
                uiPickerIcons = null
            }
        }
        val pickW = (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp * 0.36f).dp
        // 底部抽屉（恢复 ModalBottomSheet）
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { closePick() },
            sheetState = pickSheetState,
            scrimColor = Color(0x33000000),
            containerColor = Color.White,
            shape = SmoothCornerShape(14.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            sheetGesturesEnabled = true,
            contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
            dragHandle = null
        ) {
            // 抽屉也要隐藏系统栏：否则系统栏忽隐忽现会让下面的页面上下动
            val sheetView = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(sheetView) } }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        closePick()
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 卡片（标题 + 列表 + 按钮一体）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    // 打开时逐段淡入（顶部 → 列表）
                    val topAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
                    LaunchedEffect(Unit) {
                        topAlpha.animateTo(1f, tween(180))
                    }
                    // 顶部：左红取消 / 标题 / 右蓝确定
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = topAlpha.value }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            // 机型列表：左上角是「恢复」；其它抽屉是「取消」
                            if (pickTitle == "选择机型") "恢复" else if (pickTitle == "SUSFS") "删除" else "取消",
                            modifier = Modifier.clickable {
                                if (pickTitle == "选择机型") {
                                    pickConfirm = "恢复默认机型" to {
                                        uiPickerAction?.invoke("恢复原样")
                                        uiPickerSession += 1
                                        uiPicker = null
                                        uiPickerIcons = null
                                        termDrawer = null
                                        termDrawerTitle = "终端输出"
                                        // 重启该应用，让伪装立即撤销
                                        val p = zyModelPkg
                                        if (p != null) {
                                            uiScope.launch {
                                                withContext(Dispatchers.IO) {
                                                    runCatching {
                                                        Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "am force-stop " + p)).waitFor()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (pickTitle == "SUSFS" && uiPickerSelected != null) {
                                    // 取消隐藏：照 SukiSU 的 removeSusPath —— 只从 sus_paths 配置里移除（重启后生效）；auto_start 则更新模块
                                    val sel = uiPickerSelected!!
                                    if (!sel.startsWith("（")) {
                                        uiScope.launch {
                                            withContext(Dispatchers.IO) {
                                                val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                                fun shOut(c: String): String = runCatching {
                                                    val pr = ProcessBuilder(suBin(), "-c", c).redirectErrorStream(true).start()
                                                    val o = pr.inputStream.bufferedReader().readText(); pr.waitFor(); o.trim()
                                                }.getOrDefault("")
                                                val cur = shOut(ksud + " susfs config get sus_paths")
                                                val list = cur.split(";").map { it.trim() }.filter { it.isNotEmpty() }.filter { it != sel }
                                                val q = "'" + list.joinToString(";").replace("'", "'\\''") + "'"
                                                shOut(ksud + " susfs config set sus_paths " + q)
                                                // 不开模块：开机脚本会读 sus_paths 自己应用
                                            }
                                            openSusfsPicker()
                                        }
                                    }
                                } else {
                                    closePick()
                                }
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFF3B30)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = pickTitle ?: "选择",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1C1E),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            if (pickTitle == "SUSFS") "添加" else "确定",
                            modifier = Modifier.clickable {
                                if (pickTitle == "SUSFS") {
                                    // 不关列表：弹窗要压在列表上面
                                    uiScope.launch {
                                        val st = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                                val pr = ProcessBuilder(suBin(), "-c", ksud + " susfs status").redirectErrorStream(true).start()
                                                val o = pr.inputStream.bufferedReader().readText(); pr.waitFor()
                                                o.trim()
                                            }.getOrDefault("")
                                        }
                                        // 照 SukiSU 管理器：status=true 或有内置 SUSFS（implementation=builtin）就直接可用
                                        val impl = withContext(Dispatchers.IO) {
                                            runCatching {
                                                val ksud = appCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                                val pr = ProcessBuilder(suBin(), "-c", ksud + " susfs implementation").redirectErrorStream(true).start()
                                                val o = pr.inputStream.bufferedReader().readText(); pr.waitFor()
                                                o.trim()
                                            }.getOrDefault("")
                                        }
                                        if (st.equals("true", ignoreCase = true) ||
                                            impl.equals("builtin", ignoreCase = true) ||
                                            impl.equals("built-in", ignoreCase = true)) {
                                            susfsAddText = ""
                                            susfsAddOpen = true
                                        } else {
                                            // 未激活 → 提示「激活 SUSFS？」
                                            susfsAskActivate = true
                                        }
                                    }
                                } else {
                                val sel = uiPickerSelected
                                if (sel != null) {
                                    when (pickTitle) {
                                        "选择机型" -> {
                                            // 先清掉上次的确认状态，保证这次一定会重新弹
                                            pickConfirm = null
                                            termDrawerConfirm = null
                                            pickCancelClosesDrawer = false
                                            val setAct = uiPickerAction
                                            val selKeep = sel
                                            val appName = zyModelApp ?: ""
                                            termDrawerTitle = stripBrand(selKeep)
                                            // 抽屉第一行补上应用图标（之前只有标题没有图标）
                                            termDrawerIcon = runCatching {
                                                val mp = zyModelPkg
                                                if (mp.isNullOrEmpty()) null else {
                                                    val dd = appCtx.packageManager.getApplicationIcon(mp)
                                                    val ww = dd.intrinsicWidth.coerceAtLeast(48)
                                                    val hh = dd.intrinsicHeight.coerceAtLeast(48)
                                                    val bb = android.graphics.Bitmap.createBitmap(ww, hh, android.graphics.Bitmap.Config.ARGB_8888)
                                                    val cc = android.graphics.Canvas(bb)
                                                    dd.setBounds(0, 0, ww, hh); dd.draw(cc)
                                                    bb.asImageBitmap()
                                                }
                                            }.getOrNull()
                                            termDrawer = "目标机型：" + stripBrand(selKeep) + "\n" +
                                                (if (appName.isNotEmpty()) "应用：" + appName + "\n" else "")
                                            val askConfirmModel: () -> Unit = {
                                                pickConfirmOk = "确定"
                                                pickConfirmAccentWord = null
                                                pickConfirm = "设为 " + stripBrand(selKeep) + " ？" to {
                                                    uiScope.launch {
                                                        kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                                                        // 写 /data/adb/xy_zy/<pkg>.json：结果由 action 逐行写进抽屉
                                                        withContext(Dispatchers.IO) {
                                                            try { setAct?.invoke(sel) } catch (t: Throwable) {}
                                                        }
                                                        val allS = termDrawer ?: ""
                                                        termDrawer = (termDrawer ?: "") + (if (!allS.contains(".NO")) "已完成 .OK\n" else "已完成 .NO\n")
                                                        // 完成 → 弹「已生效 · 重启该应用」，点「打开」结束进程再用 root 拉起
                                                        val askDone: () -> Unit = {
                                                            runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                                                            pickConfirmOk = "打开"
                                                            pickConfirmAccentWord = null
                                                            pickConfirmAccentColor = 0xFF007AFF
                                                            pickConfirm = "已生效 · 重启该应用" to {
                                                                val p = zyModelPkg
                                                                termDrawer = null
                                                                termDrawerTitle = "终端输出"
                                                                pickCancelClosesDrawer = false
                                                                if (p != null) {
                                                                    uiScope.launch {
                                                                        // 先结束进程：不结束的话直接拉起可能还是旧进程、新配置不生效
                                                                        withContext(Dispatchers.IO) {
                                                                            runCatching {
                                                                                Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "am force-stop " + p)).waitFor()
                                                                            }
                                                                        }
                                                                        kotlinx.coroutines.delay(300)
                                                                        // root 打开（am start 失败 → monkey → 普通 startActivity）
                                                                        withContext(Dispatchers.IO) { openAppRooted(appCtx, p) }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        termDrawerConfirm = {
                                                            termDrawerConfirm = null
                                                            askDone()
                                                        }
                                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                            runCatching { askDone() }
                                                        }, 600)
                                                    }
                                                }
                                            }
                                            // 进入等待界面后自动弹「设为 X？」
                                            termDrawerConfirm = {
                                                termDrawerConfirm = null
                                                askConfirmModel()
                                            }
                                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                pickCancelClosesDrawer = true
                                                runCatching { askConfirmModel() }
                                            }, 700)
                                        }
                                        // 提取：直接打开应用操作菜单（抽屉保留）
                                        "选择要提取的应用" -> {
                                            uiPickerAction?.invoke(sel)
                                        }
                                        // 超级用户：确定 → 卸载签名确认
                                        "超级用户" -> {
                                            uiPickerAction?.invoke(sel)
                                        }
                                        // 模块仓库：下载最新版并安装
                                        "模块仓库" -> {
                                            val idx0 = uiPicker?.indexOf(sel) ?: -1
                                            val repo0 = repoRepos.getOrNull(idx0)
                                            val name0 = sel.substringBefore("  ·  ").ifBlank { repo0 ?: "模块" }
                                            val desc0 = sel.substringAfterLast("  ·  ", "").trim()
                                            if (repo0 != null) {
                                                // 和改机型同一套：抽屉终端 + 逐级确认弹窗，成功 .OK / 失败 .NO（带原因）
                                                pickCancelClosesDrawer = false
                                                termDrawerTitle = name0
                                                var baseLog = "模块：" + name0 + "\n" +
                                                    "仓库：" + repo0 + "\n" +
                                                    (if (desc0.isNotBlank()) "说明：" + desc0 + "\n" else "")
                                                // 关键：先把抽屉拉起来（之前只建了 baseLog 没赋值给 termDrawer，抽屉根本没开）
                                                termDrawer = baseLog
                                                var zipFile: java.io.File? = null
                                                var displayName = name0
                                                fun log2(s: String) { baseLog += s + "\n"; if (termDrawer != null) termDrawer = baseLog }

                                                fun askRestart() {
                                                    moduleInstalling = false
                                                    pickConfirmOk = "重启"
                                                    pickConfirmAccentWord = "重启"
                                                    pickConfirmAccentColor = 0xFF007AFF
                                                    pickConfirm = displayName + " 完成" to {
                                                        uiScope.launch {
                                                            withContext(Dispatchers.IO) {
                                                                rebootMaybeSoft(appCtx)
                                                            }
                                                        }
                                                    }
                                                }

                                                fun doInstall() {
                                                    val z = zipFile
                                                    if (z == null) { log2("没有下载文件 .NO"); return }
                                                    moduleInstalling = true
                                                    termDrawerMinimized = false
                                                    uiScope.launch {
                                                        log2("开始安装…")
                                                        val isApk = z.name.endsWith(".apk", true)
                                                        val emit: (String) -> Unit = { line ->
                                                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                                val mark = when {
                                                                    line.startsWith("[FAIL]") -> " .NO"
                                                                    line.startsWith("[OK]") || line.contains("Success") -> " .OK"
                                                                    else -> ""
                                                                }
                                                                log2(line + mark)
                                                            }
                                                        }
                                                        val ok = withContext(Dispatchers.IO) {
                                                            if (isApk) repoInstallApk(appCtx, z, emit)
                                                            else repoInstallZip(appCtx, z, emit)
                                                        }
                                                        if (ok) {
                                                            log2(if (isApk) "安装完成 .OK（去 LSPosed 启用模块后重启）" else "安装完成 .OK（重启生效）")
                                                            askRestart()
                                                        } else {
                                                            log2("安装失败 .NO（看上方 [FAIL] 行）")
                                                            moduleInstalling = false
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            pickConfirm = "安装失败" to { doInstall() }
                                                        }
                                                    }
                                                }

                                                fun startDownload() {
                                                    moduleInstalling = true
                                                    termDrawerMinimized = false
                                                    uiScope.launch {
                                                        zipFile = null
                                                        log2("检查最新版…")
                                                        val info = withContext(Dispatchers.IO) { repoLatestZip(repo0) }
                                                        if (!info.ok) {
                                                            log2("检查失败 .NO（" + info.err + "）")
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            moduleInstalling = false
                                                            pickConfirm = "下载失败" to { startDownload() }
                                                            return@launch
                                                        }
                                                        log2("最新版 " + info.tag + " .OK")
                                                        val dest = java.io.File(appCtx.cacheDir, info.asset.ifBlank { "repo_download" })
                                                        val dl = withContext(Dispatchers.IO) {
                                                            var lastPct = -1
                                                            repoDownload(info.url, dest, { done, total ->
                                                                val pct = if (total > 0) (done * 100 / total).toInt() else 0
                                                                if (pct != lastPct) {
                                                                    lastPct = pct
                                                                    val fill = (pct / 5).coerceIn(0, 20)
                                                                    val bar = "下载 [" + "█".repeat(fill) + "░".repeat(20 - fill) + "] " +
                                                                        pct + "%  " + (done / 1024) + " KB" +
                                                                        (if (total > 0) " / " + (total / 1024) + " KB" else "")
                                                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                                        // 每次百分比变化追加一行（1%、2%…），不原地刷新
                                                                        if (termDrawer != null) termDrawer = (termDrawer ?: "") + bar + "\n"
                                                                    }
                                                                }
                                                            }, { _n, msg ->
                                                                android.os.Handler(android.os.Looper.getMainLooper()).post { log2(msg) }
                                                            })
                                                        }
                                                        // 保留最后一次进度（100%），别抹掉
                                                        if (!dl.ok) {
                                                            termDrawer = baseLog
                                                            log2("下载失败 .NO（" + dl.err + "）")
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            moduleInstalling = false
                                                            pickConfirm = "下载失败" to { startDownload() }
                                                            return@launch
                                                        }
                                                        zipFile = dest
                                                        log2("下载完成 " + info.asset + " " + (dl.bytes / 1024) + " KB [100%] .OK")
                                                        val prop = withContext(Dispatchers.IO) { repoReadModuleProp(dest) }
                                                        if (prop != null) {
                                                            displayName = prop.first
                                                            log2("模块：" + prop.first + (if (prop.second.isNotBlank()) " " + prop.second else "") + " .OK")
                                                        }
                                                        // 抽屉第一行显示模块自己的图标（之前残留的是本软件图标）
                                                        val modIcon = withContext(Dispatchers.IO) { repoReadModuleIcon(dest) }
                                                        if (modIcon != null) termDrawerIcon = modIcon
                                                        moduleInstalling = false
                                                        pickConfirmOk = "安装"
                                                        pickConfirmAccentWord = null
                                                        pickConfirm = "下载完成" to { doInstall() }
                                                    }
                                                }

                                                // 先让抽屉展开，再弹「下载 XXX？」（和改机型一致）
                                                pickConfirm = null
                                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                    runCatching {
                                                        pickConfirmOk = "确定"
                                                        pickConfirmAccentWord = null
                                                        pickConfirm = "下载 " + name0 + " ？" to { startDownload() }
                                                    }
                                                }, 700)
                                            }
                                        }
                                        else -> {
                                            // 改机型：先开终端抽屉，展开后自动弹「设为 X？」（同签名）

                                            // 先弹确认，确定后再走日志抽屉
                                            pickConfirmOk = "确定"
                                            pickConfirmAccentWord = null
                                            pickConfirm = "重置 " + sel to {
                                            // 重置：打开日志抽屉 → 执行 → 结果 → 右上确定弹重启
                                            val appSel = uiPickerAction
                                            termDrawerTitle = sel
                                            // 首行图标 = 该应用图标
                                            runCatching {
                                                val idx2 = uiPicker?.indexOf(sel) ?: -1
                                                termDrawerIcon = uiPickerIcons?.getOrNull(idx2)
                                            }
                                            termDrawer = sel + "\n"
                                            uiScope.launch {
                                                kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                                                // 实时输出：每条删除/修改立即显示
                                                resetLineSink = { line ->
                                                    termDrawer = (termDrawer ?: "") + line + "\n"
                                                }
                                                withContext(Dispatchers.IO) {
                                                    try { appSel?.invoke(sel) } catch (t: Throwable) {}
                                                }
                                                resetLineSink = null
                                                // 严格：以动作自己写进抽屉的 .OK/.NO 为准
                                                val allR = termDrawer ?: ""
                                                val okR = allR.contains(".OK") && !allR.contains(".NO")
                                                termDrawer = (termDrawer ?: "") + "重置 " + sel + (if (okR) " .OK\n" else " .NO\n")
                                                termDrawer = (termDrawer ?: "") + (if (okR) "已完成 .OK\n" else "已完成 .NO\n")
                                                termDrawerConfirm = {
                                                    termDrawerConfirm = null
                                                    pickConfirmOk = "重启"
                                                    pickConfirmAccentWord = "重启"
                                                    pickConfirmAccentColor = 0xFF007AFF
                                                    pickConfirm = "重启完全生效" to {
                                                        uiScope.launch {
                                                            withContext(Dispatchers.IO) {
                                                                rebootMaybeSoft(appCtx)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            }   // pickConfirm to { 结束
                                        }
                                    }
                                }
                                }
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0A84FF)
                        )
                    }
                    val listAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(70)
                        listAlpha.animateTo(1f, tween(200))
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiPickerLoading && pickList.isEmpty() && pickTitle == "超级用户",
                            enter = androidx.compose.animation.fadeIn(tween(120)),
                            exit = androidx.compose.animation.fadeOut(tween(200))
                        ) {
                            DoubleHelixIndicator(size = 28.dp, color = Color(0xFF1C1C1E))
                        }
                        androidx.compose.foundation.lazy.LazyColumn(
                            // 半屏再低一点；内容加载后高度变化走动画（不突兀长高）
                            modifier = Modifier
                                // 列表抽屉加高：约屏幕 80%
                                .heightIn(
                                    min = 200.dp,
                                    // 整体 80%：扣掉标题栏+按钮行（约 44dp）
                                    max = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.80f - 44f).dp
                                )
                                .animateContentSize(animationSpec = tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                                .graphicsLayer { alpha = listAlpha.value }
                        ) {
                            // key 用 索引+名称：不同应用可能同名，只用名称会 Duplicate key 直接崩
                            items(pickList.size, key = { i -> "$i:" + pickList[i] }) { i ->
                                val item = pickList[i]
                                val icon = uiPickerIcons?.getOrNull(i)
                                // 和文件管理器一致的入场：从小到大(0.9→1) + 淡入 + 模糊(3dp→0)，逐行错开
                                val pkAlpha = androidx.compose.runtime.remember(i, item) { androidx.compose.animation.core.Animatable(0f) }
                                val pkScale = androidx.compose.runtime.remember(i, item) { androidx.compose.animation.core.Animatable(0.90f) }
                                androidx.compose.runtime.LaunchedEffect(i, item) {
                                    kotlinx.coroutines.delay((i % 12) * 10L)
                                    kotlinx.coroutines.coroutineScope {
                                        val ease = androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
                                        launch { pkScale.animateTo(1f, tween(520, easing = ease)) }
                                        pkAlpha.animateTo(1f, tween(420, easing = ease))
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .then(
                                            if (pkAlpha.value < 0.98f) Modifier.blur(((1f - pkAlpha.value) * 3f).dp)
                                            else Modifier
                                        )
                                        .graphicsLayer {
                                            alpha = pkAlpha.value
                                            val sc = pkScale.value
                                            scaleX = sc; scaleY = sc
                                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (uiPickerSelected == item) Color(0x4D007AFF)
                                                else Color.Transparent
                                            )
                                            .combinedClickable(
                                                onClick = {
                                                    // 点击只选中（高亮），点顶部「确定」才应用
                                                    uiPickerSelected = item
                                                },
                                                onLongClick = {
                                                    if (pickTitle == "超级用户") {
                                                        val knownPkg = suAppsGlobal.firstOrNull { it.label == item }?.pkg
                                                        uiScope.launch {
                                                            val pkg = withContext(Dispatchers.IO) {
                                                                knownPkg?.takeIf { it.isNotEmpty() } ?: runCatching {
                                                                    appCtx.packageManager.getInstalledApplications(0)
                                                                        .firstOrNull {
                                                                            it.loadLabel(appCtx.packageManager).toString() == item
                                                                        }?.packageName
                                                                }.getOrNull().orEmpty()
                                                            }
                                                            val aid = withContext(Dispatchers.IO) {
                                                                runCatching { readSsaidForPackage(appCtx, pkg) }.getOrDefault("")
                                                            }
                                                            val rootAid = withContext(Dispatchers.IO) {
                                                                runCatching {
                                                                    suNow("settings get secure android_id", 8000L).trim()
                                                                }.getOrDefault("")
                                                            }.let { it ->
                                                                Regex("[0-9a-fA-F]{16}").find(it)?.value ?: it
                                                            }
                                                            val body = "应用：" + item + "\n" +
                                                                "包名：" + pkg.ifBlank { "未找到" } + "\n" +
                                                                "安卓 ID：" + rootAid.ifBlank { "读取失败（root 未授权或系统不允许）" } + "\n" +
                                                                "SSAID：" + aid.ifBlank { "读取失败（需要 root / ABX 工具）" }
                                                            pickConfirmOk = "好"
                                                            pickConfirmAccentWord = null
                                                            pickConfirmSingle = true
                                                            pickConfirm = ("应用信息\u0001" + body) to {
                                                                pickConfirmSingle = false
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                            .padding(horizontal = 16.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        if (icon != null) {
                                            Image(
                                                bitmap = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(29.dp).clip(SmoothCornerShape(8.dp))
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                        }
                                        Text(
                                            // 机型列表：去掉【品牌】前缀
                                            text = if (pickTitle == "选择机型") item.substringAfter("】", item).trim() else item,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 17.sp,
                                            fontFamily = AppFontFamily,
                                            color = Color.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Start
                                        )
                                        // 已授权的应用：行尾蓝色「已签名」
                                        val mk = uiPickerMarks[item]
                                        if (mk != null) {
                                            Text(
                                                text = mk,
                                                fontSize = 12.sp,
                                                color = Color(0xFF007AFF),
                                                modifier = Modifier.padding(start = 6.dp)
                                            )
                                        }
                                    }
                                    if (i < pickList.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp)
                                                .height(0.33.dp)
                                                .background(Color(0x22000000))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }




    // 抽屉终端：用原本的抽屉样式（ModalBottomSheet），只显示输出
    // 新的操作换了标题时重新打开；被清空时复位最小化状态
    androidx.compose.runtime.LaunchedEffect(termDrawerTitle) {
        if (termDrawer != null) termDrawerMinimized = false
    }
    androidx.compose.runtime.LaunchedEffect(termDrawer) {
        if (termDrawer == null) termDrawerMinimized = false
    }
    val td = termDrawer
    if (td != null && !termDrawerMinimized) {
        val termSheetState = androidx.compose.material3.rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        val termScope = androidx.compose.runtime.rememberCoroutineScope()
        val closeTerm = {
            termScope.launch {
                try { termSheetState.hide() } catch (t: Throwable) {}
                // 用户滑掉抽屉时只最小化，继续接收日志但不重新弹出；点灵动岛可恢复
                termDrawerMinimized = true
            }
        }
        // 外部请求收起（带下滑动画）
        // 只在「本次请求」时收：记住已处理的 tick，避免抽屉重新打开时被上次的 tick 立刻关掉

        // 首次组合时不执行收起（否则抽屉一出现就被上一次残留的 tick 关掉 → 表现为"抽屉打不开"）
        var termFirstRun = androidx.compose.runtime.remember { true }
        LaunchedEffect(termHideTick) {
            if (termFirstRun) {
                termFirstRun = false
                lastHandledHideTickGlobal = termHideTick
                return@LaunchedEffect
            }
            if (termHideTick > lastHandledHideTickGlobal) {
                lastHandledHideTickGlobal = termHideTick
                try { termSheetState.hide() } catch (t: Throwable) {}
                termDrawer = null
                termDrawerIcon = null
                termDrawerConfirm = null
            }
        }
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { closeTerm() },
            sheetState = termSheetState,
            scrimColor = Color(0x33000000),
            containerColor = Color.White,
            shape = SmoothCornerShape(12.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            sheetGesturesEnabled = true,
            contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
            dragHandle = null
        ) {
            // 抽屉也要隐藏系统栏：否则系统栏忽隐忽现会让下面的页面上下动
            val sheetView = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(sheetView) } }
          androidx.compose.foundation.layout.Box(
              modifier = Modifier
                  .fillMaxWidth()
                  .shadow(28.dp, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp), clip = false,
                      ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
                  .background(Color.White)
          ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 抽屉终端统一：左边取消，右边确定（无标题）
                    Text(
                        "取消",
                        color = Color(0xFFFF3B30),
                        fontFamily = AppFontFamily,
                        fontSize = 16.sp,
                        modifier = Modifier.clickable { closeTerm() }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    DoubleHelixIndicator(size = 28.dp, color = Color(0xFF1C1C1E))
                    Spacer(modifier = Modifier.weight(1f))
                    val dlgConfirm = termDrawerConfirm
                    if (dlgConfirm != null) {
                        Text(
                            "确定",
                            color = Color(0xFF007AFF),
                            fontFamily = AppFontFamily,
                            fontSize = 16.sp,
                            modifier = Modifier.clickable {
                                termDrawerConfirm = null
                                dlgConfirm()
                            }
                        )
                    } else {
                        Text(
                            "确定",
                            color = Color(0xFF007AFF),
                            fontFamily = AppFontFamily,
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { closeTerm() }
                        )
                    }
                }
                val termListState = androidx.compose.foundation.lazy.rememberLazyListState()
                // 去掉末尾换行产生的空行：否则空行永远被当成“正在运行”显示转圈
                // 隐藏内部用的退出码标记行
                val termLines = td.trimEnd('\n').split("\n").filterNot { it.trim().startsWith("__XYRC=") }
                LaunchedEffect(termLines.size) {
                    try {
                        // 输出很密时用即时滚动（animate 会排队卡顿）
                        termListState.scrollToItem((termLines.size - 1).coerceAtLeast(0))
                    } catch (t: Throwable) {}
                }
                androidx.compose.foundation.lazy.LazyColumn(
                    state = termListState,
                    modifier = Modifier.fillMaxWidth().background(Color.White).height(
                        // 固定高度（整体 73% - 顶栏 44dp），避免内容多少导致时高时低
                        (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.73f - 44f).dp
                    )
                ) {
                    val lines = termLines
                    items(lines.size) { i ->
                        val ln = lines[i]
                        val okMark = ln.endsWith(".OK")
                        val noMark = ln.endsWith(".NO")
                        // 整个抽屉是否已经结束：末行带 .OK/.NO（或“已完成”）就算完成
                        val lastLn = lines.lastOrNull() ?: ""
                        val done = lastLn.endsWith(".OK") || lastLn.endsWith(".NO")
                        // 真实状态：.OK=对号(1)、.NO=错号(2)、未结束时最后一行=转圈(0)，
                        // 其余没有结果标记的行不画任何状态（不假判断）
                        val lineState = when {
                            okMark -> 1
                            noMark -> 2
                            i == lines.lastIndex && !done -> 0
                            else -> -1
                        }
                        // 「已完成」和绿色提示行作为分节点：上面画一条分割线
                        if (ln.startsWith("已完成") || ln.startsWith("▶")) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .height(0.33.dp)
                                    .background(Color(0x33000000))
                            )
                        }
                        // 和文件管理器一致的入场：从小到大(0.90→1) + 淡入 + 模糊(3dp→0)，逐行错开
                        val lineAlpha = remember(i, ln) { androidx.compose.animation.core.Animatable(0f) }
                        val lineScale = remember(i, ln) { androidx.compose.animation.core.Animatable(0.90f) }
                        LaunchedEffect(i, ln) {
                            kotlinx.coroutines.delay((i % 12) * 32L)
                            kotlinx.coroutines.coroutineScope {
                                val ease = androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
                                launch { lineScale.animateTo(1f, tween(520, easing = ease)) }
                                lineAlpha.animateTo(1f, tween(420, easing = ease))
                            }
                        }
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 1.dp)
                                .then(
                                    if (lineAlpha.value < 0.98f) {
                                        Modifier.blur(((1f - lineAlpha.value) * 3f).dp)
                                    } else Modifier
                                )
                                .graphicsLayer {
                                    alpha = lineAlpha.value
                                    val ls = lineScale.value
                                    scaleX = ls
                                    scaleY = ls
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val headIcon = termDrawerIcon
                            if (i == 0 && headIcon != null) {
                                Image(
                                    bitmap = headIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp).clip(SmoothCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            // 图标形变切换（和 Dopamine 步骤项一样：加载中 → 对号/错号）
                            androidx.compose.animation.AnimatedContent(
                                targetState = lineState,
                                transitionSpec = {
                                    (androidx.compose.animation.fadeIn(tween(150)) + androidx.compose.animation.scaleIn(tween(180), initialScale = 0.4f)) togetherWith
                                        (androidx.compose.animation.fadeOut(tween(120)) + androidx.compose.animation.scaleOut(tween(120), targetScale = 0.4f))
                                },
                                label = "lineState"
                            ) { st ->
                                when (st) {
                                    0 -> RingSpinner(size = 14.dp, color = Color(0xFF1C1C1E))
                                    1 -> Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFF007AFF), modifier = Modifier.size(14.dp))
                                    2 -> Icon(Icons.Filled.Error, contentDescription = null, tint = Color(0xFFFF3B30), modifier = Modifier.size(14.dp))
                                    else -> Spacer(modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                // 结果已经用对号/错号图标表示，正文里不再显示 ".OK"/".NO"（多此一举）
                                text = ansiToAnnotated(
                                    (if (okMark || noMark) ln.dropLast(3) else ln)
                                        .replace(".OK", "").replace(".NO", "").trimEnd()
                                ),
                                color = if (ln.startsWith("▶")) Color(0xFF34C759) else Color.Unspecified,
                                fontSize = 13.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
                if (termDrawerInput) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.text.BasicTextField(
                            value = termDrawerCmd,
                            onValueChange = { termDrawerCmd = it },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = SmoothCornerShape(12.dp),
                                    clip = false,
                                    ambientColor = Color(0x44000000),
                                    spotColor = Color(0x44000000)
                                )
                                .clip(SmoothCornerShape(12.dp))
                                .background(Color(0xFFFAFAFC))
                                .border(0.5.dp, Color(0x1F000000), SmoothCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 13.sp, color = Color(0xFF1C1C1E),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "执行",
                            color = Color(0xFF0A84FF),
                            fontSize = 15.sp,
                            modifier = Modifier.clickable {
                                val c = termDrawerCmd.trim()
                                if (c.isNotEmpty()) {
                                    termDrawerCmd = ""
                                    termDrawer = (termDrawer ?: "") + "\$ " + c + "\n"
                                    termScope.launch {
                                        // 抽屉命令走真 PTY（交互 + 颜色）；非阻塞读 + 4 秒静止超时
                                        var done = false
                                        if (PtyExec.isAvailable()) {
                                            val inner = c + "; echo __XYRC=\$?"
                                            val fd = PtyExec.open("su -c \"" + inner.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                                            if (fd >= 0) {
                                                done = true
                                                withContext(Dispatchers.IO) {
                                                    try {
                                                        val b = ByteArray(4096)
                                                        while (true) {
                                                            val n = PtyExec.read(fd, b)
                                                            if (n > 0) {
                                                                val chunk = String(b, 0, n)
                                                                withContext(Dispatchers.Main) {
                                                                    termDrawer = (termDrawer ?: "") + chunk
                                                                }
                                                            } else if (n == 0) break
                                                            else {
                                                                kotlinx.coroutines.delay(30)
                                                                if (!PtyExec.isAlive()) break
                                                            }
                                                        }
                                                    } finally {
                                                        PtyExec.close(fd)
                                                    }
                                                }
                                            }
                                        }
                                        if (!done) {
                                            val out = kotlinx.coroutines.withContext(Dispatchers.IO) {
                                                runCatching { suNow(c + "; echo __XYRC=\$?") }.getOrDefault("")
                                            }
                                            if (out.isNotBlank()) {
                                                termDrawer = (termDrawer ?: "") + out.trimEnd() + "\n"
                                            }
                                        }
                                        termDrawer = (termDrawer ?: "") + (if (xyrcOf(termDrawer ?: "") == 0) "已完成 .OK\n" else "已完成 .NO\n")
                                    }
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
          }
        }
    }

    // 抽屉「确定/取消」的确认弹窗（iOS Alert 样式：文案 + 分割线 + 左红取消/右蓝确定）
    val pc = pickConfirm
    if (pc != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,   // 全屏窗口（否则顶部会露出黑条）
                decorFitsSystemWindows = false
            )
        ) {
            val pop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            val popView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) {
                // 强制窗口铺满：否则个别设备上 Dialog 只按内容大小，遮罩盖不住背景
                runCatching {
                    val w = (popView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                    w?.setLayout(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                applyImmersiveToDialog(popView)
                pop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            // 全屏变暗遮罩（点外面关闭）
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(240.dp)
                        .then(
                            // 刚弹出时模糊，随缩放一起变清晰（和列表入场一致）
                            if (pop.value < 0.995f) {
                                Modifier.blur(((1f - pop.value) * 30f).coerceIn(0f, 4f).dp)
                            } else Modifier
                        )
                        .graphicsLayer {
                            scaleX = pop.value
                            scaleY = pop.value
                            alpha = ((pop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                        }
                        .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                        .clip(SmoothCornerShape(14.dp))
                        .background(IosAlertCardColor)
                        ) {
                val confirmRaw = pc.first
                val explicitSep = confirmRaw.indexOf('\u0001')
                val commaAt = confirmRaw.indexOf('，')
                val splitTitleBody = explicitSep < 0 && commaAt in 1..12 && commaAt < confirmRaw.length - 1
                // 单句也拆成两行：标题取动作前缀，正文保留完整提示
                val spaceAt = confirmRaw.indexOf(' ')
                val titlePrefixes = listOf(
                    "确认删除", "安装", "重置", "签名", "卸载", "重启", "下载", "搜索",
                    "恢复默认", "恢复", "设置", "设为", "删除", "执行", "移动", "复制",
                    "解压", "压缩", "保存", "分享"
                )
                val prefixTitle = titlePrefixes.firstOrNull { confirmRaw.startsWith(it) }
                    ?: if (spaceAt in 1..8) confirmRaw.substring(0, spaceAt) else null
                val confirmTitle = when {
                    explicitSep >= 0 -> confirmRaw.substring(0, explicitSep)
                    splitTitleBody -> confirmRaw.substring(0, commaAt)
                    else -> prefixTitle ?: "提示"
                }
                val confirmBody = if (explicitSep >= 0) confirmRaw.substring(explicitSep + 1)
                    else if (splitTitleBody) confirmRaw.substring(commaAt + 1) else confirmRaw
                Text(
                    text = run {
                        val w = pickConfirmAccentWord
                        androidx.compose.ui.text.buildAnnotatedString {
                            if (w != null && confirmTitle.contains(w)) {
                                val i = confirmTitle.indexOf(w)
                                append(confirmTitle.substring(0, i))
                                pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(pickConfirmAccentColor)))
                                append(w)
                                pop()
                                append(confirmTitle.substring(i + w.length))
                            } else {
                                append(confirmTitle)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                if (confirmBody != null) {
                    if (confirmTitle == "应用信息") {
                        // 应用信息正文逐行渲染，只有包名那一行可点击复制
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
                        ) {
                            confirmBody.split("\n").forEach { line ->
                                val isPkg = line.startsWith("包名：")
                                Text(
                                    text = line,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isPkg) {
                                                Modifier.clickable {
                                                    val pkgCopy = line.removePrefix("包名：").trim()
                                                    if (pkgCopy.isNotEmpty() && pkgCopy != "未找到") {
                                                        runCatching {
                                                            val cm = appCtx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("包名", pkgCopy))
                                                        }
                                                        showIosToast("包名已复制")
                                                    } else {
                                                        showIosToast("没有可复制的包名")
                                                    }
                                                }
                                            } else Modifier
                                        )
                                        .padding(vertical = 1.dp),
                                    fontSize = 13.sp,
                                    color = Color(0xFF3C3C43),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Text(
                            text = run {
                                val w = pickConfirmAccentWord
                                androidx.compose.ui.text.buildAnnotatedString {
                                    if (w != null && confirmBody.contains(w)) {
                                        val i = confirmBody.indexOf(w)
                                        append(confirmBody.substring(0, i))
                                        pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(pickConfirmAccentColor)))
                                        append(w)
                                        pop()
                                        append(confirmBody.substring(i + w.length))
                                    } else {
                                        append(confirmBody)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                            fontSize = 13.sp,
                            color = Color(0xFF3C3C43),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.33.dp)
                        .background(Color(0x33000000))
                )
                // 指定弹窗：单列两行（确认在上、取消在下）；普通弹窗仍为一行
                val tt = pickConfirm?.first ?: ""
                val singleNow = run {
                    // 单按钮只对「失败没有安装必要模块」「已完成」这类弹窗生效；
                    // pickConfirmSingle 是全局状态，弹窗被其他路径关掉时会残留，不能直接信它
                    tt == "搜索完成" || tt == "没有找到内容" ||
                        (pickConfirmSingle && tt.startsWith("应用信息\u0001")) ||
                        (pickConfirmSingle && tt.startsWith("搜索\u0001")) ||
                        (pickConfirmSingle && (tt.contains("失败没有安装必要模块") ||
                            tt.endsWith("已完成") || tt.startsWith("已完成\u0001")))
                }
                val stackedNow = !singleNow && (
                    tt.startsWith("重置\u0001将对 ") ||
                    tt == "完成\u0001所有文件已经清理完成，重启后生效" ||
                    tt.startsWith("删除\u0001确定删除 ")
                )
                fun pickCancelNow() {
                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Reject) }
                    pickConfirm = null
                    if (pickCancelClosesDrawer) termHideTick += 1
                    pickCancelClosesDrawer = false
                }
                fun pickConfirmNow() {
                    val action = pc.second
                    pickConfirm = null
                    pickCancelClosesDrawer = false
                    action()
                }
                if (stackedNow) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable { pickConfirmNow() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pickConfirmOk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable { pickCancelNow() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                        if (!singleNow) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { pickCancelNow() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                            }
                            Box(
                                modifier = Modifier
                                    .width(0.5.dp)
                                    .fillMaxHeight()
                                    .background(Color(0x33000000))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { pickConfirmNow() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pickConfirmOk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                    }
                }
                }
            }
        }
    }

    // 图片/视频预览
    val pv = previewPath
    if (pv != null) {
        val pvLower = pv.lowercase()
        val pvIsVideo = pvLower.endsWith(".mp4") || pvLower.endsWith(".mkv") ||
            pvLower.endsWith(".avi") || pvLower.endsWith(".mov") ||
            pvLower.endsWith(".webm") || pvLower.endsWith(".3gp")
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(200f)
                .background(Color.Black)
                .clickable { previewPath = null },
            contentAlignment = Alignment.Center
        ) {
            if (pvIsVideo) {
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { vctx ->
                        android.widget.VideoView(vctx).apply {
                            val tmp = java.io.File(vctx.cacheDir, "preview_${Math.abs(pv.hashCode())}.mp4")
                            if (!tmp.exists() || !tmp.canRead()) {
                                copyForPreview(pv, tmp)
                            }
                            setVideoURI(android.net.Uri.fromFile(tmp))
                            setOnPreparedListener { mp -> mp.isLooping = true; start() }
                        }
                    },
                    modifier = Modifier.fillMaxSize().padding(vertical = 60.dp)
                )
            } else {
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { vctx ->
                        android.widget.ImageView(vctx).apply {
                            val tmp = java.io.File(vctx.cacheDir, "preview_${Math.abs(pv.hashCode())}.img")
                            if (!tmp.exists() || !tmp.canRead() || tmp.length() == 0L) {
                                copyForPreview(pv, tmp)
                            }
                            // 大图（如 1880×3008 开机动画帧）不能全尺寸解码：会 OOM/解码失败 → 全黑。
                            // 按最大边 2400 降采样解码（MT 也是这么做的）。
                            val bmp = runCatching {
                                val o = android.graphics.BitmapFactory.Options()
                                o.inJustDecodeBounds = true
                                android.graphics.BitmapFactory.decodeFile(tmp.absolutePath, o)
                                var ss = 1
                                while (o.outWidth / ss > 2400 || o.outHeight / ss > 2400) ss *= 2
                                o.inJustDecodeBounds = false
                                o.inSampleSize = ss
                                android.graphics.BitmapFactory.decodeFile(tmp.absolutePath, o)
                            }.getOrNull()
                            if (bmp != null) setImageBitmap(bmp)
                            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    modifier = Modifier.fillMaxSize().padding(vertical = 60.dp)
                )
            }
        }
    }

    // 全屏终端（在模糊层之外，输出清晰）
    if (termFull) {
        TerminalOverlay(
            text = termText,
            input = termInput,
            onInputChange = { termInput = it },
            onRun = { termRun() },
            onExit = {
                termFull = false
                // 等 TerminalOverlay 的退出动画（280ms）走完、岛真正露出来再摇，否则摇晃被盖住看不到
                uiScope.launch {
                    kotlinx.coroutines.delay(320)
                    swayTick += 1
                }
            }
        )
    }

    if (panel) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(60f)
                    .graphicsLayer {
                        val s = 0.25f + 0.75f * panelP.value
                        scaleX = s
                        scaleY = s
                        alpha = panelP.value
                        transformOrigin = TransformOrigin(0.735f, 0.075f)
                    }
            ) {
                ModePanel(
                    onRunExec = { path ->
                        if (path.endsWith(".so")) {
                            selectedFile = path
                            forceSoPanelTick += 1
                        } else {
                            // 直接执行路径文件（和正常点击 sh 完全一样）
                            selectedFile = path
                            swayTick += 1   // 岛摇摆一下（灵动岛反馈）
                            uiScope.launch {
                                kotlinx.coroutines.delay(320)  // 等面板关闭动画结束
                                running = true
                                termText = ""
                                runMessage = null
                                showTerminal = true
                                withContext(Dispatchers.IO) {
                                    try {
                                        fun q3(x2: String) = "'" + x2.replace("'", "'\''") + "'"
                                        val cmd = "export HOME=" + xyWorkRoot + "; export TMPDIR=" + xyWorkRoot + "; " +
                                            "cd " + q3(java.io.File(path).parent ?: "/") + " 2>/dev/null; " +
                                            "chmod 755 " + q3(path) + " 2>/dev/null; " +
                                            "sh " + q3(path) + " 2>&1"
                                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd))
                                        activeProc = pr
                                        pr.inputStream.bufferedReader().useLines { ls ->
                                            ls.forEach { line ->
                                                withContext(Dispatchers.Main) {
                                                    termText = (termText + line + "\n").takeLast(20000)
                                                }
                                            }
                                        }
                                        pr.waitFor()
                                    } catch (t: Throwable) {
                                        withContext(Dispatchers.Main) {
                                            termText += "执行失败: " + (t.message ?: "") + "\n"
                                        }
                                    }
                                }
                                activeProc = null
                                running = false
                            }
                        }
                    },
                    onDismiss = {
                    uiScope.launch {
                        panelP.animateTo(0f, tween(280, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                        panel = false
                    }
                })
            }
        }
    if (editPath != null) {
        var editFontScale by remember { mutableStateOf(1f) }
        var findQ by remember { mutableStateOf("") }
        var findIdx by remember { mutableStateOf(0) }
        var editView by remember { mutableStateOf<android.widget.EditText?>(null) }
        var soraEditor by remember { mutableStateOf<io.github.rosemoe.sora.widget.CodeEditor?>(null) }
        // 编辑界面进入/退出：从灵动岛「编辑」按钮位置缩放展开 + 淡入淡出
        val editEnter = remember { androidx.compose.animation.core.Animatable(0f) }
        // 所有文件统一走 Sora Editor 的按行虚拟化渲染（MT 式编辑页）
        val useVirtualEditor = true
        // 保留原来的进入/退出动画；只在动画期间挂 graphicsLayer
        var editAnimationLayer by remember { mutableStateOf(true) }
        val editRootView = androidx.compose.ui.platform.LocalView.current
        val editOrigin = remember {
            if (editRootView.width > 0 && EditAnimOrigin.xPx >= 0f && EditAnimOrigin.yPx >= 0f) {
                Offset(
                    (EditAnimOrigin.xPx / editRootView.width.toFloat()).coerceIn(0f, 1f),
                    (EditAnimOrigin.yPx / editRootView.height.toFloat()).coerceIn(0f, 1f)
                )
            } else Offset(0.5f, 0.075f)
        }
        val editScope = rememberCoroutineScope()
        var editClosing by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            editEnter.animateTo(
                1f,
                animationSpec = tween(420, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            )
            editAnimationLayer = false
        }
        val closeEdit: () -> Unit = {
            if (!editClosing) {
                editClosing = true
                editAnimationLayer = true
                editScope.launch {
                    editEnter.animateTo(
                        0f,
                        animationSpec = tween(280, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                    )
                    editPath = null
                    // 释放大文件内容引用
                    try { soraEditor?.release() } catch (t: Throwable) {}
                    soraEditor = null
                    editView = null
                    editText = ""
                    // 下次从其他入口打开编辑时回到默认位置，避免沿用上一次按钮坐标
                    EditAnimOrigin.xPx = -1f
                    EditAnimOrigin.yPx = -1f
                }
            }
        }
        // 查找：高亮 + 滚动定位（小文件用 EditText，大文件用 Sora 内置搜索）
        val doFind: () -> Unit = {
            val se = soraEditor
            if (se != null) {
                if (findQ.isNotEmpty()) {
                    try {
                        se.searcher.search(findQ, io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(false, false))
                    } catch (t: Throwable) {}
                }
            } else {
            val et = editView
            if (et != null && findQ.isNotEmpty()) {
                val text = et.text
                val ms = findAllMatches(text.toString(), findQ)
                text.getSpans(0, text.length, android.text.style.BackgroundColorSpan::class.java)
                    .forEach { text.removeSpan(it) }
                ms.forEachIndexed { i, r ->
                    text.setSpan(
                        android.text.style.BackgroundColorSpan(
                            if (i == findIdx.coerceIn(0, ms.size - 1)) 0xFFAF52DE.toInt() else 0x66FFCC00
                        ),
                        r.first, r.second, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
                if (ms.isNotEmpty()) {
                    val r = ms[findIdx.coerceIn(0, ms.size - 1)]
                    // setSelection 会自动把光标滚到可见区域（比手动 scrollTo 可靠）
                    et.post {
                        try { et.setSelection(r.first) } catch (t: Throwable) {}
                        val layout = et.layout
                        if (layout != null) {
                            et.scrollTo(0, (layout.getLineTop(layout.getLineForOffset(r.first)) - et.height / 3).coerceAtLeast(0))
                        }
                    }
                }
            }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (editAnimationLayer) {
                        Modifier.graphicsLayer {
                            val p = editEnter.value
                            val sc = 0.25f + 0.75f * p
                            scaleX = sc
                            scaleY = sc
                            alpha = p
                            transformOrigin = TransformOrigin(editOrigin.x, editOrigin.y)
                        }
                    } else Modifier
                )
                .background(Color(0x33000000))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) { }
                .imePadding()
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "编辑 " + (editPath ?: "").substringAfterLast('/'),
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    androidx.compose.foundation.text.BasicTextField(
                        value = findQ,
                        onValueChange = { findQ = it; findIdx = 0 },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
                        modifier = Modifier
                            .width(110.dp)
                            .clip(SmoothCornerShape(6.dp))
                            .background(Color(0x33FFFFFF))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                    Text(
                        "确认",
                        color = Color(0xFF007AFF),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val se = soraEditor
                                if (se != null) {
                                    if (findQ.isNotEmpty()) {
                                        try {
                                            se.searcher.search(findQ, io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(false, false))
                                            uiScope.launch {
                                                kotlinx.coroutines.delay(180)
                                                runCatching { se.searcher.gotoNext() }
                                            }
                                        } catch (t: Throwable) {}
                                    }
                                } else {
                                    val et = editView
                                    if (et != null) {
                                        val ms = findAllMatches(et.text.toString(), findQ)
                                        if (ms.isNotEmpty()) findIdx = (findIdx + 1).coerceAtMost(ms.size - 1)
                                    }
                                    doFind()
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 3.dp)
                    )
                    Text(
                        "上一个",
                        color = Color(0xFFAAAAAA),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val se = soraEditor
                                if (se != null) {
                                    if (findQ.isNotEmpty()) {
                                        try {
                                            se.searcher.search(findQ, io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(false, false))
                                            uiScope.launch {
                                                kotlinx.coroutines.delay(180)
                                                runCatching { se.searcher.gotoPrevious() }
                                            }
                                        } catch (t: Throwable) {}
                                    }
                                } else {
                                    val et = editView
                                    if (et != null) {
                                        val ms = findAllMatches(et.text.toString(), findQ)
                                        if (ms.isNotEmpty()) findIdx = (findIdx - 1 + ms.size) % ms.size
                                    }
                                    doFind()
                                }
                            }
                            .padding(horizontal = 3.dp, vertical = 3.dp)
                    )
                    Text(
                        "下一个",
                        color = Color(0xFFAAAAAA),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val se = soraEditor
                                if (se != null) {
                                    if (findQ.isNotEmpty()) {
                                        try {
                                            se.searcher.search(findQ, io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(false, false))
                                            uiScope.launch {
                                                kotlinx.coroutines.delay(180)
                                                runCatching { se.searcher.gotoNext() }
                                            }
                                        } catch (t: Throwable) {}
                                    }
                                } else {
                                    val et = editView
                                    if (et != null) {
                                        val ms = findAllMatches(et.text.toString(), findQ)
                                        if (ms.isNotEmpty()) findIdx = (findIdx + 1) % ms.size
                                    }
                                    doFind()
                                }
                            }
                            .padding(horizontal = 3.dp, vertical = 3.dp)
                    )
                    Text(
                        text = "取消",
                        color = Color(0xFFAAAAAA),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { closeEdit() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "保存",
                        color = Color(0xFF007AFF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable {
                                val target = editPath
                                val saveText = soraEditor?.text?.toString() ?: editView?.text?.toString() ?: editText
                                if (target != null) {
                                    uiScope.launch {
                                        var saved = false
                                        withContext(Dispatchers.IO) {
                                            val tmp = java.io.File(
                                                appCtx.cacheDir,
                                                "edit_save_" + System.nanoTime() + ".tmp"
                                            )
                                            try {
                                                // 不再把整个大文件 base64 塞进命令行参数；先写临时文件再 root 覆盖
                                                java.io.FileOutputStream(tmp).use { it.write(saveText.toByteArray()) }
                                                val r = suNow(
                                                    "cat " + shq(tmp.absolutePath) + " > " + shq(target) +
                                                        " && echo __XY_SAVED__",
                                                    60000L
                                                )
                                                saved = r.contains("__XY_SAVED__")
                                            } catch (t: Throwable) {
                                            } finally {
                                                runCatching { tmp.delete() }
                                            }
                                        }
                                        refreshTick += 1
                                        // 保存后留在编辑界面，用界面轻提示反馈
                                        showIosToast(if (saved) "已保存" else "保存失败")
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                // 大文件：Sora Editor 按行虚拟化渲染，只排版可见区域；小文件保留原 EditText
                if (useVirtualEditor) {
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { vctx ->
                            val ed = io.github.rosemoe.sora.widget.CodeEditor(vctx)
                            ed.setTypefaceText(android.graphics.Typeface.MONOSPACE)
                            ed.setTextSize(12f * editFontScale)
                            ed.setLineNumberEnabled(true)
                            ed.setPinLineNumber(true)
                            ed.setHighlightCurrentLine(false)
                            val scheme = io.github.rosemoe.sora.widget.schemes.EditorColorScheme()
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.WHOLE_BACKGROUND,
                                android.graphics.Color.TRANSPARENT
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.LINE_NUMBER_BACKGROUND,
                                android.graphics.Color.TRANSPARENT
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.TEXT_NORMAL,
                                android.graphics.Color.parseColor("#1C1C1E")
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.LINE_NUMBER,
                                android.graphics.Color.parseColor("#991C1C1E")
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.LINE_NUMBER_CURRENT,
                                android.graphics.Color.parseColor("#991C1C1E")
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.SELECTED_TEXT_BACKGROUND,
                                0xFFAF52DE.toInt()
                            )
                            scheme.setColor(
                                io.github.rosemoe.sora.widget.schemes.EditorColorScheme.MATCHED_TEXT_BACKGROUND,
                                0x66FFCC00
                            )
                            ed.setColorScheme(scheme)
                            try {
                                ed.setText(editText)
                            } catch (e: OutOfMemoryError) {
                                runCatching { ed.release() }
                            }
                            soraEditor = ed
                            ed.post { editText = "" }
                            ed
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onRelease = { v ->
                            if (soraEditor === v) {
                                soraEditor = null
                                runCatching { v.release() }
                            }
                        }
                    )
                } else {
                // 原生 EditText：小文件保留原编辑能力
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { vctx ->
                        // 行号直接画在 EditText 自己的 onDraw 里，用同一个 Layout 的
                        // line baseline 定位：之前用独立 TextView 做行号栏，两个 View
                        // 的字体回退行高/度量不一致，会出现行号整体偏上、对不齐。
                        val numPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            typeface = android.graphics.Typeface.MONOSPACE
                            color = android.graphics.Color.parseColor("#991C1C1E")
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                        val et = object : android.widget.EditText(vctx) {
                            var gutterW = 0
                            // 大文件下不能在每次 onTextChanged/onDraw 里 text.toString() 重扫全文；
                            // 行数只按增删的字数增量维护，刷新行号栏只算宽度。
                            var lineCountCached = 1
                            var removedNewlines = 0
                            fun refreshGutter() {
                                val lineCount = lineCountCached.coerceAtLeast(1)
                                val digits = lineCount.toString().length.coerceAtLeast(1)
                                numPaint.textSize = textSize
                                val need = (12f + numPaint.measureText("9".repeat(digits)) + 12f).toInt()
                                if (need != gutterW) {
                                    gutterW = need
                                    setPadding(gutterW + 10, 10, 10, 10)
                                }
                            }
                            fun recountAllLines(src: CharSequence? = null) {
                                val t = src ?: text
                                var n = 1
                                for (i in 0 until t.length) if (t[i] == '\n') n++
                                lineCountCached = n
                            }
                            override fun onDraw(canvas: android.graphics.Canvas) {
                                val lay = layout
                                if (lay == null || gutterW <= 0) {
                                    super.onDraw(canvas)
                                    return
                                }
                                val vx = scrollX
                                val vy = scrollY
                                val padTop = compoundPaddingTop
                                // 行号固定贴在可视区左侧，不随正文横向滚动
                                canvas.save()
                                canvas.clipRect(vx, vy, vx + gutterW, vy + height)
                                numPaint.textSize = textSize
                                val first = lay.getLineForVertical((vy - padTop).coerceAtLeast(0))
                                val last = lay.getLineForVertical((vy + height - padTop).coerceAtLeast(0))
                                val nx = vx + gutterW - 12f
                                for (i in first..last) {
                                    canvas.drawText(
                                        (i + 1).toString(),
                                        nx,
                                        (padTop + lay.getLineBaseline(i)).toFloat(),
                                        numPaint
                                    )
                                }
                                canvas.restore()
                                // 正文裁在行号栏右侧，避免横向滚动时压到行号上
                                canvas.save()
                                canvas.clipRect(vx + gutterW, vy, vx + width, vy + height)
                                super.onDraw(canvas)
                                canvas.restore()
                            }
                        }
                        et.apply {
                            editView = this
                            // 允许长按选择/复制/粘贴
                            isLongClickable = true
                            setTextIsSelectable(true)
                            // 禁用输入法的"全屏提取编辑框"，直接在当前界面内联输入
                            setImeOptions(
                                android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI or
                                    android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN or
                                    android.view.inputmethod.EditorInfo.IME_ACTION_NONE
                            )
                            setRawInputType(
                                android.text.InputType.TYPE_CLASS_TEXT or
                                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                                    android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                            )
                            // 双指缩放字号（Compose 手势被 AndroidView 拦截，这里用原生检测）
                            // 缩放：过程中只做 scaleX/scaleY 视觉预览（GPU 变换，不触发重新布局），
                            // 松手才真正改 textSize —— 大文件下每帧改字号会卡死
                            // 用 lambda 而不是局部函数：匿名 ScaleGestureDetector 里捕获不到局部函数
                            var tmpScale = 1f
                            val selfEdit = this
                            val sg = android.view.ScaleGestureDetector(vctx,
                                object : android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                                    override fun onScale(d: android.view.ScaleGestureDetector): Boolean {
                                        tmpScale *= d.scaleFactor
                                        // 缩放过程中只改变 View 的 GPU 变换，不修改 textSize，不触发大文件重新排版
                                        val target = (editFontScale * tmpScale).coerceIn(0.5f, 3f)
                                        val visual = (target / editFontScale).coerceIn(0.2f, 4f)
                                        selfEdit.pivotX = d.focusX
                                        selfEdit.pivotY = d.focusY
                                        selfEdit.scaleX = visual
                                        selfEdit.scaleY = visual
                                        return true
                                    }
                                    override fun onScaleEnd(d: android.view.ScaleGestureDetector) {
                                        // 松手才真正落盘新的字号，只重排一次
                                        editFontScale = (editFontScale * tmpScale).coerceIn(0.6f, 3f)
                                        tmpScale = 1f
                                        selfEdit.scaleX = 1f
                                        selfEdit.scaleY = 1f
                                        selfEdit.textSize = 12f * editFontScale
                                        selfEdit.refreshGutter()
                                    }
                                })
                            setOnTouchListener { v, ev ->
                                sg.onTouchEvent(ev)
                                false
                            }
                            setTextColor(android.graphics.Color.parseColor("#1C1C1E"))
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            // 不折行：长行横向滚动，一行正文 = 一个行号
                            setHorizontallyScrolling(true)
                            setHorizontalScrollBarEnabled(false)
                            textSize = 12f * editFontScale
                            typeface = android.graphics.Typeface.MONOSPACE
                            includeFontPadding = false
                            setFallbackLineSpacing(false)
                            setLineSpacing(0f, 1f)
                            gravity = android.view.Gravity.TOP or android.view.Gravity.START
                            // 先把字号、等宽字体、不折行等全部配置好再 setText：
                            // 否则每改一个属性都会让 3MB 文本重新测一遍，点编辑直接卡死。
                            val seed = editText
                            recountAllLines(seed)
                            refreshGutter()
                            var seedOom = false
                            try {
                                setText(seed)
                            } catch (e: OutOfMemoryError) {
                                seedOom = true
                            }
                            if (seedOom) {
                                post {
                                    if (editView === this) {
                                        editView = null
                                        editPath = null
                                        editText = ""
                                        showIosToast("文件过大，无法编辑")
                                    }
                                }
                            } else {
                                // 大文件已经进入 EditText 的内部 Editable，释放 Compose 里那份 String
                                post { editText = "" }
                            }
                            // 编辑中不同步状态（会触发重组跳顶），保存时再取
                            addTextChangedListener(object : android.text.TextWatcher {
                                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                                    var n = 0
                                    if (s != null) {
                                        val end = (a + b).coerceAtMost(s.length)
                                        for (i in a until end) if (s[i] == '\n') n++
                                    }
                                    removedNewlines = n
                                }
                                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                                    var n = 0
                                    if (s != null) {
                                        val end = (a + c).coerceAtMost(s.length)
                                        for (i in a until end) if (s[i] == '\n') n++
                                    }
                                    lineCountCached = (lineCountCached - removedNewlines + n).coerceAtLeast(1)
                                    removedNewlines = 0
                                    refreshGutter()
                                }
                                override fun afterTextChanged(s: android.text.Editable?) {}
                            })
                        }
                        et
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                }
            }
        }
    }
    }
    }   // CompositionLocalProvider（LocalTextStyle=Inter）结束
    }   // MaterialTheme（全局 Inter 字体）结束
}



// 重新把当前 Activity 窗口设为沉浸式（ModalBottomSheet 打开时会重置系统栏）
private fun reapplyImmersiveActivity(view: android.view.View) {
    try {
        val act = (view.context as? android.app.Activity) ?: return
        val w = act.window
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(w, false)
        androidx.core.view.WindowCompat.getInsetsController(w, view).apply {
            hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    } catch (t: Throwable) {}
}


// 弹窗出现：轻微振动（音效已移除）
// 弹窗出现：轻微振动（音效已移除）
private fun playPopupFx(ctx: android.content.Context) {
    try {
        val vib = ctx.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        if (vib != null && vib.hasVibrator()) {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                vib.vibrate(android.os.VibrationEffect.createOneShot(18, 60))
            } else {
                @Suppress("DEPRECATION") vib.vibrate(18)
            }
        }
    } catch (t: Throwable) {}
}

// SUSFS 开机脚本：加载 LKM + 应用已保存的隐藏目录（不生成任何模块）
private fun susfsBootScriptText(): String {
    return "#!/system/bin/sh\n" +
        "SRC=/data/adb/loader/susfs_guard_lkm.ko\n" +
        "[ -f \"\$SRC\" ] || exit 0\n" +
        "[ -d /sys/module/susfs_guard_lkm ] && exit 0\n" +
        "[ -e /proc/susfs_path ] && exit 0\n" +
        "KSUD=/data/adb/ksu/bin/ksud\n" +
        "[ -x \"\$KSUD\" ] || KSUD=/data/adb/ksud\n" +
        "[ -x \"\$KSUD\" ] || exit 1\n" +
        "\"\$KSUD\" insmod \"\$SRC\" >> /data/adb/susfs_load.log 2>&1\n" +
        // 应用已经保存的隐藏目录（sus_paths，分号分隔）
        "P=\$(\"\$KSUD\" susfs config get sus_paths 2>/dev/null)\n" +
        "echo \"\$P\" | tr ';' '\\n' | while IFS= read -r x; do [ -n \"\$x\" ] && \"\$KSUD\" susfs add-sus-path \"\$x\" >> /data/adb/susfs_load.log 2>&1; done\n"
}

// 重启方式菜单弹窗（之前接好的那套，样式同 240dp 弹窗）
@androidx.compose.runtime.Composable
private fun RebootMenuDialog(
    entries: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onPick: (Pair<String, String>) -> Unit
) {
    val pop = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.92f) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        // 必须在 Dialog 内容里取 LocalView，才能找到 Dialog 自己的窗口并把系统 dim 清零；
        // 之前取在外面，applyImmersiveToDialog 找不到 DialogWindowProvider，
        // 弹窗保留系统默认暗化 + 自己的 0x33000000 遮罩 → 比其他弹窗更黑。
        val popView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.LaunchedEffect(Unit) {
            runCatching { applyImmersiveToDialog(popView) }
            pop.animateTo(1f, androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().background(Color(0x33000000)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .width(240.dp)
                    .graphicsLayer {
                        scaleX = pop.value; scaleY = pop.value
                        alpha = ((pop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(20.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "重启至？",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                entries.forEach { entry ->
                    val label = entry.first
                    Box(
                        modifier = Modifier.fillMaxWidth().height(44.dp).clickable { onPick(entry) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, fontSize = 16.sp, color = Color(0xFF1C1C1E))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable { onDismiss() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// 让 Dialog 自己的窗口也保持沉浸式（否则弹窗出现时会唤出系统栏）
// 只把 Dialog 窗口的 dim 设成 20%（用于没有自己画遮罩的弹窗）
@androidx.compose.runtime.Composable
private fun DialogDim20() {
    val dv = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        runCatching {
            var x: android.view.View? = dv
            while (x != null) {
                val prov = x as? androidx.compose.ui.window.DialogWindowProvider
                if (prov != null) {
                    val w = prov.window
                    w?.setDimAmount(0.2f)
                    // 带输入框的弹窗：键盘弹出时窗口上移，避免被输入法窗口压住
                    w?.setSoftInputMode(
                        android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN or
                            android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED
                    )
                    break
                }
                x = x.parent as? android.view.View
            }
        }
    }
}

/** 低版本没有系统窗口模糊时：截当前界面 → 缩小 → 盒式模糊，作为 Dialog 窗口背景。 */
private fun applyImmersiveToDialog(view: android.view.View) {
    try {
        // 1) Dialog 自己的窗口（必须单独设，Dialog window 不继承 Activity）
        //    从 view 向上找 DialogWindowProvider（有的 Compose 版本 view 本身就是/父级才挂）
        var w: android.view.Window? = null
        run {
            var x: android.view.View? = view
            while (x != null) {
                val prov = x as? androidx.compose.ui.window.DialogWindowProvider
                if (prov != null) { w = prov.window; break }
                x = x.parent as? android.view.View
            }
        }
        if (w != null) {
            // 固定尺寸 + 居中：系统栏隐显不再重排（避免弹窗上下跳）
            w.setLayout(
                android.view.WindowManager.LayoutParams.MATCH_PARENT,
                android.view.WindowManager.LayoutParams.MATCH_PARENT
            )
            w.setGravity(android.view.Gravity.CENTER)
            w.setDimAmount(0f)
            w.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
            w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            // 允许 Dialog 绘到状态栏/导航栏区域（否则系统栏重算会露出黑块）
            w.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    android.view.WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR
            )
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(w, false)
            androidx.core.view.WindowCompat.getInsetsController(w, w.decorView).apply {
                hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior =
                    androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        // 2) Activity 窗口（Dialog 透明时，底下 Activity 的栏仍会露出来）
        try {
            var c: android.content.Context? = view.context
            while (c != null && c !is android.app.Activity) c = (c as? android.content.ContextWrapper)?.baseContext
            val act = c as? android.app.Activity
            if (act != null) {
                val aw = act.window
                @Suppress("DEPRECATION")
                aw.decorView.systemUiVisibility = (
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                        android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
                androidx.core.view.WindowCompat.setDecorFitsSystemWindows(aw, false)
                androidx.core.view.WindowCompat.getInsetsController(aw, aw.decorView).apply {
                    hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                    systemBarsBehavior =
                        androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
        } catch (t: Throwable) {}
    } catch (t: Throwable) {}
}

@OptIn(ExperimentalFoundationApi::class)
/** Render ANSI SGR colors (MT-style) inside our terminal panel. */
private fun ansiAnnotated(src: String): androidx.compose.ui.text.AnnotatedString {
    val b = androidx.compose.ui.text.AnnotatedString.Builder()
    var color = Color.White
    var i = 0
    while (i < src.length) {
        val c = src[i]
        if (c == '\u001B') {
            // ESC 序列：CSI(ESC[)、OSC(ESC])、其他
            if (i + 1 < src.length) {
                val n = src[i + 1]
                if (n == '[') {
                    // CSI：ESC [ 参数 最终字节(0x40-0x7E)
                    var j = i + 2
                    while (j < src.length && src[j] !in '\u0040'..'\u007E') j++
                    if (j < src.length) {
                        val fin = src[j]
                        val params = src.substring(i + 2, j)
                        if (fin == 'm') {
                            // 按分号逐个解析：脚本里常见的是 0;32、1;31 这类组合码，
                            // 只认单独的 "32" 会导致整段输出变回白色
                            val parts = if (params.isEmpty()) listOf("0") else params.split(';')
                            var k = 0
                            while (k < parts.size) {
                                val v = parts[k].toIntOrNull()
                                if (v == null) {
                                    k++
                                    continue
                                }
                                when (v) {
                                    0, 39 -> color = Color.White
                                    30 -> color = Color(0xFF6B6B6B)   // 暗底上黑色改成深灰，避免完全看不见
                                    31 -> color = Color(0xFFFF3B30)
                                    32 -> color = Color(0xFF34C759)
                                    33 -> color = Color(0xFFFFCC00)
                                    34 -> color = Color(0xFF007AFF)
                                    35 -> color = Color(0xFFFF2D95)
                                    36 -> color = Color(0xFF32ADE6)
                                    37 -> color = Color.White
                                    90 -> color = Color(0xFF8E8E93)
                                    91 -> color = Color(0xFFFF6961)
                                    92 -> color = Color(0xFF34C759)
                                    93 -> color = Color(0xFFFFD60A)
                                    94 -> color = Color(0xFF007AFF)
                                    95 -> color = Color(0xFFFF2D95)
                                    96 -> color = Color(0xFF32ADE6)
                                    97 -> color = Color.White
                                    38, 48 -> {
                                        // 38;5;n / 48;5;n（256色）或 38;2;r;g;b（真彩）：跳过参数，不让后面的数字被误当颜色码
                                        if (k + 2 < parts.size && parts[k + 1] == "5") {
                                            k += 3
                                            continue
                                        }
                                        if (k + 4 < parts.size && parts[k + 1] == "2") {
                                            k += 5
                                            continue
                                        }
                                    }
                                }
                                k++
                            }
                        }
                        i = j + 1
                        continue
                    }
                    i = src.length
                    continue
                } else if (n == ']') {
                    // OSC：ESC ] ... BEL 或 ESC \
                    var j = i + 2
                    while (j < src.length) {
                        if (src[j] == '\u0007') { j++; break }
                        if (src[j] == '\u001B' && j + 1 < src.length && src[j + 1] == '\\') { j += 2; break }
                        j++
                    }
                    i = j
                    continue
                } else {
                    // 其他 ESC 序列（2 字符）
                    i += 2
                    continue
                }
            }
            i++
            continue
        }
        if (c == '\r') { i++; continue }   // 回车忽略
        // 普通字符（按当前颜色）
        val runStart = i
        while (i < src.length && src[i] != '\u001B' && src[i] != '\r') i++
        b.pushStyle(androidx.compose.ui.text.SpanStyle(color = color))
        b.append(src.substring(runStart, i))
        b.pop()
    }
    return b.toAnnotatedString()
}


/**
 * 仿 Dopamine 的首页：模糊背景 + 大标题 + 深色玻璃卡片菜单 + 底部状态。
 * 从胶囊左边的 App 图标进入。
 */
@Composable
private fun DopamineScreen(
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onFlashKernel: () -> Unit = {},
    onReboot: () -> Unit = {}
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // 这个界面也隐藏系统栏（沉浸）：系统栏一直在/不在，弹窗开合都不会让页面动
    val sbView = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val act = xyFindActivity(sbView.context)
        // 按可用高度判断会不会被挤压：横屏高度放不下首页内容（手机横屏/小屏）就竖屏；
        // 平板横屏高度够用就保持横屏。首页内容大约需要 640dp 高度。
        val cfg = sbView.context.resources.configuration
        val needsPortrait = cfg.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE &&
            cfg.screenHeightDp < 640
        // 退出后恢复原来的方向（文件管理器/其它界面保持横屏）
        val prevOrientation = act?.requestedOrientation
        if (needsPortrait) {
            runCatching {
                act?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        val w = act?.window
        if (w != null) {
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(w, false)
            androidx.core.view.WindowCompat.getInsetsController(w, w.decorView)
                .hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
        // 退出不动系统栏：文件管理器本来就是沉浸（隐藏）状态，
        // 之前这里 show(systemBars()) 会把主界面的通知栏/导航栏放出来
        onDispose {
            if (needsPortrait) {
                runCatching {
                    act?.requestedOrientation = if (prevOrientation == null ||
                        prevOrientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    ) android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else prevOrientation
                }
            }
        }
    }
    // 系统栏会被弹窗隐藏（insets 变化），页面不能跟着动：记住正常的状态栏高度，用固定 padding
    val densDp = androidx.compose.ui.platform.LocalDensity.current
    val liveBarTop = androidx.compose.foundation.layout.WindowInsets.statusBars.getTop(densDp)
    // 只取页面第一次组合时的值：之后系统栏（弹窗/抽屉出现时）隐显不会再改 padding
    val fixedBarTop = remember { androidx.compose.runtime.mutableIntStateOf(liveBarTop) }
    // 进入动画：学分岛的（缩放 0.55→1 + 淡入，spring 0.7/130）；退出反向
    val enter = remember { androidx.compose.animation.core.Animatable(0f) }
    val doScope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(Unit) {
        enter.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 130f))
    }
    val animatedClose: () -> Unit = {
        doScope.launch {
            runCatching { enter.animateTo(0f, tween(150)) }
            onClose()
        }
    }
    // 用 KSU 原版的检测（是否已安装内核 + 工作中），不再自己 su -c id
    var rooted by remember { mutableStateOf(false) }
    // 首页第三行：内核版本检测（当前内核 KSU 版本 vs APK 内置 ko 版本）
    var kernelChecked by remember { mutableStateOf(false) }
    var kernelVer by remember { mutableStateOf(0) }
    var embeddedVer by remember { mutableStateOf<Int?>(null) }
    // 有更新可用：1) UAPI 版本不匹配（需要更新内核/管理器） 2) 内核 ko 版本 != APK 内置 ko 版本（我们重编了内核）
    var verMismatch by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val isMgr = runCatching { me.weishu.kernelsu.Natives.isManager }.getOrDefault(false)
        rooted = isMgr
        // APK 内置 ko 的版本（每次重编内核才更新）
        val embedded = runCatching {
            ctx.assets.open("lkm/lkm_version.txt").bufferedReader().use { it.readLine().trim().toInt() }
        }.getOrNull()
        embeddedVer = embedded
        val kver = runCatching { me.weishu.kernelsu.Natives.version }.getOrDefault(0)
        kernelVer = kver
        verMismatch = runCatching {
            val mgrVer = com.tencent.THY.BuildConfig.VERSION_CODE
            isMgr && (
                me.weishu.kernelsu.Natives.kernelUAPIVersion != me.weishu.kernelsu.Natives.managerUAPIVersion ||
                (embedded != null && kver != embedded) ||
                (kver != 0 && kver != mgrVer) ||
                (kver != 0 && mgrVer < kver)
            )
        }.getOrDefault(false)
        kernelChecked = true
        android.util.Log.e("XY", "ksu isManager=" + isMgr + " kernelUAPI=" + me.weishu.kernelsu.Natives.kernelUAPIVersion + " managerUAPI=" + me.weishu.kernelsu.Natives.managerUAPIVersion + " kernelVer=" + kver + " embeddedKo=" + embedded + " mismatch=" + verMismatch)
    }
    // SUSFS 状态：ksud susfs status（SukiSU ksud 才有这个命令）
    var susfsEnabled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val r = runCatching {
            val ksud = ctx.applicationInfo.nativeLibraryDir + "/libthyk.so"
            val cmd = ksud + " susfs status"
            val pr = ProcessBuilder(suBin(), "-c", cmd).redirectErrorStream(true).start()
            val out = pr.inputStream.bufferedReader().readText(); pr.waitFor()
            android.util.Log.e("XY", "susfs check cmd=" + cmd + " code=" + pr.exitValue() + " out=" + out.trim().take(120))
            out.trim()
        }.onFailure { android.util.Log.e("XY", "susfs check failed: " + it) }.getOrDefault("")
        susfsEnabled = r.equals("true", ignoreCase = true)
        // SUSFS 已启用 → 确保开机脚本（LKM + 应用 sus_paths）存在且是最新版；不生成模块
        if (susfsEnabled) {
            runCatching {
                withContext(Dispatchers.IO) {
                    val she = susfsBootScriptText()
                    val cmd = "mkdir -p /data/adb/post-fs-data.d; printf '%s' '" + she.replace("'", "'\\''") +
                        "' > /data/adb/post-fs-data.d/99-susfs-guard-lkm.sh; chmod 755 /data/adb/post-fs-data.d/99-susfs-guard-lkm.sh"
                    ProcessBuilder(suBin(), "-c", cmd).redirectErrorStream(true).start().waitFor()
                }
            }
        }
        android.util.Log.e("XY", "susfs status raw=[" + r.take(80) + "] enabled=" + susfsEnabled)
    }
    androidx.compose.foundation.layout.Box(
        // 必须盖在最上层（胶囊/面板都在它前面）
        // 并且要吃掉触摸：否则点空白会穿透到下面的文件列表
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f)
            .graphicsLayer {
                val p = enter.value
                alpha = p.coerceIn(0f, 1f)
                val sc = 0.55f + 0.45f * p
                scaleX = sc
                scaleY = sc
                val ox = if (sbView.width > 0 && HomeAnimOrigin.xPx >= 0f)
                    (HomeAnimOrigin.xPx / sbView.width.toFloat()).coerceIn(0f, 1f) else 0.735f
                val oy = if (sbView.height > 0 && HomeAnimOrigin.yPx >= 0f)
                    (HomeAnimOrigin.yPx / sbView.height.toFloat()).coerceIn(0f, 1f) else 0.075f
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(ox, oy)
            }
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { animatedClose() }   // 点空白区域 → 返回
    ) {
        // 背景：粉色渐变图（Crop 铺满）+ 轻微模糊；底下垫黑
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = me.weishu.kernelsu.R.drawable.dopamine_bg),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(18.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle)
            )
            // 不压暗（之前 25% 黑让四周发暗）
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = with(densDp) { fixedBarTop.intValue.toDp() })
                .padding(horizontal = 22.dp)
        ) {
            Spacer(modifier = Modifier.height(102.dp))   // ≈14.6% 屏高
            // 大标题
            Text(
                text = "Emperor",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                // 第二行：内核版本（和卡片同宽同左边界）
                text = "Kernel " + (System.getProperty("os.version") ?: ""),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xCCFFFFFF),
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .align(Alignment.CenterHorizontally)
            )
            // 第三行：内核版本检测（当前内核版本 vs APK 内置最新内核版本）
            val kernelLine = when {
                !kernelChecked -> "内核版本：检测中…"
                !rooted -> "内核版本：未激活"
                kernelVer == 0 -> "内核版本：未知"
                verMismatch -> {
                    val target = embeddedVer?.takeIf { it != kernelVer }
                    if (target != null) "内核版本：$kernelVer（需更新至 $target）"
                    else "内核版本：$kernelVer（需更新）"
                }
                else -> "内核版本：$kernelVer（已是最新）"
            }
            Text(
                text = kernelLine,
                fontSize = 12.sp,
                // 和之前「作者」那行一样的颜色，不按状态变色
                color = Color(0x99FFFFFF),
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(52.dp))   // 卡片起点 ≈30% 屏高

            // 玻璃卡片菜单：居中、宽 72%（照截图左右留白）
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .align(Alignment.CenterHorizontally)
                    .clip(SmoothCornerShape(20.dp))
                    .background(Color(0x66000000))
            ) {
                // 完整改机型：先只加 UI，功能之后再说
                DopamineRow(Icons.Outlined.Smartphone, "完整改机型", true) { }
                Box(Modifier.fillMaxWidth().padding(start = 52.dp).height(0.5.dp).background(Color(0x1FFFFFFF)))
                DopamineRow(Icons.Outlined.Memory, "安装内核", false) { onFlashKernel() }
                Box(Modifier.fillMaxWidth().padding(start = 52.dp).height(0.5.dp).background(Color(0x1FFFFFFF)))
                // 重启（按以前接好的那套：重启方式菜单弹窗）
                DopamineRow(Icons.Outlined.Refresh, "重启", false) { onReboot() }
                Box(Modifier.fillMaxWidth().padding(start = 52.dp).height(0.5.dp).background(Color(0x1FFFFFFF)))
                DopamineRow(Icons.Outlined.Info, "关于", true) { onOpenAbout() }
            }
        }
        // 底部固定：更新行出现/消失不推上面的内容
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 22.dp)
        ) {
            // 版本不匹配（KSU 原版检测）→ 底部按钮上面这一行「有更新可用」
            if (verMismatch) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowCircleUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        "内核需要更新",
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            // 底部状态条
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .align(Alignment.CenterHorizontally)
                    .clip(SmoothCornerShape(16.dp))
                    // 和中间卡片同一个颜色（半透明黑）
                    .background(Color(0x66000000))
                    .clickable { animatedClose() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Material 的细线锁（换回以前的图标）
                Icon(
                    imageVector = if (rooted) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    if (rooted) "已激活" else "失效",
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
            Spacer(modifier = Modifier.height(64.dp))   // 底部按钮再往上移一点
        }
    }
}

/** iOS 风格锁图标（SF Symbols 的 lock / lock.open 那种细线圆角锁） */
@Composable
private fun DoubleHelixIndicator(size: androidx.compose.ui.unit.Dp = 30.dp, color: Color = Color.White) {
    // 仿 Dopamine DODoubleHelixIndicator：上下两排点，波浪式摆动
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "helix")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            tween(2300, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "helixT"
    )
    androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
        val unit = this.size.width / 30f
        val dot = 2f * unit
        val h = 8f * unit
        for (i in 0 until 10) {
            val f = (t + i * 0.1f / 2.3f) % 1f
            // Dopamine 的 keyframe 节奏：0 → 1 → 0，easeInOut（约等于 smoothstep）
            val u = if (f <= 0.5f) f * 2f else (1f - f) * 2f
            val wave = u * u * (3f - 2f * u)
            val x = i * 3f * unit
            // 上排（半透明）
            drawRoundRect(
                color = color.copy(alpha = 0.8f),
                topLeft = androidx.compose.ui.geometry.Offset(x, (8f * unit) - h * wave),
                size = androidx.compose.ui.geometry.Size(dot, dot),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(dot / 2f)
            )
            // 下排
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(x, h * wave),
                size = androidx.compose.ui.geometry.Size(dot, dot),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(dot / 2f)
            )
        }
    }
}

/**
 * 保留原来的六个倾斜完整环；使用共享时钟避免切换时相位重置。
 * 略微加大环的倾斜和半径差，使六个环能分辨；亮度固定，避免来回闪切换。
 */
@Composable
private fun IosVoiceRingLoader(
    rotationState: androidx.compose.runtime.State<Float>,
    breathState: androidx.compose.runtime.State<Float>,
    size: androidx.compose.ui.unit.Dp = 22.dp,
    color: Color = Color(0xFF5AC8FA)
) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
        val rotation = rotationState.value
        val breath = breathState.value
        val d = this.size.minDimension
        val c = this.center
        val baseR = d * (0.305f + 0.035f * breath)
        val stroke = (d * 0.066f).coerceAtLeast(1.15.dp.toPx())
        val glow = Brush.sweepGradient(
            0f to color.copy(alpha = 0.74f),
            0.18f to Color(0xFFD4FAFF),
            0.36f to color.copy(alpha = 0.8f),
            0.55f to Color(0xFF2E9BFF),
            0.72f to color.copy(alpha = 0.74f),
            0.88f to Color(0xFFE8FDFF),
            1f to color.copy(alpha = 0.74f),
            center = c
        )
        rotate(rotation * 0.16f, c) {
            drawCircle(
                color = color.copy(alpha = 0.075f),
                radius = baseR,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke * 3.6f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
            // 原来的六个倾斜完整环；略微加大倾斜和半径差，亮度固定避免环闪烁切换
            for (k in 0 until 6) {
                val frac = (k * 0.618f) % 1f
                val lean = 0.12f + 0.78f * frac
                val dir = (k * 67f) % 360f + (if (k % 2 == 0) rotation * 0.32f else -rotation * 0.22f)
                val rr = baseR * (1f + 0.032f * (k - 2.5f))
                val sy = kotlin.math.cos(lean).coerceAtLeast(0.45f)
                val alpha = 0.25f + 0.30f * frac
                rotate(dir, c) {
                    scale(1f, sy, pivot = c) {
                        drawCircle(
                            brush = glow,
                            radius = rr,
                            center = c,
                            alpha = alpha,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = stroke,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                        drawCircle(
                            color = Color(0xFFBFF8FF).copy(alpha = 0.16f),
                            radius = rr + stroke * 0.8f,
                            center = c,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = stroke * 0.38f,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                        drawCircle(
                            color = Color(0xFF177BFF).copy(alpha = 0.14f),
                            radius = rr - stroke * 0.8f,
                            center = c,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = stroke * 0.38f,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }
                }
            }
            drawCircle(
                brush = Brush.sweepGradient(
                    0f to Color(0xFFBDF6FF),
                    0.3f to Color(0xFF63D8FF),
                    0.55f to Color(0xFF3EB8FF),
                    0.78f to Color(0xFF9BEFFF),
                    1f to Color(0xFFBDF6FF),
                    center = c
                ),
                radius = baseR,
                center = c,
                alpha = 0.96f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke * 0.72f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
    }
}

/** iOS 风格实时进度条：白色轨道，蓝色覆盖层。 */
@Composable
private fun SearchProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val shown by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(140, easing = androidx.compose.animation.core.LinearEasing),
        label = "searchProgressShow"
    )
    Box(
        modifier = modifier
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0xFFF2F2F7))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(shown.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF0A84FF))
        )
    }
}

/** 只让这一行订阅进度变化，避免整页过度重组导致加载动画卡顿。 */
@Composable
private fun IslandProgressRow(progressProvider: () -> Float) {
    val p = progressProvider().coerceIn(0f, 1f)
    Row(
        // 和选中文件的按钮槽位同高；进度条在其中垂直居中
        modifier = Modifier.fillMaxWidth().height(44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchProgressBar(progress = p, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(
            text = (p * 100f).toInt().coerceIn(0, 100).toString() + "%",
            color = Color(0xFFF2F2F7),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun RingSpinner(size: androidx.compose.ui.unit.Dp = 22.dp, color: Color = Color.White) {
    // 仿 Dopamine DOLoadingIndicator：旋转的一圈
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "ring")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            tween(1000, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "ringAngle"
    )
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(size).graphicsLayer { rotationZ = angle }
    ) {
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 280f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = this.size.width * 0.12f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

@Composable
private fun IosLock(open: Boolean, size: androidx.compose.ui.unit.Dp = 18.dp, color: androidx.compose.ui.graphics.Color = Color.White) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        val stroke = w * 0.11f
        val bodyTop = h * 0.46f
        val bodyBottom = h * 0.90f
        val bodyLeft = w * 0.16f
        val bodyRight = w * 0.84f
        // 锁体（圆角矩形）
        val body = androidx.compose.ui.geometry.RoundRect(
            left = bodyLeft, top = bodyTop, right = bodyRight, bottom = bodyBottom,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f)
        )
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(bodyLeft, bodyTop),
            size = androidx.compose.ui.geometry.Size(bodyRight - bodyLeft, bodyBottom - bodyTop),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        // 锁梁：闭合时正中；打开时往右偏一点（并留缺口）
        val shackleCx = if (open) w * 0.72f else w * 0.50f
        val shackleTop = h * 0.14f
        val shackleR = w * 0.24f
        val path = androidx.compose.ui.graphics.Path().apply {
            if (open) {
                // 开锁：左侧接锁体，右侧抬起脱开（iOS lock.open 的方向）
                moveTo(shackleCx - shackleR, bodyTop)
                lineTo(shackleCx - shackleR, shackleTop + shackleR)
                arcTo(
                    androidx.compose.ui.geometry.Rect(
                        left = shackleCx - shackleR, top = shackleTop,
                        right = shackleCx + shackleR, bottom = shackleTop + shackleR * 2f
                    ), 180f, 180f, false
                )
                // 右端只画到一半高度就停——缺口大、明显朝右开（iOS lock.open）
                lineTo(shackleCx + shackleR, shackleTop + shackleR * 0.55f)
            } else {
                // 两侧都接锁体
                moveTo(shackleCx - shackleR, bodyTop)
                lineTo(shackleCx - shackleR, shackleTop + shackleR)
                arcTo(
                    androidx.compose.ui.geometry.Rect(
                        left = shackleCx - shackleR, top = shackleTop,
                        right = shackleCx + shackleR, bottom = shackleTop + shackleR * 2f
                    ), 180f, 180f, false
                )
                lineTo(shackleCx + shackleR, bodyTop)
            }
        }
        drawPath(path, color = color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

@Composable
private fun DopamineRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    chevron: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .heightIn(min = 52.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, fontSize = 16.sp, color = Color.White, modifier = Modifier.weight(1f))
        if (chevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0x88FFFFFF),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProMaxIsland(
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    panelOpen: Boolean,
    selectedFile: String?,
    runMessage: String?,
    runOk: Boolean,
    running: Boolean,
    terminalMode: Boolean,
    termText: String,
    termInput: String,
    onTermInput: (String) -> Unit,
    onTermRun: () -> Unit,
    onTermClose: () -> Unit,
    onClearSelection: () -> Unit,
    onGoLeft: (String) -> Unit,
    onGoRight: (String) -> Unit,
    onOpenStorage: () -> Unit,
    onOpenData: () -> Unit,
    onExtract: () -> Unit,
    onExtractApp: (String, String) -> Unit,
    onShowSuConfirm: (String, Int, String, Boolean) -> Unit,
    suOpenTick: Int,
    onSuOpen: () -> Unit,
    onShowTermDrawer: (String) -> Unit,
    onExtractPick: () -> Unit,
    onDelete: () -> Unit,
    onAction: (String) -> Unit,
    onSearch: () -> Unit = {},
    searchRunning: Boolean = false,
    searchProgressProvider: () -> Float = { 0f },
    updateRunning: Boolean = false,
    updateProgressProvider: () -> Float = { 0f },
    fileOpRunning: Boolean = false,
    fileOpProgressProvider: () -> Float = { 0f },
    moduleInstalling: Boolean = false,
    idResetRunning: Boolean = false,
    idResetDrawerClosed: Boolean = false,
    idResetProgressProvider: () -> Float = { 0f },
    onOpenTermDrawer: () -> Unit = {},
    onClearModuleInstalling: () -> Unit = {},
    onClearSearchFinished: () -> Unit = {},
    fromRight: Boolean = false,
    onArchiveEnter: () -> Unit,
    onArchiveMount: () -> Unit,
    longPressPath: String?,
    longPressIsDir: Boolean,
    longPressTick: Int,
    forceSoPanelTick: Int,
    shareFailTick: Int,
    onClearLongPress: () -> Unit,
    oppositePath: String,
    currentPath: String = "/storage/emulated/0/",
    leftPath: String = "/storage/emulated/0/",
    rightPath: String = "/data/",
    onFileOp: (String, String) -> Unit,
    onOpenTerminal: () -> Unit,
    onPreview: (String) -> Unit,
    onOpen: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onOpenDopamine: () -> Unit = {}
) {
    // 胶囊左边图标：有 QQ 号就显示 QQ 头像
    val capCtx = androidx.compose.ui.platform.LocalContext.current
    var qqAvatar by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    }
    androidx.compose.runtime.LaunchedEffect(qqHotTick) {
        val q = runCatching { capCtx.getSharedPreferences("yx_mode", 0).getString("qq", "") ?: "" }.getOrDefault("")
        qqAvatar = if (q.isBlank()) null else loadQqAvatar(q)
    }
    var expanded by remember { mutableStateOf(false) }
    var searchPanel by remember { mutableStateOf(false) }
    var updatePanel by remember { mutableStateOf(false) }
    var fileOpPanel by remember { mutableStateOf(false) }
    var resetPanel by remember { mutableStateOf(false) }
    // 只有点胶囊「撤回」图标进入时，才显示「撤回上一个事件」面板
    var undoPanelOnly by remember { mutableStateOf(false) }
    var bgModePick by remember { mutableStateOf<String?>(null) }
    var bgModeIsImg by remember { mutableStateOf(false) }
    val bgCtx = androidx.compose.ui.platform.LocalContext.current
    var bgBlurOn by remember {
        mutableStateOf(
            bgCtx.getSharedPreferences("settings", 0).getBoolean("bg_blur", true)
        )
    }
    var showWave by remember { mutableStateOf(false) }
    // 灵动岛「编辑」按钮在窗口里的中心，供编辑界面动画定位
    var editButtonCenter by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var navMode by remember { mutableStateOf(false) }
    var navTarget by remember { mutableStateOf<String?>(null) }

    var navClosing by remember { mutableStateOf(false) }
    var jumpStep by remember { mutableStateOf(0) }
    var jumpSide by remember { mutableStateOf(0) }
    var jumpInput by remember { mutableStateOf("") }
    var renameInput by remember { mutableStateOf("") }
    val ctxNav = androidx.compose.ui.platform.LocalContext.current
    var susfsVer by remember { mutableStateOf("") }
    var susfsVariant by remember { mutableStateOf("") }
    var susfsSupp by remember { mutableStateOf(false) }
    var zygiskOn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        susfsSupp = try {
            "Unsupported" == "Supported"
        } catch (t: Throwable) {
            false
        }
        susfsVer = try {
            ""
        } catch (t: Throwable) {
            ""
        }
        susfsVariant = try {
            ""
        } catch (t: Throwable) {
            ""
        }
        zygiskOn = false
    }
    var paneTarget by remember(currentPath) { mutableStateOf(currentPath.trimEnd('/') + "/") }
    var createIsDir by remember { mutableStateOf(true) }
    var extractDone by remember { mutableStateOf(false) }
    var extractFailed by remember { mutableStateOf(false) }
    var installDone by remember { mutableStateOf(false) }
    var rootOk by remember { mutableStateOf(true) }
    var rootChecked by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        // 只查一次（之前 while(true) 每 6 秒起一个 su 进程，后台一直动）
        val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { suNow("id 2>/dev/null").contains("uid=0") }.getOrDefault(false)
        }
        rootOk = ok
        rootChecked = true
    }

    var modules by remember { mutableStateOf<List<ModItem>>(emptyList()) }
    // 模块页自己的协程作用域/上下文（ProMaxIsland 没有 navScope/navCtx 参数）
    val updScope = androidx.compose.runtime.rememberCoroutineScope()
    val updCtx = androidx.compose.ui.platform.LocalContext.current

    // 云更新确认弹窗（模块页是独立页面，用自己的 Dialog，样式同文件页弹窗）
    var pendingUpdate by remember { mutableStateOf<ModItem?>(null) }
    var pendingRestart by remember { mutableStateOf(false) }
    val doUpdate: (ModItem) -> Unit = { um ->
        pendingUpdate = null
        val m = um
updScope.launch {
                                                                            val head = "模块：" + m.name + "\n版本：" + m.version + " → v" + m.updateVer + "\n"
                                                                            withContext(Dispatchers.Main) { onShowTermDrawer(head + "下载中…\n") }
                                                                            val dst = java.io.File(updCtx.cacheDir, m.id + "_update.zip")
                                                                            var lastPct = -1
                                                                            var updLog = head
                                                                            val dl = withContext(Dispatchers.IO) {
                                                                                repoDownload(m.updateZip, dst, { done, total ->
                                                                                    val pct = if (total > 0) (done * 100 / total).toInt() else 0
                                                                                    if (pct != lastPct) {
                                                                                        lastPct = pct
                                                                                        val fill = (pct / 5).coerceIn(0, 20)
                                                                                        val bar = "下载 [" + "█".repeat(fill) + "░".repeat(20 - fill) + "] " + pct + "%  " + (done / 1024) + " KB"
                                                                                        updLog += bar + "\n"
                                                                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                                                            onShowTermDrawer(updLog)
                                                                                        }
                                                                                    }
                                                                                })
                                                                            }
                                                                            if (!dl.ok) {
                                                                                withContext(Dispatchers.Main) { onShowTermDrawer(head + "下载失败 .NO（" + dl.err + "）\n") }
                                                                                return@launch
                                                                            }
                                                                            val outPair = withContext(Dispatchers.IO) {
                                                                                runCatching {
                                                                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                                        "/data/adb/ksud module install '" + dst.absolutePath + "' 2>&1 ; rm -f '" + dst.absolutePath + "'"))
                                                                                    val out = pr.inputStream.bufferedReader().readText()
                                                                                    val rc = pr.waitFor()
                                                                                    out to rc
                                                                                }.getOrNull()
                                                                            }
                                                                            val outText = outPair?.first ?: ""
                                                                            val updOk = outPair?.second == 0
                                                                            val sb = StringBuilder()
                                                                            sb.append(head)
                                                                            sb.append("方式：/data/adb/ksud module install（root）\n")
                                                                            outText.split("\n").filter { it.isNotBlank() }.forEach { sb.append(it).append("\n") }
                                                                            sb.append(if (updOk) "更新完成 .OK\n已完成 .OK\n" else "更新失败 .NO\n已完成 .NO\n")
                                                                            withContext(Dispatchers.Main) {
                                                                                onShowTermDrawer(sb.toString())
                                                                                pendingRestart = updOk
                                                                            }
                                                                        }
    }
    pendingUpdate?.let { pm ->
        AppConfirmDialog(
            title = "更新 " + pm.name + " ？",
            onCancel = { pendingUpdate = null },
            onOk = { doUpdate(pm) }
        )
    }

    if (pendingRestart) {
        AppConfirmDialog(
            title = "重启完全生效",
            okText = "重启",
            onCancel = { pendingRestart = false },
            onOk = {
                pendingRestart = false
                updScope.launch {
                    withContext(Dispatchers.IO) {
                        rebootMaybeSoft(updCtx)
                    }
                }
            }
        )
    }

    var modSel by remember { mutableStateOf(-1) }
    var suApps by remember { mutableStateOf<List<SuApp>>(emptyList()) }
    var revokedPkgs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var suSel by remember { mutableStateOf(-1) }
    val navCtx = LocalContext.current
    val navScope = rememberCoroutineScope()
    // 注册超级用户确认回调（供 Screen 层的 loadSuperUserPicker 使用）
    LaunchedEffect(Unit) { suConfirmHandler = onShowSuConfirm }
    LaunchedEffect(navTarget, jumpStep, suOpenTick) {
        modSel = -1
        suSel = -1
        if (navTarget == "module") {
            modules = withContext(Dispatchers.IO) {
                try {
                    val libKsud = navCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                    val ksudPath = if (java.io.File(libKsud).exists()) libKsud else "/data/adb/ksud"
                    // 1) 首选 ksud module list（和官方 listModules 同源）。
                    //    合法的空数组也必须直接返回：不能再回退到 shell 扫描，
                    //    否则 /data/adb/modules/*/ 没有匹配时会把字面量 "*" 当成模块。
                    val ksudJson = runCatching {
                        val p = ProcessBuilder(suBin(), "-c", ksudPath + " module list 2>/dev/null")
                            .redirectErrorStream(true).start()
                        val text = p.inputStream.bufferedReader().readText()
                        p.waitFor()
                        text.trim()
                    }.getOrDefault("")
                    parseModulesJson(ksudJson)?.let { return@withContext it }
                    // 2) 兜底：直接用 shell 扫（libsu 未初始化时也能工作）
                    val dump = runCatching {
                        val p = ProcessBuilder(suBin(), "-c", MODULE_DUMP_CMD)
                            .redirectErrorStream(true).start()
                        val lines = p.inputStream.bufferedReader().readLines()
                        p.waitFor()
                        lines
                    }.getOrDefault(emptyList())
                    if (dump.any { it.startsWith("@@@") }) {
                        return@withContext parseModulesDump(dump)
                    }
                    // 3) 最后再试一次 Shell.cmd + 扫描
                    val json2 = runCatching {
                        Shell.cmd(ksudPath + " module list 2>/dev/null").exec().out.joinToString("\n").trim()
                    }.getOrDefault("")
                    parseModulesJson(json2)?.let { return@withContext it }
                    val dump2 = runCatching { Shell.cmd(MODULE_DUMP_CMD).exec().out }.getOrDefault(emptyList())
                    parseModulesDump(dump2)
                } catch (t: Throwable) {
                    emptyList()
                }
            }
            // ksud module list 的 JSON 不含 updateJson（它在 module.prop 里）→ 补一次，
            // 否则 checkModuleUpdateOnce 会因为 updateJson 空直接跳过，永远不提示更新
            if (modules.isNotEmpty() && modules.any { it.updateJson.isBlank() }) {
                val updMap = withContext(Dispatchers.IO) {
                    runCatching {
                        val out = Shell.cmd(
                            "for d in /data/adb/modules/*/; do " +
                                "[ -d \"\$d\" ] || continue; " +
                                "id=\${d%/}; id=\${id##*/}; " +
                                "u=\$(grep -m1 '^updateJson=' \"\$d/module.prop\" 2>/dev/null | cut -d= -f2-); " +
                                "[ -n \"\$u\" ] && echo \"@@@\$id@@@\$u\"; done"
                        ).exec().out
                        out.filter { it.startsWith("@@@") }.mapNotNull { line ->
                            val pp = line.split("@@@")
                            if (pp.size >= 3) pp[1].trim() to pp[2].trim() else null
                        }.toMap()
                    }.getOrDefault(emptyMap())
                }
                modules = modules.map { m ->
                    if (m.updateJson.isBlank()) updMap[m.id]?.let { u -> m.copy(updateJson = u) } ?: m else m
                }
            }
            // 进模块列表自动检查云更新（对齐官方：进列表即检查）
            val snapshot = modules
            if (snapshot.isNotEmpty()) {
                modules = snapshot.map { m ->
                    val r = checkModuleUpdateOnce(m)
                    if (r.updateZip.isNotEmpty()) r else m
                }
            }
            // 与官方一致的排序（读取 settings 里的 module_sort_enabled_first / module_sort_action_first）
            modules = sortModulesForDisplay(navCtx, modules)
        }
        // 点超级用户图标：调用与游戏清理完全相同的加载函数
        if (false) {
            loadAppPicker(navCtx, "超级用户") { apps, icons ->
                suApps = apps
                uiPickerMarks = apps.filter { it.allowed }.associate { it.label to "已签名" }
                uiPickerAction = { sel ->
                    val app = suApps.firstOrNull { it.label == sel }
                    onShowSuConfirm(app?.pkg ?: "", app?.uid ?: -1, sel, app?.allowed == true)
                }
            }
        }

    }
    val bootCtx = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val prefs = bootCtx.getSharedPreferences("yx_mode", 0)
                if (prefs.getBoolean("open", false)) {
                    Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                        "sh /data/adb/service.d/xy_open_access.sh >/dev/null 2>&1")).waitFor()
                }
            }
        }
    }
    var soInput by remember { mutableStateOf("") }
    var soPanel by remember { mutableStateOf(false) }
    // 打开面板时把密钥文件第二行读出来填进输入框（用 su 读，App 无权限）
    LaunchedEffect(soPanel) {
        if (soPanel) {
            val k = withContext(Dispatchers.IO) {
                try {
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                        "sed -n '2p' '/data/user/0/com.tencent.THY/files/小鱼儿密钥' 2>/dev/null"))
                    val o = pr.inputStream.bufferedReader().readText().trim()
                    pr.waitFor()
                    o.ifEmpty { null }
                } catch (t: Throwable) {
                    null
                }
            }
            if (!k.isNullOrEmpty()) soInput = k
        }
    }
    LaunchedEffect(selectedFile) {
        if (selectedFile != null) {
            // 选中新文件时，先收起确认删除等步骤面板，避免两层重叠
            undoPanelOnly = false
            searchPanel = false
            updatePanel = false
            fileOpPanel = false
            onClearModuleInstalling()
            onClearSearchFinished()
            navMode = false
            navTarget = null
            navClosing = false
        }
        soPanel = false
    }
    LaunchedEffect(extractDone) {
        if (extractDone) {
            kotlinx.coroutines.delay(1000)
            extractDone = false
        }
    }
    // 安装成功同样 1s 后自动消失（之前没有清除逻辑，会一直常驻）
    LaunchedEffect(installDone) {
        if (installDone) {
            kotlinx.coroutines.delay(1000)
            installDone = false
        }
    }
    LaunchedEffect(runMessage) {
        if (runMessage == "安装成功") {
            installDone = true
            extractDone = false
            extractFailed = false
            expanded = false
        } else if (runMessage == "已完成") {
            // 灵动岛不再弹「已完成」（改为文件操作结束后的确认弹窗）
            extractDone = false
            extractFailed = false
            expanded = false
        } else if (runMessage == "安装失败") {
            extractFailed = true
            extractDone = false
            expanded = false
        } else if (runMessage == "已安装") {
            expanded = false
        }
    }
    LaunchedEffect(running) {
        if (running) {
            showWave = true
        } else {
            kotlinx.coroutines.delay(650)
            showWave = false
        }
    }
    val reopenScope = rememberCoroutineScope()
    fun foldAndReopen() {
        reopenScope.launch {
            expanded = false
            kotlinx.coroutines.delay(280)
            expanded = true
        }
    }

    fun closeIsland() {
        // 收起时结束波浪；否则之后打开其他面板会又冒出执行中的波浪
        showWave = false
        // 收起时清掉撤回记录，避免下次展开还显示"撤回上一个…"
        pendingUndo = null
        undoPanelOnly = false   // 清掉「只显示撤回面板」标记，否则下次删除会自己弹出来
        searchPanel = false
        updatePanel = false
        fileOpPanel = false
        onClearModuleInstalling()
        onClearSearchFinished()

        reopenScope.launch {
            navClosing = true
            navMode = false
            expanded = false
            onClearLongPress()
            // 保留面板内容直到收起动画播完（之前立即清空，实际没有收起动画）
            kotlinx.coroutines.delay(360)
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            navClosing = false
        }
    }

    fun openSearchPanel() {
        reopenScope.launch {
            onClearModuleInstalling()
            updatePanel = false
            fileOpPanel = false
            undoPanelOnly = false
            navClosing = false
            navMode = false
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            pendingUndo = null
            onClearLongPress()
            searchPanel = true
            expanded = true
        }
    }

    fun openUpdatePanel() {
        reopenScope.launch {
            onClearModuleInstalling()
            searchPanel = false
            fileOpPanel = false
            undoPanelOnly = false
            navClosing = false
            navMode = false
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            pendingUndo = null
            onClearLongPress()
            updatePanel = true
            expanded = true
        }
    }

    fun openFileOpPanel() {
        reopenScope.launch {
            onClearModuleInstalling()
            searchPanel = false
            updatePanel = false
            fileOpPanel = false
            undoPanelOnly = false
            navClosing = false
            navMode = false
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            pendingUndo = null
            onClearLongPress()
            fileOpPanel = true
            expanded = true
        }
    }

    fun openResetPanel() {
        reopenScope.launch {
            onClearModuleInstalling()
            searchPanel = false
            updatePanel = false
            fileOpPanel = false
            resetPanel = true
            undoPanelOnly = false
            navClosing = false
            navMode = false
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            pendingUndo = null
            onClearLongPress()
            expanded = true
        }
    }

    fun closeIslandThen(action: () -> Unit) {
        closeIsland()
        reopenScope.launch {
            kotlinx.coroutines.delay(380)
            action()
        }
    }

    fun switchStep(target: Int) {
        reopenScope.launch {
            undoPanelOnly = false
            onClearSearchFinished()
            navClosing = true
            kotlinx.coroutines.delay(110)
            jumpStep = target
            navMode = true
            navTarget = "home"
            navClosing = false
            expanded = true
        }
    }




    LaunchedEffect(longPressPath) {
        // a cleared long press (file tapped elsewhere) must fold the menu
        if (longPressPath == null && jumpStep == 9) {
            closeIsland()
        }
    }
    LaunchedEffect(shareFailTick) {
        if (shareFailTick > 0) {
            undoPanelOnly = false
            expanded = true
        }
    }
    LaunchedEffect(forceSoPanelTick) {
        if (forceSoPanelTick > 0) soPanel = true
    }
    LaunchedEffect(longPressTick) {
        if (longPressTick <= 0) return@LaunchedEffect
        val lp = longPressPath ?: return@LaunchedEffect
        if (lp.isNotEmpty()) {
            undoPanelOnly = false
            onClearSearchFinished()
            navClosing = true
            expanded = false
            jumpStep = 0
            kotlinx.coroutines.delay(110)
            navMode = true
            navTarget = "home"
            jumpStep = 9
            renameInput = lp.substringAfterLast('/')
            navClosing = false
            expanded = true
        }
    }

    fun openArchive() {
        reopenScope.launch {
            onClearModuleInstalling()
            searchPanel = false
            updatePanel = false
            fileOpPanel = false
            undoPanelOnly = false
            onClearSearchFinished()
            navClosing = true
            kotlinx.coroutines.delay(110)
            navMode = true
            navTarget = "home"
            jumpStep = 8
            navClosing = false
            expanded = true
        }
    }

    fun openNav(target: String?) {
        reopenScope.launch {
            // 打开导航/步骤面板前结束波浪并收起终端，避免波浪串到其他界面
            onClearModuleInstalling()
            searchPanel = false
            updatePanel = false
            fileOpPanel = false
            fileOpPanel = false
            undoPanelOnly = false
            onClearSearchFinished()
            showWave = false
            onTermClose()
            navClosing = true
            kotlinx.coroutines.delay(150)
            navMode = true
            navTarget = target
            navClosing = false
            expanded = true
        }
    }

    // Island.kt motion: 1s bump/sway/lift envelope（11 月初的手感）
    val bounce = remember { Animatable(0f) }
    LaunchedEffect(expanded, selectedFile, swayTick) {
        bounce.snapTo(0f)
        bounce.animateTo(1f, tween(1300))
    }
    val bt = bounce.value
    val bump = 1f + 0.088f * sin(bt * PI.toFloat())
    val sway = 10f * sin(bt * 9.424778f) * (1f - bt)
    val lift = -6f * sin(bt * PI.toFloat())

    // Island.kt ball choreography
    val wingPress = remember { Animatable(0f) }
    LaunchedEffect(panelOpen) {
        if (panelOpen) {
            wingPress.animateTo(1f, tween(300, easing = CubicBezierEasing(0.22f, 0.1f, 0.2f, 1f)))
        } else {
            wingPress.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 320f))
        }
    }
    val ball = remember { Animatable(1f) }
    var wingIconExpanded by remember { mutableStateOf(false) }
    val resetLoaderVisible = idResetRunning && idResetDrawerClosed
    val wingHidden = selectedFile != null || navMode || searchRunning || updateRunning || fileOpRunning || moduleInstalling || resetLoaderVisible
    LaunchedEffect(searchRunning) {
        if (!searchRunning && searchPanel) {
            searchPanel = false
            expanded = false
        }
    }
    LaunchedEffect(updateRunning) {
        if (!updateRunning && updatePanel) {
            updatePanel = false
            expanded = false
        }
    }
    LaunchedEffect(fileOpRunning) {
        if (!fileOpRunning && fileOpPanel) {
            fileOpPanel = false
            expanded = false
        }
    }
    LaunchedEffect(idResetRunning) {
        if (!idResetRunning) {
            resetPanel = false
            if (expanded) {
                expanded = false
                navClosing = false
            }
        }
    }
    LaunchedEffect(wingHidden) {
        if (wingHidden) {
            ball.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 95f))
        } else {
            ball.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 130f))
        }
    }
    // 执行文件时：分岛从胶囊里滑出（复用显出的动画）
    LaunchedEffect(terminalMode) {
        if (terminalMode) {
            wingIconExpanded = true
            ball.snapTo(0f)
            ball.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 130f))
        } else {
            // 收起：分岛按原速滑回胶囊（保持放大图标），滑出前才变层叠
            ball.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 95f))
            wingIconExpanded = false
            ball.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 130f))
        }
    }
    val ballShift = ball.value
    val ballScale = 0.42f + 0.58f * ballShift

    val config = LocalConfiguration.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val pillW = (config.screenWidthDp * 0.36f).dp
    // 加载动画共享时钟：切换显隐/状态时不重置相位，避免顿一下
    val loaderClock = androidx.compose.animation.core.rememberInfiniteTransition(label = "islandLoaderClock")
    val loaderRotationState = loaderClock.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            tween(2300, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "islandLoaderRotation"
    )
    val loaderBreathState = loaderClock.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            tween(3200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "islandLoaderBreath"
    )
    // 加载时保留 40dp 大环；但进度面板展开后头部高度与选中文件一致为 42dp，
    // 面板本身 44dp + 底部 8dp，整张展开卡片与选中文件完全同高。
    val loaderActive = searchRunning || updateRunning || fileOpRunning || moduleInstalling || resetLoaderVisible
    val progressPanelOpen = searchPanel || updatePanel || fileOpPanel || resetPanel
    val searchIslandHeight by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (loaderActive) (if (progressPanelOpen) 42.dp else 52.dp) else 42.dp,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 210f),
        label = "searchIslandHeight"
    )
    val searchIconSize by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (searchRunning || updateRunning || fileOpRunning || moduleInstalling || resetLoaderVisible) 40.dp else 22.dp,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 210f),
        label = "searchIconSize"
    )

    val sel = selectedFile
    val selName = sel?.substringAfterLast('/') ?: ""
    val accent = sel?.let { fileAccent(it) } ?: Color(0xFFEDEDED)
    val lowerSel = sel?.lowercase() ?: ""
    val _lowerSel2 = selName.lowercase()
    val _isImgSel = _lowerSel2.endsWith(".jpg") || _lowerSel2.endsWith(".jpeg") || _lowerSel2.endsWith(".png") ||
        _lowerSel2.endsWith(".webp") || _lowerSel2.endsWith(".bmp") || _lowerSel2.endsWith(".gif")
    val _isVidSel = _lowerSel2.endsWith(".mp4") || _lowerSel2.endsWith(".mkv") || _lowerSel2.endsWith(".avi") ||
        _lowerSel2.endsWith(".mov") || _lowerSel2.endsWith(".webm") || _lowerSel2.endsWith(".3gp")
    val actionLabel = when {
        sel == null -> ""
        _isImgSel || _isVidSel -> "查看"
        isApk(selName) -> "安装"
        lowerSel.endsWith(".so") -> "启动"
        lowerSel.endsWith(".sh") || lowerSel.endsWith(".rc") -> "执行"
        isArchiveName(selName) -> "更多"
        else -> {
            // 无扩展名的文件不再默认「执行」（很多是配置/文本，误点就跑了）：
            // 只有明确的二进制/脚本后缀才给「执行」，其余一律「编辑」
            val ext = selName.substringAfterLast('.', "")
            val binExt = ext in listOf("bin", "elf", "run", "out", "shx", "so.64")
            if (binExt) "执行" else "编辑"
        }
    }
    val actionColor = Color(0xFF007AFF)

    val zyEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    // 只有展开态用连续曲率；收起态保持原来的 RoundedCornerShape
    // 与选中文件面板一致：进度条面板展开时也用 RoundedCornerShape，不单独变平滑圆角
    val pillShape = if (expanded && !searchPanel && !updatePanel && !fileOpPanel && !resetPanel) SmoothCornerShape(34.dp) else RoundedCornerShape(34.dp)


    Box(
        // 粒子层 zIndex=50；灵动岛要压住它（用户要求粒子从岛下面穿过）
        modifier = Modifier.fillMaxWidth().offset(y = 10.dp).zIndex(60f),
        contentAlignment = Alignment.TopCenter
    ) {
        // wing sits UNDER the pill and slides out of it
        Row(
            modifier = Modifier
                .offset(x = (pillW.value / 2f + 30f).dp, y = 0.dp)
                .width(52.dp)
                .height(42.dp)
                .graphicsLayer {
                    val travel = with(density) { (pillW.value / 2f + 3f).dp.toPx() }
                    val press = 1f - 0.16f * wingPress.value
                    translationX = (ballShift - 1f) * travel
                    scaleX = ballScale * bump * press
                    scaleY = ballScale * bump * press
                    alpha = (ballShift * 3f).coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(21.dp))
                .background(Color.Black)
                .border(0.5.dp, Color(0x47FFFFFF), RoundedCornerShape(21.dp))
                .combinedClickable(
                    onLongClick = {
                        // 长按分岛：始终展开导航栏（不进撤回面板、不收起）
                        undoPanelOnly = false
                        openNav(null)
                    },
                    onClick = {
                    if (wingIconExpanded) {
                        // 显示的是全屏终端图标时优先执行全屏；否则有撤回记录时会误开撤回面板
                        onTermClose()
                        onClearLongPress()
                        onClearSelection()
                        closeIsland()
                        onOpenTerminal()
                    } else if (pendingUndo != null) {
                        // 有撤销事件：展开胶囊（只显示撤回）
                        onClearModuleInstalling()
                        searchPanel = false
                        updatePanel = false
                        fileOpPanel = false
                        onClearSearchFinished()
                        undoPanelOnly = true
                        reopenScope.launch {
                            navMode = true
                            navTarget = null
                            navClosing = false
                            expanded = true
                        }
                    } else {
                        onClearModuleInstalling()
                        searchPanel = false
                        updatePanel = false
                        fileOpPanel = false
                        undoPanelOnly = false
                        onClearSearchFinished()
                        // 分岛点击：打开模式面板（FPS+/性能模式/执行此文件）
                        onOpen()
                    }
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (wingIconExpanded) {
                Icon(
                    imageVector = Icons.Rounded.Fullscreen,
                    contentDescription = "放大",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            } else if (pendingUndo != null) {
                // 有可撤销操作：只显示撤回图标
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "撤回",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Image(
                    painter = painterResource(id = me.weishu.kernelsu.R.mipmap.mod_icon),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // main pill on top
        Column(
            modifier = Modifier
                .zIndex(1f)
                .width(pillW)
                .graphicsLayer {
                    scaleX = bump
                    scaleY = bump
                    translationX = with(density) { sway.dp.toPx() }
                    translationY = with(density) { lift.dp.toPx() }
                }
                .clip(pillShape)
                .background(Color.Black)
                .border(0.5.dp, Color(0x47FFFFFF), pillShape)
                .combinedClickable(
                    onClick = {
                        if (terminalMode) onTermClose()
                        if (idResetRunning) {
                            // 重置进行中：打开实时进度条，并继续打开日志抽屉
                            openResetPanel()
                            onOpenTermDrawer()
                        } else if (moduleInstalling) {
                            // 模块安装中直接打开终端抽屉，不展开进度条
                            onOpenTermDrawer()
                        } else if (searchPanel) {
                            // 再点一次收起搜索面板，并清除这次搜索结果
                            searchPanel = false
                            expanded = false
                            navClosing = false
                            onClearLongPress()
                            onClearSearchFinished()
                        } else if (updatePanel) {
                            updatePanel = false
                            expanded = false
                            navClosing = false
                            onClearLongPress()
                        } else if (fileOpPanel) {
                            fileOpPanel = false
                            expanded = false
                            navClosing = false
                            onClearLongPress()
                        } else if (searchRunning) {
                            // 搜索中：点岛展开进度条面板
                            openSearchPanel()
                        } else if (updateRunning) {
                            openUpdatePanel()
                        } else if (fileOpRunning) {
                            openFileOpPanel()
                        } else {
                        // 收起灵动岛就结束波浪，不让执行中的动画串到其他界面
                        showWave = false
                        // 收起时清空撤销事件
                        pendingUndo = null
                        onClearSearchFinished()
                        // let the panels shrink before the pill settles, so closing keeps its animation
                        val hadNav = navMode || navTarget != null
                        navMode = false
                        expanded = false
                        onClearLongPress()
                        if (hadNav) {
                            navClosing = true
                            reopenScope.launch {
                                kotlinx.coroutines.delay(360)
                                navTarget = null
                                jumpStep = 0
                                jumpInput = ""
                                navClosing = false
                            }
                        }
                        soPanel = false
                        if (sel != null) onClearSelection()
                        expanded = false
                        reopenScope.launch {
                            kotlinx.coroutines.delay(360)
                            jumpStep = 0
                            jumpInput = ""
                        }
                        }
                    },
                    // 长按展开导航栏（点击只做收起/清状态）
                    onLongClick = { openNav(null) }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(searchIslandHeight)
                    .padding(start = 12.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val logoCtx = LocalContext.current
                val logoBmp = remember(logoCtx) {
                    val d = logoCtx.applicationInfo.loadIcon(logoCtx.packageManager)
                    val w = d.intrinsicWidth.coerceAtLeast(1)
                    val h = d.intrinsicHeight.coerceAtLeast(1)
                    val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bmp)
                    d.setBounds(0, 0, w, h)
                    d.draw(canvas)
                    bmp.asImageBitmap()
                }
                val qqPill = qqAvatar
                if (qqPill != null) {
                    // 胶囊靠左边的图标 = QQ 头像
                    Image(
                        bitmap = qqPill,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    )
                } else {
                    Image(
                        painter = painterResource(id = me.weishu.kernelsu.R.mipmap.ic_modules_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp).clip(RoundedCornerShape(percent = 22))
                    )
                }
                val statusText = when {
                    installDone -> "安装成功"
                    extractFailed -> "安装失败"
                    extractDone -> "已完成"
                    else -> null
                }
                if (statusText != null) {
                    // 状态文字独占整行并居中，不再被左右元素分摊宽度
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = statusText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = if (extractFailed) Color(0xFFFF3B30) else Color(0xFF007AFF)
                        )
                    }
                } else if (terminalMode || (showWave && expanded)) {
                    val tmAppear = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.90f) }
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        tmAppear.animateTo(1f, tween(380, easing = zyEase))
                    }
                    YukiWave(
                        color = Color(0xFFFFB6C8),
                        running = running,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (tmAppear.value < 0.98f) Modifier.blur(((1f - tmAppear.value) * 3f).dp) else Modifier
                            )
                            .graphicsLayer {
                                val sc = tmAppear.value
                                scaleX = sc; scaleY = sc
                            }
                    )
                } else if (sel != null || longPressPath != null) {
                    val smAppear = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.90f) }
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        smAppear.animateTo(1f, tween(380, easing = zyEase))
                    }
                    Text(
                        text = if (longPressPath != null) longPressPath.substringAfterLast('/') else selName,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (smAppear.value < 0.98f) Modifier.blur(((1f - smAppear.value) * 3f).dp) else Modifier
                            )
                            .graphicsLayer {
                                val sc = smAppear.value
                                scaleX = sc; scaleY = sc
                            }
                            .padding(horizontal = 8.dp),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = if (runMessage != null && !runOk) Icons.Rounded.Lock else Icons.Rounded.InsertDriveFile,
                        contentDescription = null,
                        tint = if (runMessage != null && !runOk) Color(0xFFFF3B30) else accent,
                        modifier = Modifier.size(22.dp).clickable { onClearSelection() }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                    val searchOrRoot = when {
                        searchRunning || updateRunning || fileOpRunning || moduleInstalling || resetLoaderVisible -> 0
                        // 搜索完成后不再显示蓝对号，恢复原来的图标
                        !rootChecked || rootOk -> 2
                        else -> 3
                    }
                    Box(
                        modifier = Modifier
                            .size(searchIconSize)
                            // 记录首页按钮位置，Dopamine 页从这里缩放出来
                            .onGloballyPositioned { c ->
                                val pos = c.positionInWindow()
                                HomeAnimOrigin.xPx = pos.x + c.size.width / 2f
                                HomeAnimOrigin.yPx = pos.y + c.size.height / 2f
                            }
                            // 搜索完成后，点击对号重新打开搜索抽屉；否则进入 Dopamine 页
                            .clickable {
                                if (idResetRunning) {
                                    openResetPanel()
                                    onOpenTermDrawer()
                                } else if (moduleInstalling) {
                                    onOpenTermDrawer()
                                } else if (searchRunning) {
                                    openSearchPanel()
                                } else if (updateRunning) {
                                    openUpdatePanel()
                                } else if (fileOpRunning) {
                                    openFileOpPanel()
                                } else onOpenDopamine()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedContent(
                            targetState = searchOrRoot,
                            transitionSpec = {
                                // 与岛向下延伸/收回同一个节奏：整个过程中逐渐显隐，不在瞬间完成
                                val ease = androidx.compose.animation.core.FastOutSlowInEasing
                                (fadeIn(tween(420, easing = ease)) + scaleIn(tween(460, easing = ease), initialScale = 0.78f)) togetherWith
                                    (fadeOut(tween(380, easing = ease)) + scaleOut(tween(380, easing = ease), targetScale = 0.78f))
                            },
                            label = "searchOrRoot"
                        ) { mode ->
                            when (mode) {
                                0 -> IosVoiceRingLoader(
                                    rotationState = loaderRotationState,
                                    breathState = loaderBreathState,
                                    size = searchIconSize,
                                    color = Color(0xFF5AC8FA)
                                )
                                1 -> Icon(
                                    imageVector = Icons.Rounded.TaskAlt,
                                    contentDescription = "搜索",
                                    tint = Color(0xFF0A84FF),
                                    modifier = Modifier.size(22.dp)
                                )
                                2 -> Icon(
                                    imageVector = Icons.Rounded.TaskAlt,
                                    contentDescription = "home",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "home",
                                    tint = Color(0xFFFF3B30),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            // 搜索信息面板：搜索中点岛显示 iOS 实时进度条，完成后显示“找到 n 个 + 展开”
            AnimatedVisibility(
                visible = (searchPanel && searchRunning) || (updatePanel && updateRunning) || (fileOpPanel && fileOpRunning) || (resetPanel && idResetRunning),
                enter = androidx.compose.animation.expandVertically(
                    animationSpec = tween(360, easing = zyEase),
                    expandFrom = Alignment.CenterVertically
                ) + fadeIn(tween(160)),
                exit = androidx.compose.animation.shrinkVertically(
                    animationSpec = tween(260, easing = zyEase),
                    shrinkTowards = Alignment.CenterVertically
                ) + fadeOut(tween(160))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    if (resetPanel && idResetRunning) {
                        IslandProgressRow(progressProvider = { idResetProgressProvider() })
                    } else if (fileOpRunning) {
                        IslandProgressRow(progressProvider = { fileOpProgressProvider() })
                    } else if (updateRunning) {
                        IslandProgressRow(progressProvider = { updateProgressProvider() })
                    } else if (searchRunning) {
                        IslandProgressRow(progressProvider = { searchProgressProvider() })
                    }
                }
            }

            }

            // 撤回按钮：独立浮层（不放进导航栏面板，收起只收它自己）
            AnimatedVisibility(
                // 只在展开面板时显示（删除后收起面板不直接弹撤回按钮）
                visible = undoPanelOnly && pendingUndo != null,
                // 与其他按钮/面板同一套：高度伸缩 + 淡入淡出
                enter = androidx.compose.animation.expandVertically(
                    // 尺寸变化带弹性：快起、轻微过冲、稳住（iOS 灵动岛那种 Q 弹）
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.68f, stiffness = 210f),
                    expandFrom = Alignment.Top
                ) + fadeIn(tween(200)),
                exit = androidx.compose.animation.shrinkVertically(
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.78f, stiffness = 240f),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(tween(180))
            ) {
            // 有可撤销操作：展开面板顶部显示蓝色大按钮
            if (navTarget == null && pendingUndo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            // 提取同款胶囊按钮
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFF0A84FF))
                            .clickable {
                                val op = pendingUndo
                                // 先只关可见性：内容（pendingUndo）留着，shrinkVertically 才有东西可缩
                                undoPanelOnly = false
                                reopenScope.launch {
                                    navClosing = true
                                    // 等浮层收起动画播完，再清内容 → 否则缩的是空容器，看不到收起
                                    kotlinx.coroutines.delay(280)
                                    pendingUndo = null
                                    navMode = false
                                    navTarget = null
                                    navClosing = false
                                    expanded = false
                                }
                                if (op != null) {
                                    navScope.launch {
                                        // 撤回时：当前目标位置的文件先消散，恢复回原位置的文件再凝聚
                                        val undoDust: Set<String> = when (op.kind) {
                                            "move" -> op.src.mapIndexed { i, src ->
                                                (op.dst.getOrElse(i) { op.dst.firstOrNull() ?: "" }).trimEnd('/') +
                                                    "/" + src.substringAfterLast('/')
                                            }.toSet()
                                            "copy" -> op.src.map { src ->
                                                (op.dst.firstOrNull() ?: "").trimEnd('/') +
                                                    "/" + src.substringAfterLast('/')
                                            }.toSet()
                                            "rename" -> op.dst.toSet()
                                            "unzip" -> op.src.toSet()
                                            "archiveMove" -> op.dst.toSet()
                                            else -> emptySet()
                                        }
                                        withContext(Dispatchers.Main) {
                                            // 清掉旧操作残留的消散态，避免 dissolving 优先把行一直按在透明
                                            DustState.paths = DustState.paths - op.src.toSet() + undoDust
                                            // 只有恢复被移动/删除/重命名的文件才凝聚；
                                            // 撤回解压/复制是删除产物，只消散，不能再凝聚
                                            val condenseBack = when (op.kind) {
                                                "delete", "move", "rename", "archiveMove" -> op.src.toSet()
                                                else -> emptySet()
                                            }
                                            DustState.undoCondense = DustState.undoCondense + condenseBack
                                            // 解压刚完成时产物可能还在凝聚；撤回时取消它，确保走消散
                                            if (op.kind == "unzip") {
                                                DustState.condense = DustState.condense - op.src.toSet()
                                            }
                                        }
                                        withContext(Dispatchers.IO) {
                                            try {
                                                fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                                                // 与备份一致：App 私有目录 files/回收站（用 su 读写）
                                                val trashDir = java.io.File(xyTrashRoot)
                                                when (op.kind) {
                                                    "delete" -> {
                                                        // 逐个恢复并记录（之前 || true 会吞掉失败，看起来"只恢复了一个"）
                                                        var okN = 0
                                                        var failN = 0
                                                        val failed = StringBuilder()
                                                        val detail = StringBuilder()
                                                        op.src.forEachIndexed { idx, src ->
                                                            val name = src.substringAfterLast('/')
                                                            val dir = src.substringBeforeLast('/', "/")
                                                            // 兼容旧格式（单删曾直接存 name，没 1_ 前缀）
                                                            val bpA = trashDir.absolutePath + "/" + (idx + 1) + "_" + name
                                                            val bpB = trashDir.absolutePath + "/" + name
                                                            val backupPath = if (java.io.File(bpA).exists()) bpA else if (java.io.File(bpB).exists()) bpB else bpA
                                                            val dstPath = dir + "/" + name
                                                            // su 复制回去（root 读 /sdcard 回收站、写回原目录都没问题）
                                                            val outTxt = runCatching {
                                                                val qb = "'" + backupPath.replace("'", "'\''") + "'"
                                                                val qd = "'" + dstPath.replace("'", "'\''") + "'"
                                                                val pr = ProcessBuilder(
                                                                    suBin(), "-c",
                                                                    "if [ -e " + qb + " ]; then rm -rf " + qd + " ; cp -a " + qb + " " + qd +
                                                                        " 2>&1; test -e " + qd + " && echo __OK__ || echo __FAIL__; else echo __SKIP__; fi"
                                                                ).redirectErrorStream(true).start()
                                                                val o = pr.inputStream.bufferedReader().readText(); pr.waitFor(); o
                                                            }.getOrDefault("__FAIL__")
                                                            if (outTxt.contains("__OK__")) {
                                                                okN++
                                                                detail.append("恢复" + name + "←" + backupPath + "→" + dir + "/ .OK; ")
                                                            } else if (outTxt.contains("__SKIP__")) {
                                                                okN++
                                                                detail.append("跳过" + name + "（无备份，解压产物无需恢复） .OK; ")
                                                            } else {
                                                                failN++
                                                                failed.append(name).append(" ")
                                                                detail.append("恢复" + name + "←" + backupPath + "→" + dir + "/ .NO(" + outTxt.take(80).replace("\n", " ") + "); ")
                                                            }
                                                        }
                                                        // 只有全部成功才清回收站（否则保留，能再试）
                                                        if (failN == 0) {
                                                            runCatching { trashDir.deleteRecursively() }
                                                        }
                                                        runCatching {
                                                            java.io.File("/sdcard/撤回日志.txt").appendText(
                                                                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                                                                " 撤回(" + op.src.size + "项): 成功 $okN, 失败 $failN" +
                                                                (if (failN > 0) "（$failed）" else "") + "\n  " + detail + "\n")
                                                        }
                                                    }
                                                    "move" -> {
                                                        var mvOk = 0
                                                        var mvFail = 0
                                                        val mvBad = StringBuilder()
                                                        op.src.forEachIndexed { i, src ->
                                                            val name = src.substringAfterLast('/')
                                                            val target = op.dst.getOrElse(i) { op.dst.firstOrNull() ?: "" }
                                                            val r = runCatching {
                                                                ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                    "mv -f " + q(target + "/" + name) + " " + q(src) +
                                                                    " 2>&1; test -e " + q(src) + " && echo __OK__")
                                                                    .redirectErrorStream(true).start()
                                                            }.getOrNull()
                                                            val txt = r?.let {
                                                                val o = it.inputStream.bufferedReader().readText(); it.waitFor(); o
                                                            } ?: ""
                                                            if (txt.contains("__OK__")) mvOk++ else { mvFail++; mvBad.append(name).append(" ") }
                                                        }
                                                        android.util.Log.i("XY-UNDO", "撤回移动(" + op.src.size + "项): 成功 $mvOk, 失败 $mvFail" +
                                                            (if (mvFail > 0) "（$mvBad）" else ""))
                                                    }
                                                    "copy" -> {
                                                        op.src.forEach { src ->
                                                            val name = src.substringAfterLast('/')
                                                            val target = op.dst.firstOrNull() ?: ""
                                                            ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                "rm -rf " + q(target + "/" + name))
                                                                .redirectErrorStream(true).start().waitFor()
                                                        }
                                                    }
                                                    "unzip" -> {
                                                        // 撤回解压：删掉本次解压产生的文件/目录
                                                        op.src.forEach { src ->
                                                            runCatching {
                                                                ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                    "rm -rf " + q(src)).redirectErrorStream(true).start().waitFor()
                                                            }
                                                        }
                                                        runCatching {
                                                            java.io.File("/sdcard/撤回日志.txt").appendText(
                                                                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                                                                " 撤回解压(" + op.src.size + "项)\n")
                                                        }
                                                    }
                                                    "archiveMove" -> {
                                                        // 删掉刚移动到压缩包内的目标，再把备份移回原位置
                                                        var targetZip = ""
                                                        val groups = op.dst.groupBy { ZipView.parse(it).first }
                                                        for ((zip, list) in groups) {
                                                            val inners = list.map { ZipView.parse(it).second.trim('/') }.filter { it.isNotEmpty() }
                                                            val r = deleteArchiveEntries(zip, inners, ctxNav.cacheDir)
                                                            if (r.startsWith("OK")) targetZip = zip
                                                        }
                                                        for (i in op.src.indices) {
                                                            val src = op.src[i]
                                                            val bp = op.extra.getOrNull(i) ?: continue
                                                            if (bp.isEmpty()) continue
                                                            val parent = src.substringBeforeLast('/', "/")
                                                            runCatching {
                                                                suNow("mkdir -p " + q(parent) + " ; rm -rf " + q(src) +
                                                                    " ; mv -f " + q(bp) + " " + q(src) +
                                                                    " 2>/dev/null; test -e " + q(src) +
                                                                    " && echo __XY_UNDO_OK__", 120000L)
                                                            }
                                                        }
                                                        // 清掉已空的备份目录
                                                        op.extra.mapNotNull { bp ->
                                                            if (bp.isNotEmpty()) java.io.File(bp).parentFile else null
                                                        }.distinct().forEach { d ->
                                                            runCatching { suNow("rmdir " + q(d.absolutePath) + " 2>/dev/null", 3000L) }
                                                        }
                                                        if (targetZip.isNotEmpty()) {
                                                            val after = runCatching { readArchiveListing(targetZip) }.getOrNull()
                                                            if (after != null) {
                                                                withContext(Dispatchers.Main) {
                                                                    ZipView.entries = after.entries
                                                                    ZipView.sizes = after.sizes
                                                                    ZipView.tick += 1
                                                                }
                                                            }
                                                        }
                                                        runCatching {
                                                            java.io.File("/sdcard/撤回日志.txt").appendText(
                                                                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                                                                " 撤回移入压缩包(" + op.dst.size + "项)\n")
                                                        }
                                                    }
                                                    "rename" -> {
                                                        val oldP = op.src.firstOrNull() ?: ""
                                                        val newP = op.dst.firstOrNull() ?: ""
                                                        if (oldP.isNotEmpty() && newP.isNotEmpty()) {
                                                            ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                "mv -f " + q(newP) + " " + q(oldP))
                                                                .redirectErrorStream(true).start().waitFor()
                                                        }
                                                    }
                                                }
                                            } catch (t: Throwable) {}
                                        }
                                        // 撤回后刷新列表：被撤回的文件用粒子「凝聚」出现（删除消散的反向）
                                        onRefresh()
                                        kotlinx.coroutines.delay(2600)
                                        withContext(Dispatchers.Main) {
                                            DustState.undoCondense = DustState.undoCondense - op.src.toSet()
                                            DustState.paths = DustState.paths - undoDust
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "撤回上一个事件",
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontFamily = AppFontFamily,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            }
            AnimatedVisibility(
                visible = (navMode || navTarget != null) && !navClosing,
                enter = expandVertically(
                    animationSpec = tween(340, easing = zyEase),
                    expandFrom = Alignment.Bottom
                ) + fadeIn(tween(200)),
                exit = shrinkVertically(
                    animationSpec = tween(340, easing = zyEase),
                    shrinkTowards = Alignment.Bottom
                ) + fadeOut(tween(60))
            ) {
                // 内容：从 0.92 放大到 1（顶部为原点），配合高度弹性，像从胶囊里长出来
                val panelScale by transition.animateFloat(
                    transitionSpec = { tween(340, easing = zyEase) },
                    label = "panelScale"
                ) { state -> if (state == androidx.compose.animation.EnterExitState.Visible) 1f else 0.92f }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = panelScale
                            scaleY = panelScale
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                        }
                        .animateContentSize(animationSpec = tween(340, easing = zyEase))
                ) {

                // 只显示撤回面板时不带导航图标（undoPanelOnly）；长按进来（导航模式）才显示
                if (navTarget == null && !undoPanelOnly) Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavIcon(Icons.Rounded.InsertDriveFile) { openNav("home") }
                    NavIcon(Icons.Rounded.AdminPanelSettings) { closeIslandThen { onSuOpen() } }
                    NavIcon(Icons.Rounded.Layers) { openNav("module") }
                    NavIcon(Icons.Rounded.Tune) {
                        // 只改这一个图标：先完整收起，再展开到设置
                        reopenScope.launch {
                            undoPanelOnly = false
                            navClosing = true
                            navMode = false
                            expanded = false
                            kotlinx.coroutines.delay(300)
                            navTarget = null
                            navClosing = false
                            navMode = true
                            navTarget = "tweaks"
                            expanded = true
                        }
                    }
                }
            }

                if (navTarget != null) Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (navTarget) {
                        "tweaks" -> {
                            var softReboot by remember { mutableStateOf(false) }
                            var selinuxHide by remember { mutableStateOf(false) }
                            var showModelPicker by remember { mutableStateOf(false) }
                            var showCleanPicker by remember { mutableStateOf(false) }
                            var fpsShow by remember {
                                mutableStateOf(
                                    try {
                                        navCtx.getSharedPreferences("settings", 0).getBoolean("fps_show", false)
                                    } catch (t: Throwable) { false }
                                )
                            }
                            // DRM 目录禁用（tmpfs 覆盖 Widevine 证书目录）
                            var drmHide by remember {
                                mutableStateOf(runCatching {
                                    navCtx.getSharedPreferences("settings", 0).getBoolean("drm_hide", false)
                                }.getOrDefault(false))
                            }
                            // 进界面时校验：Service 没在跑就同步关闭状态
                            LaunchedEffect(Unit) {
                                try {
                                    val running = withContext(Dispatchers.IO) {
                                        try {
                                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                "dumpsys activity services com.tencent.THY 2>/dev/null | grep -c FpsOverlayService"))
                                            val o = pr.inputStream.bufferedReader().readText().trim()
                                            pr.waitFor()
                                            (o.toIntOrNull() ?: 0) > 0
                                        } catch (t: Throwable) { false }
                                    }
                                    if (!running && fpsShow) {
                                        fpsShow = false
                                        navCtx.getSharedPreferences("settings", 0).edit()
                                            .putBoolean("fps_show", false).apply()
                                    }
                                } catch (t: Throwable) {}
                            }
                            var kernelUmount by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) {
                                withContext(Dispatchers.IO) {
                                    softReboot = navCtx.getSharedPreferences("settings", 0).getBoolean("soft_reboot", false)
                                    try {
                                        fun q(c: String): String {
                                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                                            val o = pr.inputStream.bufferedReader().readText()
                                            pr.waitFor()
                                            return o
                                        }
                                        selinuxHide = q("/data/adb/ksud feature get selinux_hide 2>/dev/null").contains("Value: 1")
                                        kernelUmount = q("/data/adb/ksud feature get kernel_umount 2>/dev/null").contains("Value: 1")
                                    } catch (t: Throwable) {
                                    }
                                }
                            }
                            fun setFeature(name: String, v: Boolean) {
                                navScope.launch {
                                    withContext(Dispatchers.IO) {
                                        try {
                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                "/data/adb/ksud feature set $name ${if (v) 1 else 0}; /data/adb/ksud feature save")).waitFor()
                                        } catch (t: Throwable) {
                                        }
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .background(Color(0xFF0E0E10), SmoothCornerShape(12.dp))
                                    .padding(8.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            repoOpenPicker(navCtx)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "模块仓库\n浏览 KSU 模块仓库，下载后在「模块」里安装",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(text = "打开", fontSize = 12.sp, color = Color(0xFF007AFF))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            writeFpsLog(navCtx, "点击: 显示帧率 " + if (fpsShow) "关" else "开")
                                            fpsShow = !fpsShow
                                            navCtx.getSharedPreferences("settings", 0).edit()
                                                .putBoolean("fps_show", fpsShow).apply()
                                            try {
                                                if (fpsShow) {
                                                    if (!android.provider.Settings.canDrawOverlays(navCtx)) {
                                                        // 没悬浮窗权限：先引导授权，别启动（否则看起来"开了没效果"）
                                                        fpsShow = false
                                                        navCtx.getSharedPreferences("settings", 0).edit()
                                                            .putBoolean("fps_show", false).apply()
                                                        android.widget.Toast.makeText(navCtx, "请先授予「显示在其他应用上层」权限，再打开帧率", android.widget.Toast.LENGTH_LONG).show()
                                                        val it = android.content.Intent(
                                                            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                            android.net.Uri.parse("package:" + navCtx.packageName)
                                                        )
                                                        it.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        navCtx.startActivity(it)
                                                    } else {
                                                        // 先停再启：服务可能卡在"已运行但没在采集"的状态
                                                        // （用户反馈：重新开关一次才有效果）
                                                        runCatching {
                                                            navCtx.stopService(android.content.Intent(navCtx, FpsOverlayService::class.java))
                                                        }
                                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                            runCatching {
                                                                navCtx.startForegroundService(
                                                                    android.content.Intent(navCtx, FpsOverlayService::class.java)
                                                                )
                                                            }
                                                        }, 250)
                                                    }
                                                } else {
                                                    navCtx.stopService(
                                                        android.content.Intent(navCtx, FpsOverlayService::class.java)
                                                    )
                                                }
                                            } catch (t: Throwable) {
                                                fpsShow = false
                                                navCtx.getSharedPreferences("settings", 0).edit()
                                                    .putBoolean("fps_show", false).apply()
                                                android.widget.Toast.makeText(navCtx, "帧率启动失败：" + (t.message ?: ""), android.widget.Toast.LENGTH_LONG).show()
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "显示帧率\n在文件管理器顶部实时显示当前帧率",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "开", fontSize = 12.sp,
                                            color = if (fpsShow) Color.White else Color(0xFF5A5A5E))
                                        Text(text = " | ", fontSize = 12.sp, color = Color(0xFF5A5A5E))
                                        Text(text = "关", fontSize = 12.sp,
                                            color = if (fpsShow) Color(0xFF5A5A5E) else Color.White)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            // 打开全屏终端（可输入命令）
                                            onOpenTerminal()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "终端\n打开终端，可输入命令",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(text = "打开", fontSize = 12.sp, color = Color(0xFF007AFF))
                                }
                            }
                        }
                        "module" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .background(Color(0xFF0E0E10), SmoothCornerShape(12.dp))
                                    .padding(6.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    if (modules.isEmpty()) {
                                        Text(text = "没有添加模块", fontSize = 11.sp, color = Color(0xFFBDBDBD))
                                    } else {
                                        modules.forEachIndexed { mi, m ->
                                            val chosen = modSel == mi
                                            // 模块横幅背景：module.prop 的 banner=，和 KSU/SukiSU 原版一样显示模块自带的图
                                            val modBannerBmp = rememberModBanner(m.id, m.banner)
                                            val modBannerShape = SmoothCornerShape(10.dp)
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp)
                                                    .background(
                                                        if (chosen) Color(0xFF00BCD4) else Color(0x33FFFFFF),
                                                        modBannerShape
                                                    )
                                                    .padding(1.dp)
                                                    .background(Color(0xFF16161A), modBannerShape)
                                                    .clip(modBannerShape)
                                                    .then(
                                                        if (modBannerBmp != null) Modifier.drawBehind {
                                                            val b = modBannerBmp
                                                            val sc = maxOf(size.width / b.width, size.height / b.height)
                                                            val sw = (size.width / sc).toInt().coerceIn(1, b.width)
                                                            val sh = (size.height / sc).toInt().coerceIn(1, b.height)
                                                            drawImage(
                                                                image = b,
                                                                srcOffset = androidx.compose.ui.unit.IntOffset((b.width - sw) / 2, (b.height - sh) / 2),
                                                                srcSize = androidx.compose.ui.unit.IntSize(sw, sh),
                                                                dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt())
                                                            )
                                                            // 左侧压暗，保证文字可读（同原版渐变遮罩）
                                                            drawRect(
                                                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                                    listOf(Color(0xEB000000), Color(0xC7000000), Color(0x73000000))
                                                                )
                                                            )
                                                        } else Modifier
                                                    )
                                                    .clickable { modSel = if (chosen) -1 else mi }
                                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = m.name,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = Color.White,
                                                        textDecoration = if (m.remove) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = when {
                                                            m.remove -> "待卸载"
                                                            m.updatePending -> "待更新"
                                                            m.disabled -> "已禁用"
                                                            else -> "启用"
                                                        },
                                                        fontSize = 10.sp,
                                                        color = when {
                                                            m.remove -> Color(0xFFFF3B30)
                                                            m.updatePending -> Color(0xFFFFB300)
                                                            m.disabled -> Color(0xFFFF9800)
                                                            else -> Color(0xFF4CAF50)
                                                        }
                                                    )
                                                }
                                                if (m.version.isNotEmpty() || m.author.isNotEmpty()) {
                                                    Text(
                                                        text = listOf(m.version, m.author).filter { it.isNotEmpty() }.joinToString(" · "),
                                                        fontSize = 10.sp,
                                                        color = Color(0xFF9E9E9E)
                                                    )
                                                }
                                                if (m.desc.isNotEmpty()) {
                                                    Text(
                                                        text = m.desc,
                                                        fontSize = 10.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = Color(0xFF9E9E9E)
                                                    )
                                                }
                                                val preinitText = when (m.preinit) {
                                                    "no_space" -> "preinit 跳过：/metadata 空间不足"
                                                    "error" -> "preinit 跳过：目录无效"
                                                    "bootloop" -> "preinit 已停用：多次启动失败"
                                                    "unsupported" -> "preinit 跳过：内核不支持"
                                                    else -> ""
                                                }
                                                if (m.metamodule || preinitText.isNotEmpty()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (m.metamodule) {
                                                            Text(
                                                                text = "META",
                                                                fontSize = 9.sp,
                                                                color = Color.White,
                                                                modifier = Modifier
                                                                    .background(Color(0xFF007AFF), SmoothCornerShape(4.dp))
                                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                        if (preinitText.isNotEmpty()) {
                                                            Text(
                                                                text = preinitText,
                                                                fontSize = 9.sp,
                                                                color = Color(0xFFFF9800)
                                                            )
                                                        }
                                                    }
                                                }
                                                // 官方同款：每个模块按 ksud 返回的 action/web 标志显示「执行 / 打开UI」
                                                val actionsEnabled = !m.remove && !m.disabled
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                    horizontalArrangement = Arrangement.Start,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (m.hasAction && actionsEnabled) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(RoundedCornerShape(percent = 50))
                                                                .background(Color(0xFF0D0D10))
                                                                .clickable {
                                                                    navScope.launch {
                                                                        // 输出到抽屉终端（实时），不再弹 Toast
                                                                        withContext(Dispatchers.Main) {
                                                                            onShowTermDrawer("模块：${m.id}\n")
                                                                        }
                                                                        kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                                                                        withContext(Dispatchers.IO) {
                                                                            runCatching {
                                                                                val pr = Runtime.getRuntime().exec(arrayOf("su", "-c",
                                                                                    "cd \"/data/adb/modules/${m.id}\" && sh action.sh 2>&1"))
                                                                                var acc = ""
                                                                                val reader = pr.inputStream.bufferedReader()
                                                                                var line = reader.readLine()
                                                                                while (line != null) {
                                                                                    acc = (acc + line + "\n").takeLast(40000)
                                                                                    val snapshot = acc
                                                                                    withContext(Dispatchers.Main) {
                                                                                        onShowTermDrawer("模块：${m.id}\n" + snapshot)
                                                                                    }
                                                                                    line = reader.readLine()
                                                                                }
                                                                                val rcA = pr.waitFor()
                                                                                val fin = acc
                                                                                withContext(Dispatchers.Main) {
                                                                                    onShowTermDrawer("模块：${m.id}\n" + fin + (if (rcA == 0) "已完成 .OK\n" else "已完成 .NO\n"))
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.PlayArrow,
                                                                contentDescription = "执行",
                                                                tint = Color(0xFF007AFF),
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    if (m.hasWebUi && actionsEnabled) {
                                                        // 与「执行」一致的灰色圆球底
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(RoundedCornerShape(percent = 50))
                                                                .background(Color(0xFF0D0D10))
                                                                .clickable {
                                                                    try {
                                                                        val token = me.weishu.kernelsu.data.repository.SettingsRepositoryImpl().intentToken
                                                                        val it2 = android.content.Intent(
                                                                            navCtx,
                                                                            me.weishu.kernelsu.ui.webui.WebUIActivity::class.java
                                                                        ).apply {
                                                                            putExtra("is_internal_transition", true)
                                                                            setData(android.net.Uri.parse("ksu://webui?id=${m.id}&token=$token"))
                                                                            putExtra("id", m.id)
                                                                            putExtra("name", m.name)
                                                                        }
                                                                        navCtx.startActivity(it2)
                                                                    } catch (t: Throwable) {}
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.OpenInNew,
                                                                contentDescription = "打开UI",
                                                                tint = Color(0xFF007AFF),
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    // 云更新：有新版时在「打开UI」旁边显示更新图标（绿色）
                                                    if (m.updateZip.isNotEmpty()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .padding(start = 8.dp)
                                                                .size(30.dp)
                                                                .clip(RoundedCornerShape(percent = 50))
                                                                .background(Color(0xFF0D0D10))
                                                                .clickable {
                                                                    // 先开抽屉（显示准备信息），再弹确认窗
                                                                    onShowTermDrawer("模块：" + m.name + "\n版本：" + m.version + " → v" + m.updateVer + "\n等待确认…\n")
                                                                    pendingUpdate = m
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Refresh,
                                                                contentDescription = "可更新 v${m.updateVer}",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (modSel >= 0 && modSel < modules.size) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        IslandActionButton("删除", Color(0xFFFF3B30)) {
                                            val mod = modules.getOrNull(modSel)
                                            if (mod != null) {
                                                navScope.launch {
                                                    withContext(Dispatchers.IO) {
                                                        try {
                                                            // 与官方一致：走 ksud 正规卸载流程（和列表一样优先用 libthyk.so，别写死 /data/adb/ksud）
                                                            val libKsud = navCtx.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                                            val ksudPath = if (java.io.File(libKsud).exists()) libKsud else "/data/adb/ksud"
                                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                ksudPath + " module uninstall \"" + mod.id + "\""))
                                                                .waitFor()
                                                            // 校验：还有残留（modules / modules_update）就兜底直接删，避免删完刷新又出来
                                                            fun remains(): Boolean = runCatching {
                                                                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                    "ls /data/adb/modules/" + mod.id + "/module.prop /data/adb/modules_update/" + mod.id + "/module.prop 2>/dev/null"))
                                                                val o = pr.inputStream.bufferedReader().readText().trim()
                                                                pr.waitFor()
                                                                o.isNotEmpty()
                                                            }.getOrDefault(false)
                                                            if (remains()) {
                                                                Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                    "rm -rf \"/data/adb/modules/" + mod.id + "\" \"/data/adb/modules_update/" + mod.id + "\" ; " +
                                                                        "/data/adb/ksud module uninstall \"" + mod.id + "\" 2>/dev/null"))
                                                                    .waitFor()
                                                            }
                                                        } catch (t: Throwable) {
                                                        }
                                                    }
                                                    modules = modules.filterNot { it.id == mod.id }
                                                    modSel = -1
                                                }
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        val curMod = modules.getOrNull(modSel)
                                        // 与官方一致：待更新（update）的模块不能再切换启用状态；
                                        // 待卸载（remove）的模块也不提供启用/禁用。
                                        if (curMod != null && !curMod.updatePending && !curMod.remove) {
                                            IslandActionButton(
                                                if (curMod.disabled) "启用" else "禁用",
                                                Color(0xFF007AFF)
                                            ) {
                                                val mod = curMod
                                                navScope.launch {
                                                    withContext(Dispatchers.IO) {
                                                        try {
                                                            val d = "/data/adb/modules/${mod.id}/disable"
                                                            if (mod.disabled) {
                                                                Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", "rm -f \"$d\"")).waitFor()
                                                            } else {
                                                                Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", "touch \"$d\"")).waitFor()
                                                            }
                                                        } catch (t: Throwable) {}
                                                    }
                                                    // 刷新列表
                                                    modules = modules.map { if (it.id == mod.id) it.copy(disabled = !mod.disabled) else it }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "su" -> {
                            // 超级用户改用抽屉显示（原面板不再渲染）
                        }
                        "home" -> {
                            when (jumpStep) {
                                8 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("进入", Color(0xFF007AFF)) {
                                                onArchiveEnter()
                                                closeIsland()
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("挂载", Color(0xFFFFB300)) {
                                                onArchiveMount()
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                9 -> {
                                    val lp = longPressPath ?: ""
                                    val lowerLp = lp.lowercase()
                                    val isArchive = isArchiveName(lp)
                                    val isApkFile = isApk(lp.substringAfterLast('/'))
                                    val isExec = lowerLp.endsWith(".sh") || lowerLp.endsWith(".so") ||
                                        lowerLp.endsWith(".rc")
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IslandActionButton("移动/复制", Color(0xFF007AFF)) {
                                            switchStep(10)
                                        }
                                        IslandActionButton(
                                            if (isArchive) "解压" else "压缩",
                                            Color(0xFF007AFF)
                                        ) {
                                            if (isArchive) onArchiveEnter()   // 虚拟浏览，不整包解压
                                            else onFileOp("zip", "")
                                            closeIsland()
                                        }
                                        IslandActionButton("重命名", Color(0xFF007AFF)) {
                                            switchStep(11)
                                        }
                                        IslandActionButton("复制路径", Color(0xFF007AFF)) {
                                            try {
                                                val cm = ctxNav.getSystemService(
                                                    android.content.Context.CLIPBOARD_SERVICE
                                                ) as android.content.ClipboardManager
                                                cm.setPrimaryClip(
                                                    android.content.ClipData.newPlainText("path", lp)
                                                )
                                            } catch (t: Throwable) {
                                            }
                                            closeIsland()
                                        }
                                        if (longPressIsDir) {
                                            IslandActionButton("删除", Color(0xFFFF3B30)) {
                                                pendingUndo = null
                                                switchStep(12)
                                            }
                                        } else {
                                            IslandActionButton("分享", Color(0xFF007AFF)) {
                                                onFileOp("share", "")
                                                closeIsland()
                                            }
                                        }
                                        if (!longPressIsDir) {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().onGloballyPositioned { c ->
                                                    val p = c.positionInWindow()
                                                    editButtonCenter = (p.x + c.size.width / 2f) to (p.y + c.size.height / 2f)
                                                }
                                            ) {
                                                IslandActionButton(
                                                    when {
                                                        isApkFile -> "安装"
                                                        isArchive -> "进入"
                                                        isExec -> "编辑"
                                                        else -> "执行"
                                                    },
                                                    Color(0xFF007AFF)
                                                ) {
                                                    when {
                                                        isApkFile -> onAction("")   // 走 doActionFile：抽屉终端 + 确认弹窗
                                                        isArchive -> onArchiveEnter()
                                                        isExec -> {
                                                            editButtonCenter?.let {
                                                                EditAnimOrigin.xPx = it.first
                                                                EditAnimOrigin.yPx = it.second
                                                            }
                                                            onFileOp("edit", "")
                                                        }
                                                        else -> { swayTick += 1; onAction("") }
                                                    }
                                                    closeIsland()
                                                }
                                            }
                                        }
                                    }
                                }
                                10 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("移动", Color(0xFF3A3A3C)) {
                                                onFileOp("move", oppositePath)
                                                closeIsland()
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("复制", Color(0xFF007AFF)) {
                                                onFileOp("copy", oppositePath)
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                11 -> {
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = renameInput,
                                        onValueChange = { renameInput = it },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            color = Color.White,
                                            fontSize = 12.sp
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                                            .padding(8.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("确定", Color(0xFF007AFF)) {
                                                if (renameInput.isNotBlank()) {
                                                    onFileOp("rename", renameInput.trim())
                                                }
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                12 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("确认删除", Color(0xFFFF3B30)) {
                                                onFileOp("delete", "")
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                0 -> {
                                    GradientActionButton("data/储存", Color(0xFF007AFF), 0) { switchStep(2) }
                                    GradientActionButton("文件/文件夹", Color(0xFF007AFF), 2) { switchStep(1) }
                                    GradientActionButton("跳转", Color(0xFF007AFF), 3) { switchStep(4) }
                                    GradientActionButton("搜索", Color(0xFF007AFF), 4) { closeIslandThen { onSearch() } }
                                }
                                1 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("创建文件", Color(0xFF3A3A3C)) {
                                                createIsDir = false
                                                jumpInput = ""
                                                switchStep(6)
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("创建文件夹", Color(0xFF007AFF)) {
                                                createIsDir = true
                                                jumpInput = ""
                                                switchStep(6)
                                            }
                                        }
                                    }
                                }
                                2 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("data", Color(0xFF3A3A3C)) {
                                                // 直接按活动区域跳转（不再点一下）
                                                if (fromRight) onGoRight("/data/") else onGoLeft("/data/")
                                                closeIsland()
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("储存", Color(0xFF007AFF)) {
                                                if (fromRight) onGoRight("/storage/emulated/0/") else onGoLeft("/storage/emulated/0/")
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                3 -> {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        IslandActionButton("跳转", Color(0xFF007AFF)) {
                                            // 按活动区域跳转
                                            if (fromRight) onGoRight(paneTarget) else onGoLeft(paneTarget)
                                            closeIsland()
                                        }
                                    }
                                }
                                4 -> {
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = jumpInput,
                                        onValueChange = { jumpInput = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                                            .padding(8.dp),
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            color = Color.White,
                                            fontSize = 12.sp
                                        ),
                                        singleLine = true
                                    )
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        IslandActionButton("跳转", Color(0xFF007AFF)) {
                                            // 按活动区域跳转（右滑右、左滑左）
                                            if (fromRight) onGoRight(jumpInput) else onGoLeft(jumpInput)
                                            closeIsland()
                                        }
                                    }
                                }
                                7 -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .background(Color(0xFF0E0E10), SmoothCornerShape(12.dp))
                                            .padding(6.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .verticalScroll(rememberScrollState())
                                        ) {
                                            if (suApps.isEmpty()) {
                                                Text(text = "没有应用", fontSize = 11.sp, color = Color(0xFFBDBDBD))
                                            } else {
                                                suApps.forEach { app ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(bottom = 6.dp)
                                                            .background(Color(0x33FFFFFF), SmoothCornerShape(10.dp))
                                                            .padding(1.dp)
                                                            .background(Color(0xFF16161A), SmoothCornerShape(10.dp))
                                                            .clickable {
                                                                onExtractApp(app.pkg, app.label)
                                                                jumpStep = 0
                                                                navTarget = null
                                                                navMode = false
                                                                expanded = false
                                                            }
                                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        val iconBmp = app.icon
                                                        if (iconBmp != null) {
                                                            Image(
                                                                bitmap = iconBmp.asImageBitmap(),
                                                                contentDescription = null,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                        }
                                                        Text(
                                                            text = app.label,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            color = Color.White,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = jumpInput,
                                        onValueChange = { jumpInput = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                                            .padding(8.dp),
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            color = Color.White,
                                            fontSize = 12.sp
                                        ),
                                        singleLine = true
                                    )
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        IslandActionButton("创建", Color(0xFF007AFF)) {
                                            val nm = jumpInput.trim()
                                            if (nm.isNotEmpty()) {
                                                navScope.launch {
                                                    val dir = (if (fromRight) rightPath else leftPath).trimEnd('/').ifEmpty { "/" }
                                                    val full = if (dir == "/") "/" + nm else dir + "/" + nm
                                                    if (ZipView.isZipPath(dir)) {
                                                        closeIsland()
                                                        showIosToast("压缩包内不能创建")
                                                        return@launch
                                                    }
                                                    var code = -1
                                                    var errText = ""
                                                    withContext(Dispatchers.IO) {
                                                        try {
                                                            val q = "'" + full.replace("'", "'\\''") + "'"
                                                            // 创建 + 校验合成一次 su，并用明确的退出码标记判断；
                                                            // 已存在返回 2，避免“看起来没效果”。
                                                            val check = if (createIsDir) "[ -d " else "[ -f "
                                                            val out = suNow(
                                                                "if [ -e " + q + " ]; then echo __XYRC=2; else " +
                                                                    (if (createIsDir) "mkdir -p " else "touch ") + q + " 2>&1; " +
                                                                    "if " + check + q + " ]; then echo __XYRC=0; else echo __XYRC=1; fi; fi"
                                                            )
                                                            code = xyrcOf(out)
                                                            errText = out.lines()
                                                                .map { it.trim() }
                                                                .lastOrNull { it.isNotEmpty() && !it.startsWith("__XYRC=") }
                                                                ?.take(90) ?: ""
                                                        } catch (t: Throwable) {
                                                        }
                                                    }
                                                    val ok = code == 0
                                                    if (ok) {
                                                        DustState.condense = DustState.condense + setOf(full)
                                                    }
                                                    // 直接刷新当前列表；350ms 后再刷一次，避免文件刚落地时列表抢读
                                                    onRefresh()
                                                    closeIsland()
                                                    showIosToast(
                                                        when (code) {
                                                            0 -> "已创建 " + nm
                                                            2 -> "已存在 " + nm
                                                            else -> {
                                                                val why = when {
                                                                    errText.contains("Read-only file system", true) -> "只读文件系统（需挂载读写）"
                                                                    errText.contains("Permission denied", true) -> "没有权限"
                                                                    errText.contains("No such file or directory", true) -> "父目录不存在"
                                                                    errText.isNotEmpty() -> errText
                                                                    else -> "未知原因"
                                                                }
                                                                "创建失败：" + why
                                                            }
                                                        }
                                                    )
                                                    if (ok) {
                                                        kotlinx.coroutines.delay(350)
                                                        onRefresh()
                                                        kotlinx.coroutines.delay(2600)
                                                        DustState.condense = DustState.condense - setOf(full)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = terminalMode,
                enter = expandVertically(animationSpec = tween(360, easing = zyEase), expandFrom = Alignment.CenterVertically) + fadeIn(tween(160)),
                exit = shrinkVertically(animationSpec = tween(260, easing = zyEase), shrinkTowards = Alignment.CenterVertically) + fadeOut(tween(160))
            ) {
                val termScroll = rememberScrollState()
                    LaunchedEffect(termText) {
                        termScroll.animateScrollTo(termScroll.maxValue)
                    }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = ansiAnnotated(termText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .verticalScroll(termScroll),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.text.BasicTextField(
                            value = termInput,
                            onValueChange = onTermInput,
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = SmoothCornerShape(12.dp),
                                    clip = false,
                                    ambientColor = Color(0x66000000),
                                    spotColor = Color(0x66000000)
                                )
                                .clip(SmoothCornerShape(12.dp))
                                .background(Color(0xFF0E0E10))
                                .border(0.5.dp, Color(0x33FFFFFF), SmoothCornerShape(12.dp))
                                .padding(4.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 22.sp
                            ),
                            singleLine = true
                        )
                        Box(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .height(30.dp)
                                .clip(SmoothCornerShape(8.dp))
                                .background(Color(0xFF0A84FF))
                                .clickable { onTermRun() }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("发送", fontSize = 12.sp, color = Color.White)
                        }

                    }
                }
            }

            AnimatedVisibility(
                visible = sel != null && !terminalMode && !navMode && !soPanel,
                enter = expandVertically(
                    animationSpec = tween(360, easing = zyEase),
                    expandFrom = Alignment.CenterVertically
                ) + fadeIn(tween(160)),
                exit = shrinkVertically(
                    animationSpec = tween(260, easing = zyEase),
                    shrinkTowards = Alignment.CenterVertically
                ) + fadeOut(tween(160))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            IslandActionButton("删除", Color(0xFFFF3B30)) {
                                // 进入确认删除：上一个事件先清掉
                                pendingUndo = null
                                switchStep(12)
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f).onGloballyPositioned { c ->
                                val p = c.positionInWindow()
                                editButtonCenter = (p.x + c.size.width / 2f) to (p.y + c.size.height / 2f)
                            }
                        ) {
                            IslandActionButton(actionLabel, actionColor) {
                                if (actionLabel == "查看") {
                                    sel?.let { onPreview(it) }
                                } else if (actionLabel == "更多") openArchive()
                                else if (actionLabel == "编辑") {
                                    editButtonCenter?.let {
                                        EditAnimOrigin.xPx = it.first
                                        EditAnimOrigin.yPx = it.second
                                    }
                                    onFileOp("edit", "")
                                } else if (lowerSel.endsWith(".so")) soPanel = true
                                else onAction("")
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = soPanel && sel != null && !terminalMode && !navMode,
                enter = expandVertically(
                    animationSpec = tween(260, easing = zyEase),
                    expandFrom = Alignment.CenterVertically
                ) + fadeIn(tween(180)),
                exit = shrinkVertically(
                    animationSpec = tween(240, easing = zyEase),
                    shrinkTowards = Alignment.CenterVertically
                ) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = soInput,
                        onValueChange = { soInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                            .padding(8.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 12.sp
                        ),
                        singleLine = true
                    )
                    IslandActionButton("启动", Color(0xFF007AFF)) {
                        // 输入框有内容 -> 用 su 写入密钥文件第二行（App 无权限直接写）；空 -> 读第二行
                        navScope.launch {
                            val manual = soInput.trim()
                            val key = withContext(Dispatchers.IO) {
                                try {
                                    fun sq(x: String) = "'" + x.replace("'", "'\''") + "'"
                                    if (manual.isNotEmpty()) {
                                        // 只改第 2 行，保留 1/3/4/5（之前 printf 会截断后面几行）
                                        val cmd = "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; " +
                                            "[ -f \"\$F\" ] || : > \"\$F\" ; " +
                                            "awk -v n=2 -v v=" + sq(manual) + " 'NR==n{print v; f=1; next} {print} END{if(!f) for(i=NR+1;i<=n;i++) print (i==n?v:\"\")}' \"\$F\" > ${xyFlagRoot}/xy_kf2 && cat ${xyFlagRoot}/xy_kf2 > \"\$F\" ; rm -f ${xyFlagRoot}/xy_kf2 ; chmod 600 \"\$F\""
                                        Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd)).waitFor()
                                        manual
                                    } else {
                                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                            "sed -n '2p' '/data/user/0/com.tencent.THY/files/小鱼儿密钥' 2>/dev/null"))
                                        val o = pr.inputStream.bufferedReader().readText().trim()
                                        pr.waitFor()
                                        o.ifEmpty { null }
                                    }
                                } catch (t: Throwable) {
                                    manual.ifEmpty { null }
                                }
                            }
                            onAction(key ?: soInput)
                        }
                        soPanel = false
                    }
                }
            }
        }
    }
}

@Composable
private fun GradientActionButton(
    label: String,
    color: Color,
    index: Int = 0,
    onClick: () -> Unit
) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(color, RoundedCornerShape(percent = 50))
            .padding(vertical = 11.dp),
        fontSize = 14.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = Color.White
    )
}

@Composable
private fun DarkActionButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color(0xFF16161A), RoundedCornerShape(percent = 50))
            .border(0.5.dp, Color(0xFF3A3A3C), RoundedCornerShape(percent = 50))
            .padding(vertical = 11.dp),
        fontSize = 14.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = Color.White
    )
}

@Composable
private fun FileBigButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color(0xFF16161A), SmoothCornerShape(26.dp))
            .border(0.5.dp, Color(0xFF3A3A3C), SmoothCornerShape(26.dp))
            .padding(vertical = 15.dp),
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = Color.White
    )
}

@Composable
private fun NavIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(percent = 50))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun IosTextButton(label: String, color: Color, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        fontSize = 16.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = color
    )
}

@Composable
private fun IslandActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(color, RoundedCornerShape(percent = 50))
            .padding(vertical = 11.dp),
        fontSize = 14.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = Color.White
    )
}

@Composable
private fun TerminalOverlay(
    text: String,
    input: String,
    onInputChange: (String) -> Unit,
    onRun: () -> Unit,
    onExit: () -> Unit
) {
    val scroll = rememberScrollState()
    var fontScale by remember { mutableStateOf(1f) }
    // 进入动画和模式面板（FPS+/性能模式/执行此文件）一致：
    // 从岛上的放大按钮位置缩放展开 + 淡入
    val enter = remember { androidx.compose.animation.core.Animatable(0f) }
    val exitScope = androidx.compose.runtime.rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        enter.animateTo(
            1f,
            animationSpec = tween(420, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
    }
    // 缩小：先按面板同款缩放淡出，再交给父级移除
    val closeWithAnim: () -> Unit = {
        if (!closing) {
            closing = true
            exitScope.launch {
                enter.animateTo(
                    0f,
                    animationSpec = tween(280, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                )
                onExit()
            }
        }
    }
    LaunchedEffect(text) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f)
            // 背景和内容一起从灵动岛中间缩放/淡入，不再只有内容动
            .graphicsLayer {
                val p = enter.value
                val sc = 0.25f + 0.75f * p
                scaleX = sc
                scaleY = sc
                alpha = p
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.075f)
            }
            .background(Color(0xE6000000))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SelectionContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Text(
                        // 全屏终端和灵动岛里的小终端一致：深底浅字 + ansiAnnotated 配色
                        text = ansiAnnotated(text),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    do {
                                        val ev = awaitPointerEvent()
                                        if (ev.changes.size >= 2) {
                                            val zoom = ev.calculateZoom()
                                            if (zoom != 1f && zoom > 0f) {
                                                fontScale = (fontScale * zoom).coerceIn(0.6f, 3f)
                                                ev.changes.forEach { it.consume() }
                                            }
                                        }
                                    } while (ev.changes.any { it.pressed })
                                }
                            }
                            .verticalScroll(scroll),
                        fontSize = (12f * fontScale).sp,
                        lineHeight = (18f * fontScale).sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = input,
                        onValueChange = onInputChange,
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = SmoothCornerShape(12.dp),
                                clip = false,
                                ambientColor = Color(0x66000000),
                                spotColor = Color(0x66000000)
                            )
                            .clip(SmoothCornerShape(12.dp))
                            .background(Color(0xFF0E0E10))
                            .border(0.5.dp, Color(0x33FFFFFF), SmoothCornerShape(12.dp))
                            .padding(4.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 11.sp,
                            lineHeight = 22.sp
                        ),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Send
                        ),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onSend = { onRun() }
                        )
                    )
                    IconButton(onClick = closeWithAnim, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.FullscreenExit,
                            contentDescription = "缩小",
                            tint = Color(0xFFB0B0B0)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .height(30.dp)
                            .clip(SmoothCornerShape(8.dp))
                            .background(Color(0xFF0A84FF))
                            .clickable { onRun() }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("发送", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun YukiWave(color: Color, running: Boolean, modifier: Modifier = Modifier) {
    val phase = remember { Animatable(0f) }
    val fill = remember { Animatable(0f) }
    val finishing = remember { mutableStateOf(false) }
    val round = remember { mutableStateOf(0) }
    LaunchedEffect(running) {
        if (running) {
            fill.snapTo(0f)
            while (true) {
                phase.snapTo(0f)
                phase.animateTo(1f, tween(900, easing = LinearEasing))
                round.value = round.value + 1
            }
        } else {
            finishing.value = true
            phase.animateTo(1f, tween(450, easing = LinearEasing))
            phase.snapTo(0f)
            phase.animateTo(1f, tween(320, easing = LinearEasing))
            round.value = round.value + 1
            finishing.value = false
            fill.animateTo(1f, tween(340, easing = LinearEasing))
        }
    }
    Canvas(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .height(12.dp)
            .clipToBounds()
    ) {
        val cy = size.height / 2f
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(0f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        if (running || finishing.value) {
            val seg = size.width * (0.30f + 0.10f * kotlin.math.min(round.value, 4).toFloat())
            val amp = 2.6.dp.toPx()
            for (k in 0 until 2) {
                val p = (phase.value + k * 0.5f) % 1f
                val x0 = -seg + p * (size.width + seg)
                val path = Path()
                var x = 0f
                while (x <= seg) {
                    val px = x0 + x
                    val py = cy + amp * kotlin.math.sin(x / 26.dp.toPx() * 6.2831855f - phase.value * 6.2831855f)
                    if (x <= 0f) path.moveTo(px, py) else path.lineTo(px, py)
                    x += 1f
                }
                val ribbon = Brush.horizontalGradient(
                    0f to color.copy(alpha = 0.05f),
                    0.14f to color,
                    0.86f to color,
                    1f to color.copy(alpha = 0.05f)
                )
                drawPath(
                    path = path,
                    brush = ribbon,
                    alpha = 0.18f,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    brush = ribbon,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
        if (fill.value > 0.001f) {
            drawLine(
                color = color,
                start = Offset(0f, cy),
                end = Offset(size.width * fill.value.coerceIn(0f, 1f), cy),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ModePanel(onDismiss: () -> Unit, onRunExec: (String) -> Unit = {}) {
    Box(
        modifier = Modifier.fillMaxSize().clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.width(300.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 小字：直接读 /data/user/0/com.tencent.THY/files/小鱼儿密钥 第 6 行（脚本开启时写入机型名）
            var devLabel by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf("")
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                devLabel = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                            "sed -n '6p' '/data/user/0/com.tencent.THY/files/小鱼儿密钥' 2>/dev/null"))
                        val v = pr.inputStream.bufferedReader().readText().trim()
                        pr.waitFor()
                        if (v.isEmpty()) "未适配此机型" else v
                    } catch (t: Throwable) { "未适配此机型" }
                }
            }
            ModeButton(Icons.Rounded.DarkMode, "FPS+", subtitle = "根据帧率调节频率")
            ModeButton(Icons.Rounded.AcUnit, "性能模式", subtitle = "游戏运行时固定${PERF_MODE_PERCENT}%频率 + 线程优化")
            ModeButton(Icons.Rounded.Folder, "执行此文件", onRun = {
                onDismiss()
                onRunExec(it)
            })
            ModeButton(Icons.Rounded.Folder, "执行此文件", slot = "path2", onRun = {
                onDismiss()
                onRunExec(it)
            })
            ModeButton(Icons.Rounded.Folder, "执行此文件", slot = "path3", onRun = {
                onDismiss()
                onRunExec(it)
            })
        }
    }
}

private fun execSlotKey(slot: String): String = if (slot.isBlank()) "path" else slot

private fun loadExecPath(ctx: android.content.Context, slot: String): String? {
    // 优先读 SharedPreferences：密钥文件会被保存密钥/机型的 echo 覆盖，之前的路径就丢了
    val key = execSlotKey(slot)
    runCatching {
        val v = ctx.getSharedPreferences("yx_exec", 0).getString("exec_" + key, null)
        if (!v.isNullOrBlank()) return v
    }
    return try {
        val lineNo = when (key) { "path" -> 3; "path2" -> 4; "path3" -> 5; else -> 3 }
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
            "sed -n '" + lineNo + "p' '/data/user/0/com.tencent.THY/files/小鱼儿密钥' 2>/dev/null"))
        val o = pr.inputStream.bufferedReader().readText().trim()
        pr.waitFor()
        o.ifEmpty { null }
    } catch (t: Throwable) {
        null
    }
}

@Composable
private fun ModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onRun: ((String) -> Unit)? = null,
    slot: String = "path"
) {
    var on by remember { mutableStateOf(false) }
    var clickTick by remember { mutableStateOf(0) }
    var execPath by remember { mutableStateOf<String?>(null) }
    val ctxMsg = androidx.compose.ui.platform.LocalContext.current
    var latencyMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        latencyMsg = ctxMsg.getSharedPreferences("yx_mode", 0).getString("msg_" + title, null)
        // 进界面就读取"执行此文件"的路径（不用点击）
        if (title == "执行此文件") {
            execPath = withContext(kotlinx.coroutines.Dispatchers.IO) { loadExecPath(ctxMsg, slot) }
        }
        // 进界面检测 FPS+ / 性能模式开关
        if (title == "FPS+") {
            on = ctxMsg.getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
        }
        if (title == "性能模式") {
            on = ctxMsg.getSharedPreferences("settings", 0).getBoolean("perf_mode", false)
        }
    }
    LaunchedEffect(latencyMsg) {
        val v = latencyMsg
        if (v != null) {
            ctxMsg.getSharedPreferences("yx_mode", 0).edit().putString("msg_" + title, v).apply()
        }
    }
    val ctx3 = androidx.compose.ui.platform.LocalContext.current
    val scope2 = rememberCoroutineScope()
    var showPathDialog by remember { mutableStateOf(false) }
    var showKeyDialog by remember { mutableStateOf(false) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var urlInput by remember { mutableStateOf("") }
    var pathInput by remember { mutableStateOf("") }
    var keyInput by remember { mutableStateOf("") }
    suspend fun refreshLatency() {
        latencyMsg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    fun measure(p: String): Double {
                        var best = Double.MAX_VALUE
                        for (r in 0 until 3) {
                            val iter = 8000
                            val t0 = System.nanoTime()
                            for (i in 0 until iter) {
                                try {
                                    android.system.Os.stat(p)
                                } catch (e: Throwable) {
                                }
                            }
                            val per = (System.nanoTime() - t0).toDouble() / iter
                            if (per < best) best = per
                        }
                        return best
                    }
                    val den = (measure("/data/system") + measure("/data/misc")) / 2.0
                    val mod = measure("/data/adb/modules")
                    if (mod - den > 500.0) "会拉闸" else "不会拉闸"
                } catch (t: Throwable) {
                    null
                }
            }
    }
    // 首次进入跳过，只有用户点击（on 变化）才执行
    var modeFirstRun by remember { mutableStateOf(true) }
    LaunchedEffect(title, clickTick) {
        if (clickTick == 0) return@LaunchedEffect
        if (title == "FPS+") {
            val enabling = on
            writeFpsLog(ctx3, "点击: FPS+ " + if (enabling) "开" else "关")
            ctx3.getSharedPreferences("settings", 0).edit().putBoolean("fps_plus", enabling).apply()
            latencyMsg = if (enabling) "已开启（按实时帧率调节）" else "已关闭"
            return@LaunchedEffect
        }
        if (title == "性能模式") {
            val enabling = on
            writePerfLog(ctx3, "点击: 性能模式 " + if (enabling) "开" else "关")
            ctx3.getSharedPreferences("settings", 0).edit().putBoolean("perf_mode", enabling).apply()
            try {
                if (enabling) {
                    // 独立服务：不碰显示帧率/ FPS+ / FpsOverlayService
                    ctx3.startForegroundService(android.content.Intent(ctx3, PerfModeService::class.java))
                } else {
                    ctx3.stopService(android.content.Intent(ctx3, PerfModeService::class.java))
                }
            } catch (t: Throwable) {}
            latencyMsg = if (enabling) "已开启（游戏运行时固定${PERF_MODE_PERCENT}%频率 + 线程优化）" else "已关闭"
            return@LaunchedEffect
        }
        if (title == "执行此文件") {
            // 点击时也刷新一次（保险）
            execPath = withContext(kotlinx.coroutines.Dispatchers.IO) { loadExecPath(ctxMsg, slot) }
        }
        if (title == "隐藏BL") {
            on = ctx3.getSharedPreferences("yx_mode", 0).getBoolean("bl", false) ||
                withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    fun q(c: String): String {
                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                        val o = pr.inputStream.bufferedReader().readText()
                        pr.waitFor()
                        return o
                    }
                    val mod = q("grep -l 'alwaysstrong\\|小鱼儿附属' /data/adb/modules/*/module.prop 2>/dev/null | head -n1").trim()
                    val vs = q("getprop ro.boot.verifiedbootstate 2>/dev/null").trim()
                    val lk = q("getprop ro.boot.flash.locked 2>/dev/null").trim()
                    mod.isNotEmpty() || (vs == "green" && lk == "1")
                } catch (t: Throwable) {
                    false
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            // 正常胶囊（不要连续曲率）
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0x8C000000))
            .clickable {
                on = !on
                clickTick++
                if (title == "刷入内核模块") {
                    latencyMsg = "导出中…"
                    scope2.launch {
                        val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                fun sh(c: String): String {
                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                                    val o = pr.inputStream.bufferedReader().readText()
                                    pr.waitFor()
                                    return o
                                }
                                val rel = sh("uname -r 2>/dev/null").trim()
                                val ver = rel.substringBefore('-')
                                val mm = ver.split(".").take(2).joinToString(".")
                                val sdk = android.os.Build.VERSION.SDK_INT
                                val android = when {
                                    sdk >= 36 -> "android17"
                                    sdk >= 35 -> "android16"
                                    sdk >= 34 -> "android15"
                                    sdk >= 33 -> "android14"
                                    sdk >= 31 -> "android13"
                                    else -> "android12"
                                }
                                val candidates = listOf(
                                    android + "-" + mm + "_lkm.ko.bin",
                                    android + "-" + mm + "_susfs_guard_lkm.ko.bin"
                                )
                                val assets = ctx3.assets
                                val listed = assets.list("lkm")?.toList() ?: emptyList()
                                // prefer the file whose kmi matches both android level and kernel line
                                val pick = listed.firstOrNull { it.startsWith(android + "-" + mm) }
                                    ?: listed.firstOrNull { it.startsWith(android) && it.contains(mm) }
                                    ?: candidates.firstOrNull { it in listed }
                                if (pick == null) {
                                    "无匹配模块(" + android + "-" + mm + ")"
                                } else {
                                    val key = byteArrayOf(
                                        -89, 31, 60, -98, 91, 45, -124, 96, -7, -63, -25, -93,
                                        -43, -72, 32, 70, 19, -49, -98, 122, 91, 45, -124, 97,
                                        -16, -29, -55, -89, -75, -46, 70, 24
                                    )
                                    val raw = assets.open("lkm/" + pick).readBytes()
                                    val plain = ByteArray(raw.size) { i ->
                                        (raw[i].toInt() xor key[i % key.size].toInt()).toByte()
                                    }
                                    val dir = java.io.File("/data/user/0/com.tencent.THY/files")
                                    dir.mkdirs()
                                    val out = java.io.File(dir, pick.removeSuffix(".bin"))
                                    out.writeBytes(plain)
                                    sh("chmod 644 '" + out.absolutePath.replace("'", "'\\''") + "'")
                                    "已导出 " + out.name
                                }
                            } catch (t: Throwable) {
                                "导出失败"
                            }
                        }
                        latencyMsg = msg
                    }
                }
                ctx3.getSharedPreferences("yx_mode", 0).edit().putBoolean(
                    when (title) {
                        "隐藏BL" -> "bl"
                        else -> "none"
                    },
                    on
                ).apply()
                if (title == "下载RT驱动") {
                    urlInput = ctx3.getSharedPreferences("yx_exec", 0).getString("rt_url", "") ?: ""
                    showUrlDialog = true
                }
                if (title == "执行此文件" && onRun != null) {
                    val savedPath = execPath
                    if (savedPath.isNullOrBlank()) {
                        latencyMsg = "暂无设置"
                    } else {
                        onRun(savedPath)
                    }
                } else if (title == "执行此文件") {
                    val path = execPath
                    if (path.isNullOrBlank()) {
                        latencyMsg = "暂无设置"
                    } else if (path.endsWith(".zip")) {
                        // zip = 模块 → ksud 安装（不是 sh 执行）
                        val qz = "'" + path.replace("'", "'\''") + "'"
                        val cmd = "ZID=$(unzip -p " + qz + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\r') ; " +
                            "[ -n \"\$ZID\" ] && { rm -rf \"/data/adb/modules/\$ZID\" \"/data/adb/modules_update/\$ZID\" ; } ; " +
                            "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; " +
                            "\"/data/adb/ksud\" module install " + qz + " 2>&1 ; " +
                            "if [ -f \"/data/adb/modules/\$ZID/module.prop\" ] || [ -f \"/data/adb/modules_update/\$ZID/module.prop\" ]; then echo \"[OK] \$ZID installed\" ; else echo \"[FAIL]\" ; fi"
                        latencyMsg = "安装模块…"
                        scope2.launch {
                            withContext(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd))
                                    val o = pr.inputStream.bufferedReader().readText()
                                    pr.waitFor()
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        latencyMsg = o.take(200).replace("\n", " ")
                                    }
                                } catch (t: Throwable) {
                                    withContext(kotlinx.coroutines.Dispatchers.Main) { latencyMsg = "安装失败: " + (t.message ?: "") }
                                }
                            }
                        }
                    } else if (path.endsWith(".so")) {
                        keyInput = ""
                        showKeyDialog = true
                    } else {
                        latencyMsg = "执行中…"
                        scope2.launch {
                            val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    fun su2(c: String): String {
                                        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                                        val o = pr.inputStream.bufferedReader().readText()
                                        pr.waitFor()
                                        return o
                                    }
                                    val q = "'" + path.replace("'", "'\\''") + "'"
                                    val out = su2("export HOME=" + xyWorkRoot + "; export TMPDIR=" + xyWorkRoot + "; " +
                                        "cd '" + java.io.File(path).parent + "' 2>/dev/null; " +
                                        "chmod 755 $q 2>/dev/null; sh $q 2>&1 | tail -n 2")
                                    (if (out.contains("fail") || out.contains("error")) "执行失败" else "已执行")
                                } catch (t: Throwable) {
                                    "执行异常"
                                }
                            }
                            latencyMsg = msg
                        }
                    }
                }
                if (title == "隐藏BL") {
                    val enabling = on
                    latencyMsg = "处理中…"
                    scope2.launch {
                        val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                fun su(c: String): String {
                                    val p = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                                    val out = p.inputStream.bufferedReader().readText()
                                    p.waitFor()
                                    return out
                                }
                                // resetprop is what makes the props invisible to detection
                                if (enabling) {
                                    su("resetprop ro.boot.verifiedbootstate green 2>/dev/null; " +
                                        "resetprop ro.boot.flash.locked 1 2>/dev/null; " +
                                        "resetprop ro.boot.veritymode enforcing 2>/dev/null; " +
                                        "resetprop ro.secureboot.lockstate locked 2>/dev/null; " +
                                        "resetprop ro.boot.warranty_bit 0 2>/dev/null; true")
                                    // download through the app (Android has no curl), then hand it to ksud
                                    su("mkdir -p /data/local/tmp")
                                    val cacheZip = java.io.File(ctx3.cacheDir, "as.zip")
                                    try {
                                        if (!cacheZip.exists() || cacheZip.length() < 10000) {
                                            val conn = java.net.URL(
                                                "https://gitlab.com/api/v4/projects/87739512/packages/generic/AlwaysStrong/v1.0.5-r2/AlwaysStrong-v1.0.5.zip"
                                            ).openConnection() as java.net.HttpURLConnection
                                            conn.connectTimeout = 20000
                                            conn.readTimeout = 60000
                                            conn.instanceFollowRedirects = true
                                            conn.inputStream.use { input ->
                                                cacheZip.outputStream().use { out -> input.copyTo(out) }
                                            }
                                        }

                                    } catch (t: Throwable) {
                                    }
                                    val ksud = ctx3.applicationInfo.nativeLibraryDir + "/libthyk.so"
                                    su("'" + ksud.replace("'", "'\''") + "' module install '" + cacheZip.absolutePath.replace("'", "'\''") + "' 2>&1")
                                    // rename it so the module list shows 小鱼儿附属
                                    su("for d in /data/adb/modules/*/; do " +
                                        "if [ -f \"\${d}module.prop\" ] && grep -qi 'alwaysstrong' \"\${d}module.prop\" 2>/dev/null; then " +
                                        "sed -i 's/^name=.*/name=小鱼儿附属/' \"\${d}module.prop\" 2>/dev/null; " +
                                        "sed -i 's/^description=.*/description=小鱼儿bl控制器/' \"\${d}module.prop\" 2>/dev/null; " +
                                        "fi; done; true")
val modDir = su("grep -l '小鱼儿附属' /data/adb/modules/*/module.prop 2>/dev/null | head -n1").trim()
                                    val vs = su("getprop ro.boot.verifiedbootstate 2>/dev/null").trim()
                                    val lk = su("getprop ro.boot.flash.locked 2>/dev/null").trim()
                                    val propOk = vs == "green" && lk == "1"
                                    val modOk = modDir.isNotEmpty()
                                    (if (modOk) "小鱼儿附属已装·重启" else "模块安装失败") +
                                        (if (propOk) " · BL✓" else " · BL✗")
                                } else {
                                    su("resetprop --delete ro.boot.verifiedbootstate 2>/dev/null; " +
                                        "resetprop --delete ro.boot.flash.locked 2>/dev/null; " +
                                        "resetprop --delete ro.boot.veritymode 2>/dev/null; " +
                                        "resetprop --delete ro.secureboot.lockstate 2>/dev/null; " +
                                        "resetprop --delete ro.boot.warranty_bit 2>/dev/null; true")
                                    su("for d in /data/adb/modules/*/; do " +
                                        "if [ -f \"\${d}module.prop\" ] && grep -qi 'alwaysstrong\\|小鱼儿附属' \"\${d}module.prop\" 2>/dev/null; then touch \"\${d}disable\"; fi; done; " +
                                        "pkill -9 -f 'alwaysstrong' 2>/dev/null; pkill -9 -f 'keybox' 2>/dev/null; true")
                                    "已停用（模块 disable，重启后不加载）"
                                }
                            } catch (t: Throwable) {
                                "操作失败"
                            }
                        }
                        latencyMsg = msg
                    }
                }
            }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.Center)
            )
            Text(
                text = subtitle ?: (execPath ?: latencyMsg)
                    ?: (if (title == "执行此文件") (execPath ?: "暂无设置") else ""),
                // 深色胶囊上的小字：浅灰白
                color = Color(0x99FFFFFF),
                fontSize = 9.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .then(
                        if (title == "执行此文件") {
                            Modifier.clickable {
                                pathInput = execPath ?: ""
                                showPathDialog = true
                            }
                        } else Modifier
                    )
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "开",
                color = if (on) Color.White else Color(0xFF5A5A5E),
                fontSize = 15.sp,
                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(text = " | ", color = Color(0xFF6A6A6E), fontSize = 15.sp)
            Text(
                text = "关",
                color = if (!on) Color.White else Color(0xFF5A5A5E),
                fontSize = 15.sp,
                fontWeight = if (!on) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
    if (showUrlDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showUrlDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            val urlPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                urlPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .width(240.dp)
                    .graphicsLayer {
                        scaleX = urlPop.value
                        scaleY = urlPop.value
                        alpha = ((urlPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "驱动 zip 直链",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { showUrlDialog = false },
                        contentAlignment = Alignment.Center
                    ) { Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF)) }
                    Box(modifier = Modifier.width(0.33.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            val u = urlInput.trim()
                            ctx3.getSharedPreferences("yx_exec", 0).edit().putString("rt_url", u).apply()
                            showUrlDialog = false
                            if (u.isNotEmpty()) {
                                latencyMsg = "下载中…"
                                scope2.launch {
                                    val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        try {
                                            val dir = java.io.File("/data/user/0/com.tencent.THY/files")
                                            dir.mkdirs()
                                            val zip = java.io.File(dir, "rtdrv.zip")
                                            val conn = java.net.URL(u).openConnection() as java.net.HttpURLConnection
                                            conn.connectTimeout = 20000
                                            conn.readTimeout = 120000
                                            conn.instanceFollowRedirects = true
                                            conn.inputStream.use { input ->
                                                zip.outputStream().use { out -> input.copyTo(out) }
                                            }
                                            val pr = ProcessBuilder(
                                                suBin(), "--mount-master", "-c",
                                                "cd '/data/user/0/com.tencent.THY/files' && " +
                                                    "(unzip -o -q rtdrv.zip 2>/dev/null || busybox unzip -o rtdrv.zip 2>/dev/null || tar -xf rtdrv.zip) ; " +
                                                    "chmod 644 /data/user/0/com.tencent.THY/files/*.sh 2>/dev/null ; ls /data/user/0/com.tencent.THY/files/*.sh 2>/dev/null | wc -l"
                                            ).redirectErrorStream(true).start()
                                            val out = pr.inputStream.bufferedReader().readText()
                                            pr.waitFor()
                                            val n = out.trim().lines().lastOrNull()?.trim() ?: "?"
                                            "已下载并解压 $n 个脚本"
                                        } catch (t: Throwable) {
                                            "下载失败：" + (t.message ?: "")
                                        }
                                    }
                                    latencyMsg = msg
                                }
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) { Text("下载", fontSize = 17.sp, color = Color(0xFF0A84FF), fontWeight = FontWeight.SemiBold) }
                }
            }
        
            }
        }
    }
    if (showPathDialog) {
        // 与重命名弹窗同款：标题 + 输入框 + 分割线 + 取消|确定
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showPathDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            val pathPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                pathPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .then(
                        if (pathPop.value < 0.995f) Modifier.blur(((1f - pathPop.value) * 30f).coerceIn(0f, 4f).dp)
                        else Modifier
                    )
                    .graphicsLayer {
                        scaleX = pathPop.value
                        scaleY = pathPop.value
                        alpha = ((pathPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "执行文件路径",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = pathInput,
                        onValueChange = { pathInput = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "取消",
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { showPathDialog = false }.padding(vertical = 8.dp),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0A84FF),
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Text(
                        "确定",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0A84FF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            run {
                    val v = pathInput.trim()
                    val lineNo = when (execSlotKey(slot)) { "path" -> 3; "path2" -> 4; "path3" -> 5; else -> 3 }
                    execPath = v
                    showPathDialog = false
                    // 主存储：SharedPreferences（密钥文件里的旧位置会被 echo 覆盖冲掉）
                    runCatching {
                        ctxMsg.getSharedPreferences("yx_exec", 0).edit()
                            .putString("exec_" + execSlotKey(slot), v).apply()
                    }
                    scope2.launch {
                        withContext(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val sv = v.replace("'", "'\\''")
                                val awk = "awk -v n=$lineNo -v v='" + sv + "' 'NR==n{print v; f=1; next} {print} END{if(!f) for(i=NR+1;i<=n;i++) print (i==n?v:\"\")}'"
                                val cmd = "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; " +
                                    "[ -f \"\$F\" ] || : > \"\$F\" ; " +
                                    awk + " \"\$F\" > ${xyFlagRoot}/xy_kf && cat ${xyFlagRoot}/xy_kf > \"\$F\" ; rm -f ${xyFlagRoot}/xy_kf ; chmod 600 \"\$F\""
                                Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd)).waitFor()
                            } catch (t: Throwable) {
                            }
                        }
                    }
                            }
                        }.padding(vertical = 8.dp)
                    )
                }
            }
        
            }
        }
    }
    if (showKeyDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showKeyDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dlgView = androidx.compose.ui.platform.LocalView.current
            LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(dlgView) } }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
                contentAlignment = Alignment.Center
            ) {

            val keyPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                keyPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .width(240.dp)
                    .graphicsLayer {
                        scaleX = keyPop.value
                        scaleY = keyPop.value
                        alpha = ((keyPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "so 密钥",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { showKeyDialog = false },
                        contentAlignment = Alignment.Center
                    ) { Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF)) }
                    Box(modifier = Modifier.width(0.33.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            val p2 = ctx3.getSharedPreferences("yx_exec", 0).getString("path", null)
                            showKeyDialog = false
                            if (!p2.isNullOrBlank()) {
                                latencyMsg = "执行中…"
                                scope2.launch {
                                    val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        try {
                                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                "export HOME=" + xyWorkRoot + "; export TMPDIR=" + xyWorkRoot + "; " +
                                                    "cd '" + java.io.File(p2).parent + "' 2>/dev/null; " +
                                                    "chmod 755 '" + p2.replace("'", "'\\''") + "' 2>/dev/null; " +
                                                    "'" + p2.replace("'", "'\\''") + "' -k '" + keyInput.replace("'", "'\\''") + "' 2>&1 | tail -n 2"))
                                            val o = pr.inputStream.bufferedReader().readText()
                                            pr.waitFor()
                                            if (o.contains("fail") || o.contains("error")) "执行失败" else "已执行 so"
                                        } catch (t: Throwable) {
                                            "执行异常"
                                        }
                                    }
                                    latencyMsg = msg
                                }
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) { Text("执行", fontSize = 17.sp, color = Color(0xFF0A84FF), fontWeight = FontWeight.SemiBold) }
                }
            }
        
            }
        }
    }
}

/**
 * 目录切换：单页滑入滑出（性能优先，不再同时渲染两套列表）
 * 进入：新页从右滑入、旧页左移 1/3；返回：反向。
 */
@Composable
private fun SlidingPane(
    current: String,
    fromLeft: Boolean = true,   // 右栏：分割线在左；左栏镜像
    zoomFrom: androidx.compose.ui.geometry.Rect? = null,
    modifier: Modifier = Modifier.fillMaxSize(),
    content: @Composable (String) -> Unit
) {
    // 栈式推进（iOS 手感）：用 graphicsLayer 位移，不走 layout（AnimatedContent 的 slide 每帧 layout 会卡）
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    var shown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(current) }
    var leaving by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var forward by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    androidx.compose.runtime.LaunchedEffect(current) {
        if (current == shown) return@LaunchedEffect
        val cur0 = current.trimEnd('/').ifEmpty { "/" }
        val old0 = shown.trimEnd('/').ifEmpty { "/" }
        forward = !(old0 != cur0 && (cur0 == "/" || old0.startsWith("$cur0/")))
        // 先把进度归零再换页：反过来会有一帧「新页已经到位、进度还是 1」→ 返回时闪一下
        progress.snapTo(0f)
        leaving = shown
        shown = current
        // 仿 iOS 导航转场：阻尼 1 的临界阻尼 spring（不回弹），刚度 320 ≈ response 0.35s
        progress.animateTo(
            1f,
            androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 320f)
        )
        leaving = null
    }
    androidx.compose.foundation.layout.Box(modifier = modifier.clipToBounds()) {
        val lv = leaving
        // 下层：进入子目录时的旧页（左移 30%）；返回时不需要
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                translationX = if (lv == null || !forward) 0f else -size.width * 0.3f * progress.value
            }.background(Color(0xFFF2F2F7))
        ) { if (lv != null && forward) content(lv) }
        // 当前页（常驻同一个 slot）：进入时从右滑入，返回时从左侧 -30% 滑回
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                translationX = if (lv == null) 0f
                else if (forward) size.width * (1f - progress.value)
                else -size.width * 0.3f * (1f - progress.value)
                // iOS 那种「整页压过来」的层次感：转场中给上层页左侧加阴影
                shadowElevation = if (lv != null && forward) 10.dp.toPx() else 0f
                shape = androidx.compose.ui.graphics.RectangleShape
                ambientShadowColor = Color(0x66000000)
                spotShadowColor = Color(0x66000000)
            }.background(Color(0xFFF2F2F7))
        ) { content(shown) }
        // 返回：被退回的旧页（子目录）要盖在最上层向右滑出，否则一开始就会被上一级遮住
        if (lv != null && !forward) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    translationX = size.width * progress.value
                    shadowElevation = 10.dp.toPx()
                    shape = androidx.compose.ui.graphics.RectangleShape
                    ambientShadowColor = Color(0x66000000)
                    spotShadowColor = Color(0x66000000)
                }.background(Color(0xFFF2F2F7))
            ) { content(lv) }
        }
    }
}

@Composable
private fun BrowserPane(
    blurBackdrop: top.yukonga.miuix.kmp.blur.LayerBackdrop? = null,
    onRowZoom: (androidx.compose.ui.geometry.Rect) -> Unit = {},
    path: String,
    dirScroll: MutableMap<String, Int>,
    dirScrollOff: MutableMap<String, Int>,
    dirCacheState: androidx.compose.runtime.MutableState<Map<String, List<FsEntry>>>? = null,
    onNavigate: (String) -> Unit,
    onFileClick: (String) -> Unit,
    refreshTick: Int = 0,
    selectedPath: String? = null,
    highlightName: String? = null,
    highlightNames: Set<String> = emptySet(),
    onSetHighlight: ((String?) -> Unit)? = null,
    onLongPress: (String, Boolean) -> Unit = { _, _ -> },
    onLongPressRow: (String, Int) -> Unit = { _, _ -> },
    onRowPos: (String, Float) -> Unit = { _, _ -> },
    onRowH: (String, Float) -> Unit = { _, _ -> },
    onRowX: (String, Float) -> Unit = { _, _ -> },
    pathAlignRight: Boolean = false,
    pressedPath: String? = null,
    onRefresh: () -> Unit = {},
    multiSel: Set<String> = emptySet(),
    onMultiSelect: (String) -> Unit = {},
    onMultiDeselect: (String) -> Unit = {},
    onActivate: () -> Unit = {},
    // 压缩包内长按 → 解压到对面目录（虚拟路径）
    onZipExtractTo: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val paneCtx = androidx.compose.ui.platform.LocalContext.current
    val paneHaptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val paneScope = androidx.compose.runtime.rememberCoroutineScope()
    // 目录内容缓存：返回上级时先用缓存渲染，LazyListState 才能按记下的位置落位
    // （entries 是异步加载的，初始为空时 listState 的初始 index 会被夹到 0）
    val localDirCache = remember { mutableStateOf<Map<String, List<FsEntry>>>(emptyMap()) }
    val dirCache = dirCacheState ?: localDirCache
    var entries by remember(path) { mutableStateOf(dirCache.value[path] ?: emptyList()) }
    // 刚进目录时播「行进入动画」，滚动时不播（窗口 1600ms）
    // 目录切换（进入文件夹/返回上级）时 +1，强制所有行重播入场波浪
    var enterTick by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var dirEnterAt by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    androidx.compose.runtime.LaunchedEffect(path) {
        enterTick += 1
        dirEnterAt = System.currentTimeMillis()
    }
    var rowAnimWindow by remember { mutableStateOf(true) }
    LaunchedEffect(path, entries.size) {
        if (entries.isEmpty()) return@LaunchedEffect
        rowAnimWindow = true
        kotlinx.coroutines.delay(1600)
        rowAnimWindow = false
    }
    var multiMode by remember { mutableStateOf(false) }
    var pullDy by remember { mutableStateOf(0f) }
    // 列表状态与目录解耦：目录内容异步加载，挂 path 的初始 index 在首帧空列表时会被夹到 0，
    // 所以改回「数据到齐后 scrollToItem 恢复」（11-30 的做法），offset 也一起还原
    val listState = rememberLazyListState()
    var restoredPath by remember { mutableStateOf<String?>(null) }
    // 程序化恢复滚动位置时 isScrollInProgress 也会是 true —— 用这个标志排除，
    // 否则进目录/返回时会误触发「左右延伸」的行入场动画
    var restoringScroll by remember { mutableStateOf(false) }
    LaunchedEffect(entries) {
        if (entries.isNotEmpty() && restoredPath != path) {
            val idx = (dirScroll[path] ?: 0).coerceAtLeast(0)
            val off = (dirScrollOff[path] ?: 0).coerceAtLeast(0)
            restoringScroll = true
            listState.scrollToItem(idx.coerceIn(0, maxOf(0, entries.size - 1)), off)
            kotlinx.coroutines.delay(120)
            restoringScroll = false
            restoredPath = path
        }
    }
    val refreshRef = androidx.compose.runtime.rememberUpdatedState(onRefresh)
    var pullRefreshing by remember { mutableStateOf(false) }
    var lastPullRefreshAt by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    val pullConn = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val atTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                if (available.y > 0f && atTop) {
                    pullDy = (pullDy + available.y).coerceAtMost(340f)
                    val now = System.currentTimeMillis()
                    // 冷却 1.5s：避免刷新后列表重建又被判定为"下拉"→ 无限刷新
                    if (pullDy > 260f && !pullRefreshing && now - lastPullRefreshAt > 1500L) {
                        lastPullRefreshAt = now
                        pullRefreshing = true
                        pullDy = 0f
                        refreshRef.value()
                    }
                } else if (available.y < 0f || !atTop) {
                    pullDy = 0f
                }
                return Offset.Zero
            }
        }
    }
    // 刷新完成（列表变化）后收起指示器
    LaunchedEffect(pullRefreshing) {
        if (pullRefreshing) {
            kotlinx.coroutines.delay(1000)
            pullRefreshing = false
        }
    }

    LaunchedEffect(path, refreshTick) {
        val list = listDir(path)
        entries = list
        dirCache.value = dirCache.value + (path to list)
    }

    val parent = parentOf(path)
    // 路径栏：单击 → 输入框改路径后跳转；长按 → 复制路径
    var pathEditOpen by remember { mutableStateOf(false) }
    var pathEditText by remember { mutableStateOf("") }
    // 滚动方向：1 = 手指上滑看下面（新行从下方进）；-1 = 手指下滑看上面（新行从上方进）
    var enterFromDir by remember { mutableStateOf(1) }
    LaunchedEffect(listState) {
        var lastIdx = listState.firstVisibleItemIndex
        snapshotFlow { listState.firstVisibleItemIndex }.collect { idx ->
            if (idx > lastIdx) enterFromDir = 1 else if (idx < lastIdx) enterFromDir = -1
            lastIdx = idx
        }
    }
    // 滑动（滚动）该区域 → 激活该区域
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { onActivate() }
    }
    // 滚动位置由 LazyListState 的初始值直接给定（见上面 remember(path)），
    // 不再用 scrollToItem 二次跳转 —— 那会让列表先渲染在顶部再跳过去
    val scrollPositions = dirScroll
    // 实时记录滚动位置：onDispose 时 listState 可能已重置成 0，
    // 那样 dirScroll[path] 存下来永远是 0，返回上级就只能从列表顶部开始
    androidx.compose.runtime.LaunchedEffect(path, listState) {
        androidx.compose.runtime.snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (idx, off) ->
            if (idx > 0 || !scrollPositions.containsKey(path)) {
                scrollPositions[path] = idx
                dirScrollOff[path] = off
            }
        }
    }
    LaunchedEffect(highlightName, entries) {
        // 优先按完整路径定位；匹配不到时回退到文件名
        val byPath = entries.indexOfFirst {
            val joined = if (path.endsWith("/")) path + it.name else "$path/${it.name}"
            joined == highlightName
        }
        val byName = if (byPath < 0 && highlightName != null) {
            val n = highlightName.substringAfterLast('/')
            entries.indexOfFirst { it.name == n }
        } else -1
        val idx = if (byPath >= 0) byPath else byName
        if (idx >= 0) {
            // 列表就是 entries 本身，没有额外的 header item；之前 idx+1 会滚到下一行/越界
            listState.animateScrollToItem(idx)
        }
    }

        run {
        // 旧 AnimatedContent 已删：这里直接用外层 path 参数
        // 下拉进度（果冻拉伸与指示器共用）
        val pullProgress = (pullDy / 260f).coerceIn(0f, 1f)
        // 去掉整体旋转（用户反馈"感觉会倾斜"）；下拉时整列轻微纵向拉伸（果冻感）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val stretch = 1f + (pullProgress * 0.045f)
                    scaleY = stretch
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                }
        ) {
        // 下拉/刷新指示器：跟手下拉时旋转放大，刷新中转圈
        if (pullProgress > 0.02f || pullRefreshing) {
            val spin = rememberInfiniteTransition(label = "pullspin")
            val angle by spin.animateFloat(
                initialValue = 0f, targetValue = 360f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    tween(700, easing = androidx.compose.animation.core.LinearEasing)
                ), label = "angle"
            )
            androidx.compose.material3.CircularProgressIndicator(
                color = Color(0xFF007AFF),
                strokeWidth = 2.dp,
                modifier = Modifier
                    // 左栏靠左、右栏靠右（跟随该区域的方向）
                    .align(if (pathAlignRight) Alignment.TopEnd else Alignment.TopStart)
                    .padding(
                        top = 8.dp + (pullProgress * 10).dp,
                        start = if (pathAlignRight) 0.dp else 16.dp,
                        end = if (pathAlignRight) 16.dp else 0.dp
                    )
                    .size(18.dp)
                    .then(
                        // 和列表入场一致：下拉初期模糊，拉到位变清晰
                        if (!pullRefreshing && pullProgress < 0.85f) {
                            Modifier.blur(((1f - pullProgress) * 3.5f).dp)
                        } else Modifier
                    )
                    .graphicsLayer {
                        alpha = if (pullRefreshing) 1f else pullProgress
                        rotationZ = if (pullRefreshing) angle else pullProgress * 270f
                        // 从小到大（0.55 → 1），弹性一点
                        val ps = 0.55f + pullProgress * 0.45f
                        scaleX = ps
                        scaleY = ps
                    }
            )
        }
        if (pathEditOpen) {
            KernelPathDialog(
                path = pathEditText,
                onPathChange = { pathEditText = it },
                onDismiss = { pathEditOpen = false },
                onOk = {
                    val np = pathEditText.trim()
                    if (np.isNotEmpty()) {
                        paneScope.launch {
                            val norm = if (np == "/") "/" else np.trimEnd('/')
                            // D=目录 F=文件 空=不存在（App 读不到 /data 等，用 su 判断）
                            val kind = withContext(Dispatchers.IO) {
                                runCatching {
                                    suNow("if [ -e " + "'" + norm.replace("'", "'\\''") + "' ]; then if [ -d " + "'" + norm.replace("'", "'\\''") + "' ]; then echo D; else echo F; fi; fi").trim()
                                }.getOrDefault("")
                            }
                            if (kind == "D") {
                                pathEditOpen = false
                                onNavigate(norm)
                            } else if (kind == "F") {
                                // 和「定位/跳转」一致：跳到所在目录并高亮该文件
                                pathEditOpen = false
                                onNavigate(norm.substringBeforeLast('/', "/"))
                                onSetHighlight?.invoke(norm)
                            } else {
                                showIosToast("路径不存在")
                            }
                        }
                    }
                }
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
        // 顶部导航栏：和页面背景同一个色（iOS 那种同色导航栏）
        Column(
            modifier = Modifier
                .background(Color(0xFFF2F2F7))
                .height(36.dp)   // 44dp 上下空白太多
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 高度贴着文字：比 17sp 文字略高一点（不再是 12dp 上下留白）
                .padding(horizontal = 14.dp, vertical = 3.dp)
                .heightIn(min = 30.dp),
            // 右栏整体靠右显示（iOS 双栏拿它那种对称）
            horizontalArrangement = if (pathAlignRight) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pathTextClick = Modifier.combinedClickable(
                onClick = {
                    // 默认空输入框，不用先删当前路径
                    pathEditText = ""
                    pathEditOpen = true
                },
                onLongClick = {
                    try {
                        val cbm = paneCtx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cbm.setPrimaryClip(android.content.ClipData.newPlainText("path", path))
                        showIosToast("已复制该路径")
                    } catch (t: Throwable) {}
                }
            )
            val arrowClick = Modifier.clickable(enabled = parent != path) {
                if (multiMode) { multiMode = false; onMultiDeselect("") }
                else onNavigate(parent)
            }
            if (pathAlignRight) {
                // 右栏：路径名 → 箭头，箭头靠最右边、方向反成目录 >
                Text(
                    text = path,
                    modifier = Modifier.weight(1f).then(pathTextClick),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF007AFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(6.dp))
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.ChevronRight,
                    contentDescription = "上一级",
                    tint = Color(0xFF007AFF),
                    modifier = Modifier.size(22.dp).then(arrowClick)
                )
            } else {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.ChevronLeft,
                    contentDescription = "上一级",
                    tint = Color(0xFF007AFF),
                    modifier = Modifier.size(22.dp).then(arrowClick)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = path,
                    modifier = Modifier.weight(1f).then(pathTextClick),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF007AFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )
            }
        }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)   // 外层 Column 里占剩余高度
                .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 8.dp)
                .nestedScroll(pullConn),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
        // key 用完整路径：避免刷新/排序时条目被复用导致图标、缩略图错位
        itemsIndexed(entries, key = { _, e -> joinPath(path, e.name) }) { idx, entry ->
            val rowPath = joinPath(path, entry.name)
            FsRow(
                index = idx,
                animateIn = true,   // 每行出现都播；进目录/返回用长波，滚动用短波
                // 基准 = 这个目录记录的滚动位置（scrollToItem 恢复到的第一行）：
                // 同步可取，滚动到中间再返回也从「看得见的顶部」逐行错开铺到尾
                animBase = { (dirScroll[path] ?: 0).coerceAtLeast(0) },
                enterFrom = enterFromDir,
                name = entry.name,
                isDir = entry.isDir,
                fullPath = rowPath,
                sizeText = entry.sizeText,
                timeText = entry.timeText,
                selected = selectedPath == rowPath,
                highlight = highlightName,
                highlightNames = highlightNames,
                isLast = idx == entries.lastIndex,
                multiSelected = multiSel.contains(rowPath),
                multiMode = multiMode,
                onSwipeSelect = { onMultiSelect(rowPath) },
                onSwipeDeselect = { onMultiDeselect(rowPath) },
                // 关键：点小圆点/大小文字切换多选（之前漏传这个 lambda，点了永远空执行）
                onToggleSelect = {
                    multiMode = true
                    if (multiSel.contains(rowPath)) onMultiDeselect(rowPath) else onMultiSelect(rowPath)
                },
                onLongPressEnterMulti = { multiMode = true },
                onRowPos = { y -> onRowPos(rowPath, y) },
                onRowH = { h -> onRowH(rowPath, h) },
                onRowX = { x -> onRowX(rowPath, x) },
                onRowZoom = onRowZoom,
                flyDir = if (pathAlignRight) 1f else -1f,
                isPressed = pressedPath == rowPath,
                alignRight = pathAlignRight,
                // 进目录 1.6 秒内 = 波浪入场；之后（滚动）一律 0→1 放大
                // 只有手指真的在滑动、且不是程序化恢复滚动时才播
                scrolling = listState.isScrollInProgress && !restoringScroll,
                // 用「离开该目录时记录的第一行」当基准：同步可取，
                // 而 listState.firstVisibleItemIndex 在 scrollToItem 完成前还是 0 → 动画会从列表顶部开始
                realtimeBase = { (dirScroll[path] ?: 0).coerceAtLeast(0) },
                enterTick = enterTick,
                dirEnterAt = dirEnterAt,
                onClick = {
                    // 进子目录前先记住当前滚动位置（返回上级时按它恢复）
                    if (entry.isDir) {
                        dirScroll[path] = listState.firstVisibleItemIndex
                        dirScrollOff[path] = listState.firstVisibleItemScrollOffset
                    }
                    if (ZipView.isZipPath(path)) {
                        // 压缩包内：点文件夹进入；点文件只选中（不解压）
                        val vp = joinPath(path, entry.name)
                        if (entry.isDir) onNavigate(vp + "/") else onFileClick(vp)
                    } else if (entry.isDir) onNavigate(joinPath(path, entry.name)) else onFileClick(joinPath(path, entry.name))
                },
                onLongClick = {
                    // 长按给一下触感（BrowserPane 内没有 Screen 的 hp，这里直接取）
                    runCatching {
                        paneHaptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    }
                    // 先记录行号再开菜单，否则菜单会先用旧位置出现再跳
                    onLongPressRow(rowPath, idx)
                    onLongPress(rowPath, entry.isDir)
                }
            )
        }
        }   // 外层 Column（返回行 + 列表）结束
        }   // Box（下拉指示器容器）结束
        }   // run 结束
    }
}

// ==== 远程 QQ 白名单 ====
// 仓库里 allowed_qq.txt：一行一个 QQ（也支持逗号/空格分隔，# 后面是注释）。
// 远程改文件即可生效，不用重新发版。
private const val QQ_WHITELIST_PATH = "https://raw.githubusercontent.com/thy6070/KernelSU-Xiaoyuer/main/allowed_qq.txt"
// 和「发现新版本」用同一条 api.github.com 通道：raw/镜像在手机网络下可能慢或被墙，
// 更新弹窗能拉到，说明 api.github.com 是可用的，所以把它放第一位。
private const val QQ_WHITELIST_API = "https://api.github.com/repos/thy6070/KernelSU-Xiaoyuer/contents/allowed_qq.txt?ref=main"
private val QQ_WHITELIST_URLS = listOf(
    QQ_WHITELIST_API,
    "https://gh-proxy.com/" + QQ_WHITELIST_PATH,
    "https://ghfast.top/" + QQ_WHITELIST_PATH,
    QQ_WHITELIST_PATH,
    "https://ghproxy.net/" + QQ_WHITELIST_PATH
)

private fun parseAllowedQqList(text: String): Set<String> =
    text.lines().flatMap { line ->
        line.substringBefore('#').split(Regex("[^0-9]+"))
    }.map { it.trim() }
        .filter { it.length in 5..11 && !it.startsWith("0") }
        .toSet()

private fun cachedAllowedQqList(ctx: android.content.Context): Set<String> =
    parseAllowedQqList(runCatching {
        ctx.getSharedPreferences("yx_mode", 0).getString("allowed_qq_cache", "") ?: ""
    }.getOrDefault(""))

// 阻塞网络请求，调用方放到 Dispatchers.IO
private fun fetchWhitelistBody(url: String): String? {
    val c = java.net.URL(url).openConnection() as java.net.HttpURLConnection
    val isApi = url.startsWith("https://api.github.com/")
    c.requestMethod = "GET"
    c.connectTimeout = 3000
    c.readTimeout = 3000
    c.instanceFollowRedirects = true
    c.setRequestProperty("User-Agent", "KernelSU-Manager")
    if (isApi) c.setRequestProperty("Accept", "application/vnd.github+json")
    return try {
        if (c.responseCode !in 200..299) null
        else {
            val body = c.inputStream.bufferedReader().readText()
            if (!isApi) body
            else {
                // contents API 返回 base64 的 content 字段
                val content = org.json.JSONObject(body).optString("content", "")
                if (content.isBlank()) null
                else String(
                    android.util.Base64.decode(
                        content.replace("\n", "").replace("\r", ""),
                        android.util.Base64.DEFAULT
                    )
                )
            }
        }
    } finally {
        runCatching { c.disconnect() }
    }
}

private fun fetchAllowedQqList(ctx: android.content.Context): Set<String>? {
    for (u in QQ_WHITELIST_URLS) {
        val body = runCatching { fetchWhitelistBody(u) }.getOrNull()
        if (!body.isNullOrBlank()) {
            val set = parseAllowedQqList(body)
            // api.github.com 能正常返回但列表为空（只剩注释）→ 说明白名单被清空了，
            // 以远程为准清掉本地缓存并返回空集合，而不是继续用旧缓存放行。
            if (set.isNotEmpty() || u == QQ_WHITELIST_API) {
                runCatching {
                    ctx.getSharedPreferences("yx_mode", 0).edit()
                        .putString("allowed_qq_cache", set.joinToString(","))
                        .apply()
                }
                return set
            }
        }
    }
    // 远程不可用：用上次缓存；没有缓存返回 null，由界面提示无法获取
    return cachedAllowedQqList(ctx).takeIf { it.isNotEmpty() }
}


/** 浏览器不可用/被系统拦住时，直接在应用内显示购买二维码 */
private fun showPurchaseQrApp(ctx: android.content.Context) {
    try {
        val act = xyFindActivity(ctx) ?: ctx
        val bmp = act.assets.open("qq_qr.jpg").use { android.graphics.BitmapFactory.decodeStream(it) }
        val dlg = android.app.Dialog(act)
        val root = android.widget.FrameLayout(act).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            setOnClickListener { dlg.dismiss() }
        }
        val iv = android.widget.ImageView(act).apply {
            setImageBitmap(bmp)
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            setPadding(24, 24, 24, 24)
        }
        root.addView(
            iv,
            android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        dlg.setContentView(root)
        dlg.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dlg.show()
        dlg.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )
    } catch (t: Throwable) {
        android.widget.Toast.makeText(ctx, "二维码读取失败", android.widget.Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun CardLoginSheet(ctx: android.content.Context, onDone: () -> Unit) {
    // 用 Activity 自己的 Context 去 startActivity（比 Application Context 更可靠）
    val activityCtx = androidx.compose.ui.platform.LocalContext.current
    // 直接从存档同步初始化：有验证记录时第一帧就能开始自动验证，不再等文件/su/网络读完
    val prefs0 = remember { ctx.getSharedPreferences("yx_mode", 0) }
    var key by remember { mutableStateOf(prefs0.getString("card_key", "") ?: "") }
    var qq by remember { mutableStateOf(prefs0.getString("qq", "") ?: "") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    // 只有「手动点过验证并通过」过，之后才自动验证；验证失败过就不自动，要手动再验证
    var autoVerify by remember { mutableStateOf(prefs0.getBoolean("card_ok", false)) }
    // 远程 QQ 白名单（null = 还没拉到）；有缓存时第一帧就用缓存，不用等远程
    val cachedAllow0 = remember { cachedAllowedQqList(ctx) }
    var allowedQqs by remember { mutableStateOf<Set<String>?>(cachedAllow0.takeIf { it.isNotEmpty() }) }
    var whitelistReady by remember { mutableStateOf(cachedAllow0.isNotEmpty()) }
    val scope = rememberCoroutineScope()
    // 自动验证只要有任何失败（白名单拉不到/QQ 未授权/卡密无效）就不再自动重试，交回给用户手动重新认证
    val failAuto: (String) -> Unit = { m ->
        msg = m
        autoVerify = false
        runCatching { prefs0.edit().putBoolean("card_ok", false).apply() }
    }
    // 沿用旧版保存位置：/data/user/0/com.tencent.THY/files/小鱼儿密钥（第一行）
    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) {
            // 优先读 App 私有目录（我们自己的文件，无需 root）
            try {
                val own = java.io.File(ctx.filesDir, "card_key.txt")
                if (own.exists()) {
                    val t = own.readText().trim()
                    if (t.isNotEmpty()) return@withContext t
                }
            } catch (t: Throwable) {}
            // 多次重试：su 刚启动时偶发读不到（文件是 600 权限，只能 root 读）
            repeat(3) { attempt ->
                try {
                    val r = com.topjohnwu.superuser.Shell.cmd(
                        "head -1 \"/data/user/0/com.tencent.THY/files/小鱼儿密钥\" 2>/dev/null"
                    ).exec().out.joinToString("").trim()
                    if (r.isNotEmpty()) return@withContext r
                } catch (t: Throwable) {
                }
                // 兜底：直接文件读（部分设备权限允许）
                try {
                    val f = java.io.File("/data/user/0/com.tencent.THY/files/小鱼儿密钥")
                    if (f.exists()) {
                        val t = f.readLines().firstOrNull()?.trim() ?: ""
                        if (t.isNotEmpty()) return@withContext t
                    }
                } catch (t: Throwable) {
                }
                kotlinx.coroutines.delay(300)
            }
            ""
        }
        try {
            val pk0 = ctx.getSharedPreferences("yx_mode", 0).getString("card_key", "") ?: ""
            if (pk0.isNotEmpty() && key.isEmpty()) key = pk0
        } catch (t: Throwable) {}
        if (saved.isNotEmpty() && key.isEmpty()) key = saved
        // autoVerify 已在上面同步从存档初始化；这里不再异步重设，
        // 避免用户已经开始改 QQ/卡密时又把自动验证重新打开。
        // 已保存的 QQ 号也带出来
        try {
            val pk = ctx.getSharedPreferences("yx_mode", 0).getString("qq", "") ?: ""
            if (pk.isNotEmpty() && qq.isEmpty()) qq = pk
        } catch (t: Throwable) {}
    }
    // 远程 QQ 白名单：先用缓存（有缓存就立刻放行去验证），再后台拉最新
    LaunchedEffect(Unit) {
        val cached = cachedAllowedQqList(ctx)
        if (cached.isNotEmpty()) {
            allowedQqs = cached
            whitelistReady = true
        }
        val remote = withContext(Dispatchers.IO) { fetchAllowedQqList(ctx) }
        if (remote != null) {
            // 空集合也照收：远程把 QQ 清空时立刻生效，不再用旧缓存
            allowedQqs = remote
            whitelistReady = true
        } else if (!whitelistReady) {
            // 拉不到且没有缓存：标记完成，让自动验证给出明确提示，不无限等
            whitelistReady = true
        }
    }
    // QQ 号校验：5~11 位数字、不能以 0 开头
    fun qqOk(v: String) = v.length in 5..11 && v.all { it.isDigit() } && !v.startsWith("0")
    // 卡密正确 → 自动验证并收起（不用手动点激活）；只有之前手动验证通过过才自动
    LaunchedEffect(key, qq, whitelistReady, autoVerify) {
        if (!autoVerify) return@LaunchedEffect
        // 没填 QQ 号不允许进入
        if (key.isBlank() || qq.isBlank()) {
            if (qq.isBlank() && key.isNotBlank()) msg = "请输入QQ号"
            return@LaunchedEffect
        }
        if (!qqOk(qq)) {
            msg = "QQ号不正确"
            return@LaunchedEffect
        }
        // 远程白名单：必须是指定的 QQ 才允许进入
        if (!whitelistReady) return@LaunchedEffect   // 白名单还在加载，等 ready 后再验证
        val allow = allowedQqs
        if (allow == null) {
            failAuto("无法获取QQ授权列表")
            return@LaunchedEffect
        }
        if (allow.isEmpty()) {
            failAuto("未配置授权QQ")
            return@LaunchedEffect
        }
        if (qq.trim() !in allow) {
            failAuto("QQ号未授权")
            return@LaunchedEffect
        }
        if (busy) return@LaunchedEffect
        // 短防抖：输入停顿 250ms 即验证（无感）
        kotlinx.coroutines.delay(250)
        if (key.isBlank() || qq.isBlank() || busy) return@LaunchedEffect
        busy = true
        msg = "验证中…"
        val err = try {
            withContext(Dispatchers.IO) {
                try { me.weishu.kernelsu.ui.screen.WeiYan.verify(ctx, key.trim()) } catch (t: Throwable) { t.message ?: "验证失败" }
            }
        } finally {
            busy = false
        }
        if (err == null) {
            try {
                ctx.getSharedPreferences("yx_mode", 0).edit().putBoolean("card_ok", true).putString("qq", qq.trim()).putString("card_key", key.trim()).apply()
                qqHotTick++
            } catch (t: Throwable) {}
            try {
                java.io.File(ctx.filesDir, "card_key.txt").writeText(key.trim())
            } catch (t: Throwable) {}
            try {
                val k = key.trim().replace("'", "'\\''")
                com.topjohnwu.superuser.Shell.cmd(
                    "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; [ -f \"\$F\" ] || : > \"\$F\" ; awk -v n=1 -v v='" + k + "' 'NR==n{print v; f=1; next} {print} END{if(!f) for(i=NR+1;i<=n;i++) print (i==n?v:\"\")}' \"\$F\" > /data/local/tmp/xy_kf1 && cat /data/local/tmp/xy_kf1 > \"\$F\" ; rm -f /data/local/tmp/xy_kf1 ; chmod 600 \"\$F\""
                ).exec()
            } catch (t: Throwable) {}
            me.weishu.kernelsu.ui.screen.CardLoginScreenUnlocked = true
            msg = "激活成功"
            onDone()
        } else {
            failAuto(err)
        }
    }
    // 验证逻辑（购买按钮跳浏览器；这里手动/自动都走同一个函数）
    val doVerify: () -> Unit = {
        if (busy) {
            // 正在验证，忽略
        } else if (qq.isBlank()) {
            msg = "请输入QQ号"
        } else if (!qqOk(qq)) {
            msg = "QQ号不正确"
        } else if (key.isBlank()) {
            msg = "请输入卡密"
        } else {
            busy = true
            msg = "验证中…"
            scope.launch {
                // 手动点「验证」时强制拉一次最新白名单：远程刚加/删 QQ 立刻生效；
                // 拉不到时 fetchAllowedQqList 自己会回退缓存。
                val allow = withContext(Dispatchers.IO) { fetchAllowedQqList(ctx) }
                if (allow != null) allowedQqs = allow
                if (allow.isNullOrEmpty()) {
                    busy = false
                    msg = if (allow == null) "无法获取QQ授权列表" else "未配置授权QQ"
                    return@launch
                }
                if (qq.trim() !in allow) {
                    busy = false
                    msg = "QQ号未授权"
                    return@launch
                }
                val err = withContext(Dispatchers.IO) {
                    try { me.weishu.kernelsu.ui.screen.WeiYan.verify(ctx, key.trim()) } catch (t: Throwable) { t.message ?: "验证失败" }
                }
                busy = false
                if (err == null) {
                    try { ctx.getSharedPreferences("yx_mode", 0).edit().putBoolean("card_ok", true).putString("qq", qq.trim()).putString("card_key", key.trim()).apply() } catch (t: Throwable) {}
                    qqHotTick++
                    try { java.io.File(ctx.filesDir, "card_key.txt").writeText(key.trim()) } catch (t: Throwable) {}
                    try {
                        val k = key.trim().replace("'", "'\\''")
                        com.topjohnwu.superuser.Shell.cmd(
                            "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; [ -f \"\$F\" ] || : > \"\$F\" ; awk -v n=1 -v v='" + k + "' 'NR==n{print v; f=1; next} {print} END{if(!f) for(i=NR+1;i<=n;i++) print (i==n?v:\"\")}' \"\$F\" > /data/local/tmp/xy_kf1 && cat /data/local/tmp/xy_kf1 > \"\$F\" ; rm -f /data/local/tmp/xy_kf1 ; chmod 600 \"\$F\""
                        ).exec()
                    } catch (t: Throwable) {}
                    me.weishu.kernelsu.ui.screen.CardLoginScreenUnlocked = true
                    autoVerify = true
                    msg = "激活成功"
                    onDone()
                } else {
                    msg = err
                    autoVerify = false
                    runCatching { ctx.getSharedPreferences("yx_mode", 0).edit().putBoolean("card_ok", false).apply() }
                }
            }
        }
    }
    // 与「重命名」弹窗完全同尺寸：240dp 卡片 + 同款标题/输入/分割线/按钮
    val pop = remember { androidx.compose.animation.core.Animatable(0.92f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    Column(
        modifier = Modifier
            .width(240.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
                alpha = ((pop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
            }
            .shadow(20.dp, SmoothCornerShape(14.dp), clip = false,
                ambientColor = Color(0x8C000000), spotColor = Color(0x8C000000))
            .clip(SmoothCornerShape(14.dp))
            .background(IosAlertCardColor)
    ) {
        // 沿用旧行为：标题直接显示状态提示，不额外增加正文
        Text(
            text = if (msg.isNotEmpty()) msg else "卡密验证",
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
            fontSize = if (msg.isNotEmpty()) 14.sp else 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = when {
                msg.isEmpty() -> Color(0xFF1C1C1E)
                msg.contains("成功") -> Color(0xFF34C759)
                else -> Color(0xFFFF3B30)
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        // iOS 分组输入：整体一个浅灰圆角框，中间一条分割线（上 QQ 号 / 下卡密）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(SmoothCornerShape(10.dp))
                .background(Color(0x11000000))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (qq.isEmpty()) {
                    Text("QQ号", fontSize = 16.sp, color = Color(0xFFC7C7CC), fontFamily = AppFontFamily)
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = qq,
                    onValueChange = { v ->
                        // 用户开始修改 QQ → 取消自动验证，避免还没输完就自动提交
                        if (autoVerify) {
                            autoVerify = false
                            msg = ""
                        }
                        qq = v.filter { it.isDigit() }.take(12)
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp)
                    .height(0.33.dp)
                    .background(Color(0x22000000))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (key.isEmpty()) {
                    Text("卡密", fontSize = 16.sp, color = Color(0xFFC7C7CC), fontFamily = AppFontFamily)
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = key,
                    onValueChange = { v ->
                        // 用户开始修改卡密 → 取消自动验证，等手动点验证
                        if (autoVerify) {
                            autoVerify = false
                            msg = ""
                        }
                        key = v
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
        Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable {
                        // 不跳浏览器，直接在应用内显示购买二维码
                        showPurchaseQrApp(activityCtx)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("购买", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
            }
            Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(enabled = !busy) { doVerify() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (busy) "验证中" else "验证", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
            }
        }
    }
}

// ===== 删除「灰飞消散」动效 =====
// 气泡按 5px 取样成沙粒（扁椭圆、沿用项目色），从左往右依次脱离（错开 0.4s），
// 每粒飞 0.6~0.9s 往右上飘、过半后淡出，缓动 1-(1-p)^2.1，固定随机种子。
/** 消散粒子的调色板（多种颜色随机混合） */
private val DUST_PALETTE = listOf(
    androidx.compose.ui.graphics.Color(0xFF3478F6),  // 蓝
    androidx.compose.ui.graphics.Color(0xFF34C759),  // 绿
    androidx.compose.ui.graphics.Color(0xFFFF9500),  // 橙
    androidx.compose.ui.graphics.Color(0xFFFF3B30),  // 红
    androidx.compose.ui.graphics.Color(0xFFAF52DE),  // 紫
    androidx.compose.ui.graphics.Color(0xFF5AC8FA),  // 青
    androidx.compose.ui.graphics.Color(0xFFFFCC00),  // 黄
    androidx.compose.ui.graphics.Color(0xFFFF2D55),  // 粉
    androidx.compose.ui.graphics.Color(0xFF8E8E93)   // 灰
)

/** 一条正在飞的粒子（全局层用，独立于行） */
data class DustParticle(
    val x0: Float,       // 起始 x（屏幕坐标 px）
    val y0: Float,       // 起始 y（屏幕坐标 px）
    val w: Float,        // 行宽 px
    val h: Float,        // 行高 px
    val dir: Float,      // +1 向右 -1 向左
    val colorA: androidx.compose.ui.graphics.Color,
    val colorB: androidx.compose.ui.graphics.Color,
    val seed: Int,
    val startMs: Long,
    val inward: Boolean = false,  // true = 凝聚（撤回恢复时）；false = 消散（删除时）
    val path: String = ""         // 行路径：绘制时按它取行的实时位置（滚动/插入新行也不跑偏）
)

// ===== 模块横幅（module.prop 的 banner=，与 KSU/SukiSU 原版一致） =====
private val modBannerCache = android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(24)

private fun readModBannerBytes(input: java.io.InputStream, max: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(8192)
    var total = 0
    while (true) {
        val n = input.read(buf)
        if (n <= 0) break
        total += n
        if (total > max) break
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}

private suspend fun loadModBanner(moduleId: String, banner: String): androidx.compose.ui.graphics.ImageBitmap? {
    if (banner.isBlank()) return null
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            fun qs(x: String) = "'" + x.replace("'", "'\\''") + "'"
            val max = 4 * 1024 * 1024
            val bytes: ByteArray? = if (banner.startsWith("http://", true) || banner.startsWith("https://", true)) {
                val c = java.net.URL(banner).openConnection()
                c.connectTimeout = 8000
                c.readTimeout = 12000
                c.inputStream.use { readModBannerBytes(it, max) }
            } else {
                if (banner.split('/').contains("..")) return@runCatching null
                val cands = if (banner.startsWith("/")) listOf(banner)
                    else listOf("/data/adb/modules/$moduleId/$banner", "/data/adb/modules_update/$moduleId/$banner")
                val ok = cands.filter {
                    it.startsWith("/data/adb/modules/") || it.startsWith("/data/adb/modules_update/")
                }
                var found: String? = null
                for (c in ok) {
                    val pr = ProcessBuilder(suBin(), "-c", "test -f " + qs(c) + " && echo y")
                        .redirectErrorStream(true).start()
                    val o = pr.inputStream.bufferedReader().use { it.readText() }.trim()
                    runCatching { pr.waitFor() }
                    if (o == "y") { found = c; break }
                }
                if (found == null) null else {
                    val pr = ProcessBuilder(suBin(), "-c", "cat " + qs(found)).start()
                    val b = readModBannerBytes(pr.inputStream, max)
                    runCatching { pr.waitFor() }
                    b
                }
            }
            if (bytes == null || bytes.isEmpty()) return@runCatching null
            val bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
            bmp.asImageBitmap()
        }.getOrNull()
    }
}

@androidx.compose.runtime.Composable
private fun rememberModBanner(moduleId: String, banner: String): androidx.compose.ui.graphics.ImageBitmap? {
    if (banner.isBlank()) return null
    val key = moduleId + "|" + banner
    var bmp by androidx.compose.runtime.remember(key) {
        androidx.compose.runtime.mutableStateOf(modBannerCache.get(key))
    }
    androidx.compose.runtime.LaunchedEffect(key) {
        if (bmp == null) {
            val b = loadModBanner(moduleId, banner)
            if (b != null) {
                modBannerCache.put(key, b)
                bmp = b
            }
        }
    }
    return bmp
}

// QQ 头像变更计数（卡密登录成功后 +1，胶囊图标据此刷新）
var qqHotTick by androidx.compose.runtime.mutableIntStateOf(0)

/** 拉 QQ 头像（qlogo 公开接口），失败返回 null */
internal suspend fun loadQqAvatar(qq: String): androidx.compose.ui.graphics.ImageBitmap? =
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val c = java.net.URL("https://q1.qlogo.cn/g?b=qq&nk=" + qq.trim() + "&s=640").openConnection()
            c.connectTimeout = 8000
            c.readTimeout = 12000
            val bytes = c.inputStream.use { readModBannerBytes(it, 2 * 1024 * 1024) }
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

@androidx.compose.runtime.Composable
private fun IosSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "iosSwitch"
    )
    val trackColor = androidx.compose.ui.graphics.lerp(Color(0xFFE9E9EB), Color(0xFF34C759), progress)
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .size(51.dp, 31.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .offset { androidx.compose.ui.unit.IntOffset((20f * progress * density).toInt(), 0) }
                .padding(2.dp)
                .size(27.dp)
                .shadow(2.dp, androidx.compose.foundation.shape.CircleShape, clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                .background(Color.White, androidx.compose.foundation.shape.CircleShape)
        )
    }
}

// iOS 风格轻提示（深色胶囊、顶部居中、淡入淡出）
object IosToastState {
    var msg by androidx.compose.runtime.mutableStateOf<String?>(null)
    var tick by androidx.compose.runtime.mutableIntStateOf(0)
}

/** 用 root 打开应用：am start（失败→monkey），都不行再普通 startActivity；需在 IO 线程调用 */
internal fun openAppRooted(ctx: android.content.Context, pkg: String): Boolean {
    fun suOut(c: String): String = try {
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", c))
        val o = pr.inputStream.bufferedReader().readText()
        pr.waitFor()
        o
    } catch (t: Throwable) { "" }
    fun bad(o: String) = o.contains("Error", true) || o.contains("Exception", true) ||
        o.contains("does not exist", true) || o.contains("Permission Denial", true) ||
        o.contains("No activities found", true)
    // 刚装完/刚解析出来的包，PackageManager 可能还没刷新：等一会
    var li = runCatching { ctx.packageManager.getLaunchIntentForPackage(pkg) }.getOrNull()
    var tries = 0
    while (li == null && tries < 8) {
        try { Thread.sleep(250) } catch (t: Throwable) {}
        li = runCatching { ctx.packageManager.getLaunchIntentForPackage(pkg) }.getOrNull()
        tries++
    }
    val comp = li?.component?.flattenToString() ?: ""
    var launched = false
    if (comp.isNotEmpty()) {
        launched = !bad(suOut("am start --user 0 -n " + comp + " 2>&1"))
    }
    if (!launched) {
        launched = !bad(suOut("monkey -p " + pkg + " -c android.intent.category.LAUNCHER 1 2>&1"))
    }
    if (!launched) {
        runCatching {
            val i2 = ctx.packageManager.getLaunchIntentForPackage(pkg)
            if (i2 != null) ctx.startActivity(i2.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
    return launched
}

private fun showIosToast(m: String) {
    IosToastState.msg = m
    IosToastState.tick++
}

@androidx.compose.runtime.Composable
private fun IosToastHost() {
    val text = IosToastState.msg ?: return
    val ap = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(IosToastState.tick) {
        ap.snapTo(0f)
        ap.animateTo(1f, tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    androidx.compose.runtime.LaunchedEffect(IosToastState.tick, text) {
        kotlinx.coroutines.delay(1500)
        ap.animateTo(0f, tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        if (IosToastState.msg == text) IosToastState.msg = null
    }
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize().zIndex(200f),
        contentAlignment = Alignment.BottomCenter
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .padding(bottom = 96.dp)
                .graphicsLayer {
                    val v = ap.value
                    alpha = v
                    scaleX = 0.92f + 0.08f * v
                    scaleY = 0.92f + 0.08f * v
                }
                .background(Color(0xE61C1C1E), SmoothCornerShape(22.dp))
                .padding(start = 14.dp, end = 14.dp, top = 22.dp, bottom = 0.dp)
        ) {
            Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

object DustState {
    var paths by androidx.compose.runtime.mutableStateOf<Set<String>>(emptySet())
    // 普通操作/创建：目标行粒子凝聚
    var condense by androidx.compose.runtime.mutableStateOf<Set<String>>(emptySet())
    // 撤回恢复单独一份：避免被上一次操作 2.6s 后的清理提前删掉
    var undoCondense by androidx.compose.runtime.mutableStateOf<Set<String>>(emptySet())
    // 全局粒子（行消失后仍继续飞）
    var particles by androidx.compose.runtime.mutableStateOf<List<DustParticle>>(emptyList())
}

/**
 * 全局粒子层：铺满整个面板，画所有正在消散的粒子。
 * 粒子独立于行 —— 行消失后它们继续向左/右飞远、逐渐淡出。
 */
@androidx.compose.runtime.Composable
private fun DustLayer(
    rowXs: Map<String, Float> = emptyMap(),
    rowYs: Map<String, Float> = emptyMap(),
    rowHs: Map<String, Float> = emptyMap()
) {
    val list = DustState.particles
    if (list.isEmpty()) return
    // 每帧刷新一次（否则不会动）
    var frame by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            androidx.compose.runtime.withFrameNanos { frame = it }
        }
    }
    // 注意：withFrameNanos 给的是开机后的纳秒（不是纪元时间），只能用它触发重组，
    // 真实当前时间必须用 System.currentTimeMillis() 和 DustParticle.startMs 对齐
    // 关键：必须读一下 frame，状态变化才会触发重组；否则 now 永远停在第一帧（粒子只登记、不画）
    if (frame < 0L) return
    val now = System.currentTimeMillis()
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().zIndex(50f)) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        list.firstOrNull()?.let { f ->
            android.util.Log.e("FPSD", "dust draw n=" + list.size + " x0=" + f.x0 + " y0=" + f.y0 + " w=" + f.w + " dir=" + f.dir + " canvas=" + w + "x" + h)
        }
        list.forEach { dp ->
            val tRaw = (now - dp.startMs).toFloat() / 1500f
            val t = tRaw.coerceIn(0f, 1f)
            // 消散：1.5s 时粒子已飘远并透明，直接停；
            // 凝聚：1.5s 飞回行上时还是实体，再原地淡出 0.35s 才停（不直接消失）
            if (tRaw >= 1f + if (dp.inward) 0.35f else 0f) return@forEach
            val rnd = java.util.Random(dp.seed.toLong())
            // 60 粒 × 12 行网格，向一侧大范围飘散
            for (i in 0 until 60 * 12) {
                val u = (i % 60) / 60f + 0.008f
                val v = (i / 60) / 12f + 0.05f
                val delay = u * 0.4f
                val dur = 0.6f + (rnd.nextFloat() * 0.3f)
                val tt = ((t - delay) / dur).coerceIn(0f, 1f)
                if (tt <= 0f) continue
                val e0 = 1f - Math.pow((1f - tt).toDouble(), 2.1).toFloat()
                // 凝聚 = 反向：从远处飞回行上
                val e = if (dp.inward) 1f - e0 else e0
                // 幅度尽量大：一路飘到屏幕外
                val dx = dp.dir * (180f + rnd.nextFloat() * 620f) * e
                val dy = -(100f + rnd.nextFloat() * 320f) * e
                // 消散：从出发一路渐隐；凝聚：从透明慢慢亮起来（^0.7）
                val aBase = if (dp.inward) Math.pow(tt.toDouble(), 0.7).toFloat().coerceAtLeast(0f)
                        else Math.pow((1f - tt).toDouble(), 0.7).toFloat().coerceAtLeast(0f)
                // 凝聚回到行上之后原地淡出
                val fadeTail = if (dp.inward && tRaw > 1f) (1f - (tRaw - 1f) / 0.35f).coerceIn(0f, 1f) else 1f
                val a = aBase * fadeTail
                // 颜色用行图标取色（colorA），混一点文字色，再随机调明暗 → 每粒不太一样
                val mix = 0.12f
                val rr = dp.colorA.red * (1f - mix) + dp.colorB.red * mix
                val gg = dp.colorA.green * (1f - mix) + dp.colorB.green * mix
                val bb = dp.colorA.blue * (1f - mix) + dp.colorB.blue * mix
                val bright = 0.82f + rnd.nextFloat() * 0.36f
                val col = androidx.compose.ui.graphics.Color(
                    red = (rr * bright).coerceIn(0f, 1f),
                    green = (gg * bright).coerceIn(0f, 1f),
                    blue = (bb * bright).coerceIn(0f, 1f),
                    alpha = a
                )
                // 行位置实时取（滚动、插入新行时跟着走，不跑偏）
                val baseX = rowXs[dp.path] ?: dp.x0
                val baseY = rowYs[dp.path] ?: dp.y0
                val baseH = rowHs[dp.path] ?: dp.h
                val x = baseX + dp.w * u + dx
                val y = baseY + baseH * v + dy
                drawOval(
                    color = col,
                    topLeft = androidx.compose.ui.geometry.Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(3.6.dp.toPx(), 2.0.dp.toPx())
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun DustOverlay(
    colorA: androidx.compose.ui.graphics.Color,   // 图标色
    colorB: androidx.compose.ui.graphics.Color,   // 文字色
    dir: Float,                                    // +1 向右飞出，-1 向左飞出
    seed: Int,
    modifier: Modifier = Modifier
) {
    val p = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(seed) {
        p.snapTo(0f)
        p.animateTo(
            1f,
            androidx.compose.animation.core.tween(
                1100,
                easing = androidx.compose.animation.core.LinearEasing
            )
        )
    }
    // 鸿蒙式：整行炸成沙粒，向一侧一直飘到屏幕外；每粒颜色在「图标色 ↔ 文字色」之间融合
    val grains = androidx.compose.runtime.remember(seed) {
        val rnd = java.util.Random(seed.toLong())
        val cols = 60
        val rows = 9
        val out = ArrayList<Grain>(cols * rows)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val u = (c + 0.5f) / cols
                val v = (r + 0.5f) / rows
                out.add(
                    Grain(
                        u = u + (rnd.nextFloat() - 0.5f) * 0.02f,
                        v = v + (rnd.nextFloat() - 0.5f) * 0.15f,
                        delay = u * 0.4f,                              // TG：前后错开 0.4s
                        dur = 0.6f + rnd.nextFloat() * 0.3f,           // TG：每粒飞 0.6~0.9s
                        // 右栏往右上飘、左栏往左上飘（TG 那种轻盈飘散，不飞出屏幕）
                        dx = dir * (10f + rnd.nextFloat() * 26f),
                        dy = -(6f + rnd.nextFloat() * 20f),
                        mix = 0.35f + rnd.nextFloat() * 0.3f           // 颜色偏统一（不再每粒乱跳）
                    )
                )
            }
        }
        out
    }
    androidx.compose.foundation.Canvas(
        modifier = modifier
            // 比行高很多：让粒子能往上飘出行外（不占列表高度）
            .fillMaxWidth()
            .requiredHeight(260.dp)
    ) {
        val pv = p.value
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val gw = 2.2.dp.toPx()
        val gh = 1.2.dp.toPx()
        grains.forEach { g ->
            val tt = ((pv - g.delay) / g.dur).coerceIn(0f, 1f)
            if (tt <= 0f) return@forEach
            val e = 1f - Math.pow((1f - tt).toDouble(), 2.1).toFloat()
            val x = g.u * w + e * g.dx.dp.toPx()
            val y = g.v * h + e * g.dy.dp.toPx()
            val a = if (tt < 0.55f) 1f else (1f - (tt - 0.55f) / 0.45f).coerceAtLeast(0f)
            // 图标色和文字色按比例混合
            val col = androidx.compose.ui.graphics.Color(
                red = colorA.red + (colorB.red - colorA.red) * g.mix,
                green = colorA.green + (colorB.green - colorA.green) * g.mix,
                blue = colorA.blue + (colorB.blue - colorA.blue) * g.mix,
                alpha = a
            )
            drawOval(
                color = col,
                topLeft = androidx.compose.ui.geometry.Offset(x, y),
                size = androidx.compose.ui.geometry.Size(gw, gh)
            )
        }
    }
}

private data class Grain(
    val u: Float,      // 横向位置比例
    val v: Float,      // 纵向位置比例
    val delay: Float,  // 出发延迟
    val dur: Float,    // 飞行时长
    val dx: Float,     // 横向飘移（dp，方向由 dir 决定）
    val dy: Float,     // 纵向飘移（dp）
    val mix: Float     // 图标色→文字色的混合比例
)

@Composable
private fun FsRow(
    index: Int = -1,
    animateIn: Boolean = false,
    animBase: () -> Int = { 0 },
    enterFrom: Int = 1,
    name: String,
    isDir: Boolean,
    fullPath: String,
    sizeText: String = "",
    timeText: String = "",
    selected: Boolean = false,
    highlight: String? = null,
    highlightNames: Set<String> = emptySet(),
    isLast: Boolean = false,
    multiSelected: Boolean = false,
    multiMode: Boolean = false,
    onSwipeSelect: () -> Unit = {},
    onSwipeDeselect: () -> Unit = {},
    onToggleSelect: () -> Unit = {},
    onLongPressEnterMulti: () -> Unit = {},
    onRowPos: (Float) -> Unit = {},
    onRowH: (Float) -> Unit = {},
    onRowX: (Float) -> Unit = {},
    onRowZoom: (androidx.compose.ui.geometry.Rect) -> Unit = {},   // 点击行时上报它的屏幕区域（iOS zoom 用）
    flyDir: Float = 1f,          // 消散方向：1 向右飞出，-1 向左
    isPressed: Boolean = false,
    alignRight: Boolean = false,
    scrolling: Boolean = false,
    realtimeBase: () -> Int = { 0 },
    enterTick: Int = 0,
    dirEnterAt: Long = 0L,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {

    val rowCtx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    var rowTop by remember { mutableStateOf(0f) }
    var rowWidth by remember { mutableStateOf(0f) }
    var rowLeft by remember { mutableStateOf(0f) }
    var rowHeight by remember { mutableStateOf(0f) }
    val dissolving = fullPath in DustState.paths
    val condensing = fullPath in DustState.condense || fullPath in DustState.undoCondense
    // 消散：整行同步淡出；凝聚：从 0 淡入（粒子从四周汇回来的反向）
    // 初始值也要给 0：否则行会先以 alpha=1 出现一帧，看起来「先出现再凝聚」
    val dissolveAlpha = remember {
        androidx.compose.animation.core.Animatable(if (condensing) 0f else 1f)
    }
    LaunchedEffect(dissolving, condensing, fullPath) {
        when {
            dissolving -> dissolveAlpha.animateTo(
                0f, tween(720, easing = androidx.compose.animation.core.LinearEasing)
            )
            condensing -> {
                dissolveAlpha.snapTo(0f)
                // 等粒子全部飞回（1.5s）后，再开始逐渐显示这一行
                kotlinx.coroutines.delay(1500)
                dissolveAlpha.animateTo(
                    1f, tween(720, easing = androidx.compose.animation.core.LinearEasing)
                )
            }
            else -> dissolveAlpha.snapTo(1f)
        }
    }
    // 调试：确认这一行有没有被标记成「消散中」
    if (dissolving) {
        android.util.Log.e("FPSD", "FsRow dissolving: " + fullPath)
        // LocalContext 必须在 Composable 作用域取，不能放进 runCatching
        val ctx = androidx.compose.ui.platform.LocalContext.current.applicationContext
        runCatching { writeOpLog(ctx, "dust: 行进入消散 " + fullPath) }
    }
    // 波浪式进入：从屏幕顶部往下逐行铺开
    // 用 animateFloatAsState：即使被打断也一定会落到 1f/0f，不会卡在透明
    var rowVisible by remember(enterTick) { mutableStateOf(!animateIn) }
    // 波浪曲线：快起慢收（iOS 那种"荡开"的手感）
    // 丝滑缓动：慢起 → 加速 → 柔收（不用"快起"曲线，避免突兀）
    val waveEase = androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
    // 只有滚动中新出现的行做 0→1 放大；进目录直接 1（波浪已删）
    val rowScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (scrolling) (if (rowVisible) 1f else 0f) else 1f,
        animationSpec = tween(520, easing = waveEase),
        label = "rowScale"
    )
    LaunchedEffect(fullPath, enterTick) {
        if (animateIn && !rowVisible) {
            // 先等滚动恢复落地，再取「屏幕可见第一行」作为基准，否则基准会停在 0 → 从列表顶部铺
            kotlinx.coroutines.delay(64)
            val rel = if (scrolling) 0 else (index - animBase()).coerceAtLeast(0)
            // 进入/返回之后的 1.5 秒内：所有行按行号完整错开（波浪铺到尾）
            // 只有之后的滚动中新滚出来的行才压扁，不拖沓
            // 波浪错开已删：不再延迟
            val d = 0L
            kotlinx.coroutines.delay(d)
            rowVisible = true
        }
    }
    // iOS Inset Grouped：整体卡片 + 行间 0.5dp 分隔线
    Column {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    // 上报该行在屏幕上的 y（菜单贴分割线用）
                    onRowPos(coords.positionInWindow().y)
                    onRowH(coords.size.height.toFloat())
                    onRowX(coords.positionInWindow().x)
                    rowTop = coords.positionInWindow().y
                    rowWidth = coords.size.width.toFloat()
                    rowLeft = coords.positionInWindow().x
                    rowHeight = coords.size.height.toFloat()
                }
                .graphicsLayer {
                    alpha = dissolveAlpha.value
                    if (animateIn) {
                        // 新行：从 70% 大小开始，以本行中心向四周延伸到 100%
                        // 横向 0→1 展开 + 纵向 70%→100%（叠加）
                        scaleX = rowScale
                        scaleY = 0.7f + 0.3f * rowScale
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f)
                    }
                }
                // iOS 没有点击涟漪，只有按压高亮
                .combinedClickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        // 点击时把这一行的屏幕区域报上去（iOS zoom 从这里放大）
                        onRowZoom(
                            androidx.compose.ui.geometry.Rect(
                                left = rowLeft, top = rowTop,
                                right = rowLeft + rowWidth, bottom = rowTop + rowHeight
                            )
                        )
                        onClick()
                    },
                    onLongClick = onLongClick
                )
                .fillMaxWidth()
                // 列表第一行圆左上/右上，最后一行圆左下/右下（iOS 连续曲率）
                .clip(
                    when {
                        isLast && index == 0 -> SmoothCornerShape(12.dp)
                        index == 0 -> androidx.compose.foundation.shape.RoundedCornerShape(
                            topStart = 12.dp, topEnd = 12.dp
                        )
                        isLast -> androidx.compose.foundation.shape.RoundedCornerShape(
                            bottomStart = 12.dp, bottomEnd = 12.dp
                        )
                        else -> androidx.compose.ui.graphics.RectangleShape
                    }
                )
                .background(
                    if (multiSelected) Color(0x88FF69B4)
                    else if ((highlight != null && (highlight == fullPath || highlight == name)) ||
                        fullPath in highlightNames || name in highlightNames) Color(0x4D007AFF)
                    else Color.White                        // 长按也不变暗                        // 白底跟着行一起滚（iOS 那种整块白卡效果）
                )
                // 右侧不留内边距：大小/时间小字正好贴在分割线尽头
                .padding(start = 16.dp, end = 2.dp, top = 9.dp, bottom = 9.dp),  // iOS 44dp 行高
            verticalAlignment = Alignment.CenterVertically
        ) {
            RowIcon(isDir = isDir, name = name, fullPath = fullPath)
            Spacer(modifier = Modifier.width(8.dp))
            // （模糊只在入场时作用于整行，见上方 graphicsLayer 的 alpha 曲线）
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                // iOS 文件列表：正文 17pt 视觉 → 16sp，行高固定避免跳动
                fontSize = 16.sp,
                lineHeight = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = AppFontFamily,
                color = Color(TEXT_COLOR)
            )
            // 文件夹：右侧 iOS 那种进入箭头
            if (isDir) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0x33000000),
                    modifier = Modifier.padding(start = 4.dp, end = 6.dp).size(18.dp)
                )
            }
            // 文件大小：极淡的小字（不抢文件名视线）；点它也能多选
            if (!isDir && sizeText.isNotEmpty()) {
                Text(
                    text = sizeText,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    maxLines = 1,
                    color = Color(0x33000000),
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .padding(start = 6.dp, end = 2.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { onToggleSelect() }
                )
            }
        }
        // 删除：灰飞消散（沙粒从左往右飞散，空位先留着）；撤回：反向粒子凝聚
        if (dissolving || condensing) {
            // 粒子颜色：图标主色（应用图标/图片/视频缩略图取主色，其他用类型色）；在 IO 里算，避免卡
            LaunchedEffect(fullPath, condensing) {
                val iconColor = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    dustColorOf(rowCtx, fullPath, isDir, name)
                }
                // 新出现的行第一帧还没测量（rowTop/rowWidth=0）→ 等测完再登记，否则粒子画在错的位置
                var guard = 0
                while ((rowTop <= 0f || rowWidth <= 0f) && guard < 60) {
                    kotlinx.coroutines.delay(16)
                    guard++
                }
                if (rowTop <= 0f || rowWidth <= 0f) return@LaunchedEffect
                android.util.Log.e("FPSD", "dust register y=" + rowTop + " w=" + rowWidth + " dir=" + flyDir)
                DustState.particles = DustState.particles + DustParticle(
                    x0 = rowLeft,
                    y0 = rowTop,
                    w = rowWidth,
                    h = if (rowHeight > 0f) rowHeight else 44f,
                    dir = flyDir,
                    colorA = iconColor,
                    colorB = Color(TEXT_COLOR),
                    seed = fullPath.hashCode(),
                    startMs = System.currentTimeMillis(),
                    inward = condensing,
                    path = fullPath
                )
                // 清掉这一条，避免无限累积（动画 1.5s）
                kotlinx.coroutines.delay(2000)
                DustState.particles = DustState.particles.filterNot { it.seed == fullPath.hashCode() && it.startMs <= System.currentTimeMillis() - 1500 }
            }
        }
        }
        if (!isLast) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp)
                    .height(0.33.dp)
                    // 白底下用深色分割线
                    .background(Color(0x22000000))
            )
        }
    }
}


/**
 * iOS 风格连续曲率圆角（squircle）。
 * 和 RoundedCornerShape 的四分之一圆弧不同：直线到曲线的过渡用贝塞尔曲线拉长，
 * 曲率变化更平滑，视觉上更"圆润"，不会有硬切线。
 * smoothing 越大越接近 iOS 的 continuous corner。
 */
class SmoothCornerShape(
    private val cornerRadius: androidx.compose.ui.unit.Dp,
    private val smoothing: Float = 0.6f
) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val r = with(density) { cornerRadius.toPx() }
            .coerceIn(0f, minOf(size.width, size.height) / 2f)
        if (r <= 0.5f) {
            return androidx.compose.ui.graphics.Outline.Rectangle(
                androidx.compose.ui.geometry.Rect(
                    androidx.compose.ui.geometry.Offset.Zero,
                    androidx.compose.ui.geometry.Size(size.width, size.height)
                )
            )
        }
        val w = size.width
        val h = size.height
        val s = smoothing.coerceIn(0f, 1f)
        // iOS continuous corner：曲线更长（直线段更早结束），控制点按 1.28 倍半径拉伸，
        // 让曲率过渡更缓（单段贝塞尔做不到严格 G2，但视觉上接近 squircle）
        val p = (r * (1f + 0.28f * s)).coerceAtMost(minOf(w, h) / 2f)
        val c = p * 0.62f
        val path = androidx.compose.ui.graphics.Path()
        path.moveTo(p, 0f)
        path.lineTo(w - p, 0f)
        path.cubicTo(w - p + c, 0f, w, p - c, w, p)
        path.lineTo(w, h - p)
        path.cubicTo(w, h - p + c, w - p + c, h, w - p, h)
        path.lineTo(p, h)
        path.cubicTo(p - c, h, 0f, h - p + c, 0f, h - p)
        path.lineTo(0f, p)
        path.cubicTo(0f, p - c, p - c, 0f, p, 0f)
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

private fun fileAccent(name: String): Color? {
    val l = name.lowercase()
    return when {
        l.endsWith(".apk") -> Color(0xFFFFB6C8)
        l.endsWith(".so") -> Color(0xFF4A9EFF)
        l.endsWith(".sh") || l.endsWith(".rc") -> Color(0xFF26C6DA)
        l.endsWith(".zip") || l.endsWith(".tar") || l.endsWith(".gz") ||
            l.endsWith(".7z") || l.endsWith(".rar") || l.endsWith(".xz") -> Color(0xFFFFCA24)
        else -> null
    }
}

/** 从图标位图里取主色（忽略透明/过亮过暗的像素，颜色量化后取最多的桶） */
private fun dominantColorOf(bmp: android.graphics.Bitmap): androidx.compose.ui.graphics.Color {
    return try {
        val w = bmp.width
        val h = bmp.height
        if (w <= 0 || h <= 0) return androidx.compose.ui.graphics.Color(0xFF8E8E93)
        val stepX = (w / 24).coerceAtLeast(1)
        val stepY = (h / 24).coerceAtLeast(1)
        val counts = HashMap<Int, Int>()
        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val px = bmp.getPixel(x, y)
                if (android.graphics.Color.alpha(px) > 40) {
                    val r = android.graphics.Color.red(px)
                    val g = android.graphics.Color.green(px)
                    val b = android.graphics.Color.blue(px)
                    val lum = (r * 299 + g * 587 + b * 114) / 1000
                    if (lum in 24..236) {
                        val key = (r / 40) * 49 + (g / 40) * 7 + (b / 40)
                        counts[key] = (counts[key] ?: 0) + 1
                    }
                }
                x += stepX
            }
            y += stepY
        }
        val best = counts.maxByOrNull { it.value }?.key ?: return androidx.compose.ui.graphics.Color(0xFF8E8E93)
        val cr = ((best / 49) % 7) * 40 + 20
        val cg = ((best / 7) % 7) * 40 + 20
        val cb = (best % 7) * 40 + 20
        androidx.compose.ui.graphics.Color(
            red = cr / 255f, green = cg / 255f, blue = cb / 255f, alpha = 1f
        )
    } catch (t: Throwable) {
        androidx.compose.ui.graphics.Color(0xFF8E8E93)
    }
}

/** 文件类型图标色（与 RowIcon 的类型配色一致） */
private fun fsIconTintOf(lowerName: String): androidx.compose.ui.graphics.Color {
    fun has(vararg exts: String) = exts.any { lowerName.endsWith(it) }
    return when {
        has(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".heic", ".svg", ".ico", ".raw") -> androidx.compose.ui.graphics.Color(0xFF34C759)
        has(".mp4", ".mkv", ".avi", ".mov", ".3gp", ".webm", ".ts", ".flv", ".wmv") -> androidx.compose.ui.graphics.Color(0xFFFF3B30)
        has(".mp3", ".wav", ".flac", ".ogg", ".m4a", ".aac", ".opus", ".amr", ".wma") -> androidx.compose.ui.graphics.Color(0xFFAF52DE)
        has(".zip", ".tar", ".gz", ".tgz", ".7z", ".rar", ".xz", ".bz2", ".zst", ".jar", ".apks") -> androidx.compose.ui.graphics.Color(0xFFFF9500)
        has(".apk", ".xapk", ".apkm", ".apkx") -> androidx.compose.ui.graphics.Color(0xFF34C759)
        has(".pdf") -> androidx.compose.ui.graphics.Color(0xFFFF3B30)
        has(".xls", ".xlsx", ".csv", ".ods") -> androidx.compose.ui.graphics.Color(0xFF34C759)
        has(".doc", ".docx", ".rtf", ".odt", ".ppt", ".pptx") -> androidx.compose.ui.graphics.Color(0xFF5856D6)
        has(".txt", ".md", ".log", ".nfo", ".readme") -> androidx.compose.ui.graphics.Color(0xFF8E8E93)
        has(".sh", ".bash", ".zsh", ".rc", ".profile") -> androidx.compose.ui.graphics.Color(0xFFFFA3C7)
        has(".so", ".elf", ".bin64") -> androidx.compose.ui.graphics.Color(0xFF64D2FF)
        has(".py", ".js", ".ts", ".kt", ".java", ".c", ".cpp", ".h", ".hpp", ".rs", ".go", ".lua", ".php", ".rb", ".swift", ".json", ".xml", ".yml", ".yaml", ".gradle", ".toml", ".ini", ".conf", ".prop", ".mk", ".cmake") -> androidx.compose.ui.graphics.Color(0xFF5AC8FA)
        has(".so", ".bin", ".img", ".ko", ".elf", ".dex", ".o", ".a", ".lib") -> androidx.compose.ui.graphics.Color(0xFF8E8E93)
        has(".ttf", ".otf", ".woff", ".woff2") -> androidx.compose.ui.graphics.Color(0xFFFF9500)
        has(".db", ".sqlite", ".sqlite3", ".db-wal", ".db-shm") -> androidx.compose.ui.graphics.Color(0xFF5AC8FA)
        has(".iso", ".dmg", ".img.gz", ".raw") -> androidx.compose.ui.graphics.Color(0xFFAF52DE)
        else -> androidx.compose.ui.graphics.Color(0xFF8E8E93)
    }
}

/** 一行文件消散/凝聚时用的粒子颜色：取它的图标颜色（图片/视频用缩略图主色） */
private fun dustColorOf(ctx: android.content.Context, fullPath: String, isDir: Boolean, name: String): androidx.compose.ui.graphics.Color {
    return try {
        if (isDir) {
            pkgIconCache[fullPath]?.let { return dominantColorOf(it.asAndroidBitmap()) }
            return androidx.compose.ui.graphics.Color(FOLDER_ICON)
        }
        apkIconCache[fullPath]?.let { return dominantColorOf(it.asAndroidBitmap()) }
        val lower = name.lowercase()
        val isImg = lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") ||
            lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".bmp")
        val isVid = lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".avi") ||
            lower.endsWith(".mov") || lower.endsWith(".3gp") || lower.endsWith(".webm")
        if (isImg || isVid) {
            // 和 RowIcon 的缩略图缓存同名：thumb_<md5(fullPath)>
            val key = try {
                java.security.MessageDigest.getInstance("MD5").digest(fullPath.toByteArray())
                    .joinToString("") { b -> "%02x".format(b) }
            } catch (t: Throwable) { Math.abs(fullPath.hashCode()).toString() }
            val tmp = java.io.File(ctx.cacheDir, "thumb_$key")
            if (tmp.exists() && tmp.length() > 0) {
                if (isImg) {
                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 8 }
                    android.graphics.BitmapFactory.decodeFile(tmp.absolutePath, opts)?.let {
                        return dominantColorOf(it)
                    }
                } else {
                    val retr = android.media.MediaMetadataRetriever()
                    try {
                        retr.setDataSource(tmp.absolutePath)
                        val bmp = retr.frameAtTime ?: retr.getFrameAtTime(0)
                        if (bmp != null) {
                            val sc = android.graphics.Bitmap.createScaledBitmap(bmp, 48, 48, true)
                            if (sc !== bmp) bmp.recycle()
                            return dominantColorOf(sc)
                        }
                    } finally {
                        runCatching { retr.release() }
                    }
                }
            }
        }
        fsIconTintOf(lower)
    } catch (t: Throwable) {
        androidx.compose.ui.graphics.Color(0xFF8E8E93)
    }
}

@Composable
private fun RowIcon(isDir: Boolean, name: String, fullPath: String) {
    val ctx = LocalContext.current

    // 图片/视频缩略图
    val lowerName = name.lowercase()
    val isImageFile = lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
        lowerName.endsWith(".png") || lowerName.endsWith(".gif") ||
        lowerName.endsWith(".webp") || lowerName.endsWith(".bmp")
    val isVideoFile = lowerName.endsWith(".mp4") || lowerName.endsWith(".mkv") ||
        lowerName.endsWith(".avi") || lowerName.endsWith(".mov") ||
        lowerName.endsWith(".3gp") || lowerName.endsWith(".webm")
    val mediaThumb by produceState<ImageBitmap?>(null, fullPath) {
        if (value != null) return@produceState
        if (isDir || (!isImageFile && !isVideoFile)) return@produceState
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // App 无存储权限：先用 root 复制到 cache 再解码
                // 用 MD5 而不是 hashCode：hashCode 会碰撞，导致缩略图显示成别的文件
                val key = try {
                    java.security.MessageDigest.getInstance("MD5")
                        .digest(fullPath.toByteArray())
                        .joinToString("") { b -> "%02x".format(b) }
                } catch (t: Throwable) {
                    Math.abs(fullPath.hashCode()).toString()
                }
                val tmp = java.io.File(ctx.cacheDir, "thumb_$key")
                if (!tmp.exists() || tmp.length() == 0L) {
                    // 统一走 preview 的提取逻辑：支持普通路径（root 读）、压缩包虚拟路径、tar/7z/rar
                    copyForPreview(fullPath, tmp)
                    runCatching {
                        java.io.File(ctx.cacheDir, "xy_thumb_log.txt").appendText(
                            "thumb " + fullPath + " -> " + tmp.length() + "\n"
                        )
                    }
                }
                if (!tmp.exists() || tmp.length() == 0L) null
                else if (isImageFile) {
                    val bmp = android.graphics.BitmapFactory.decodeFile(tmp.absolutePath)
                    if (bmp != null) {
                        val scaled = android.graphics.Bitmap.createScaledBitmap(bmp, 96, 96, true)
                        if (scaled !== bmp) bmp.recycle()
                        scaled.asImageBitmap()
                    } else null
                } else {
                    val retr = android.media.MediaMetadataRetriever()
                    retr.setDataSource(tmp.absolutePath)
                    // 多时间点尝试：0 → 1s → 2s → 时长 1/4 → 任意帧
                    var bmp: android.graphics.Bitmap? = null
                    val durs = runCatching {
                        (retr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION) ?: "0").toLong()
                    }.getOrDefault(0L)
                    for (t in listOf(0L, 1_000_000L, 2_000_000L, if (durs > 0) durs * 1000 / 4 else 0L)) {
                        if (bmp != null) break
                        bmp = runCatching { retr.getFrameAtTime(t, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC) }.getOrNull()
                    }
                    if (bmp == null) bmp = runCatching { retr.frameAtTime }.getOrNull()
                    retr.release()
                    if (bmp != null) {
                        val scaled = android.graphics.Bitmap.createScaledBitmap(bmp, 96, 96, true)
                        if (scaled !== bmp) bmp.recycle()
                        scaled.asImageBitmap()
                    } else null
                }
            } catch (t: Throwable) { null }
        }
    }
    val apkIcon by produceState<ImageBitmap?>(apkIconCache[fullPath], fullPath) {
        if (value != null) return@produceState
        if (isDir || !isApk(name)) return@produceState
        value = withContext(Dispatchers.IO) {
            apkIconMutex.withLock {
                val cached = apkIconCache[fullPath]
                if (cached != null) cached
                else {
                    val icon = loadApkIcon(ctx, fullPath)
                    if (icon != null) apkIconCache[fullPath] = icon  // 只存非 null（ConcurrentHashMap 不允许 null）
                    icon
                }
            }
        }
    }

    val apkIconNow = apkIcon
    val mediaThumbNow = mediaThumb
    // 异步加载出来的图标/缩略图淡入（避免先占位再"跳"出图标）
    val iconAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(mediaThumbNow, apkIconNow) {
        if (mediaThumbNow != null || apkIconNow != null) {
            iconAlpha.animateTo(1f, tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    if (mediaThumbNow != null) {
        Image(
            bitmap = mediaThumbNow,
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.size(31.dp).clip(SmoothCornerShape(7.dp))
                .graphicsLayer { alpha = iconAlpha.value }
        )
    } else if (apkIconNow != null) {
        Image(
            bitmap = apkIconNow,
            contentDescription = null,
            modifier = Modifier.size(20.dp).graphicsLayer { alpha = iconAlpha.value }
        )
    } else if (isDir) {
        // /data/user/0/<pkg>、/data/data/<pkg>、Android/data/<pkg> → 显示该应用图标
        val parent = fullPath.substringBeforeLast('/', "")
        val isAppDataDir = parent.endsWith("/data/user/0") || parent.endsWith("/data/data") ||
            parent.endsWith("/Android/data") || parent.endsWith("/Android/obb")
        // /data/app 下的目录名不是包名：可能是 "~~xxxx==" 容器目录，或 "<pkg>-<hash>"
        // /data/app 下任意层目录（~~xxx== 容器、<pkg>-hash）都尝试匹配应用图标
        val isDataAppDir = isDir && fullPath.startsWith("/data/app/")
        val appIcon by produceState<ImageBitmap?>(
            if (isAppDataDir) pkgIconCache[name] else null, fullPath
        ) {
            if (isAppDataDir) {
                value = kotlinx.coroutines.withContext(Dispatchers.IO) { loadPkgIcon(ctx, name) }
            } else if (isDataAppDir) {
                value = kotlinx.coroutines.withContext(Dispatchers.IO) { loadPkgIconByPath(ctx, fullPath) }
            }
        }
        if (appIcon != null) {
            Image(
                bitmap = appIcon!!,
                contentDescription = null,
                modifier = Modifier.size(31.dp).clip(SmoothCornerShape(7.dp))
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color(FOLDER_ICON)
            )
        }
    } else {
        // 按类型配 iOS 风格图标 + 配色（简约）
        fun has(vararg exts: String) = exts.any { lowerName.endsWith(it) }
        val (ic, tintColor) = when {
            // iOS 风：细线图标 + 系统色（不铺彩色底块），形状即类型，一眼可辨
            has(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".heic", ".svg", ".ico", ".raw") ->
                Icons.Rounded.Image to Color(0xFF34C759)              // 图片：绿
            has(".mp4", ".mkv", ".avi", ".mov", ".3gp", ".webm", ".ts", ".flv", ".wmv") ->
                Icons.Rounded.Movie to Color(0xFFFF3B30)              // 视频：红
            has(".mp3", ".wav", ".flac", ".ogg", ".m4a", ".aac", ".opus", ".amr", ".wma") ->
                Icons.Rounded.Audiotrack to Color(0xFFAF52DE)         // 音频：紫
            has(".zip", ".tar", ".gz", ".tgz", ".7z", ".rar", ".xz", ".bz2", ".zst", ".jar", ".apks") ->
                Icons.Rounded.FolderZip to Color(0xFFFF9500)          // 压缩包：橙
            has(".apk", ".xapk", ".apkm", ".apkx") ->
                Icons.Rounded.Android to Color(0xFF34C759)            // 安装包：绿
            has(".pdf") ->
                Icons.Rounded.PictureAsPdf to Color(0xFFFF3B30)       // PDF：红
            has(".xls", ".xlsx", ".csv", ".ods") ->
                Icons.Rounded.TableChart to Color(0xFF34C759)         // 表格：绿
            has(".doc", ".docx", ".rtf", ".odt", ".ppt", ".pptx") ->
                Icons.Rounded.Description to Color(0xFF5856D6)        // 文档：靛
            has(".txt", ".md", ".log", ".nfo", ".readme") ->
                Icons.Rounded.TextSnippet to Color(0xFF8E8E93)        // 纯文本：灰
            has(".sh", ".bash", ".zsh", ".rc", ".profile") ->
                Icons.Rounded.Terminal to Color(0xFFFFA3C7)           // 可执行脚本：淡粉终端
            has(".so", ".elf", ".bin64") ->
                Icons.Rounded.PlayCircle to Color(0xFF64D2FF)         // 可执行二进制：浅蓝播放
            has(".py", ".js", ".ts", ".kt", ".java", ".c", ".cpp", ".h", ".hpp", ".rs", ".go", ".lua", ".php", ".rb", ".swift", ".json", ".xml", ".yml", ".yaml", ".gradle", ".toml", ".ini", ".conf", ".prop", ".mk", ".cmake") ->
                Icons.Rounded.Code to Color(0xFF5AC8FA)               // 代码：浅蓝
            has(".so", ".bin", ".img", ".ko", ".elf", ".dex", ".o", ".a", ".lib") ->
                Icons.Rounded.Memory to Color(0xFF8E8E93)             // 二进制：灰
            has(".ttf", ".otf", ".woff", ".woff2") ->
                Icons.Rounded.FontDownload to Color(0xFFFF9500)       // 字体：橙
            has(".db", ".sqlite", ".sqlite3", ".db-wal", ".db-shm") ->
                Icons.Rounded.Storage to Color(0xFF5AC8FA)            // 数据库：浅蓝
            has(".iso", ".dmg", ".img.gz", ".raw") ->
                Icons.Rounded.Album to Color(0xFFAF52DE)              // 镜像：紫
            else -> Icons.Rounded.InsertDriveFile to Color(0xFF8E8E93) // 其它：灰
        }
        Icon(
            imageVector = ic,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = tintColor
        )
    }
}

// /data/app 下的目录（~~xxx== 容器 或 pkg-hash）→ 用 sourceDir 前缀匹配已安装应用，拿图标
private fun loadPkgIconByPath(ctx: Context, dirPath: String): ImageBitmap? {
    pkgIconCache[dirPath]?.let { return it }
    return runCatching {
        val pm = ctx.packageManager
        var hit: android.graphics.drawable.Drawable? = null
        for (a in pm.getInstalledApplications(0)) {
            val sd = a.sourceDir ?: continue
            if (sd.startsWith(dirPath.trimEnd('/') + "/")) {
                hit = pm.getApplicationIcon(a)
                break
            }
        }
        if (hit == null) {
            val seg = dirPath.trimEnd('/').substringAfterLast('/')
            if (!seg.startsWith("~~")) {
                val pkg = seg.substringBeforeLast("-").ifBlank { seg }
                hit = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
            }
        }
        val d = hit ?: return null
        val w = d.intrinsicWidth.coerceAtLeast(48)
        val h = d.intrinsicHeight.coerceAtLeast(48)
        val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val cv = android.graphics.Canvas(bmp)
        d.setBounds(0, 0, w, h)
        d.draw(cv)
        bmp.asImageBitmap().also { pkgIconCache[dirPath] = it }
    }.getOrNull()
}

private fun loadPkgIcon(ctx: Context, pkg: String): ImageBitmap? {
    return try {
        pkgIconCache[pkg] ?: run {
            val pm = ctx.packageManager
            val d = pm.getApplicationIcon(pkg)
            val w = d.intrinsicWidth.coerceAtLeast(48)
            val h = d.intrinsicHeight.coerceAtLeast(48)
            val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val cv = android.graphics.Canvas(b)
            d.setBounds(0, 0, w, h)
            d.draw(cv)
            val img = b.asImageBitmap()
            pkgIconCache[pkg] = img
            img
        }
    } catch (t: Throwable) {
        null
    }
}

// 预览用临时文件：App 能直接读就复制，不能读（别的 App 私有目录）才走 root，最后统一 chmod 644
private fun copyForPreview(src: String, dst: java.io.File) {
    try {
        // 压缩包内的文件是虚拟路径（zipview://<zip>!<inner>）：按压缩包格式提取该条目到缓存再预览/做缩略图
        if (ZipView.isZipPath(src)) {
            val (zp, inner) = ZipView.parse(src)
            if (inner.isBlank() || inner.split('/').contains("..")) return
            fun q1(x: String) = "'" + x.replace("'", "'\\''") + "'"
            val lz = zp.lowercase()
            val outQ = q1(dst.absolutePath)
            val inQ = q1(inner)
            val isTar = lz.endsWith(".tar") || lz.endsWith(".tar.gz") || lz.endsWith(".tgz") ||
                lz.endsWith(".tar.xz") || lz.endsWith(".txz") || lz.endsWith(".tar.bz2") ||
                lz.endsWith(".tbz2") || lz.endsWith(".tar.zst")
            val cmd = when {
                isTar -> {
                    val flag = when {
                        lz.endsWith(".tar.gz") || lz.endsWith(".tgz") -> "-xzf"
                        lz.endsWith(".tar.xz") || lz.endsWith(".txz") -> "-xJf"
                        lz.endsWith(".tar.bz2") || lz.endsWith(".tbz2") -> "-xjf"
                        lz.endsWith(".tar.zst") -> "--zstd -xf"
                        else -> "-xf"
                    }
                    // tar 不方便输出到 stdout：解到临时目录再取出该条目
                    "D=\$(mktemp -d /data/local/tmp/xy_thumb.XXXXXX 2>/dev/null || echo /data/local/tmp/xy_thumb_\$\$); " +
                        "mkdir -p \"\$D\" && tar " + flag + " " + q1(zp) + " -C \"\$D\" " + inQ + " >/dev/null 2>&1 && " +
                        "cat \"\$D\"/" + inQ + " > " + outQ + " 2>/dev/null; " +
                        "rm -rf \"\$D\" ; chmod 644 " + outQ + " 2>/dev/null"
                }
                lz.endsWith(".7z") ->
                    "7z x -so " + q1(zp) + " " + inQ + " > " + outQ + " 2>/dev/null ; chmod 644 " + outQ + " 2>/dev/null"
                lz.endsWith(".rar") ->
                    "(unrar p -inul " + q1(zp) + " " + inQ + " 2>/dev/null || 7z x -so " + q1(zp) + " " + inQ + " 2>/dev/null) > " + outQ +
                        " ; chmod 644 " + outQ + " 2>/dev/null"
                else ->
                    "unzip -p " + q1(zp) + " " + inQ + " > " + outQ + " 2>/dev/null ; chmod 644 " + outQ + " 2>/dev/null"
            }
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
            pr.waitFor()
            return
        }
        val f = java.io.File(src)
        if (f.canRead() && f.length() > 0) {
            f.copyTo(dst, overwrite = true)
            return
        }
        val q = "'" + src.replace("'", "'\\''") + "'"
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
            "(cp -f " + q + " '" + dst.absolutePath + "' 2>/dev/null || cat " + q + " > '" + dst.absolutePath + "') ; chmod 644 '" + dst.absolutePath + "'"))
        pr.waitFor()
    } catch (t: Throwable) {}
}

private fun loadApkIcon(ctx: Context, path: String): ImageBitmap? {
    return try {
        val pm = ctx.packageManager
        var usedPath = path
        var info = pm.getPackageArchiveInfo(path, 0)

        if (info == null) {
            val probe = ctx.cacheDir.absolutePath + "/icon_probe_" + Math.abs(path.hashCode()) + ".apk"
            copyOutForIcon(path, probe)
            usedPath = probe
            info = pm.getPackageArchiveInfo(probe, 0)
        }

        val app = info?.applicationInfo
        if (app == null) null else {
            app.sourceDir = usedPath
            app.publicSourceDir = usedPath
            // 同包名不同 APK 的图标会串（系统按包名缓存）：包名临时改成唯一路径再 loadIcon，完了恢复
            val oldPkg = app.packageName
            app.packageName = usedPath
            try {
                val drawable = app.loadIcon(pm)
                val bmp = if (drawable is android.graphics.drawable.BitmapDrawable && drawable.bitmap != null) {
                    drawable.bitmap
                } else {
                    val w = drawable.intrinsicWidth.coerceAtLeast(1)
                    val h = drawable.intrinsicHeight.coerceAtLeast(1)
                    val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(b)
                    drawable.setBounds(0, 0, w, h)
                    drawable.draw(canvas)
                    b
                }
                val resultBmp = bmp.asImageBitmap()
                // 探测用的临时 APK 用完即删，避免缓存越积越大
                if (usedPath != path) { try { java.io.File(usedPath).delete() } catch (t: Throwable) {} }
                resultBmp
            } catch (t: Throwable) {
                null
            } finally {
                app.packageName = oldPkg
            }
        }
    } catch (t: Throwable) {
        null
    }
}

private fun copyOutForIcon(src: String, dest: String) {
    try {
        val p = Runtime.getRuntime().exec(
            arrayOf(suBin(), "--mount-master", "-c", "cp " + shq(src) + " " + shq(dest) + " && chmod 644 " + shq(dest))
        )
        p.waitFor()
    } catch (t: Throwable) {
    }
}

private fun shq(s: String): String = "'" + s.replace("'", "'\''") + "'"

internal fun isApk(n: String): Boolean {
    val lower = n.lowercase()
    if (lower.endsWith(".apk")) return true
    val tail = lower.substringAfterLast(".apk.", "")
    return tail.isNotEmpty() && tail.all { it.isDigit() }
}

private fun formatSizeText(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format("%.2f GB", gb)
}

private suspend fun listDir(path: String): List<FsEntry> = withContext(Dispatchers.IO) {
    // 虚拟压缩包目录：直接用 ZipView 里的条目渲染（不解压）
    if (ZipView.isZipPath(path)) {
        val (zip, inner) = ZipView.parse(path)
        if (zip != ZipView.zipPath || inner != ZipView.inner) {
            ZipView.zipPath = zip
            ZipView.inner = inner
        }
        val prefix = ZipView.inner.trimStart('/').let { if (it.isEmpty() || it.endsWith("/")) it else "$it/" }
        return@withContext ZipView.children().map { (n, isDir) ->
            val size = if (isDir) null else ZipView.sizes[prefix + n]
            FsEntry(name = n, isDir = isDir, sizeText = size?.let { formatSizeText(it) } ?: "")
        }
    }
    val norm = if (path.endsWith("/")) path else "$path/"

    // go straight through su: libsu may be uninitialised and silently yields an empty list
    // ls -l 顺便拿到大小和修改时间（显示在行右侧小字）
    // 单引号安全包裹：路径里有 $、反引号、引号等字符时目录仍能正常列出
    val normQ = "'" + norm.replace("'", "'\\''") + "'"
    val shellOut = suNow("ls -lL " + normQ + " 2>/dev/null")
        .lines().filter { it.isNotBlank() }

    val fromShell = shellOut.mapNotNull { raw ->
        val line = raw.trim()
        // toybox ls -l: perms links owner group [size] date [time] name
        // 部分设备没有 time 段，或 size 段格式不同，做兼容
        val m = Regex("^([dl-])[rwxsStT-]{9}[+@.]?\\s+\\d+\\s+\\S+\\s+\\S+\\s+(\\d+)\\s+(\\S+)\\s*(\\S*)\\s+(.+)$").find(line)
            ?: return@mapNotNull null
        val isDir = m.groupValues[1] == "d"
        val size = m.groupValues[2].toLongOrNull() ?: 0L
        // 分组：1=类型 2=size 3=date 4=time(可空) 5=name
        val date = m.groupValues[3]
        val g4 = m.groupValues[4]
        val g5 = m.groupValues[5]
        val hasTime = g4.contains(":")
        val time = if (hasTime) g4 else ""
        val name = (if (hasTime) g5 else (g4 + " " + g5)).trim().removeSuffix("/")
        // 文件夹只显示时间，不显示大小（算目录大小要递归扫盘，会卡）
        val sizeText = if (isDir) "" else formatSizeText(size)
        // 时间去掉年份：2026-11-19 -> 11-19
        val dateShort = if (date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) date.substring(5) else date
        FsEntry(name, isDir, sizeText, "$dateShort $time")
    }

    if (fromShell.isNotEmpty()) {
        fromShell.sortedWith(compareByDescending<FsEntry> { it.isDir }.thenBy { it.name.lowercase() })
    } else {
        runCatching { File(norm).listFiles() }.getOrNull()
            ?.map { FsEntry(it.name, it.isDirectory) }
            ?.sortedWith(compareByDescending<FsEntry> { it.isDir }.thenBy { it.name.lowercase() })
            ?: emptyList()
    }
}

private fun parentOf(path: String): String {
    // 虚拟压缩包：末层返回 zip 所在目录，否则退到上一级内部路径
    if (ZipView.isZipPath(path)) {
        val (zip, inner) = ZipView.parse(path)
        val trimmed = inner.trimEnd('/')
        if (trimmed.isEmpty()) {
            return zip.substringBeforeLast('/', "/")
        }
        val up = trimmed.substringBeforeLast('/', "")
        return ZipView.makePath(zip, if (up.isEmpty()) "" else up + "/")
    }
    val p = if (path.length > 1 && path.endsWith("/")) path.dropLast(1) else path
    val i = p.lastIndexOf('/')
    return if (i <= 0) "/" else p.substring(0, i)
}

private fun joinPath(base: String, name: String): String =
    if (base.endsWith("/")) "$base$name" else "$base/$name"

private const val RT_DRIVER_URL = "https://github.com/thy6070/KernelSU-Next/releases/download/rtdrv-v1/xiaoyuer_rtdrv.zip"
private val RT_DRIVER_MIRRORS = listOf(
    "https://ghfast.top/",
    "https://gh-proxy.com/",
    "https://ghproxy.net/",
    "https://gh.llkk.cc/",
    "https://hub.gitmirror.com/"
)

// 把 content:// URI 解析成真实文件路径（MediaStore / Downloads）
// 从 content:// URI 查显示文件名
// 改机型（iOS 风格选择 → 写 /data/adb/xy_zy 配置，由 Zygisk 模块在应用进程内伪装）
// ── 模块仓库：从 GitHub API 取最新 release 的 zip 并安装 ──
var repoRepos: List<String> = emptyList()


// 必要模块（fakedevice：机型 + 设备标识）是否已安装
internal fun fakedeviceInstalled(): Boolean = runCatching {
    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
        "ls /data/adb/modules/yh_faker/module.prop /data/adb/modules_update/yh_faker/module.prop 2>/dev/null | head -1"))
    val o = pr.inputStream.bufferedReader().readText()
    pr.waitFor()
    o.isNotBlank()
}.getOrDefault(false)

// 「失败 / 没有安装必要模块」单按钮弹窗（和确认弹窗同款样式，蓝色「好」）
internal fun showMissingModuleDialog() {
    // 模块缺失 = 流程终止（termDrawerConfirm 是界面局部状态，这里不能碰，
    // 调用方 doReset 里已经先清掉了）
    pickCancelClosesDrawer = false
    pickConfirmOk = "好"
    // 标题里的「失败」标红
    pickConfirmAccentWord = "失败"
    pickConfirmAccentColor = 0xFFFF3B30
    pickConfirmSingle = true
    pickConfirm = "失败没有安装必要模块" to {
        pickConfirmSingle = false
        pickConfirm = null
    }
}

// ZY 改机型当前目标（抽屉流程显示 / 完成后重启应用用）
var zyModelApp by androidx.compose.runtime.mutableStateOf<String?>(null)
var zyModelPkg by androidx.compose.runtime.mutableStateOf<String?>(null)

// ZY 改机型（按应用）：只对选中的应用生效。
// 机型表来自 assets/df_models.json（品牌/型号/CPU/指纹/构建号/安全补丁全量字段），
// 写进 /data/adb/xy_zy/<pkg>.json，由 fakedevice 模块（用户自行安装）在目标进程里展开伪装。
// 不写系统属性、不动其他应用，所以不需要重启整机。
internal fun changeDeviceModel(ctx: android.content.Context, pkg: String, label: String, log: (String) -> Unit = {}) {
    zyModelApp = label
    zyModelPkg = pkg
    val arr = runCatching {
        org.json.JSONArray(ctx.assets.open("df_models.json").bufferedReader().readText())
    }.getOrDefault(org.json.JSONArray())
    val models = ArrayList<String>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val nm = o.optString("name")
        val br = o.optString("brand")
        models.add(if (br.isNotBlank() && !nm.startsWith(br, true)) "【" + br + "】" + nm else nm)
    }
    uiPickerTitle = "选择机型"
    uiPickerIcons = null
    uiPicker = models
    uiPickerAction = pick@{ sel ->
        // 开始前检测必要模块，没有就弹「失败 / 没有安装必要模块」
        if (!fakedeviceInstalled()) {
            android.os.Handler(android.os.Looper.getMainLooper()).post { showMissingModuleDialog() }
            return@pick
        }
        if (sel == "恢复原样") {
            try {
                val cfgPath0 = "/data/adb/YH/YHGames/config/spoof.json"
                val raw0 = runCatching {
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "cat " + cfgPath0 + " 2>/dev/null"))
                    val s = pr.inputStream.bufferedReader().readText(); pr.waitFor(); s
                }.getOrDefault("")
                val cfg0 = runCatching { if (raw0.isBlank()) org.json.JSONObject() else org.json.JSONObject(raw0) }.getOrDefault(org.json.JSONObject())
                val apps0 = cfg0.optJSONArray("apps") ?: org.json.JSONArray()
                val keep0 = org.json.JSONArray()
                for (i in 0 until apps0.length()) {
                    val a = apps0.optJSONObject(i) ?: continue
                    if (a.optString("package") == pkg) continue
                    keep0.put(a)
                }
                cfg0.put("apps", keep0)
                if (!cfg0.has("templates")) cfg0.put("templates", org.json.JSONObject())
                val b640 = android.util.Base64.encodeToString(cfg0.toString().toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
                Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
                    "mkdir -p /data/adb/YH/YHGames/config; " +
                    "printf '%s' '" + b640 + "' | base64 -d > " + cfgPath0 + "; chmod 644 " + cfgPath0 + "; true")).waitFor()
                // 旧进程里的 Build 字段已经改过、不会自己回滚，必须强停让它下次重启读新配置
                runCatching {
                    Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "am force-stop " + pkg)).waitFor()
                }
                writeOpLog(ctx, "ZY改机型 → " + label + "(" + pkg + ") = 恢复原样（已强停）")
                android.widget.Toast.makeText(ctx, "已恢复：" + label + "\n已强制停止，重新打开即为真机", android.widget.Toast.LENGTH_LONG).show()
            } catch (t: Throwable) {
                android.widget.Toast.makeText(ctx, "恢复失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
            }
            return@pick
        }
        val o = arr.optJSONObject(models.indexOf(sel))
        if (o == null) {
            log("机型数据缺失 .NO")
            return@pick
        }
        // YH 引擎的 AppConfig 字段：model/brand/manufacturer/device/product/name/
        // fingerprint/build_id/android_version/marketname + sdk_int(数字)
        // 其余硬件/构建字段走 custom_props（属性直写）
        val json = org.json.JSONObject()
        json.put("package", pkg)
        for (k in listOf(
            "model", "brand", "manufacturer", "device", "product", "name",
            "fingerprint", "build_id", "android_version", "marketname",
            // Build.HARDWARE（AIDA64/游戏读的 CPU 硬件名）—— 引擎有这个字段
            "hardware"
        )) {
            val v = o.optString(k)
            if (v.isNotBlank()) json.put(k, v)
        }
        val sdkN = o.optInt("sdk_int", 0)
        if (sdkN > 0) json.put("sdk_int", sdkN)
        val cprops = org.json.JSONObject()
        fun putProp(k: String, v: String) { if (v.isNotBlank()) cprops.put(k, v) }
        putProp("ro.product.board", o.optString("board"))
        putProp("ro.soc.model", o.optString("soc_model"))
        putProp("ro.soc.manufacturer", o.optString("soc_manufacturer"))
        // CPU/GPU 相关（游戏判高帧率会读这些）
        putProp("ro.board.platform", o.optString("platform"))
        putProp("ro.hardware", o.optString("hardware"))
        putProp("ro.hardware.egl", o.optString("hardware_egl"))
        putProp("ro.hardware.vulkan", o.optString("hardware_vulkan"))
        putProp("ro.opengles.version", o.optString("opengles"))
        putProp("ro.product.cpu.abilist", o.optString("abilist"))
        putProp("ro.build.display.id", o.optString("display_id"))
        putProp("ro.build.version.incremental", o.optString("incremental"))
        putProp("ro.build.version.security_patch", o.optString("security_patch"))
        if (cprops.length() > 0) json.put("custom_props", cprops)
        val name = o.optString("name").ifBlank { sel }
        val brand = o.optString("brand")
        val soc = o.optString("soc_model")
        val cfgPath = "/data/adb/YH/YHGames/config/spoof.json"
        val ok = runCatching {
            val raw = (runCatching {
                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "cat " + cfgPath + " 2>/dev/null"))
                val s = pr.inputStream.bufferedReader().readText(); pr.waitFor(); s
            }.getOrDefault(""))
            val cfg = runCatching { if (raw.isBlank()) org.json.JSONObject() else org.json.JSONObject(raw) }.getOrDefault(org.json.JSONObject())
            if (!cfg.has("templates")) cfg.put("templates", org.json.JSONObject())
            // 属性伪装走 companion resetprop（COW 在部分机型/ZN 版本上会失败）
            cfg.put("default_companion_resetprop", true)
            val apps = cfg.optJSONArray("apps") ?: org.json.JSONArray()
            val next = org.json.JSONArray()
            for (i in 0 until apps.length()) {
                val a = apps.optJSONObject(i) ?: continue
                if (a.optString("package") == pkg) continue
                next.put(a)
            }
            next.put(json)
            cfg.put("apps", next)
            val b64 = android.util.Base64.encodeToString(cfg.toString().toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
            // 假 /proc/cpuinfo（游戏判 CPU 会读 Hardware 字段，属性改不到它）
            val cpuinfo = buildString {
                val features = "fp asimd evtstrm aes pmull sha1 sha2 crc32 atomics fphp asimdhp cpuid asimdrdm jscvt fcma lrcpc dcpop sha3 sm3 sm4 asimddp sha512 sve asimdfhm dit uscat ilrcpc flagm sb paca pacg dcpodp sve2 sveaes svepmull svebitperm svesha3 svesm4 flagm2 frint svei8mm svebf16 i8mm bf16 dgh bti ecv afp wfxt"
                for (i in 0 until 8) {
                    append("processor\t: ").append(i).append("\n")
                    append("BogoMIPS\t: 26.00\n")
                    append("Features\t: ").append(features).append("\n")
                    append("CPU implementer\t: 0x41\nCPU architecture: 8\nCPU variant\t: 0x0\nCPU part\t: 0xd81\nCPU revision\t: 1\n\n")
                }
                append("Hardware\t: ").append(if (soc.isNotBlank()) soc else "MT6993").append("\n")
                append("Revision\t: 0000\nSerial\t\t: 0000000000000000\n")
            }
            val cpuB64 = android.util.Base64.encodeToString(cpuinfo.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
                "mkdir -p /data/adb/YH/YHGames/config; " +
                "printf '%s' '" + b64 + "' | base64 -d > " + cfgPath + "; chmod 644 " + cfgPath + "; " +
                "printf '%s' '" + cpuB64 + "' | base64 -d > /data/adb/YH/YHGames/cpuinfo.spoof; chmod 644 /data/adb/YH/YHGames/cpuinfo.spoof; true"))
            pr.inputStream.bufferedReader().readText()
            pr.waitFor()
            // 校验：文件非空且内容里包含这个包名（grep -c 那层引号在 su -c 里匹配不稳）
            val chk = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
                "[ -s " + cfgPath + " ] && grep -q " + pkg + " " + cfgPath + " && echo YES || echo NO"))
            val c = chk.inputStream.bufferedReader().readText().trim(); chk.waitFor()
            c == "YES"
        }.getOrDefault(false)
        // 逐字段展开（与签名同款：每行结尾 .OK/.NO）
        log("目标应用：" + label + "  " + pkg)
        val oaidNow = ""
        val fields = listOf(
            "型号 model" to o.optString("model"),
            "品牌 brand" to o.optString("brand"),
            "厂商 manufacturer" to o.optString("manufacturer"),
            "代号 device" to o.optString("device"),
            "产品 product" to o.optString("product"),
            "产品名 name" to o.optString("product"),
            "主板 board" to o.optString("board"),
            "SoC 型号 soc_model" to o.optString("soc_model"),
            "SoC 厂商 soc_manufacturer" to o.optString("soc_manufacturer"),
            "指纹 fingerprint" to o.optString("fingerprint"),
            "构建号 build_id" to o.optString("build_id"),
            "显示号 display_id" to o.optString("display_id"),
            "增量 incremental" to o.optString("incremental"),
            "系统版本 android_version" to o.optString("android_version"),
            "SDK sdk_int" to o.optString("sdk_int"),
            "安全补丁 security_patch" to o.optString("security_patch"),
            "市场名 marketname" to o.optString("marketname"),
        )
        for ((k, v) in fields) {
            log(if (v.isNotBlank()) "$k：" + v else "$k：未提供，跳过")
        }
        log("写入 /data/adb/YH/YHGames/config/spoof.json " + (if (ok) ".OK" else ".NO"))
        val ls = runCatching {
            val pr2 = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "ls -l " + cfgPath + " 2>/dev/null"))
            val l = pr2.inputStream.bufferedReader().readText().trim()
            pr2.waitFor()
            l
        }.getOrDefault("")
        log(if (ls.isNotEmpty()) "配置校验：" + ls + " .OK" else "配置校验：文件不存在 .NO")
        // 配置写成功 ≠ 伪装生效：模块没装/没加载（没重启）都不会生效，这里如实标出来
        val modIn = fakedeviceInstalled()
        log(if (modIn) "模块已安装 .OK（每次启动应用时读取配置）" else "模块未安装 .NO（配置不会生效）")
        if (modIn) {
            log("生效条件：重启手机一次后，启动该应用")
        } else {
            log("生效条件：先安装模块并重启手机")
        }
        log("结果：配置" + (if (ok) "已保存" else "保存失败") + "，是否生效以模块加载为准" + (if (ok) " .OK" else " .NO"))
        writeOpLog(ctx, "ZY改机型 → " + label + "(" + pkg + ") = " + name + (if (soc.isNotBlank()) " " + soc else "") +
            " | " + (if (ok) "配置已写入" else "写入失败"))
    }
}


// 安装 OhMyKeymint（内置 zip → ksud install，模块列表不显示）

internal fun repoOpenPicker(ctx: android.content.Context) {
    val pickSession = ++uiPickerSession
    val arr = try {
        org.json.JSONArray(ctx.assets.open("repo.json").bufferedReader().readText())
    } catch (t: Throwable) { org.json.JSONArray() }
    val baseNames = ArrayList<String>()
    val descs = ArrayList<String>()
    val repos = ArrayList<String>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        baseNames.add(o.optString("name"))
        descs.add(o.optString("desc"))
        repos.add(o.optString("repo"))
    }
    fun build(vers: List<String>): List<String> = repos.indices.map { i ->
        val v = vers.getOrNull(i)?.takeIf { it.isNotBlank() }
        baseNames[i] + (if (v != null) "  ·  " + v else "") + "  ·  " + descs[i]
    }
    repoRepos = repos
    uiPickerTitle = "模块仓库"
    uiPickerIcons = null
    uiPicker = build(List(repos.size) { "" })
    uiPickerAction = null
    // 异步查每个仓库的最新 release tag，补到列表里（先显示名字，查到版本再刷新）
    Thread {
        val vers = repos.map { r -> runCatching { repoLatestZip(r).tag }.getOrDefault("") }
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            // 用户已经离开这个列表就别刷了，更不能把它重新撑开
            if (uiPickerSession == pickSession && uiPicker != null && repoRepos == repos && uiPickerTitle == "模块仓库") {
                uiPicker = build(vers)
            }
        }
    }.apply { isDaemon = true }.start()
}

// 模块仓库：取最新 release 的 zip 地址（带失败原因，供终端显示 .OK/.NO）
internal data class RepoInfo(val ok: Boolean, val tag: String, val url: String, val asset: String, val err: String)

internal fun repoLatestZip(repo: String): RepoInfo {
    var conn: java.net.HttpURLConnection? = null
    return try {
        conn = java.net.URL("https://api.github.com/repos/" + repo + "/releases/latest")
            .openConnection() as java.net.HttpURLConnection
        conn.setRequestProperty("User-Agent", "xy-manager")
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.connectTimeout = 30000
        conn.readTimeout = 30000
        val code = conn.responseCode
        if (code != 200) {
            val body = runCatching { conn.errorStream?.bufferedReader()?.readText()?.take(120) }.getOrNull() ?: ""
            return RepoInfo(false, "", "", "", "HTTP " + code + (if (body.isNotBlank()) "（" + body + "）" else ""))
        }
        val o = org.json.JSONObject(conn.inputStream.bufferedReader().readText())
        val tag = o.optString("tag_name", "")
        val assets = o.optJSONArray("assets") ?: return RepoInfo(false, tag, "", "", "release " + tag + " 没有 assets")
        var zipBest = ""; var zipZygisk = ""; var zipRelease = ""; var apkBest = ""
        var urlBest = ""; var urlZygisk = ""; var urlRelease = ""; var urlApk = ""
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            val n = a.optString("name", "")
            val u = a.optString("browser_download_url", "")
            if (n.endsWith(".zip", true)) {
                when {
                    n.contains("zygisk", true) -> if (zipZygisk.isEmpty()) { zipZygisk = n; urlZygisk = u }
                    // release 优先于 debug：OhMyKeymint 这类同时提供 debug/release 的包，debug 有 10MB
                    n.contains("release", true) -> if (zipRelease.isEmpty()) { zipRelease = n; urlRelease = u }
                    else -> if (zipBest.isEmpty()) { zipBest = n; urlBest = u }
                }
            } else if (n.endsWith(".apk", true)) {
                if (apkBest.isEmpty()) { apkBest = n; urlApk = u }
            }
        }
        when {
            zipZygisk.isNotEmpty() -> RepoInfo(true, tag, urlZygisk, zipZygisk, "")
            zipRelease.isNotEmpty() -> RepoInfo(true, tag, urlRelease, zipRelease, "")
            zipBest.isNotEmpty() -> RepoInfo(true, tag, urlBest, zipBest, "")
            apkBest.isNotEmpty() -> RepoInfo(true, tag, urlApk, apkBest, "")
            else -> RepoInfo(false, tag, "", "", "release " + tag + " 里没有 zip/apk 资产")
        }
    } catch (t: Throwable) {
        RepoInfo(false, "", "", "", "请求异常: " + (t.message ?: t.javaClass.simpleName))
    } finally {
        runCatching { conn?.disconnect() }
    }
}

// 模块仓库：带进度的下载（返回失败原因）
internal data class RepoDl(val ok: Boolean, val bytes: Long, val err: String)

internal fun repoDownload(url: String, dest: java.io.File, onProgress: (Long, Long) -> Unit, onRetry: (Int, String) -> Unit = { _, _ -> }): RepoDl {
    var lastErr = ""
    for (attempt in 1..3) {
        onRetry(attempt, "下载开始（第 " + attempt + "/3 次）")
        var conn: java.net.HttpURLConnection? = null
        try {
            conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn.setRequestProperty("User-Agent", "xy-manager")
            conn.instanceFollowRedirects = true
            conn.connectTimeout = 30000
            conn.readTimeout = 120000
            val code = conn.responseCode
            if (code !in 200..299) {
                lastErr = "HTTP " + code
                onRetry(attempt, "第 " + attempt + "/3 次失败：" + lastErr + "，稍后重试")
                runCatching { conn.disconnect() }
                try { Thread.sleep(800) } catch (_: Throwable) {}
                continue
            }
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                dest.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L
                    var last = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        done += n
                        val now = System.currentTimeMillis()
                        if (now - last > 100L) { last = now; onProgress(done, total) }
                    }
                    onProgress(done, total)
                }
            }
            val len = dest.length()
            if (len <= 1024) {
                lastErr = "文件只有 " + len + " 字节，不是有效 zip"
                onRetry(attempt, "第 " + attempt + "/3 次失败：" + lastErr)
            } else {
                onRetry(attempt, "第 " + attempt + "/3 次成功，共 " + (len / 1024) + " KB")
                return RepoDl(true, len, "")
            }
        } catch (t: Throwable) {
            lastErr = "下载异常: " + (t.message ?: t.javaClass.simpleName)
            onRetry(attempt, "第 " + attempt + "/3 次失败：" + lastErr)
        } finally {
            runCatching { conn?.disconnect() }
        }
        try { Thread.sleep(800) } catch (_: Throwable) {}
    }
    return RepoDl(false, 0, lastErr + "（已重试 3 次）")
}

// 模块仓库：安装 apk（Xposed 模块走这里，pm install）
internal fun repoInstallApk(ctx: android.content.Context, apk: java.io.File, onLine: (String) -> Unit): Boolean {
    return try {
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "pm install -r " + shq(apk.absolutePath) + " 2>&1"))
        val out = pr.inputStream.bufferedReader().readText()
        pr.waitFor()
        out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { onLine(it) }
        out.contains("Success", true)
    } catch (t: Throwable) {
        onLine("[FAIL] apk 安装异常: " + (t.message ?: t.javaClass.simpleName))
        false
    }
}

// 模块仓库：从 zip 里读模块图标（module.prop 的 icon= 指向 zip 内文件）
internal fun repoReadModuleIcon(zip: java.io.File): androidx.compose.ui.graphics.ImageBitmap? {
    return try {
        java.util.zip.ZipFile(zip).use { zf ->
            val prop = zf.getEntry("module.prop") ?: return null
            val text = zf.getInputStream(prop).bufferedReader().readText()
            val iconPath = text.lines().firstOrNull { it.startsWith("icon=") }
                ?.substringAfter("=")?.trim()
            if (iconPath.isNullOrBlank()) return null
            val e = zf.getEntry(iconPath) ?: return null
            val bmp = android.graphics.BitmapFactory.decodeStream(zf.getInputStream(e)) ?: return null
            bmp.asImageBitmap()
        }
    } catch (t: Throwable) { null }
}

// 模块仓库：从 zip 里读 module.prop 的真实 name/version（列表名以它为准）
internal fun repoReadModuleProp(zip: java.io.File): Pair<String, String>? {
    return try {
        java.util.zip.ZipFile(zip).use { zf ->
            val e = zf.getEntry("module.prop") ?: return null
            val text = zf.getInputStream(e).bufferedReader().readText()
            var name = ""
            var ver = ""
            text.lines().forEach { l ->
                if (l.startsWith("name=")) name = l.substringAfter("=").trim()
                if (l.startsWith("version=")) ver = l.substringAfter("=").trim()
            }
            if (name.isBlank()) null else name to ver
        }
    } catch (t: Throwable) { null }
}

// 模块仓库：安装 zip（libthyk.so 优先，装完验证），回调每行输出
internal fun repoInstallZip(ctx: android.content.Context, zip: java.io.File, onLine: (String) -> Unit): Boolean {
    return try {
        val libKsud = ctx.applicationInfo.nativeLibraryDir + "/libthyk.so"
        val zp = shq(zip.absolutePath)
        val cmd = "ZID=\$(unzip -p " + zp + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\\r') ; " +
                "if [ -z \"\$ZID\" ]; then echo '[FAIL] 不是模块 zip（缺 module.prop）'; exit 0; fi ; " +
                "rm -rf \"/data/adb/modules/\$ZID\" \"/data/adb/modules_update/\$ZID\" ; " +
                "KSUD=" + shq(libKsud) + " ; [ -x \"\$KSUD\" ] || KSUD=/data/adb/ksud ; " +
                "echo \"[INFO] ksud=\$KSUD id=\$ZID\" ; " +
                "\"\$KSUD\" module install " + zp + " 2>&1 ; " +
                "echo '--- verify:' ; " +
                "if [ -f \"/data/adb/modules/\$ZID/module.prop\" ] || [ -f \"/data/adb/modules_update/\$ZID/module.prop\" ]; then echo \"[OK] \$ZID installed\" ; else echo \"[FAIL] \$ZID incomplete\" ; fi"
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
        val out = pr.inputStream.bufferedReader().readText()
        pr.waitFor()
        val code = pr.exitValue()
        out.lines().filter { it.isNotBlank() && !it.trim().startsWith("__XYRC=") }.forEach { onLine(it) }
        if (code != 0) onLine("[FAIL] 命令退出码 " + code)
        out.contains("[OK]")
    } catch (t: Throwable) {
        onLine("[FAIL] 安装异常: " + (t.message ?: t.javaClass.simpleName))
        false
    }
}

// 编辑界面查找：返回所有匹配区间 [start, end)
private fun findAllMatches(text: String, q: String): List<Pair<Int, Int>> {
    if (q.isEmpty() || text.isEmpty()) return emptyList()
    val out = ArrayList<Pair<Int, Int>>()
    var i = text.indexOf(q, 0, ignoreCase = true)
    while (i >= 0) {
        out.add(i to i + q.length)
        i = text.indexOf(q, i + 1, ignoreCase = true)
    }
    return out
}

// 游戏清理：先选应用再清理该应用缓存

// 应用列表加载（游戏清理 / 超级用户共用同一套）

// 安装 APK 并输出结构化报告（5 行，行尾 .OK/.NO）
internal fun installApkReport(ctx: android.content.Context, path: String, onLine: (String, Boolean) -> Unit, onDone: (Boolean) -> Unit) {
    Thread {
        fun dbg(m: String) {
            runCatching { java.io.File(ctx.cacheDir, "xy_install_log.txt").appendText(System.currentTimeMillis().toString() + " " + m + "\n") }
        }
        try {
        dbg("start path=" + path)
        onLine("解析安装包 …", true)
        val pm = ctx.packageManager
        // ① 图标 + 名称 + 版本
        var label = path.substringAfterLast('/')
        var ver = ""
        var pkgName = ""
        var icon: android.graphics.Bitmap? = null
        try {
            val info = pm.getPackageArchiveInfo(path, 0)
            pkgName = info?.packageName ?: ""
            val ai = info?.applicationInfo
            if (ai != null) {
                ai.sourceDir = path
                ai.publicSourceDir = path
                label = pm.getApplicationLabel(ai).toString()
                ver = info.versionName ?: ""
                val d = ai.loadIcon(pm)
                val w = d.intrinsicWidth.coerceAtLeast(1)
                val h = d.intrinsicHeight.coerceAtLeast(1)
                icon = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                android.graphics.Canvas(icon).also { c -> d.setBounds(0, 0, w, h); d.draw(c) }
            }
        } catch (t: Throwable) {}
        onLine("应用：" + label + "  v" + ver + "  " + pkgName, true)
        // ② 准备
        onLine("准备将此程序加载至桌面", true)
        // ③ root 检测
        val hasRoot = try {
            val p = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "id"))
            val o = p.inputStream.bufferedReader().readText()
            p.waitFor()
            o.contains("uid=0")
        } catch (t: Throwable) { false }
        onLine("SU", hasRoot)
        if (!hasRoot) {
            // 系统安装器
            try {
                ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    setDataAndType(
                        androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", java.io.File(path)),
                        "application/vnd.android.package-archive"
                    )
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                onLine("已调用系统安装器", true)
                onDone(true)
            } catch (t: Throwable) {
                onLine("调用系统安装器失败：" + (t.message ?: ""), false)
                onDone(false)
            }
            return@Thread
        }
        // ④ root 安装
        // 把「用什么方式安装」写清楚：复制到 tmp + pm install 参数
        onLine("安装方式：su -c（KernelSU root）", true)
        onLine("复制到：/data/local/tmp/xy_install.apk", true)
        onLine("命令：pm install -r -d -g --user 0（覆盖/降级/授权/主用户）", true)
        val pair: Pair<Boolean, String> = try {
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                "cp -f '" + path.replace("'", "'\\''") + "' /data/local/tmp/xy_install.apk && " +
                    "chmod 644 /data/local/tmp/xy_install.apk && " +
                    "pm install -r -d -g --user 0 /data/local/tmp/xy_install.apk 2>&1 ; " +
                    // 装完立刻删掉临时副本（/data/local/tmp 重启不会清，会一直占几十 MB）
                    "rm -f /data/local/tmp/xy_install.apk"))
            val t = pr.inputStream.bufferedReader().readText()
            pr.waitFor()
            Pair(t.contains("Success"), t.trim().takeLast(300))
        } catch (t: Throwable) {
            Pair(false, t.message ?: "执行失败")
        }
        val ok = pair.first
        val out = pair.second
        out.split("\n").filter { it.isNotBlank() }.forEach { onLine(it, ok) }
        // ⑤ 结果
        onLine(if (ok) "已加载至桌面" else "安装失败", ok)
        onLine("已完成", ok)
        onDone(ok)
        dbg("done ok=" + ok)
        } catch (t: Throwable) {
            dbg("EX " + t)
            onLine("安装异常: " + (t.message ?: ""), false)
            onDone(false)
        }
    }.start()
}

internal fun loadAppPicker(
    ctx: android.content.Context,
    title: String,
    onLoaded: (List<SuApp>, List<androidx.compose.ui.graphics.ImageBitmap?>) -> Unit
) {
    val pickSession = ++uiPickerSession
    uiPickerTitle = title
    uiPicker = emptyList()
    uiPickerLoading = true
    uiPickerIcons = null
    uiPickerSelected = null
    Thread {
        try {
            val pm = ctx.packageManager
            val suList = try {
                val repo = me.weishu.kernelsu.data.repository.SuperUserRepositoryImpl()
                val res = kotlinx.coroutines.runBlocking { repo.getAppList() }
                res.getOrNull()?.first ?: emptyList()
            } catch (t: Throwable) { emptyList() }
            val apps: List<SuApp> = if (suList.isNotEmpty()) {
                suList.filter { ai ->
                    val aiInfo = ai.packageInfo.applicationInfo
                    val isSystem = aiInfo != null && (aiInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    (!isSystem || ai.allowSu) && ai.packageName != "android"
                }
                    .sortedBy { it.label }
                    .map { SuApp(it.packageName, it.label, it.uid, it.allowSu, null) }
            } else {
                pm.getInstalledApplications(0)
                    .filter {
                        val isSystem = (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                        val hasCode = (it.flags and android.content.pm.ApplicationInfo.FLAG_HAS_CODE) != 0
                        !isSystem && hasCode && it.packageName != "android"
                    }
                    .sortedBy { it.loadLabel(pm).toString() }
                    .map { SuApp(it.packageName, it.loadLabel(pm).toString(), it.uid, false, null) }
            }
            val icons = apps.map { app ->
                try {
                    val d = pm.getApplicationIcon(app.pkg)
                    val bmp = android.graphics.Bitmap.createBitmap(
                        d.intrinsicWidth.coerceAtLeast(48),
                        d.intrinsicHeight.coerceAtLeast(48),
                        android.graphics.Bitmap.Config.ARGB_8888
                    )
                    val cv = android.graphics.Canvas(bmp)
                    d.setBounds(0, 0, cv.width, cv.height)
                    d.draw(cv)
                    bmp.asImageBitmap()
                } catch (t: Throwable) { null }
            }
            runCatching {
                java.io.File(ctx.cacheDir, "xy_su_log.txt").appendText("loaded " + title + " apps=" + apps.size + "\n")
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (uiPickerSession != pickSession || uiPicker == null || uiPickerTitle != title) return@post
                uiPicker = apps.map { it.label }
                uiPickerIcons = icons
                uiPickerLoading = false
                onLoaded(apps, icons)
            }
        } catch (t: Throwable) {
            runCatching {
                java.io.File(ctx.cacheDir, "xy_su_log.txt").appendText("ERR " + title + " " + t + "\n")
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post { uiPickerLoading = false }
        }
    }.start()
}


// 模块云更新（对齐 KSU 官方 checkUpdate）：
// GET module.prop 里的 updateJson → 解析 version/versionCode/zipUrl/changelog
// 只要远端 versionCode 更大且 zipUrl 非空，就认为有更新
internal suspend fun checkModuleUpdateOnce(m: ModItem): ModItem = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    // 与官方 checkUpdate 一致：待卸载 / 待更新 / 已禁用的模块不检查更新
    if (m.updateJson.isBlank() || m.disabled || m.remove || m.updatePending) return@withContext m
    return@withContext runCatching {
        val url = java.net.URL(m.updateJson)
        val conn = url.openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 6000
        conn.readTimeout = 6000
        conn.requestMethod = "GET"
        conn.setRequestProperty("User-Agent", "KernelSU-Manager")
        val body = try {
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().readText() else ""
        } finally {
            runCatching { conn.disconnect() }
        }
        if (body.isBlank()) return@runCatching m
        val o = org.json.JSONObject(body)
        val ver = o.optString("version", "").trim()
        val vc = o.optInt("versionCode", 0)
        val zip = o.optString("zipUrl", "").trim()
        val log = o.optString("changelog", "").trim()
        if (vc > m.versionCode && zip.isNotEmpty()) {
            m.copy(updateVer = ver, updateZip = zip, updateChangelog = log)
        } else m
    }.getOrDefault(m)
}

// 超级用户列表（和 gameCleanCache 完全同款：顶层函数，点击即加载）
internal fun loadSuperUserPicker(ctx: android.content.Context) {
    val pickSession = ++uiPickerSession
    uiPickerTitle = "超级用户"
    uiPicker = emptyList()
    uiPickerLoading = true
    uiPickerIcons = null
    uiPickerSelected = null
    uiPickerMarks = emptyMap()
    Thread {
        try {
            val pm = ctx.packageManager
            val suList = try {
                val repo = me.weishu.kernelsu.data.repository.SuperUserRepositoryImpl()
                val res = kotlinx.coroutines.runBlocking { repo.getAppList() }
                res.getOrNull()?.first ?: emptyList()
            } catch (t: Throwable) { emptyList() }
            val apps: List<SuApp> = if (suList.isNotEmpty()) {
                suList.filter { ai ->
                    val aiInfo = ai.packageInfo.applicationInfo
                    val isSystem = aiInfo != null && (aiInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    !isSystem && ai.packageName != "android"
                }
                    .map { SuApp(it.packageName, it.label, it.uid, it.allowSu, null) }
                    // 已授权的置顶，其余按名称
                    .sortedWith(compareByDescending<SuApp> { it.allowed }.thenBy { it.label })
            } else {
                pm.getInstalledApplications(0)
                    .filter {
                        val isSystem = (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                        val hasCode = (it.flags and android.content.pm.ApplicationInfo.FLAG_HAS_CODE) != 0
                        !isSystem && hasCode && it.packageName != "android"
                    }
                    .sortedBy { it.loadLabel(pm).toString() }
                    .map { SuApp(it.packageName, it.loadLabel(pm).toString(), it.uid, false, null) }
            }
            val labels = apps.map { it.label }
            val icons = apps.map { app ->
                try {
                    val d = pm.getApplicationIcon(app.pkg)
                    val bmp = android.graphics.Bitmap.createBitmap(
                        d.intrinsicWidth.coerceAtLeast(48),
                        d.intrinsicHeight.coerceAtLeast(48),
                        android.graphics.Bitmap.Config.ARGB_8888
                    )
                    val cv = android.graphics.Canvas(bmp)
                    d.setBounds(0, 0, cv.width, cv.height)
                    d.draw(cv)
                    bmp.asImageBitmap()
                } catch (t: Throwable) { null }
            }
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (uiPickerSession != pickSession || uiPicker == null || uiPickerTitle != "超级用户") return@post
                uiPicker = labels
                uiPickerIcons = icons
                uiPickerMarks = apps.filter { it.allowed }.associate { it.label to "已签名" }
                uiPickerLoading = false
                uiPickerAction = { sel ->
                    val app = apps.firstOrNull { it.label == sel }
                    // 和「提取」一样：弹应用菜单（提取/打开普通目录/打开根目录 + 签名）
                    suMenuHandler?.invoke(app?.pkg ?: "", sel, app?.allowed == true)
                }
            }
        } catch (t: Throwable) {
            runCatching { java.io.File(ctx.cacheDir, "xy_su_log.txt").appendText("ERR " + t + "\n") }
            android.os.Handler(android.os.Looper.getMainLooper()).post { uiPickerLoading = false }
        }
    }.start()
}

internal fun gameCleanCache(ctx: android.content.Context, silent: Boolean = false) {
    // 立即打开抽屉（先空列表，加载完再填）；silent=true 时只装 action，不碰列表
    val pickSession = if (!silent) ++uiPickerSession else uiPickerSession
    if (!silent) {
        uiPickerTitle = "选择要重置的应用"
        uiPicker = emptyList()
        uiPickerLoading = true
    }
    uiPickerIcons = null
    uiPickerSelected = null
    uiPickerMarks = emptyMap()   // 游戏清理不显示「已签名」
    // 后台线程加载应用列表，避免卡 UI
    Thread {
    try {
        val pm = ctx.packageManager
        // 用超级用户列表（KSU 授权列表，和提取功能一致）
        val suList = try {
            val repo = me.weishu.kernelsu.data.repository.SuperUserRepositoryImpl()
            val res = kotlinx.coroutines.runBlocking { repo.getAppList() }
            res.getOrNull()?.first ?: emptyList()
        } catch (t: Throwable) { emptyList() }
        val apps: List<SuApp> = if (suList.isNotEmpty()) {
            suList.filter { ai ->
                // 过滤系统应用（只留用户应用）
                val aiInfo = ai.packageInfo.applicationInfo
                val isSystem = aiInfo != null && (aiInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                !isSystem && ai.packageName != "android"
            }
                .sortedBy { it.label }
                .map { SuApp(it.packageName, it.label, -1, it.allowSu, null) }
        } else {
            // 兜底：全部非系统应用
            pm.getInstalledApplications(0)
                .filter {
                    val isSystem = (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    val hasCode = (it.flags and android.content.pm.ApplicationInfo.FLAG_HAS_CODE) != 0
                    !isSystem && hasCode && it.packageName != "android"
                }
                .sortedBy { it.loadLabel(pm).toString() }
                .map { SuApp(it.packageName, it.loadLabel(pm).toString(), it.uid, false, null) }
        }
        val labels = apps.map { it.label }
        val icons = apps.map { app ->
            try {
                val d = pm.getApplicationIcon(app.pkg)
                val bmp = android.graphics.Bitmap.createBitmap(
                    d.intrinsicWidth.coerceAtLeast(48),
                    d.intrinsicHeight.coerceAtLeast(48),
                    android.graphics.Bitmap.Config.ARGB_8888
                )
                val cv = android.graphics.Canvas(bmp)
                d.setBounds(0, 0, cv.width, cv.height)
                d.draw(cv)
                bmp.asImageBitmap()
            } catch (t: Throwable) { null }
        }
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            if (!silent && uiPickerSession == pickSession && uiPicker != null &&
                uiPickerTitle == "选择要重置的应用") {
                uiPicker = labels
                uiPickerIcons = icons
                uiPickerLoading = false
            }
        }
        uiPickerAction = { label ->
            performGameReset(ctx, label, apps)
        }

    } catch (t: Throwable) {
        android.widget.Toast.makeText(ctx, "失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
        if (!silent) android.os.Handler(android.os.Looper.getMainLooper()).post { uiPickerLoading = false }
    }
    }.start()
}

internal fun queryDisplayName(ctx: android.content.Context, uri: android.net.Uri): String? {
    try {
        ctx.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return c.getString(idx)
            }
        }
    } catch (t: Throwable) {}
    return null
}


// 执行「改机/清理」的核心逻辑（不依赖列表：重置直接调它）
// 重置（游戏清理）：只动这个应用自己，不碰真机全局。
// 1) 停应用 → 清应用自己的 obb/data/私有目录（全部删除，不再保留 >3GB）
// 2) 清这个游戏留下的临时标记
// 3) 无模块：用 root 直接重置安卓 ID/SSAID；不动 OAID
internal fun performGameReset(ctx: android.content.Context, label: String, apps: List<SuApp>, sink: ((String) -> Unit)? = null, progress: ((Float) -> Unit)? = null): Boolean {
    var anyFail = false
    try {
        val pkg = apps.firstOrNull { it.label == label }?.pkg
            ?: runCatching {
                val pm0 = ctx.packageManager
                pm0.getInstalledApplications(0)
                    .firstOrNull { it.loadLabel(pm0).toString() == label }?.packageName
            }.getOrNull() ?: label
        sink?.invoke("目标应用：" + label + "  " + pkg)
        sink?.invoke("清理范围：该应用的内部 data/user* / user_de* / 外置卡 Android/data、obb、media / android sandbox，以及 Download 整个目录")
        // 先停应用，避免边写边删把数据写坏
        val stopOk = runCatching {
            Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "am force-stop " + pkg)).waitFor() == 0
        }.getOrDefault(false)
        if (!stopOk) anyFail = true
        sink?.invoke("停止应用 " + (if (stopOk) ".OK" else ".NO"))
        val dirs = listOf(
            "/storage/emulated/0/Android/obb/" + pkg,
            "/storage/emulated/0/Android/data/" + pkg,
            "/storage/emulated/0/Android/media/" + pkg,
            "/storage/emulated/0/Android/sandbox/" + pkg,
            // 所有用户/工作资料
            "/data/user/*/" + pkg,
            "/data/user_de/*/" + pkg,
            // 外置 SD 卡/其他存储卷
            "/storage/*/Android/data/" + pkg,
            "/storage/*/Android/obb/" + pkg,
            "/storage/*/Android/media/" + pkg,
            "/storage/emulated/0/Download"
        )
        val cmd = "for D in " + dirs.joinToString(" ") { if (it.contains("*")) it else "'" + it + "'" } + "; do " +
            "if [ -d \"\$D\" ]; then " +
            "for IT in \"\$D\"/* \"\$D\"/.[!.]*; do " +
            "[ -e \"\$IT\" ] || [ -L \"\$IT\" ] || continue; " +
            "rm -rf \"\$IT\" 2>/dev/null; " +
            "if [ -e \"\$IT\" ] || [ -L \"\$IT\" ]; then echo \"删除 \$IT .NO\"; else echo \"删除 \$IT .OK\"; fi; " +
            "done; " +
            "if [ -z \"\$(ls -A \"\$D\" 2>/dev/null)\" ]; then echo \"清空 \$D .OK\"; else echo \"清空 \$D .NO\"; fi; " +
            "else echo \"跳过 \$D（不存在）\"; fi; done; " +
            // 只清这个游戏留下的临时标记（不碰 magisk/ksud 这类工具文件）
            "for F in /data/local/tmp/ace_*.mark /data/local/tmp/*.ban; do " +
            "[ -e \"\$F\" ] || continue; " +
            "rm -f \"\$F\" 2>/dev/null; " +
            "if [ -e \"\$F\" ]; then echo \"删除 \$F .NO\"; else echo \"删除 \$F .OK\"; fi; " +
            "done; " +
            "true"
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
        pr.inputStream.bufferedReader().forEachLine {
            if (it.trimEnd().endsWith(".NO")) anyFail = true
            sink?.invoke(it)
        }
        pr.waitFor()
        // 无模块：用 root 直接重置目标应用 SSAID 和当前安卓 ID
        val idsOk = runCatching {
            val out = resetAndroidAndSsaid(
                ctx, pkg,
                onLog = { line -> sink?.invoke(line) },
                onProgress = { p -> progress?.invoke(0.35f + 0.65f * p.coerceIn(0f, 1f)) }
            )
            out.contains("结果: .OK")
        }.getOrDefault(false)
        if (!idsOk) anyFail = true
        progress?.invoke(1f)
        // 改完 force-stop 一次，下次启动读新值
        val stopOk2 = runCatching {
            Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "am force-stop " + pkg)).waitFor() == 0
        }.getOrDefault(false)
        sink?.invoke("重启该应用（让广告 ID 生效）" + (if (stopOk2) " .OK" else " .NO"))
        sink?.invoke("作用范围：清理该应用数据；同时用 root 重置安卓 ID 和 SSAID（不使用模块，不改 OAID）")
        val resetOk = !anyFail && stopOk2
        sink?.invoke("清理" + (if (resetOk) "完成 .OK" else "失败 .NO") + "（Android ID 需重启手机后生效）")
        return resetOk
    } catch (t: Throwable) {
        sink?.invoke("清理失败: " + (t.message ?: "") + " .NO")
        return false
    }
}

/** 读取指定包在 user 0 的 SSAID；Android 8+ 保存在 settings_ssaid.xml。 */
internal fun readSsaidForPackage(ctx: android.content.Context, pkg: String): String {
    if (pkg.isBlank()) return ""
    val out = suNow(
        "for f in /data/system/users/0/settings_ssaid.xml /data/system/users/0/ssaid.xml /data/system/ssaid.xml; " +
            "do [ -f \"\$f\" ] || continue; " +
            "if head -c 1 \"\$f\" 2>/dev/null | grep -q '<'; then cat \"\$f\"; else " +
            "(abx2xml \"\$f\" - 2>/dev/null || /system/bin/abx2xml \"\$f\" - 2>/dev/null || " +
            "/vendor/bin/abx2xml \"\$f\" - 2>/dev/null || toybox abx2xml \"\$f\" - 2>/dev/null || " +
            "/data/adb/ksu/bin/abx2xml \"\$f\" - 2>/dev/null || true); fi; done",
        12000L
    )
    if (out.isBlank()) return ""
    val tags = Regex("<setting\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).findAll(out).map { it.value }.toList()
    fun attr(tag: String, name: String): String? =
        Regex("\\b" + name + "=\"([^\"]*)\"").find(tag)?.groupValues?.getOrNull(1)

    // 已生成过的 SSAID：先按包名，再按 UID（共享 UID 的包可能挂在别的包名下）
    tags.firstOrNull { attr(it, "package") == pkg }?.let {
        val v = attr(it, "value").orEmpty()
        if (v.isNotEmpty()) return v
    }
    val uid = runCatching { ctx.packageManager.getApplicationInfo(pkg, 0).uid.toString() }.getOrNull()
    if (uid != null) {
        tags.firstOrNull { attr(it, "name") == uid }?.let {
            val v = attr(it, "value").orEmpty()
            if (v.isNotEmpty()) return v
        }
    }

    // 该应用还没读取过 Android ID，系统尚未生成 SSAID。
    // 按 AOSP SettingsProvider 的算法算出来；不写系统文件，首次读取时系统会得到同一值。
    val userKey = tags.firstOrNull { attr(it, "name") == "userkey" }?.let { attr(it, "value") } ?: return ""
    val keyBytes = hexToBytesOrNull(userKey) ?: return ""
    if (keyBytes.size != 16 && keyBytes.size != 32) return ""
    val sigs: List<ByteArray> = runCatching {
        val pm = ctx.packageManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(pkg, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            val si = info.signingInfo
            (si?.apkContentsSigners ?: si?.signingCertificateHistory)
                ?.map { it.toByteArray() } ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, android.content.pm.PackageManager.GET_SIGNATURES)
                .signatures?.map { it.toByteArray() } ?: emptyList()
        }
    }.getOrDefault(emptyList())
    if (sigs.isEmpty()) return ""
    return runCatching {
        val mac = javax.crypto.Mac.getInstance("HmacSHA256")
        mac.init(javax.crypto.spec.SecretKeySpec(keyBytes, "HmacSHA256"))
        for (sig in sigs) {
            mac.update(java.nio.ByteBuffer.allocate(4).putInt(sig.size).array())
            mac.update(sig)
        }
        mac.doFinal().joinToString("") { "%02x".format(it.toInt() and 0xff) }.take(16)
    }.getOrDefault("")
}

private fun randomSsaidHex(): String {
    val b = ByteArray(8)
    java.security.SecureRandom().nextBytes(b)
    return b.joinToString("") { "%02x".format(it.toInt() and 0xff) }
}

/**
 * 无模块直接重置：删除旧的 SSAID 行后写入新值。
 * 同时重置当前 root 环境的 Android ID 行和目标应用的 SSAID 行。
 * 说明：只写 settings_ssaid.xml，不动 OAID 和广告 ID。
 * 返回逐行日志；需要 root，重启/强停应用后生效。
 */
internal fun resetAndroidAndSsaid(
    ctx: android.content.Context,
    pkg: String,
    onLog: (String) -> Unit = {},
    onProgress: (Float) -> Unit = {}
): String {
    if (pkg.isBlank()) return "失败：包名为空\n结果: .NO\n"
    val sb = StringBuilder()
    fun log(s: String) { sb.append(s).append('\n'); onLog(s) }
    onProgress(0f)
    log("方式: root 直接修改 settings_ssaid.xml，不使用模块")
    val f = "/data/system/users/0/settings_ssaid.xml"
    val xmlPath = "/data/local/tmp/ssaid_edit.xml"
    val backup = "/data/local/tmp/settings_ssaid.xml.bak_" + System.currentTimeMillis()
    val q = { x: String -> shq(x) }

    val oldRoot = runCatching { suNow("settings get secure android_id", 8000L).trim() }.getOrDefault("")
    if (oldRoot.isBlank() || oldRoot == "null") {
        log("失败：读不到当前安卓 ID")
        log("结果: .NO")
        return sb.toString()
    }
    val oldTarget = runCatching { readSsaidForPackage(ctx, pkg) }.getOrDefault("")
    onProgress(0.08f)

    val prep = runCatching {
        suNow(
            "cp -a " + q(f) + " " + q(backup) + " && " +
                "{ abx2xml " + q(f) + " " + q(xmlPath) + " 2>/dev/null || cp -a " + q(f) + " " + q(xmlPath) + "; } && " +
                "echo __SSAID_PREP_OK__",
            20000L
        )
    }.getOrDefault("")
    if (!prep.contains("__SSAID_PREP_OK__")) {
        log("失败：无法备份/转换 settings_ssaid.xml")
        log("结果: .NO")
        return sb.toString()
    }
    onProgress(0.22f)
    val xml = runCatching { suNow("cat " + q(xmlPath), 20000L) }.getOrDefault("")
    if (xml.isBlank()) {
        log("失败：转换后的 XML 为空")
        log("结果: .NO")
        return sb.toString()
    }

    val tags = Regex("<setting\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).findAll(xml).map { it.value }.toList()
    fun attr(tag: String, name: String): String =
        Regex("\\b" + name + "=\"([^\"]*)\"").find(tag)?.groupValues?.getOrNull(1).orEmpty()
    fun setAttr(tag: String, name: String, value: String): String {
        val r = Regex("\\b" + name + "=\"[^\"]*\"")
        return if (r.containsMatchIn(tag)) r.replace(tag, name + "=\"" + value + "\"")
        else tag.replace(" />", " " + name + "=\"" + value + "\" />")
    }

    val rootTag = tags.firstOrNull {
        attr(it, "value").equals(oldRoot, true) || attr(it, "defaultValue").equals(oldRoot, true)
    }
    val targetTag = tags.firstOrNull { attr(it, "package") == pkg }
    onProgress(0.34f)
    if (rootTag == null) {
        log("失败：settings_ssaid.xml 中找不到当前安卓 ID 对应的行")
        log("结果: .NO")
        return sb.toString()
    }
    val uid = runCatching {
        ctx.packageManager.getApplicationInfo(pkg, 0).uid.toString()
    }.getOrNull()
    if (targetTag == null && uid.isNullOrEmpty()) {
        log("失败：找不到目标应用，无法重建 SSAID 行")
        log("结果: .NO")
        return sb.toString()
    }

    val sameRow = targetTag != null && targetTag == rootTag
    var newTarget = randomSsaidHex()
    var newRoot = randomSsaidHex()
    if (newTarget.equals(oldTarget, true)) newTarget = randomSsaidHex()
    if (sameRow) {
        newRoot = newTarget
    } else if (newRoot.equals(oldRoot, true) || newRoot == newTarget) {
        newRoot = randomSsaidHex()
    }

    onProgress(0.48f)
    val maxId = tags.mapNotNull {
        Regex("\\bid=\"([0-9]+)\"").find(it)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }.maxOrNull() ?: 0

    val remove = LinkedHashSet<String>()
    targetTag?.let { remove.add(it) }
    remove.add(rootTag)
    var outXml = xml
    remove.forEach { outXml = outXml.replace(it, "") }

    val newTags = ArrayList<String>()
    if (targetTag != null) {
        var t = targetTag
        t = setAttr(t, "value", newTarget)
        t = setAttr(t, "defaultValue", newTarget)
        newTags.add(t)
        // SSAID 的 .OK 等写回后校验再输出
    } else {
        newTags.add(
            "<setting id=\"" + (maxId + 1) + "\" name=\"" + (uid ?: "") + "\" " +
                "value=\"" + newTarget + "\" package=\"" + pkg + "\" " +
                "defaultValue=\"" + newTarget + "\" defaultSysSet=\"false\" tag=\"null\" />"
        )
        // SSAID 的 .OK 等写回后校验再输出
    }

    if (!sameRow) {
        var r = rootTag
        r = setAttr(r, "value", newRoot)
        r = setAttr(r, "defaultValue", newRoot)
        newTags.add(r)
    }
    // 安卓 ID 的 .OK 等写回后校验再输出

    val end = outXml.lastIndexOf("</settings>")
    if (end < 0) {
        log("失败：XML 结构不完整")
        log("结果: .NO")
        return sb.toString()
    }
    outXml = outXml.substring(0, end) + "\n" + newTags.joinToString("\n") + "\n" + outXml.substring(end)
    onProgress(0.60f)
    val local = java.io.File(ctx.cacheDir, "ssaid_edit.xml")
    runCatching { local.writeText(outXml) }.onFailure {
        log("失败：写入临时 XML 失败")
        log("结果: .NO")
        return sb.toString()
    }

    onProgress(0.72f)
    val save = runCatching {
        suNow(
            "cp " + q(local.absolutePath) + " " + q(xmlPath) + " && " +
                "xml2abx " + q(xmlPath) + " " + q(f) + " && " +
                "chown system:system " + q(f) + " && chmod 600 " + q(f) + " && " +
                "restorecon " + q(f) + " 2>/dev/null; sync; echo __SSAID_SAVE_OK__",
            30000L
        )
    }.getOrDefault("")
    if (!save.contains("__SSAID_SAVE_OK__")) {
        runCatching {
            suNow("cp -a " + q(backup) + " " + q(f) + " && chown system:system " + q(f) + " && " +
                "chmod 600 " + q(f) + " && restorecon " + q(f) + " 2>/dev/null; sync", 20000L)
        }
        log("失败：写回系统文件失败，已恢复备份")
        log("备份: " + backup)
        log("结果: .NO")
        return sb.toString()
    }

    onProgress(0.88f)
    runCatching { suNow("am force-stop " + q(pkg), 5000L) }
    val verifyXml = runCatching { suNow("abx2xml " + q(f) + " - 2>/dev/null", 15000L) }.getOrDefault("")
    val targetVerified = verifyXml.contains("value=\"" + newTarget + "\"", ignoreCase = true)
    val rootVerified = verifyXml.contains("value=\"" + newRoot + "\"", ignoreCase = true)
    val newTargetRead = runCatching { readSsaidForPackage(ctx, pkg) }.getOrDefault("")
    val newRootRead = runCatching { suNow("settings get secure android_id", 8000L).trim() }.getOrDefault("")
    log("SSAID: " + oldTarget.ifBlank { "(空)" } + " -> " + newTarget + (if (targetVerified) " .OK" else " .NO"))
    log("安卓 ID: " + oldRoot + " -> " + newRoot + (if (rootVerified) " .OK" else " .NO"))
    log("写入后的 SSAID: " + newTargetRead.ifBlank { newTarget })
    log("写入后的安卓 ID: " + newRootRead.ifBlank { newRoot })
    log("备份: " + backup)
    log("系统文件: " + f)
    onProgress(1f)
    if (targetVerified && rootVerified) {
        log("结果: .OK（重启系统后完全生效）")
    } else {
        log("结果: .NO（写入后校验未通过）")
    }
    return sb.toString()
}

private fun hexToBytesOrNull(hex: String): ByteArray? {
    if (hex.isEmpty() || hex.length % 2 != 0) return null
    return try {
        ByteArray(hex.length / 2) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
    } catch (t: Throwable) {
        null
    }
}

internal fun queryRealPath(ctx: android.content.Context, uri: android.net.Uri): String? {
    try {
        if (uri.scheme == "file") return uri.path
        val proj = arrayOf(android.provider.MediaStore.Files.FileColumns.DATA)
        ctx.contentResolver.query(uri, proj, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(android.provider.MediaStore.Files.FileColumns.DATA)
                if (idx >= 0) {
                    val p = c.getString(idx)
                    if (!p.isNullOrBlank()) return p
                }
            }
        }
    } catch (t: Throwable) {}
    try {
        val id = android.provider.DocumentsContract.getDocumentId(uri)
        if (id.startsWith("raw:")) return id.removePrefix("raw:")
        if (id.contains(":")) {
            val p = id.substringAfter(":")
            if (p.startsWith("/")) return p
            return p
        }
    } catch (t: Throwable) {}
    return null
}

// 操作日志
internal fun writeOpLog(ctx: android.content.Context, msg: String) {
    try {
        val f = java.io.File("/data/user/0/com.tencent.THY/files/操作日志.txt")
        f.parentFile?.mkdirs()
        val ts = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        f.appendText("[" + ts + "] " + msg + "\n")
    } catch (t: Throwable) {}
}

// 原神帧率切换（改 playerprefs.xml）
internal fun genshinFps(ctx: android.content.Context) {
    val prefs = "/data/data/com.miHoYo.Yuanshen/shared_prefs/com.miHoYo.Yuanshen.v2.playerprefs.xml"
    uiPickerTitle = "选择原神帧率"
    uiPicker = listOf("24 帧", "30 帧", "45 帧", "60 帧")
    uiPickerAction = { label ->
        val code = when (label) {
            "24 帧" -> "0"
            "30 帧" -> "1"
            "45 帧" -> "3"
            else -> "2"
        }
        try {
            // 强制停止游戏
            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                "am force-stop com.miHoYo.Yuanshen 2>/dev/null"))
            // 改 prefs
            val cmd = "F='" + prefs + "'; " +
                    "[ -f \"\$F\" ] || { echo '找不到原神配置'; exit 1; }; " +
                    "chmod 644 \"\$F\" 2>/dev/null; " +
                    "sed -i -E 's#(22index%5C%22%3A)[0-9]+#\\1" + code + "#g' \"\$F\"; " +
                    "echo \"已设置 " + label + "\""
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd))
            val out = pr.inputStream.bufferedReader().readText()
            pr.waitFor()
            writeOpLog(ctx, "原神帧率 → " + label + " (code=" + code + ")")
            android.widget.Toast.makeText(ctx, out.take(80), android.widget.Toast.LENGTH_LONG).show()
        } catch (t: Throwable) {
            android.widget.Toast.makeText(ctx, "失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

// iOS 风格选择框的全局状态（Compose 可观察）
var uiPickerTitle by androidx.compose.runtime.mutableStateOf<String?>(null)
var uiPicker by androidx.compose.runtime.mutableStateOf<List<String>?>(null)
var uiPickerIcons by androidx.compose.runtime.mutableStateOf<List<androidx.compose.ui.graphics.ImageBitmap?>?>(null)
var uiPickerAction by androidx.compose.runtime.mutableStateOf<((String) -> Unit)?>(null)
// 抽屉项右侧标记（如"已签名"）
var uiPickerMarks by androidx.compose.runtime.mutableStateOf<Map<String, String>>(emptyMap())
// 选择列表是否还在加载（加载中抽屉标题位置显示双螺旋，加载完淡出）
var uiPickerLoading by androidx.compose.runtime.mutableStateOf(false)
// 每次打开/关闭选择抽屉递增，异步加载完成时只有同一代会写回，避免关闭后又被重新打开
@Volatile var uiPickerSession: Int = 0
// SUSFS 隐藏目录添加弹窗
var susfsAddOpen by androidx.compose.runtime.mutableStateOf(false)
var susfsAddText by androidx.compose.runtime.mutableStateOf("")
var susfsAskActivate by androidx.compose.runtime.mutableStateOf(false)

// 加密压缩包：密码输入弹窗（iOS 重命名同款）
var pickCancelClosesDrawer by androidx.compose.runtime.mutableStateOf(false)
// 单按钮模式（如「提取完成」只有一个「好」）
var pickConfirmSingle by androidx.compose.runtime.mutableStateOf(false)

// 执行会话（照 MT 的 TerminalSession：PTY fd 全局持有，输入永远写这里，不依赖 Compose 状态）
object ExecSession {
    @Volatile var ptyFd = -1
    @Volatile var alive = false
}
// 请求收起终端抽屉（走 ModalBottomSheet 下滑动画）
var termHideTick by androidx.compose.runtime.mutableIntStateOf(0)
// 单独触发灵动岛摇摆（不影响 expanded，用于全屏终端收起等场景）
var swayTick by androidx.compose.runtime.mutableIntStateOf(0)
// 编辑界面进入动画的原点（窗口像素）：由灵动岛里的「编辑」按钮点击时写入
object EditAnimOrigin {
    var xPx = -1f
    var yPx = -1f
}
// 仿 Dopamine 首页的进入/退出动画原点（窗口像素）：灵动岛右侧首页按钮的位置
object HomeAnimOrigin {
    var xPx = -1f
    var yPx = -1f
}
// 左右两栏共享的入场动画 tick：任何一栏切换目录都让两边同时重播，观感完全一致
var fileAnimTick by androidx.compose.runtime.mutableIntStateOf(0)
var lastHandledHideTickGlobal by androidx.compose.runtime.mutableIntStateOf(0)
// 目录切换标记：行进入动画只在新目录第一屏播放
var dirEnterTick by androidx.compose.runtime.mutableIntStateOf(0)
var zipPwdVisible by androidx.compose.runtime.mutableStateOf(false)
var zipPwdText by androidx.compose.runtime.mutableStateOf("")
var zipPwdName by androidx.compose.runtime.mutableStateOf("")
var zipPwdOnOk by androidx.compose.runtime.mutableStateOf<(() -> Unit)?>(null)

// 虚拟压缩包浏览（MT 式）：只登记条目，点文件才解压该文件

private data class StagedArchiveSources(val sources: List<String>, val tempDir: java.io.File?)

/** 源文件在 /data、Android/data 等 App 无权读取的目录时，先由 root 复制到缓存再打包。 */
private fun stageArchiveSources(sources: List<String>, cacheDir: java.io.File?): StagedArchiveSources? {
    fun q(s: String) = "'" + s.replace("'", "'\\''") + "'"
    var tempRoot: java.io.File? = null
    val local = ArrayList<String>()
    for ((idx, src) in sources.withIndex()) {
        if (src.startsWith(ZipView.SCHEME)) return null
        val f = java.io.File(src)
        if (f.exists() && f.canRead()) {
            local.add(src)
            continue
        }
        if (cacheDir == null) return null
        val root = tempRoot ?: java.io.File(cacheDir, ".xy_addsrc_" + System.nanoTime()).also {
            it.mkdirs()
            tempRoot = it
        }
        val sub = java.io.File(root, idx.toString()).also { it.mkdirs() }
        val name = src.trimEnd('/').substringAfterLast('/')
        if (name.isEmpty()) {
            runCatching { root.deleteRecursively() }
            return null
        }
        val out = runCatching {
            suNow("cp -a " + q(src) + " " + q(sub.absolutePath + "/") + " && chmod -R 777 " +
                q(sub.absolutePath) + " && echo __XY_STAGE_OK__", 120000L)
        }.getOrDefault("")
        val lf = java.io.File(sub, name)
        if (!out.contains("__XY_STAGE_OK__") || !lf.exists()) {
            runCatching { root.deleteRecursively() }
            return null
        }
        local.add(lf.absolutePath)
    }
    return StagedArchiveSources(local, tempRoot)
}

/** 向已有 ZIP 内添加文件/文件夹；返回结果文本。仅处理 App 可直接读写的真实路径。 */
internal fun addSourcesToZip(zipPath: String, innerDir: String, sources: List<String>, cacheDir: java.io.File? = null): String {
    fun q(s: String) = "'" + s.replace("'", "'\\''") + "'"
    val target = java.io.File(zipPath)
    val direct = target.isFile && target.canRead() && target.parentFile?.canWrite() == true
    val remote = !direct
    val cache = cacheDir
    if (remote && cache == null) return "添加失败：压缩包不存在"
    val work = if (remote) java.io.File(cache!!, ".xy_add_zip_" + System.nanoTime() + ".zip") else target
    if (remote) {
        val cp = runCatching {
            suNow("cp " + q(zipPath) + " " + q(work.absolutePath) +
                " && chmod 666 " + q(work.absolutePath) + " && echo __XY_CP__", 60000L)
        }.getOrDefault("")
        if (!cp.contains("__XY_CP__")) {
            runCatching { work.delete() }
            return "添加失败：压缩包不存在或无法读取（无权限）"
        }
    } else if (!target.isFile) {
        return "添加失败：压缩包不存在"
    }
    val cleanInner = innerDir.trim('/').let { if (it.isEmpty()) "" else "$it/" }
    val newEntries = LinkedHashMap<String, java.io.File>()
    for (src in sources) {
        if (src.startsWith(ZipView.SCHEME)) return "添加失败：压缩包内的文件请先解压再添加"
        val f = java.io.File(src)
        if (!f.exists()) return "添加失败：找不到 $src"
        if (f.isDirectory) {
            f.walkTopDown().forEach { file ->
                if (file == f) return@forEach
                val rel = file.relativeTo(f).path.replace('\\', '/')
                if (rel.isNotBlank()) newEntries[cleanInner + rel] = file
            }
        } else {
            newEntries[cleanInner + f.name] = f
        }
    }
    if (newEntries.isEmpty()) {
        if (remote) runCatching { work.delete() }
        return "添加失败：没有可添加的文件"
    }
    val tmp = java.io.File(work.parentFile, "." + work.name + ".tmp")
    try {
        java.util.zip.ZipOutputStream(java.io.FileOutputStream(tmp)).use { out ->
            java.util.zip.ZipFile(work).use { zf ->
                val en = zf.entries()
                while (en.hasMoreElements()) {
                    val e = en.nextElement()
                    if (newEntries.containsKey(e.name)) continue
                    val ne = java.util.zip.ZipEntry(e.name)
                    ne.time = e.time
                    out.putNextEntry(ne)
                    if (!e.isDirectory) zf.getInputStream(e).use { input ->
                        input.copyTo(out, 64 * 1024)
                    }
                    out.closeEntry()
                }
            }
            for ((name, file) in newEntries) {
                val e = java.util.zip.ZipEntry(if (file.isDirectory) "$name/" else name)
                e.time = file.lastModified()
                out.putNextEntry(e)
                if (!file.isDirectory) file.inputStream().use { input ->
                    input.copyTo(out, 64 * 1024)
                }
                out.closeEntry()
            }
        }
        if (remote) {
            val wr = runCatching {
                suNow("cat " + q(tmp.absolutePath) + " > " + q(zipPath) + " && echo __XY_SAVE__", 60000L)
            }.getOrDefault("")
            if (!wr.contains("__XY_SAVE__")) {
                runCatching { tmp.delete() }
                runCatching { work.delete() }
                return "添加失败：写回压缩包失败"
            }
        } else if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        runCatching { tmp.delete() }
        if (remote) runCatching { work.delete() }
        return "已添加 " + newEntries.size + " 个文件"
    } catch (t: Throwable) {
        runCatching { tmp.delete() }
        if (remote) runCatching { work.delete() }
        return "添加失败：" + (t.message ?: t.javaClass.simpleName)
    }
}

/** 重写 ZIP 条目：transform 返回新名字；返回 null 表示删除。 */
internal fun rewriteZipEntries(zipPath: String, cacheDir: java.io.File?, transform: (String) -> String?): String {
    fun q(s: String) = "'" + s.replace("'", "'\\''") + "'"
    val target = java.io.File(zipPath)
    val direct = target.isFile && target.canRead() && target.parentFile?.canWrite() == true
    val remote = !direct
    if (remote && cacheDir == null) return "操作失败：压缩包不存在或无法访问"
    val work = if (remote) java.io.File(cacheDir!!, ".xy_edit_zip_" + System.nanoTime() + ".zip") else target
    if (remote) {
        val cp = runCatching {
            suNow("cp " + q(zipPath) + " " + q(work.absolutePath) +
                " && chmod 666 " + q(work.absolutePath) + " && echo __XY_CP__", 60000L)
        }.getOrDefault("")
        if (!cp.contains("__XY_CP__")) {
            runCatching { work.delete() }
            return "操作失败：压缩包不存在或无法读取"
        }
    } else if (!target.isFile) {
        return "操作失败：压缩包不存在"
    }
    val tmp = java.io.File(work.parentFile, "." + work.name + ".edit.tmp")
    var kept = 0
    var removed = 0
    try {
        java.util.zip.ZipOutputStream(java.io.FileOutputStream(tmp)).use { out ->
            java.util.zip.ZipFile(work).use { zf ->
                val en = zf.entries()
                while (en.hasMoreElements()) {
                    val e = en.nextElement()
                    val newName = transform(e.name)
                    if (newName == null) {
                        removed++
                        continue
                    }
                    val ne = java.util.zip.ZipEntry(newName)
                    ne.time = e.time
                    out.putNextEntry(ne)
                    if (!e.isDirectory) zf.getInputStream(e).use { input -> input.copyTo(out, 64 * 1024) }
                    out.closeEntry()
                    kept++
                }
            }
        }
        if (remote) {
            val wr = runCatching {
                suNow("cat " + q(tmp.absolutePath) + " > " + q(zipPath) + " && echo __XY_SAVE__", 60000L)
            }.getOrDefault("")
            if (!wr.contains("__XY_SAVE__")) {
                runCatching { tmp.delete() }
                runCatching { work.delete() }
                return "操作失败：写回压缩包失败"
            }
        } else if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            runCatching { tmp.delete() }
        }
        runCatching { tmp.delete() }
        if (remote) runCatching { work.delete() }
        return "OK|" + kept + "|" + removed
    } catch (t: Throwable) {
        runCatching { tmp.delete() }
        if (remote) runCatching { work.delete() }
        return "操作失败：" + (t.message ?: t.javaClass.simpleName)
    }
}

/** 在同一个 ZIP 内重命名/移动条目（目录按前缀移动）。 */
internal fun moveZipEntries(zipPath: String, moves: List<Pair<String, String>>, cacheDir: java.io.File?): String {
    val fixed = moves.map { (a, b) -> a.trim('/') to b.trim('/') }
    return rewriteZipEntries(zipPath, cacheDir) edit@{ name ->
        for ((src, dst) in fixed) {
            if (name == src || name.startsWith(src + "/")) {
                return@edit dst + name.removePrefix(src)
            }
        }
        name
    }
}

/** 删除 ZIP 内条目（目录按前缀删除）。 */
internal fun deleteZipEntries(zipPath: String, entries: List<String>, cacheDir: java.io.File?): String {
    val fixed = entries.map { it.trim('/') }.filter { it.isNotEmpty() }
    return rewriteZipEntries(zipPath, cacheDir) { name ->
        if (fixed.any { name == it || name.startsWith(it + "/") }) null else name
    }
}

private fun archiveTarWriteFlags(lower: String): Pair<String, String>? = when {
    lower.endsWith(".tar.gz") || lower.endsWith(".tgz") -> "-xzf" to "-czf"
    lower.endsWith(".tar.xz") || lower.endsWith(".txz") -> "-xJf" to "-cJf"
    lower.endsWith(".tar.bz2") || lower.endsWith(".tbz2") || lower.endsWith(".tbz") -> "-xjf" to "-cjf"
    lower.endsWith(".tar.zst") -> "--zstd -xf" to "--zstd -cf"
    lower.endsWith(".tar") -> "-xf" to "-cf"
    else -> null
}

/** 用 root 解开 TAR → 删除/移动 → 重新打包写回。 */
internal fun mutateTarEntries(archivePath: String, cacheDir: java.io.File?, deletes: List<String>, moves: List<Pair<String, String>>): String {
    val cache = cacheDir ?: return "操作失败：缓存目录不可用"
    val flags = archiveTarWriteFlags(archivePath.lowercase()) ?: return "操作失败：当前格式暂不支持写入"
    fun q(s: String) = "'" + s.replace("'", "'\\''") + "'"
    val qa = q(archivePath)
    if (!suNow("test -f " + qa + " && echo __XY_ARCH_OK__", 20000L).contains("__XY_ARCH_OK__")) {
        return "操作失败：压缩包不存在"
    }
    val token = System.nanoTime()
    val tempDir = java.io.File(cache, ".xy_tar_edit_" + token)
    val tempOut = java.io.File(cache, ".xy_tar_edit_out_" + token)
    val sb = StringBuilder()
    sb.append("mkdir -p ").append(q(tempDir.absolutePath)).append(" && ")
    sb.append("tar ").append(flags.first).append(" ").append(qa).append(" -C ")
        .append(q(tempDir.absolutePath)).append(" || exit 1; ")
    for (d in deletes) {
        val inner = d.trim('/')
        if (inner.isEmpty()) continue
        sb.append("rm -rf ").append(q(tempDir.absolutePath + "/" + inner)).append("; ")
    }
    for ((srcRaw, dstRaw) in moves) {
        val src = srcRaw.trim('/')
        val dst = dstRaw.trim('/')
        if (src.isEmpty() || dst.isEmpty() || src == dst) continue
        val parent = dst.substringBeforeLast('/', "")
        if (parent.isNotEmpty()) sb.append("mkdir -p ").append(q(tempDir.absolutePath + "/" + parent)).append(" && ")
        sb.append("mv -f ").append(q(tempDir.absolutePath + "/" + src)).append(" ")
            .append(q(tempDir.absolutePath + "/" + dst)).append("; ")
    }
    sb.append("tar ").append(flags.second).append(" ").append(q(tempOut.absolutePath)).append(" -C ")
        .append(q(tempDir.absolutePath)).append(" . && ")
    sb.append("cat ").append(q(tempOut.absolutePath)).append(" > ").append(qa).append(" && echo __XY_TAR_EDIT_OK__")
    val out = runCatching { suNow(sb.toString(), 300000L) }.getOrDefault("")
    runCatching { suNow("rm -rf " + q(tempDir.absolutePath) + " " + q(tempOut.absolutePath), 20000L) }
    if (!out.contains("__XY_TAR_EDIT_OK__")) {
        return "操作失败：" + (out.lines().lastOrNull { it.isNotBlank() } ?: "写入失败")
    }
    return "OK"
}

/** 把压缩包内的若干条目提取到真实目录（zip/tar/7z/rar）。 */
internal fun extractArchiveEntries(archivePath: String, inners: List<String>, dstDir: String): String {
    fun q(s: String) = "'" + s.replace("'", "'\\''") + "'"
    val lower = archivePath.lowercase()
    val clean = inners.map { it.trim('/') }.filter { it.isNotEmpty() }
    if (clean.isEmpty()) return "操作失败：没有可提取的条目"
    var cmd = "mkdir -p " + q(dstDir) + " && "
    val patterns = ArrayList<String>()
    when {
        lower.endsWith(".zip") || lower.endsWith(".jar") || lower.endsWith(".apks") -> {
            for (inner in clean) {
                patterns.add(q(inner))
                patterns.add(q(inner + "/*"))
            }
            cmd += "cd " + q(dstDir) + " && unzip -o " + q(archivePath) + " " + patterns.joinToString(" ") + " 2>&1"
        }
        lower.endsWith(".rar") -> {
            clean.forEach { patterns.add(q(it)) }
            cmd += "cd " + q(dstDir) + " && unrar x -o+ " + q(archivePath) + " " + patterns.joinToString(" ") + " ./ 2>&1"
        }
        lower.endsWith(".7z") -> {
            clean.forEach { patterns.add(q(it)) }
            cmd += "7z x -y -o" + q(dstDir) + " " + q(archivePath) + " " + patterns.joinToString(" ") + " 2>&1"
        }
        archiveTarWriteFlags(lower) != null -> {
            val (xflag, _) = archiveTarWriteFlags(lower)!!
            for (inner in clean) patterns.add(q(inner))
            cmd += "tar " + xflag + " " + q(archivePath) + " -C " + q(dstDir) + " " + patterns.joinToString(" ") + " 2>&1"
        }
        else -> return "操作失败：当前格式暂不支持操作"
    }
    return runCatching { suNow(cmd + " ; echo __XY_EXTRACT_DONE__", 300000L) }.getOrDefault("")
}

/**
 * 删除压缩包内条目，支持 zip/tar。
 * 返回 "OK" 或错误文本。
 */
internal fun deleteArchiveEntries(archivePath: String, inners: List<String>, cacheDir: java.io.File?): String {
    val lower = archivePath.lowercase()
    return when {
        lower.endsWith(".zip") || lower.endsWith(".jar") || lower.endsWith(".apks") ->
            deleteZipEntries(archivePath, inners, cacheDir)
        archiveTarWriteFlags(lower) != null ->
            mutateTarEntries(archivePath, cacheDir, inners, emptyList())
        else -> "操作失败：当前压缩格式暂不支持删除"
    }
}

/**
 * 同一个压缩包内移动条目（zip/tar）。
 */
internal fun moveArchiveEntriesInPlace(archivePath: String, moves: List<Pair<String, String>>, cacheDir: java.io.File?): String {
    val lower = archivePath.lowercase()
    return when {
        lower.endsWith(".zip") || lower.endsWith(".jar") || lower.endsWith(".apks") ->
            moveZipEntries(archivePath, moves, cacheDir)
        archiveTarWriteFlags(lower) != null ->
            mutateTarEntries(archivePath, cacheDir, emptyList(), moves)
        else -> "操作失败：当前压缩格式暂不支持移动"
    }
}

/** 往压缩包内添加文件：zip 用 Java，tar 系列用 root 重新打包 */
internal fun addSourcesToArchive(archivePath: String, innerDir: String, sources: List<String>, cacheDir: java.io.File?): String {
    val l = archivePath.lowercase()
    return when {
        l.endsWith(".zip") || l.endsWith(".jar") || l.endsWith(".apks") ->
            addSourcesToZip(archivePath, innerDir, sources, cacheDir)
        archiveTarFlags(l) != null -> addSourcesToTar(archivePath, innerDir, sources, cacheDir)
        else -> "添加失败：当前压缩格式暂不支持写入"
    }
}

private fun addSourcesToTar(archivePath: String, innerDir: String, sources: List<String>, cacheDir: java.io.File?): String {
    if (sources.isEmpty()) return "添加失败：没有可添加的文件"
    if (sources.any { it.startsWith(ZipView.SCHEME) }) return "添加失败：压缩包内的文件请先解压再添加"
    val cache = cacheDir ?: return "添加失败：缓存目录不可用"
    fun q(x: String) = "'" + x.replace("'", "'\\''") + "'"
    val lower = archivePath.lowercase()
    val (xflag, cflag) = when {
        lower.endsWith(".tar.gz") || lower.endsWith(".tgz") -> "-xzf" to "-czf"
        lower.endsWith(".tar.xz") || lower.endsWith(".txz") -> "-xJf" to "-cJf"
        lower.endsWith(".tar.bz2") || lower.endsWith(".tbz2") || lower.endsWith(".tbz") -> "-xjf" to "-cjf"
        lower.endsWith(".tar.zst") -> "--zstd -xf" to "--zstd -cf"
        lower.endsWith(".tar") -> "-xf" to "-cf"
        else -> return "添加失败：当前压缩格式暂不支持写入"
    }
    val qa = q(archivePath)
    if (!suNow("test -f " + qa + " && echo __XY_ARCH_OK__", 20000L).contains("__XY_ARCH_OK__")) {
        return "添加失败：压缩包不存在"
    }
    for (src in sources) {
        if (!suNow("test -e " + q(src) + " && echo __XY_SRC_OK__", 20000L).contains("__XY_SRC_OK__")) {
            return "添加失败：找不到 " + src
        }
    }
    val token = System.nanoTime()
    val tempDir = java.io.File(cache, ".xy_tar_dir_" + token)
    val tempOut = java.io.File(cache, ".xy_tar_out_" + token)
    val dest = tempDir.absolutePath + "/" + innerDir.trim('/').let { if (it.isEmpty()) "" else "$it/" }
    val sb = StringBuilder()
    sb.append("mkdir -p ").append(q(tempDir.absolutePath)).append(" && ")
    sb.append("tar ").append(xflag).append(" ").append(qa).append(" -C ").append(q(tempDir.absolutePath)).append(" && ")
    sb.append("mkdir -p ").append(q(dest.replace(Regex("/+$"), ""))).append(" && ")
    for (src in sources) {
        val qs = q(src)
        val base = java.io.File(src).name
        val qb = q(base)
        sb.append("if [ -d ").append(qs).append(" ]; then mkdir -p ").append(q(dest + base.replace(Regex("/+$"), "")))
            .append(" && cp -a ").append(qs).append("/. ").append(q(dest + base.replace(Regex("/+$"), ""))).append("/; ")
            .append("else cp -af ").append(qs).append(" ").append(q(dest.replace(Regex("/+$"), ""))).append("/; fi && ")
    }
    sb.append("tar ").append(cflag).append(" ").append(q(tempOut.absolutePath)).append(" -C ")
        .append(q(tempDir.absolutePath)).append(" . && ")
    sb.append("cat ").append(q(tempOut.absolutePath)).append(" > ").append(qa).append(" && echo __XY_TAR_OK__")
    val out = runCatching { suNow(sb.toString(), 300000L) }.getOrDefault("")
    runCatching { suNow("rm -rf " + q(tempDir.absolutePath) + " " + q(tempOut.absolutePath), 20000L) }
    if (!out.contains("__XY_TAR_OK__")) {
        return "添加失败：" + (out.lines().lastOrNull { it.isNotBlank() } ?: "写入失败")
    }
    return "已添加 " + sources.size + " 项"
}

internal data class ArchiveListing(val entries: List<String>, val sizes: Map<String, Long>)

private fun archiveNormEntry(raw: String): String {
    var n = raw.trim().replace('\\', '/')
    while (n.startsWith("./")) n = n.substring(2)
    if (n == ".") return ""
    return n
}

private fun archiveTarFlags(lower: String): Pair<String, String>? = when {
    lower.endsWith(".tar.gz") || lower.endsWith(".tgz") -> "-tzf" to "-tvzf"
    lower.endsWith(".tar.xz") || lower.endsWith(".txz") -> "-tJf" to "-tvJf"
    lower.endsWith(".tar.bz2") || lower.endsWith(".tbz2") || lower.endsWith(".tbz") -> "-tjf" to "-tvjf"
    lower.endsWith(".tar.zst") -> "--zstd -tf" to "--zstd -tvf"
    lower.endsWith(".tar") -> "-tf" to "-tvf"
    else -> null
}

internal fun archiveExtractDirName(name: String): String {
    val l = name.lowercase()
    for (ext in listOf(".tar.gz", ".tgz", ".tar.xz", ".txz", ".tar.bz2", ".tbz2", ".tbz", ".tar.zst", ".zip", ".7z", ".rar", ".tar")) {
        if (l.endsWith(ext)) return name.dropLast(ext.length)
    }
    return name
}

internal fun isArchiveName(path: String): Boolean {
    val l = path.lowercase()
    return l.endsWith(".zip") || l.endsWith(".jar") || l.endsWith(".apks") ||
        l.endsWith(".tar") || l.endsWith(".tar.gz") || l.endsWith(".tgz") ||
        l.endsWith(".tar.xz") || l.endsWith(".txz") || l.endsWith(".xz") ||
        l.endsWith(".tar.bz2") || l.endsWith(".tbz2") || l.endsWith(".tbz") || l.endsWith(".bz2") ||
        l.endsWith(".tar.zst") || l.endsWith(".zst") ||
        l.endsWith(".7z") || l.endsWith(".rar")
}

/** 统一读取 zip/tar/7z/rar 的条目与大小，供虚拟目录和大小显示使用 */
internal fun readArchiveListing(path: String): ArchiveListing {
    val lower = path.lowercase()
    fun q(x: String) = "'" + x.replace("'", "'\\''") + "'"
    val qz = q(path)
    val rawEntries = LinkedHashSet<String>()
    val rawSizes = HashMap<String, Long>()
    if (lower.endsWith(".zip") || lower.endsWith(".jar") || lower.endsWith(".apks")) {
        var out = runCatching { suNow("unzip -Z1 " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        var entries = out.lines().map { archiveNormEntry(it) }.filter { it.isNotEmpty() }
        if (entries.isEmpty()) {
            out = runCatching { suNow("unzip -l " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
            entries = out.lines().mapNotNull { ln ->
                val m = Regex("^\\s*\\d+\\s+\\S+\\s+\\S+\\s+(.+)$").find(ln)
                m?.groupValues?.get(1)?.let { archiveNormEntry(it) }
            }.filter { it.isNotEmpty() && it != "Name" && !it.contains(" files") }
        }
        rawEntries.addAll(entries)
        val sizesOut = runCatching { suNow("unzip -l " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        sizesOut.lines().forEach { ln ->
            val m = Regex("^\\s*(\\d+)\\s+\\S+\\s+\\S+\\s+(.+)$").find(ln)
            if (m != null) {
                val n = archiveNormEntry(m.groupValues[2])
                if (n.isNotEmpty() && n != "Name") rawSizes[n] = m.groupValues[1].toLongOrNull() ?: 0L
            }
        }
    } else if (archiveTarFlags(lower) != null) {
        val (listFlag, verboseFlag) = archiveTarFlags(lower)!!
        val decomp = when {
            lower.endsWith(".tar.gz") || lower.endsWith(".tgz") -> "gzip -dc"
            lower.endsWith(".tar.xz") || lower.endsWith(".txz") -> "xz -dc"
            lower.endsWith(".tar.bz2") || lower.endsWith(".tbz2") || lower.endsWith(".tbz") -> "bzip2 -dc"
            lower.endsWith(".tar.zst") -> "zstd -dc"
            else -> null
        }
        var out = runCatching { suNow("tar " + listFlag + " " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        if (out.isBlank()) out = runCatching { suNow("tar -tf " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        if (out.isBlank() && decomp != null) {
            out = runCatching { suNow(decomp + " " + qz + " | tar -tf - 2>/dev/null", 60000L) }.getOrDefault("")
        }
        rawEntries.addAll(out.lines().map { archiveNormEntry(it) }.filter { it.isNotEmpty() && !it.startsWith("tar:") })
        var vout = runCatching { suNow("tar " + verboseFlag + " " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        if (vout.isBlank() && decomp != null) {
            vout = runCatching { suNow(decomp + " " + qz + " | tar -tvf - 2>/dev/null", 60000L) }.getOrDefault("")
        }
        vout.lines().forEach { ln ->
            if (ln.isBlank() || ln.startsWith("tar:")) return@forEach
            val m = Regex("^\\S+\\s+\\S+\\s+(\\d+)\\s+\\d{4}-\\d{2}-\\d{2}\\s+\\d{1,2}:\\d{2}(?::\\d{2})?\\s+(.+)$").find(ln)
            if (m != null) {
                val n = archiveNormEntry(m.groupValues[2])
                if (n.isNotEmpty()) rawSizes[n] = m.groupValues[1].toLongOrNull() ?: 0L
            } else {
                val p = ln.trim().split(Regex("\\s+"), limit = 6)
                if (p.size >= 6) {
                    val sz = p[2].toLongOrNull()
                    val n = archiveNormEntry(p[5])
                    if (sz != null && n.isNotEmpty()) rawSizes[n] = sz
                }
            }
        }
    } else if (lower.endsWith(".7z") || lower.endsWith(".rar")) {
        fun parseSlt(out: String) {
            var p: String? = null
            var sz: Long? = null
            fun flush() {
                val e = archiveNormEntry(p ?: return)
                val self = archiveNormEntry(path)
                if (e.isNotEmpty() && e != self) {
                    rawEntries.add(e)
                    val sizeNow = sz
                    if (sizeNow != null) rawSizes[e] = sizeNow
                }
                p = null
                sz = null
            }
            out.lines().forEach { ln ->
                when {
                    ln.startsWith("Path = ") -> { flush(); p = ln.removePrefix("Path = ") }
                    ln.startsWith("Size = ") -> sz = ln.removePrefix("Size = ").trim().toLongOrNull()
                }
            }
            flush()
        }
        val slt = runCatching { suNow("7z l -slt " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
        if (slt.isNotBlank()) parseSlt(slt)
        if (rawEntries.isEmpty() && lower.endsWith(".rar")) {
            val out = runCatching { suNow("unrar lb " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
            rawEntries.addAll(out.lines().map { archiveNormEntry(it) }.filter { it.isNotEmpty() && !it.startsWith("Archive") })
        }
        if (rawEntries.isEmpty()) {
            val out = runCatching { suNow("7z l -ba " + qz + " 2>/dev/null", 60000L) }.getOrDefault("")
            out.lines().forEach { ln ->
                val p = ln.trim().split(Regex("\\s+"), limit = 6)
                if (p.size >= 6) rawEntries.add(archiveNormEntry(p[5]))
            }
        }
    }
    val cleaned = rawEntries.map { archiveNormEntry(it) }.filter { it.isNotEmpty() }.distinct()
    val normalized = cleaned.map { e ->
        if (!e.endsWith("/") && cleaned.any { it != e && it.startsWith(e + "/") }) e + "/" else e
    }.distinct()
    val sizesNorm = HashMap<String, Long>()
    for ((k, v) in rawSizes) {
        val e = archiveNormEntry(k)
        if (e.isEmpty()) continue
        val n = if (!e.endsWith("/") && cleaned.any { it != e && it.startsWith(e + "/") }) e + "/" else e
        sizesNorm[n] = v
    }
    return ArchiveListing(if (normalized.isNotEmpty()) normalized else sizesNorm.keys.toList(), sizesNorm)
}

private data class ZipBatchTarget(
    val vp: String, val zipP: String, val inner: String,
    val isDir: Boolean, val nm: String, val pat: String, val junk: String
)

object ZipView {
    const val SCHEME = "zipview://"
    var zipPath: String = ""                 // 真实 zip 路径
    var inner: String = ""                   // 内部路径，如 "" 或 "res/" 
    var entries: List<String> = emptyList()  // 全量条目名
    var sizes: Map<String, Long> = emptyMap() // 条目大小（进入压缩包时解析）
    var tick by androidx.compose.runtime.mutableStateOf(0)
    fun isZipPath(p: String) = p.startsWith(SCHEME)
    fun makePath(zip: String, inner: String) = SCHEME + zip + "!" + inner
    fun parse(p: String): Pair<String, String> {
        val body = p.removePrefix(SCHEME)
        val i = body.lastIndexOf('!')
        return if (i < 0) body to "" else body.substring(0, i) to body.substring(i + 1).trimStart('/')
    }
    /** 当前层的直接子项：目录名以 "/" 结尾，文件为完整名 */
    fun children(): List<Pair<String, Boolean>> {
        val prefix = inner.trimStart('/').let { if (it.isEmpty() || it.endsWith("/")) it else it + "/" }
        val dirs = LinkedHashSet<String>()
        val files = LinkedHashSet<String>()
        for (e in entries) {
            if (!e.startsWith(prefix)) continue
            val rest = e.substring(prefix.length)
            if (rest.isEmpty()) continue
            val slash = rest.indexOf('/')
            if (slash >= 0) {
                dirs.add(rest.substring(0, slash))
            } else {
                files.add(rest)
            }
        }
        return dirs.map { it to true } + files.map { it to false }
    }
}

// 移动/复制进度（iOS 弹窗）
data class MoveCopyState(
    val moving: Boolean,      // true=移动 false=复制
    val name: String,
    val src: String,
    val dst: String,
    val done: Int,
    val total: Int,
    val finished: Boolean = false,
    val failed: Boolean = false,
    val message: String = ""
)
var moveCopyState by androidx.compose.runtime.mutableStateOf<MoveCopyState?>(null)
// 重置过程的实时输出回调（供抽屉终端逐行显示）
var resetLineSink by androidx.compose.runtime.mutableStateOf<((String) -> Unit)?>(null)
var uiPickerSelected by androidx.compose.runtime.mutableStateOf<String?>(null)
// 抽屉确定/取消的确认弹窗：文案 + 动作
var pickConfirm by androidx.compose.runtime.mutableStateOf<Pair<String, () -> Unit>?>(null)
// 超级用户确认回调（ProMaxIsland 注册，Screen 层调用）
var suConfirmHandler by androidx.compose.runtime.mutableStateOf<((String, Int, String, Boolean) -> Unit)?>(null)

// 改机型：当前目标应用（供选中后打开终端抽屉用）
// 超级用户列表点应用 → 打开「应用菜单」（提取/打开目录/签名）
var suMenuHandler by androidx.compose.runtime.mutableStateOf<((String, String, Boolean) -> Unit)?>(null)
// 签名两阶段：第一次进入只展示，点确认后才执行
var suConfirmArmed by androidx.compose.runtime.mutableStateOf(false)
// 确认弹窗「确定」按钮文字（默认 确定；可设 打开 / 重试）
var pickConfirmOk by androidx.compose.runtime.mutableStateOf("确定")
// 确认弹窗标题中要高亮的词与颜色（如「已签名」蓝 / 「失败」红）
var pickConfirmAccentWord by androidx.compose.runtime.mutableStateOf<String?>(null)
var pickConfirmAccentColor by androidx.compose.runtime.mutableStateOf(0xFF007AFF)
// 撤销：记录上一个文件操作（移动/复制/重命名/删除）
data class UndoOp(val kind: String, val src: List<String>, val dst: List<String> = emptyList(), val extra: List<String> = emptyList())
var pendingUndo by androidx.compose.runtime.mutableStateOf<UndoOp?>(null)


// 顶层写帧率日志（供 Composable/设置面板调用；FpsOverlayService 的 logLine 是服务私有方法）
internal fun writeFpsLog(ctx: android.content.Context, msg: String) {
    try {
        val f = java.io.File(ctx.filesDir, "帧率日志.txt")
        if (f.length() > 512 * 1024) f.writeText("")
        f.appendText(
            java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
                .format(java.util.Date()) + " " + msg + "\n"
        )
    } catch (t: Throwable) {}
}

// 性能模式单独一份日志，不和帧率/FPS+ 日志混在一起
internal fun writePerfLog(ctx: android.content.Context, msg: String) {
    try {
        val f = java.io.File(ctx.filesDir, "性能模式日志.txt")
        if (f.length() > 512 * 1024) f.writeText("")
        f.appendText(
            java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
                .format(java.util.Date()) + " " + msg + "\n"
        )
    } catch (t: Throwable) {}
}

/** 重启：设置里开了「使用软重启代替重启」就 ctl.restart zygote，否则完整重启 */
internal fun rebootMaybeSoft(ctx: android.content.Context) {
    try {
        val soft = ctx.getSharedPreferences("settings", 0).getBoolean("soft_reboot", false)
        Runtime.getRuntime().exec(arrayOf(suBin(), "-c", if (soft) "setprop ctl.restart zygote" else "reboot")).waitFor()
    } catch (t: Throwable) {}
}

internal fun suBin(): String {
    // Never probe at length here: the first su call may block on the grant dialog.
    // Just pick the first candidate that exists, else let the shell resolve "su".
    for (c in listOf("/data/adb/ksu/bin/su", "/data/adb/magisk/su",
                     "/system/bin/su", "/system/xbin/su")) {
        try {
            if (java.io.File(c).exists()) return c
        } catch (t: Throwable) {
        }
    }
    return "su"
}

/** 取命令输出里 __XYRC= 行的退出码（-1 未知） */
internal fun xyrcOf(out: String): Int =
    out.lines().lastOrNull { it.trim().startsWith("__XYRC=") }?.substringAfter("=")?.trim()?.toIntOrNull() ?: -1

/** Runs a root command with a bounded wait so a hidden grant dialog cannot stall the UI. */
internal fun suNow(cmd: String, timeoutMs: Long = 20000L): String {
    // 注意：旧实现每次调用都 newSingleThreadExecutor 且不 shutdown，线程会永久泄漏；
    // 而且先 waitFor 再读输出，输出超过管道缓冲（如大目录 ls）会互相卡死到超时。
    // 现在只用一个临时守护线程并发读输出，等待超时后销毁进程。
    var proc: Process? = null
    return try {
        val p = ProcessBuilder(suBin(), "-c", cmd).redirectErrorStream(true).start()
        proc = p
        val sb = StringBuffer()
        val reader = Thread {
            try {
                p.inputStream.bufferedReader().useLines { lines ->
                    lines.forEach { sb.append(it).append('\n') }
                }
            } catch (_: Throwable) {
            }
        }
        reader.isDaemon = true
        reader.start()
        val done = p.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        if (!done) {
            try { p.destroy() } catch (_: Throwable) {}
            reader.join(1000)
            ""
        } else {
            reader.join(2000)
            sb.toString()
        }
    } catch (t: Throwable) {
        try { proc?.destroy() } catch (_: Throwable) {}
        ""
    }
}


/**
 * 帧率悬浮窗（对标 Scene 的 FPS 悬浮窗）
 *
 * 数据源（按优先级）：
 *   1. dumpsys SurfaceFlinger --latency <layer>
 *      直接读每一帧的 present 时间戳，取最近 1 秒窗口内的帧数换算 FPS
 *      —— 与 Scene 同源，是目前安卓上最准的实时帧率
 *   2. /sys/kernel/fpsgo/fstb/fpsgo_status（MTK 兜底）
 *
 * 采样 400ms 一次；前台应用和图层名每 2 秒刷新一次。
 * 不做档位吸附、不做慢速 EMA，显示实测值。
 */
class FpsOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var fpsView: TextView? = null
    private var executor: ScheduledExecutorService? = null

    private var activePkg: String = ""
    private var lastPkgRefresh: Long = 0L
    @Volatile private var layerName: String? = null
    private var lastLayerRefresh: Long = 0L
    private var candidates: List<String> = emptyList()
    private var candIdx = 0
    private var failCount = 0
    private var zeroCount = 0
    private var suspiciousHigh = 0
    private var fpsBindStarted = false
    private var bindChannel = "无"
    private var lastBindCheckMs = 0L
    private var lastCpuSampleMs = 0L
    private var lastRawDbgMs = 0L
    private var adaptDownTick = 0
    // FPS+ 调节用的滑动窗口（取中位数，抗抖）
    private val adaptHist = ArrayList<Double>()
    private var fpsFrozen = false
    private var lastProbe = 0L
    private var idleCount = 0
    private var lastShown: Int = -1
    // 当前命中的帧率数据源（变化时打日志）
    private var lastFpsSrc = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        // 关掉再打开时，上一次的层名/daemon 状态会残留 → 强制清空，保证能重新采集
        layerName = null
        daemonLayer = null
        daemonStartedAt = 0L
        lastLayerRefresh = 0L
        failCount = 0
        zeroCount = 0
        idleCount = 0
        try { java.io.File(filesDir, "fps_raw").delete() } catch (t: Throwable) {}
        // 启动立刻拉一次 fpsgo（不等 tick 的 1 秒节流），开关切换后马上有数据
        try { refreshFpsgoFile() } catch (t: Throwable) {}
        startForegroundCompat()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        addOverlay()
        executor = Executors.newSingleThreadScheduledExecutor { r ->
            Thread({
                // 采集线程用后台优先级（不与游戏抢 CPU）
                try { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND) } catch (t: Throwable) {}
                // CPU 亲和：绑到小核（0-3），避免抢占游戏大核（root 下用 taskset）
                try {
                    val myPid = android.os.Process.myPid()
                    Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "taskset -p 0-3 " + myPid + " 2>/dev/null || taskset -p 0,1 " + myPid + " 2>/dev/null"))
                } catch (t: Throwable) {}
                r.run()
            }, "fps-sampler").apply { isDaemon = true }
        }
        executor?.schedule({ tick() }, 0L, TimeUnit.MILLISECONDS)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "com.tencent.THY.FPS_CLOSE") {
            try {
                getSharedPreferences("settings", 0).edit().putBoolean("fps_show", false).apply()
            } catch (t: Throwable) {}
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    // 前台通知（Android 8+ 必须）
    private fun startForegroundCompat() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    "fps_overlay", "帧率悬浮窗", NotificationManager.IMPORTANCE_MIN
                )
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                    .createNotificationChannel(ch)
                val closeIntent = android.content.Intent(this, FpsOverlayService::class.java)
                closeIntent.action = "com.tencent.THY.FPS_CLOSE"
                val pi = android.app.PendingIntent.getService(
                    this, 1, closeIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                val n = Notification.Builder(this, "fps_overlay")
                    .setContentTitle("帧率悬浮窗")
                    .setContentText("点击右侧按钮关闭显示")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "关闭帧率显示", pi)
                    .setOngoing(true)
                    .build()
                startForeground(9527, n)
            }
        } catch (t: Throwable) {}
    }

    // 悬浮窗：胶囊 + 背景模糊 30dp + 白色文字
    private fun addOverlay() {
        try {
            val tv = TextView(this).apply {
                text = "--"
                // 原胶囊样式保留：圆角 999、16sp 等宽粗体、内边距 26/8
                // 只改底色为半透明青、去掉金色描边
                setTextColor(android.graphics.Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(26, 8, 26, 8)
                val bg = android.graphics.drawable.GradientDrawable()
                bg.shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                bg.setColor(0x80000000.toInt())  // 半透明黑 50%
                bg.cornerRadius = 999f
                // 不设描边
                background = bg
                elevation = 6f
            }
            val type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                android.view.WindowManager.LayoutParams.TYPE_PHONE
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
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
                        downX = ev.rawX
                        downY = ev.rawY
                        startX = lp.x
                        startY = lp.y
                        true
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val dm = resources.displayMetrics
                        val maxX = (dm.widthPixels - tv.width).coerceAtLeast(0)
                        val maxY = (dm.heightPixels - tv.height).coerceAtLeast(0)
                        lp.x = (startX + (ev.rawX - downX).toInt()).coerceIn(0, maxX)
                        lp.y = (startY + (ev.rawY - downY).toInt()).coerceIn(0, maxY)
                        try { windowManager.updateViewLayout(tv, lp) } catch (t: Throwable) {}
                        true
                    }
                    else -> true
                }
            }
            windowManager.addView(tv, lp)
            fpsView = tv
        } catch (t: Throwable) {
            android.util.Log.e("FPSD", "addOverlay fail: " + t)
            stopSelf()
        }
    }

    // 执行一条 root 命令（带超时；每次独立进程，避免常驻 shell 卡死后无法恢复）
    private fun sh(cmd: String, timeoutSec: Long = 6L): String {
        return try {
            val pb = ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
            pb.redirectErrorStream(true)
            val pr = pb.start()
            val sb = StringBuilder()
            val th = Thread {
                try { sb.append(pr.inputStream.bufferedReader().readText()) } catch (e: Throwable) {}
            }
            th.isDaemon = true
            th.start()
            if (!pr.waitFor(timeoutSec, TimeUnit.SECONDS)) {
                try { pr.destroyForcibly() } catch (e: Throwable) {}
                th.join(200)
                sb.toString()
            } else {
                th.join(500)
                sb.toString()
            }
        } catch (e: Throwable) {
            ""
        }
    }

    override fun onDestroy() {
        try { stopDaemon() } catch (t: Throwable) {}
        try { executor?.shutdownNow() } catch (t: Throwable) {}
        try {
            fpsView?.let { windowManager.removeView(it) }
        } catch (t: Throwable) {}
        fpsView = null
        super.onDestroy()
    }

    // 刷新候选图层，并实测挑出真正在出帧的那一层
    // ===== root 采集守护：只启动一次，循环采样写文件，App 侧零 su 开销 =====
    private var daemonLayer: String? = null
    private var daemonStartedAt = 0L

    private fun stopDaemon() {
        try {
            val d = filesDir.absolutePath
            sh("pkill -f 'fpsgo_raw' 2>/dev/null; D=${d}; [ -f \$D/fps_pid ] && kill -9 \$(cat \$D/fps_pid) 2>/dev/null; pkill -f fpsring.sh 2>/dev/null; rm -f \$D/fps_pid \$D/fps_raw \$D/fpsgo_raw", 3L)
        } catch (t: Throwable) {}
        daemonLayer = null
    }

    private fun startDaemon(layer: String) {
        if (layer == daemonLayer) return
        stopDaemon()
        val d = filesDir.absolutePath
        // ① MTK fpsgo：内核侧实时帧率，延迟最低，全局可读（多路径兼容新旧 MTK）
        val fpsgo = listOf(
            "/sys/kernel/fpsgo/fstb/fpsgo_status",
            "/sys/kernel/fpsgo/fpsgo/fpsgo_status",
            "/proc/mtk_fpsgo/fpsgo_status"
        ).firstOrNull { File(it).exists() }
        if (fpsgo != null) {
            sh("setsid sh -c 'while true; do cat " + fpsgo + " > " + d + "/fpsgo_raw 2>/dev/null; sleep 0.2; done' </dev/null >/dev/null 2>&1 &", 3L)
            daemonLayer = layer
            daemonStartedAt = System.currentTimeMillis()
            logLine("fpsgo 采集启动: " + fpsgo)
            return
        }
        // ② 回退 native fpsbinder2（libbinder 直连，零 fork）
        val bin = File(filesDir, "fpsbinder2")
        if (!bin.exists()) {
            try { assets.open("fpsbinder2").use { input -> bin.outputStream().use { input.copyTo(it) } } } catch (t: Throwable) {}
        }
        logLine("fpsbinder2 解压检查: exists=" + bin.exists() + " len=" + bin.length())
        if (bin.exists() && bin.length() > 10000) {
            bin.setExecutable(true)
            // stderr 落 fpsbinder.log，便于诊断层选择/timestats
            sh("chmod 755 " + bin.absolutePath + "; rm -f " + d + "/fpsbinder.log; setsid " + bin.absolutePath + " \"" + layer + "\" 16 \"" + d + "/fps_raw\" </dev/null >/dev/null 2>>" + d + "/fpsbinder.log & echo \$! > " + d + "/fps_pid", 3L)
            daemonLayer = layer
            daemonStartedAt = System.currentTimeMillis()
            logLine("native fpsbinder2 启动: " + layer)
            // 3 秒后把 fpsbinder2 自己的诊断日志带进帧率日志（层名/timestats 匹配情况）
            Thread {
                try {
                    Thread.sleep(3000)
                    val lf = java.io.File(d, "fpsbinder.log")
                    if (lf.exists()) {
                        val t = lf.readLines().takeLast(8).joinToString(" | ")
                        if (t.isNotBlank()) logLine("fpsbinder2 日志: " + t)
                    } else {
                        logLine("fpsbinder2 无日志文件")
                    }
                } catch (t: Throwable) {}
            }.start()
            return
        }
        // 无兜底：fpsbinder2 不可用就不采集（显示 --）
        logLine("fpsbinder2 不可用，无帧率数据")
        daemonLayer = layer
        daemonStartedAt = System.currentTimeMillis()
    }

    // 读 daemon 写下的最新数据并解析（零 su 开销）
    private var lastRawMtime = 0L
    private var lastRawChange = 0L

    // MTK fpsgo：直接给出前台 App 的 currentFPS（联发科机型最稳的兜底）
    // fpsgo 只有 root 能读：用 su 拉一次并缓存到 fpsgo_raw（主循环读文件，零 su 开销）
    private fun refreshFpsgoFile() {
        val now = System.currentTimeMillis()
        if (now - lastFpsgoAt < 1000L) return
        lastFpsgoAt = now
        try {
            val out = sh(
                "for p in /sys/kernel/fpsgo/fstb/fpsgo_status /sys/kernel/fpsgo/fpsgo/fpsgo_status; do " +
                    "[ -r \"\$p\" ] && { cat \"\$p\"; break; }; done", 2L
            )
            if (out.isNotBlank()) java.io.File(filesDir, "fpsgo_raw").writeText(out)
        } catch (t: Throwable) {}
    }

    private fun readFpsgoFps(): Double? {
        // 优先读 daemon 缓存的文件（普通权限可读）；没有就现拉一次
        val cache = java.io.File(filesDir, "fpsgo_raw")
        var text = ""
        try {
            if (cache.exists() && System.currentTimeMillis() - cache.lastModified() < 1500L) {
                text = cache.readText()
            }
        } catch (t: Throwable) {}
        if (text.isBlank()) return null
        val pkg = activePkg
        var bestByName = -1.0
        var bestAny = -1.0
        for (line in text.lines()) {
            if (line.isBlank()) continue
            if (line.startsWith("tid") || line.contains("dfps_ceiling") || line.contains("policy")) continue
            val cols = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (cols.size < 4) continue
            val name = cols.getOrNull(2) ?: continue
            val cur = cols.getOrNull(3)?.toDoubleOrNull() ?: continue
            if (cur > bestAny) bestAny = cur
            if (pkg.isEmpty()) continue
            val hit = name.contains(pkg) || pkg.contains(name) ||
                name.endsWith(pkg.takeLast(12)) || pkg.endsWith(name) ||
                (name.length >= 6 && (pkg.startsWith(name) || name.startsWith(pkg.take(10))))
            if (hit && cur > bestByName) bestByName = cur
        }
        // 包名命中优先；否则取全局最大（MTK 的 name 常是 "main"，那就是前台渲染帧率）
        if (bestByName >= 0.0) return bestByName
        if (bestAny >= 0.0) return bestAny
        return null
    }

    private fun readFpsgoFpsOld(): Double? {
        val paths = arrayOf(
            "/sys/kernel/fpsgo/fstb/fpsgo_status",
            "/sys/kernel/fpsgo/fpsgo/fpsgo_status"
        )
        for (p in paths) {
            try {
                val f = java.io.File(p)
                if (!f.exists() || !f.canRead()) continue
                val pkg = activePkg
                var best = -1.0
                for (line in f.readLines()) {
                    if (line.isBlank()) continue
                    if (line.startsWith("tid") || line.contains("dfps_ceiling") || line.contains("policy")) continue
                    val cols = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
                    if (cols.size < 4) continue
                    val name = cols.getOrNull(2) ?: continue
                    // 只认前台 App（名字可能被截断，用 contains 双向兼容）
                    val hit = if (pkg.isEmpty()) false else
                        (name.contains(pkg) || pkg.contains(name) || name.endsWith(pkg.takeLast(12)))
                    if (!hit) continue
                    val cur = cols.getOrNull(3)?.toDoubleOrNull() ?: continue
                    if (cur > best) best = cur
                }
                if (best >= 0.0) return best
            } catch (t: Throwable) {}
        }
        return null
    }

    // ① SurfaceFlinger --latency：真实呈现帧时间戳算帧率（最准，低延迟）
    private fun readSfLatencyFps(): Double? {
        if (activePkg.isEmpty()) return null
        val now = System.currentTimeMillis()
        if (now - lastSfFallbackAt < 650L) return null
        lastSfFallbackAt = now
        return try {
            val lst = sh("dumpsys SurfaceFlinger --list 2>/dev/null | grep -i " + activePkg + " | head -5", 3L)
            for (ln in lst.lines()) {
                val i0 = ln.indexOf('{')
                val i1 = ln.indexOf(" parentId=")
                if (i0 < 0 || i1 <= i0) continue
                val name = ln.substring(i0 + 1, i1).trim()
                if (name.isEmpty()) continue
                val lat = sh("dumpsys SurfaceFlinger --latency '" + name.replace("'", "'\\''") + "' 2>/dev/null", 3L)
                val v = parseLatencyText(lat)
                if (v != null && v > 0.5) { lastSfLayer = name; return v }
            }
            null
        } catch (t: Throwable) { null }
    }

    // measured_fps：内核直接给出的帧率（高通在 drm，老设备在 fb0），读文件即可，成本最低
    private var lastMeasuredAt = 0L
    private var lastMeasuredFps = -1.0
    private fun readMeasuredFps(): Double? {
        val now = System.currentTimeMillis()
        if (now - lastMeasuredAt < 500L) return lastMeasuredFps.takeIf { it > 0 }
        lastMeasuredAt = now
        for (p in arrayOf(
            "/sys/class/drm/sde-crtc-0/measured_fps",
            "/sys/class/graphics/fb0/measured_fps"
        )) {
            val raw = sh("cat $p 2>/dev/null", 2L).trim()
            if (raw.isEmpty()) continue
            val v = raw.toDoubleOrNull() ?: continue
            if (v <= 0) continue
            lastMeasuredFps = if (v > 500) v / 1000.0 else v
            return lastMeasuredFps
        }
        lastMeasuredFps = -1.0
        return null
    }

    // gfxinfo：照 SceneBox FpsSampler，按前台应用统计累计渲染帧数，两次差值/时间差 = 真实 FPS
    private var gfxPkg = ""
    private var gfxFrames = -1L
    private var gfxAt = 0L
    private var gfxLastCallAt = 0L
    private var gfxCachedFps = -1.0
    private var lastGfxDiagAt = 0L
    private fun readGfxinfoFps(): Double? {
        val now0 = System.currentTimeMillis()
        // 2 秒采样一次（dumpsys 较贵），窗口内复用缓存
        if (now0 - gfxLastCallAt < 2000L) return gfxCachedFps.takeIf { it > 0 }
        gfxLastCallAt = now0
        val pkg = currentForegroundPkg()
        if (pkg.isEmpty()) {
            if (now0 - lastGfxDiagAt > 10000L) { lastGfxDiagAt = now0; logLine("gfxinfo: 前台包名为空，跳过") }
            gfxCachedFps = -1.0
            return null
        }
        val out = sh("dumpsys gfxinfo " + pkg + " framestats 2>/dev/null | grep -m1 'Total frames rendered'", 5L)
        val frames = Regex("Total frames rendered:\\s*(\\d+)").find(out)?.groupValues?.get(1)?.toLongOrNull()
        if (frames == null) {
            if (now0 - lastGfxDiagAt > 10000L) {
                lastGfxDiagAt = now0
                val raw = sh("dumpsys gfxinfo " + pkg + " 2>/dev/null | head -12", 5L)
                logLine("gfxinfo 未命中 pkg=" + pkg + " out=" + out.trim().take(60) + " raw=" + raw.replace("\n", " | ").take(150))
            }
            gfxCachedFps = -1.0
            return null
        }
        val now = System.currentTimeMillis()
        val fps = if (pkg == gfxPkg && gfxFrames >= 0 && now > gfxAt) {
            (frames - gfxFrames).toDouble() * 1000.0 / (now - gfxAt)
        } else null
        gfxPkg = pkg
        gfxFrames = frames
        gfxAt = now
        gfxCachedFps = fps?.takeIf { it in 0.5..300.0 } ?: -1.0
        return gfxCachedFps.takeIf { it > 0 }
    }

    // timestats：SurfaceFlinger 的 averageFPS，5 秒一次（dumpsys 较贵），读完重置统计窗口
    private var lastTimestatsAt = 0L
    private var lastTimestatsFps = -1.0
    private fun readTimestatsFps(): Double? {
        val now = System.currentTimeMillis()
        if (now - lastTimestatsAt < 5000L) return lastTimestatsFps.takeIf { it > 0 }
        lastTimestatsAt = now
        val out = sh("dumpsys SurfaceFlinger --timestats -dump 2>/dev/null | grep -m1 averageFPS", 4L)
        val v = Regex("averageFPS\\s*=\\s*([\\d.]+)").find(out)?.groupValues?.get(1)?.toDoubleOrNull()
        if (v != null && v > 0) {
            lastTimestatsFps = v
            sh("dumpsys SurfaceFlinger --timestats -clear -enable 2>/dev/null", 2L)
            return v
        }
        lastTimestatsFps = -1.0
        return null
    }

    // ── uprobe 帧率：libgui BufferQueueProducer::queueBuffer（应用提交帧，和 Scene 同口径）──
    private var uprobeHooked = false
    private var uprobeOff = -1L
    private var uprobePkg = ""
    private var uprobeTidAt = 0L
    private var uprobeTids = ""
    private var uprobeLastRead = 0L
    private var uprobeLogAt = 0L
    private var uprobeCached = -1.0

    // 解析 libgui 里 queueBuffer 的文件偏移（ELF 段换算，ROM 变了也能自动算）
    private fun libguiSlotOffset(): Long {
        if (uprobeOff >= 0) return uprobeOff
        val sym = "_ZN7android19BufferQueueProducer11queueBufferEiRKNS_22IGraphicBufferProducer16QueueBufferInputEPNS1_17QueueBufferOutputE"
        val out = sh(
            "LIB=/system/lib64/libgui.so; " +
            "A=\$(readelf -Ws \$LIB 2>/dev/null | awk '\$8==\"" + sym + "\" {print \$2; exit}'); " +
            "[ -z \"\$A\" ] && { echo -1; exit 0; }; " +
            "V=\$((16#\$A)); " +
            "PO=\$(od -An -tu8 -j32 -N8 \$LIB | tr -d ' \\n'); " +
            "PN=\$(od -An -tu2 -j56 -N2 \$LIB | tr -d ' \\n'); " +
            "PE=\$(od -An -tu2 -j54 -N2 \$LIB | tr -d ' \\n'); " +
            "i=0; F=-1; " +
            "while [ \$i -lt \$PN ]; do " +
            "B=\$((PO + i * PE)); " +
            "T=\$(od -An -tu4 -j\$B -N4 \$LIB | tr -d ' \\n'); " +
            "O=\$(od -An -tu8 -j\$((B+8)) -N8 \$LIB | tr -d ' \\n'); " +
            "R=\$(od -An -tu8 -j\$((B+16)) -N8 \$LIB | tr -d ' \\n'); " +
            "Z=\$(od -An -tu8 -j\$((B+32)) -N8 \$LIB | tr -d ' \\n'); " +
            "if [ \"\$T\" = 1 ] && [ \$V -ge \$R ] && [ \$V -lt \$((R+Z)) ]; then F=\$((O + V - R)); break; fi; " +
            "i=\$((i+1)); " +
            "done; echo \$F", 8L).trim()
        uprobeOff = out.toLongOrNull() ?: -1L
        if (uprobeOff < 0) logLine("uprobe: 解析 libgui queueBuffer 偏移失败（readelf 没找到符号）")
        else logLine("uprobe: libgui queueBuffer 偏移=0x" + java.lang.Long.toHexString(uprobeOff))
        return uprobeOff
    }

    // 挂 uprobe（只挂一次，libgui 是全局的；换应用只改 set_event_pid）
    private fun ensureUprobe(): Boolean {
        if (uprobeHooked) return true
        val off = libguiSlotOffset()
        if (off < 0) return false
        val hex = "0x" + java.lang.Long.toHexString(off)
        sh("mount -t tracefs tracefs /sys/kernel/tracing 2>/dev/null; cd /sys/kernel/tracing || exit 0; " +
            "echo 0 > tracing_on 2>/dev/null; echo > uprobe_events 2>/dev/null; " +
            "echo 'p:xyfps /system/lib64/libgui.so:" + hex + "' > uprobe_events", 5L)
        val chk = sh("cat /sys/kernel/tracing/uprobe_events 2>/dev/null", 2L)
        uprobeHooked = chk.contains("xyfps")
        if (uprobeHooked) logLine("uprobe 挂载 OK " + hex) else logLine("uprobe 挂载失败")
        return uprobeHooked
    }

    // 0.35s 窗口内数 queueBuffer 次数 → FPS
    private fun readUprobeFps(): Double? {
        val pkg = activePkg
        if (pkg.isEmpty()) return null
        val now = System.currentTimeMillis()
        if (now - uprobeLastRead < 200L) return uprobeCached.takeIf { it > 0 }
        uprobeLastRead = now
        // 数值以 SurfaceFlinger 的 present 为准（Metric 同源，最接近真正上屏的帧）；
        // daemon（fpsbinder2）在跑时优先读它，零 su 开销
        val daemonFps = readRawFps()
        if (daemonFps != null && daemonFps > 0.5) {
            uprobeCached = daemonFps
            return daemonFps
        }
        // daemon 没数据 → SF --latency（准但重，有 650ms 节流）
        val sfFps = readSfLatencyFps()
        if (sfFps != null && sfFps > 0.5) {
            uprobeCached = sfFps
            return sfFps
        }
        // 最后才用 uprobe（事件驱动、快，但统计口径比 present 略低，只做兜底）
        if (!ensureUprobe()) return null
        if (pkg != uprobePkg || now - uprobeTidAt > 3000L) {
            val pid = sh("pidof " + pkg + " 2>/dev/null", 2L).trim().split(" ").firstOrNull() ?: return null
            uprobeTids = sh("ls /proc/" + pid + "/task 2>/dev/null | tr '\\n' ' '", 2L).trim()
            uprobePkg = pkg
            uprobeTidAt = now
            if (uprobeTids.isNotBlank()) {
                val cnt = uprobeTids.split(" ").count { it.isNotBlank() }
                logLine("uprobe: 目标 " + pkg + " pid=" + pid + " 线程=" + cnt)
            } else {
                logLine("uprobe: " + pkg + " 没读到线程列表")
            }
        }
        if (uprobeTids.isEmpty()) return null
        // 用 trace 行里的时间戳（首帧→末帧）算，不用固定窗口除，避免 ±1 帧就 ±3fps 的误差
        val out = sh("cd /sys/kernel/tracing; " +
            "echo 0 > tracing_on; echo > trace; " +
            "echo \"" + uprobeTids + "\" > set_event_pid 2>/dev/null; " +
            "echo 1 > events/uprobes/xyfps/enable 2>/dev/null; " +
            "echo 1 > tracing_on; sleep 1.0; echo 0 > tracing_on; " +
            // 去重（同一帧多次 queueBuffer 间隔 <2ms 只算一次）+ 最近 1 秒滑动窗口
            // （之前用整段 trace 平均，缓冲里有好几秒数据 → 帧率偏低）
            "awk '/xyfps/ {t=\$4; sub(\":\",\"\",t); if(prev!=\"\" && (t-prev)<0.002) next; prev=t; ts[n++]=t} END {if(n<2){print 0; exit} e=ts[n-1]; s=e-0.3; if(s<0)s=0; c=0; for(i=0;i<n;i++) if(ts[i]>=s) c++; if(c>1 && e>s) printf \"%.2f\", (c-1)/(e-s); else print 0}' trace", 4L)
        val fps = out.trim().toDoubleOrNull() ?: run {
            logLine("uprobe: 计数为空（trace 读取失败）")
            return null
        }
        if (fps <= 0.5) return null
        // 不做平滑：显示的就是这一秒内的实测帧率（平滑会滞后，和实际对不上）
        uprobeCached = fps
        val tn = System.currentTimeMillis()
        if (tn - uprobeLogAt > 5000L) {
            uprobeLogAt = tn
            val latTxt = if (SfStats.latencyMs > 0) String.format("  延迟=%.1fms", SfStats.latencyMs) else ""
            val lowTxt = if (SfStats.onePercentLow > 0) String.format("  1%%low=%.0f", SfStats.onePercentLow) else ""
            val jmTxt = if (SfStats.jankMs > 0) String.format("  jank时长=%.0fms", SfStats.jankMs) else ""
            val maxTxt = if (SfStats.maxFrameMs > 0) String.format("  最大帧=%.1fms", SfStats.maxFrameMs) else ""
            logLine("uprobe: " + String.format("%.1f", fps) + " fps" + latTxt + "  jank=" + SfStats.jank + jmTxt + "  丢帧=" + SfStats.discard + maxTxt + lowTxt)
        }
        return fps
    }

    private fun readDaemonFps(): Double? {
        // 兜底：SurfaceFlinger --latency（真实呈现帧）→ fpsbinder2 → dumpsys
        // 不用 fpsgo（MTK 滑动平均，数值发死，已从数据源里删掉）
        val sf = readSfLatencyFps()
        if (sf != null && sf > 0.5) return sf
        val raw = readRawFps()
        if (raw != null && raw > 0.5) return raw

        // ③ 通用兜底：直接 dumpsys --latency（2 秒节流，避免频繁开 shell）
        val now = System.currentTimeMillis()
        if (now - lastSfFallbackAt > 2000L && !activePkg.isEmpty()) {
            lastSfFallbackAt = now
            try {
                // 从 --list 里挑一个含前台包名的层，直接读 latency
                val lst = sh("dumpsys SurfaceFlinger --list 2>/dev/null | grep -i " + activePkg + " | head -3", 3L)
                for (ln in lst.lines()) {
                    val i0 = ln.indexOf('{')
                    val i1 = ln.indexOf(" parentId=")
                    if (i0 < 0 || i1 <= i0) continue
                    val name = ln.substring(i0 + 1, i1).trim()
                    if (name.isEmpty() || name.contains("ActivityRecord") || name.contains("InputSink")) continue
                    val lat = sh("dumpsys SurfaceFlinger --latency '" + name.replace("'", "'\\''") + "' 2>/dev/null", 3L)
                    if (lat.isNotBlank()) {
                        val v = parseLatencyText(lat)
                        if (v != null && v > 0.5) {
                            lastSfLayer = name
                            return v
                        }
                    }
                }
            } catch (t: Throwable) {}
        }
        // 都没有效值：保留 0（真静止）或 null
        return raw
    }

    private fun readRawFps(): Double? {
        return try {
            val f = File(filesDir, "fps_raw")
            val nowDbg = System.currentTimeMillis()
            fun dbg(msg: String) {
                // 限频：同类问题 10 秒最多写一次
                if (nowDbg - lastRawDbgMs > 10000L) { lastRawDbgMs = nowDbg; logLine(msg) }
            }
            if (!f.exists()) { dbg("fps_raw 不存在（采集未启动或已停）"); return null }
            if (f.length() == 0L) { dbg("fps_raw 为空（采集进程无输出）"); return null }
            val mt = f.lastModified()
            val now = nowDbg
            if (mt != lastRawMtime) {
                lastRawMtime = mt
                lastRawChange = now
            } else if (now - lastRawChange > 3000L) {
                // 3 秒没更新：daemon 可能已死（脚本被删/层失效），交给上层自愈
                dbg("fps_raw 超过3秒未更新（采集进程可能已退出）")
                return null
            }
            val text = f.readText()
            // 简单数值（fpsbinder2 的 timestats 兜底会直接写 "60.00"）
            val simple = text.trim().toDoubleOrNull()
            if (simple != null && simple >= 0.0 && simple < 2000.0) return simple
            // 注意：这里不再用帧间隔推算 panelHz（游戏跑 30 帧时会被算成 30Hz，导致 FPS+ 档位全错）
            parseLatencyText(text)
        } catch (t: Throwable) {
            null
        }
    }

    // 解析 --latency 文本：取最近窗口内的 present 时间戳，帧率 = (n-1)/(末帧-首帧)
    // 这是无偏算法：n 帧之间有 n-1 个间隔，除的是真实跨度而不是窗口长度。
    // 窗口默认 800ms（144Hz 下 128 帧缓存的极限），帧数不足 4 时放宽到 1200ms。
    // 画面静止（最新帧距今 > 1.5s）返回 0。
    // 前台应用（su dumpsys window）
    private fun currentForegroundPkg(): String {
        val wout = sh("dumpsys window displays 2>/dev/null | grep -m1 mCurrentFocus", 2L)
        return Regex("([A-Za-z0-9_.]+)/[A-Za-z0-9_.]+").find(wout)?.groupValues?.get(1) ?: ""
    }

    // ===== ZY 改机型：按应用套用 /data/adb/xy_zy/<pkg>.json =====
    private var zyAppliedPkg = ""
    private var zyBackup = ""   // 套用前的原值：model|brand|manufacturer|soc|socManu

    private fun applyZyModelFor(pkg: String) {
        if (pkg == zyAppliedPkg) return
        // 先恢复上一个应用的原值
        if (zyAppliedPkg.isNotEmpty()) {
            val b = zyBackup
            if (b.isNotEmpty()) {
                val f = b.split("|")
                if (f.size >= 5) {
                    sh("""
                        for kv in "ro.product.model=${f[0]}" "ro.product.brand=${f[1]}" "ro.product.manufacturer=${f[2]}" "ro.soc.model=${f[3]}" "ro.soc.manufacturer=${f[4]}"; do
                          k=${'$'}{kv%%=*}; v=${'$'}{kv#*=}
                          [ -n "${'$'}v" ] && /data/adb/ksud resetprop -n "${'$'}k" "${'$'}v" 2>/dev/null
                        done
                    """, 2L)
                }
            }
            logLine("ZY改机型：离开 " + zyAppliedPkg + "，恢复原值")
            zyAppliedPkg = ""
            zyBackup = ""
        }
        // 读这个应用的配置
        val conf = sh("cat /data/adb/xy_zy/" + pkg + ".json 2>/dev/null", 2L).trim()
        if (conf.isEmpty()) return
        fun field(k: String): String =
            Regex("\"" + k + "\"\\s*:\\s*\"([^\"]*)\"").find(conf)?.groupValues?.get(1) ?: ""
        val model = field("model")
        val brand = field("brand")
        val manu = field("manufacturer")
        val soc = field("soc")
        val socManu = field("socManufacturer")
        if (model.isEmpty() && soc.isEmpty()) return
        // 记原值
        val origModel = sh("getprop ro.product.model", 1L).trim()
        val origBrand = sh("getprop ro.product.brand", 1L).trim()
        val origManu = sh("getprop ro.product.manufacturer", 1L).trim()
        val origSoc = sh("getprop ro.soc.model", 1L).trim()
        val origSocManu = sh("getprop ro.soc.manufacturer", 1L).trim()
        zyBackup = origModel + "|" + origBrand + "|" + origManu + "|" + origSoc + "|" + origSocManu
        val cmd = StringBuilder()
        if (model.isNotEmpty()) {
            cmd.append("/data/adb/ksud resetprop -n ro.product.model '").append(model).append("'; ")
        }
        if (brand.isNotEmpty()) {
            cmd.append("/data/adb/ksud resetprop -n ro.product.brand '").append(brand).append("'; ")
            cmd.append("/data/adb/ksud resetprop -n ro.product.manufacturer '").append(manu.ifEmpty { brand }).append("'; ")
        }
        if (soc.isNotEmpty()) {
            cmd.append("/data/adb/ksud resetprop -n ro.soc.model '").append(soc).append("'; ")
            cmd.append("/data/adb/ksud resetprop -n ro.soc.manufacturer '").append(socManu).append("'; ")
        }
        sh(cmd.toString(), 2L)
        zyAppliedPkg = pkg
        logLine("ZY改机型：" + pkg + " → " + model + (if (soc.isNotEmpty()) " / " + soc else ""))
    }

    // 系统界面/桌面/设置：不参与帧率采集
    private fun isSystemUiPackage(pkg: String): Boolean {
        if (pkg.startsWith("com.android.systemui")) return true
        if (pkg.startsWith("com.android.settings")) return true
        if (pkg.startsWith("com.android.permissioncontroller")) return true
        if (pkg.startsWith("com.android.packageinstaller")) return true
        val launchers = listOf(
            "com.miui.home", "com.android.launcher", "com.google.android.apps.nexuslauncher",
            "com.oppo.launcher", "com.oplus.launcher", "com.coloros.launcher",
            "com.huawei.android.launcher", "com.hihonor.android.launcher",
            "com.vivo.launcher", "com.bbk.launcher2", "com.sec.android.app.launcher"
        )
        return launchers.any { pkg == it || pkg.startsWith(it + ".") }
    }

    private fun refreshLayer() {
        val now = System.currentTimeMillis()
        // 合并成一次 sh（一个 su 进程，减少开锁开销）
        val combined = sh("dumpsys activity activities 2>/dev/null | grep -m1 topResumedActivity; echo '===SFL==='; dumpsys SurfaceFlinger --list 2>/dev/null", 3L)
        val parts = combined.split("===SFL===")
        val actOut = parts.getOrNull(0) ?: ""
        val out = parts.getOrNull(1) ?: ""
        if (activePkg.isEmpty() || now - lastPkgRefresh > 3000L) {
            lastPkgRefresh = now
            val m = Regex("([A-Za-z0-9_.]+)/[A-Za-z0-9_.]+").find(actOut)
            if (m != null) activePkg = m.groupValues[1]
            // ZY 改机型：目标游戏在前台时套用配置，切走就恢复
            if (activePkg.isNotEmpty()) applyZyModelFor(activePkg)
        }
        // 任何前台 App 都采集（不再用游戏白名单限制，否则小厂游戏/模拟器一律不显示）
        if (activePkg.isEmpty()) {
            layerName = null
            stopDaemon()
            return
        }
        // 系统界面不采集：通知栏/状态栏/桌面/设置这些没有“帧率”可看，
        // 采了只会显示一堆 4~60 的假值（之前日志里那些乱跳就是它们）
        if (isSystemUiPackage(activePkg)) {
            if (layerName != null) logLine("前台是系统界面（" + activePkg + "），停止采集")
            layerName = null
            stopDaemon()
            return
        }
        val scored = ArrayList<Pair<String, Int>>()
        for (l in out.lines()) {
            val i = l.indexOf('{')
            val j = l.indexOf(" parentId=")
            if (i < 0 || j <= i) continue
            val n = l.substring(i + 1, j).trim()
            if (!n.contains("#")) continue
            if (n.contains("ActivityRecord") || n.contains("InputSink") ||
                n.contains("animation-leash") || n.contains("Surface(name=") ||
                n.contains("Background for ") || n.contains("BackgroundFor")) continue
            // 排除 WebView / 广告 / 悬浮窗类层（很多游戏的 WebViewActivity 层读不到帧）
            if (n.contains("WebView") || n.contains("webview") ||
                n.contains("Splash") || n.contains("Popup") || n.contains("Toast")) continue
            // 注意：BLAST 层带 hex 前缀（如 af8c923 SurfaceView[...](BLAST)）但可读，
            // 不能按 hex 排除（之前错误排除导致选 VRI 层读不到数据）
            // 强约束：只认前台应用自己的层，避免选中壁纸/系统动画层算出假帧率
            if (activePkg.isNotEmpty() && !n.contains(activePkg)) continue
            // 排除系统/桌面层：否则会读到恒 120 的合成层（显示偏高）
            if (n.contains("com.android.systemui") || n.contains("com.miui.home") ||
                n.contains("com.oppo.launcher") || n.contains("com.huawei.android.launcher") ||
                n.contains("com.android.launcher") || n.contains("com.google.android.apps.nexuslauncher") ||
                n.contains("StatusBar") || n.contains("NavigationBar") || n.contains("NotificationShade")) continue
            var sc = 0
            if (n.contains("SurfaceView")) sc += 100
            // 游戏真正出帧的是带 (BLAST) 后缀的那个 SurfaceView 层
            if (n.contains("(BLAST)")) sc += 60
            scored.add(n to sc)
        }
        if (scored.isEmpty()) {
            // 兜底：严格规则没匹配到（Android 16/17 层名可能变化）→ 宽松匹配含包名的层
            val loose = ArrayList<String>()
            for (l in out.lines()) {
                val i = l.indexOf('{')
                val j = l.indexOf(" parentId=")
                if (i < 0 || j <= i) continue
                val n = l.substring(i + 1, j).trim()
                if (activePkg.isNotEmpty() && n.contains(activePkg) && n.contains("#") &&
                    !n.contains("ActivityRecord") && !n.contains("InputSink") &&
                    !n.contains("Background for ") && !n.contains("BackgroundFor")) {
                    loose.add(n)
                }
            }
            if (loose.isNotEmpty()) {
                candidates = loose
                candIdx = 0
                failCount = 0
                layerName = loose.first()
                return
            }
            // 三级兜底：任意 SurfaceView / BLASTBufferQueue / 任意带 # 的层
            val anyLayer = ArrayList<String>()
            for (l in out.lines()) {
                val i = l.indexOf('{')
                val j = l.indexOf(" parentId=")
                if (i < 0 || j <= i) continue
                val n = l.substring(i + 1, j).trim()
                if (!n.contains("#")) continue
                if (n.contains("ActivityRecord") || n.contains("InputSink") ||
                    n.contains("animation-leash") || n.contains("Background for ") ||
                    n.contains("BackgroundFor") || n.contains("Wallpaper")) continue
                anyLayer.add(n)
            }
            // 优先 SurfaceView / BLAST
            val preferred = anyLayer.filter { it.contains("SurfaceView") || it.contains("BLAST") }
            val pool = if (preferred.isNotEmpty()) preferred else anyLayer
            if (pool.isNotEmpty()) {
                candidates = pool
                candIdx = 0
                failCount = 0
                // 优先取「最后一个」（z-order 最高的通常是前台 App 的层）
                layerName = pool.lastOrNull() ?: pool.first()
                return
            }
            candidates = emptyList()
            layerName = null
            // 选不到层：保留采集进程（稍后会重试），但标记为不可用，UI 显示 "--"
            try { java.io.File(filesDir, "fps_raw").writeText("--") } catch (t: Throwable) {}
            return
        }
        scored.sortByDescending { it.second }
        candidates = scored.map { it.first }
        candIdx = 0
        failCount = 0
        layerName = candidates.firstOrNull()
    }

    // 主动探测其它候选层，找出真正在出帧的那一层（只在当前层疑似静止时用）
    private fun probeLayer(maxTry: Int): String? {
        if (candidates.size <= 1) return null
        var tried = 0
        // 放宽：更多候选 + 更长窗口（部分机型 --latency 较慢）
        val deadline = System.currentTimeMillis() + 2500L
        for (n in candidates) {
            if (n == layerName) continue
            if (tried >= maxTry) break
            if (System.currentTimeMillis() > deadline) break
            tried++
            val lat = sh("dumpsys SurfaceFlinger --latency '$n' 2>/dev/null", 3L)
            if (latestFrameAge(lat) < 800_000_000L) return n
        }
        return null
    }

    // 解析 --latency 输出里最新一帧距今多久（ns）
    private fun latestFrameAge(out: String): Long {
        if (out.isBlank()) return Long.MAX_VALUE
        var maxT = 0L
        val lines = out.lines()
        for (k in 1 until lines.size) {
            val line = lines[k]
            if (line.isBlank()) continue
            val parts = line.split('\t')
            if (parts.size < 2) continue
            val v = parts[1].trim().toLongOrNull() ?: continue
            if (v <= 0L || v == Long.MAX_VALUE) continue
            if (v > maxT) maxT = v
        }
        if (maxT == 0L) return Long.MAX_VALUE
        return System.nanoTime() - maxT
    }

    // FPS+ 冻结：与帧率数据无关，按钮一开就执行（原先写在 fpsRaw!=null 分支里，daemon 没数据时永远不生效）
    // 深度冻结：pm hide + disable-user + force-stop + stop-app + kill -STOP（含 :ui/:cache 子进程）
    private fun applyFpsFreeze() {
        val fpOn = try {
            getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
        } catch (t: Throwable) {
            false
        }
        if (fpOn && !fpsFrozen) {
            fpsFrozen = true
            sh("PKGS=\"com.oplus.games com.heytap.gamespace com.nearme.gamecenter com.xiaomi.joyose com.miui.securitycenter\"; " +
               "for pkg in \$PKGS; do " +
               "pm hide --user 0 \$pkg >/dev/null 2>&1; pm disable-user --user 0 \$pkg >/dev/null 2>&1; " +
               "am force-stop \$pkg >/dev/null 2>&1; cmd activity stop-app \$pkg >/dev/null 2>&1; " +
               "for pid in \$(pidof \$pkg 2>/dev/null) \$(ps -A -o PID,ARGS 2>/dev/null | grep \"[c]\${pkg}\" | awk '{print \$1}'); do " +
               "kill -STOP \$pid 2>/dev/null; echo \$pid >> ${xyFlagRoot}/fps_frozen; done; done", 20L)
            logLine("FPS+ 开启，已深度冻结系统游戏助手/云控")
        } else if (!fpOn && fpsFrozen) {
            fpsFrozen = false
            sh("PKGS=\"com.oplus.games com.heytap.gamespace com.nearme.gamecenter com.xiaomi.joyose com.miui.securitycenter\"; " +
               "for pkg in \$PKGS; do pm enable --user 0 \$pkg >/dev/null 2>&1; pm unhide --user 0 \$pkg >/dev/null 2>&1; am force-stop \$pkg >/dev/null 2>&1; done; " +
               "[ -f ${xyFlagRoot}/fps_frozen ] && while read pid; do kill -CONT \$pid 2>/dev/null; done < ${xyFlagRoot}/fps_frozen; rm -f ${xyFlagRoot}/fps_frozen", 20L)
            logLine("FPS+ 关闭，已解冻系统游戏助手/云控")
        }
    }

    // 卡顿率与帧耗时分位（照 SceneBox FpsSampler.frameStats），10 秒记一次
    private var lastJankAt = 0L
    private fun logFrameStats() {
        val now = System.currentTimeMillis()
        if (now - lastJankAt < 10000L) return
        lastJankAt = now
        val pkg = currentForegroundPkg()
        if (pkg.isEmpty()) return
        val out = sh("dumpsys gfxinfo " + pkg + " 2>/dev/null", 6L)
        if (out.isBlank()) return
        val jank = Regex("Janky frames:\\s*(\\d+)\\s*\\(([\\d.]+)%\\)").find(out)
        fun pct(n: Int): String =
            Regex(n.toString() + "(th|st|nd|rd) percentile:\\s*(\\d+)ms").find(out)?.groupValues?.get(2) ?: "-"
        if (jank != null) {

            logLine("帧统计 " + pkg + " 卡顿=" + jank.groupValues[2] + "% p50=" + pct(50) + "ms p90=" + pct(90) + "ms p99=" + pct(99) + "ms")
        }
    }

    private fun tick() {
        try {
            applyFpsFreeze()
            if (layerName == null || System.currentTimeMillis() - lastLayerRefresh > 5000L) {
                lastLayerRefresh = System.currentTimeMillis()
                refreshLayer()
                val ln = layerName
                // 只在层名变化时启停 daemon；同名层重建后 --latency 仍按名字查得到
                // measured_fps 不可用就起 native daemon：它给的是逐帧时间戳，比 timestats 的全局平均准
                if (ln != null && ln != daemonLayer && readMeasuredFps() == null) startDaemon(ln)
            }
            // 轻量前台检测（切游戏/进游戏才重扫层）：dumpsys window 比 activity 轻
            try {
                val wnow = System.currentTimeMillis()
                if (wnow - lastPkgRefresh > 4000L) {
                    lastPkgRefresh = wnow
                    val newPkg = currentForegroundPkg()
                    if (newPkg.isNotEmpty() && newPkg != activePkg) {
                        activePkg = newPkg
                        layerName = null   // 切游戏 → 重扫层
                    }
                }
            } catch (t: Throwable) {}
            // 唯一数据源：SurfaceFlinger present 时间戳（帧真正上屏的时刻）
            // fps_raw 文件长时间不更新（>2.5 秒）→ 层失效，强制重扫
            try {
                val fRaw = File(filesDir, "fps_raw")
                if (fRaw.exists() && System.currentTimeMillis() - fRaw.lastModified() > 2500L) {
                    layerName = null
                    lastLayerRefresh = 0L
                    fRaw.delete()
                    logLine("fps_raw 超时未更新，强制重扫层")
                }
            } catch (t: Throwable) {}
            refreshPanelHz()   // 保证 panelHz 是真实刷新率（不用帧间隔推算）
            // 帧率数据源（按准度）：
            //   ① uprobe：libgui queueBuffer，应用提交帧（和 Scene 同口径，最准）
            //   ② measured_fps：内核节点（部分高通）
            //   ③ daemon/fpsbinder2：SurfaceFlinger 逐帧 present
            //   ④ dumpsys latency 兜底
            // fpsgo（MTK 滑动平均、数值发死）/ timestats（全局平均）/ gfxinfo（SurfaceView 无数据）已删除
            val uFps = readUprobeFps()
            val mFps = if (uFps == null) readMeasuredFps() else null
            val bFps = if (uFps == null && mFps == null) readRawFps() else null
            val dFps = if (uFps == null && mFps == null && bFps == null) readDaemonFps() else null
            val fpsRaw0 = uFps ?: mFps ?: bFps ?: dFps
            val srcNow = when {
                uFps != null -> "uprobe(应用提交帧)"
                mFps != null -> "measured_fps"
                bFps != null -> "daemon(fpsbinder2 逐帧)"
                dFps != null -> "dumpsys latency"
                else -> "none"
            }
            if (srcNow != lastFpsSrc) {
                lastFpsSrc = srcNow
                logLine("fps 数据源 -> " + srcNow)
            }
            logFrameStats()
            // 异常值过滤：超过面板刷新率 10% 视为选错层/合成层，直接丢弃
            val fpsRaw = if (fpsRaw0 != null && panelHz > 0.0 && fpsRaw0 > panelHz * 1.10) {
                logLine("丢弃异常帧率 " + String.format("%.1f", fpsRaw0) + "（面板 " + String.format("%.0f", panelHz) + "Hz）")
                null
            } else fpsRaw0
            if (fpsRaw == null) {
                // daemon 刚启动的 2 秒内不算失败（文件还没写出来）
                if (System.currentTimeMillis() - daemonStartedAt < 2000L) {
                    // 宽限期内，跳过自愈
                } else {
                // 文件缺失或解析失败（层已失效 / daemon 没起来）→ 自愈
                failCount++
                if (failCount >= 3) {
                    failCount = 0
                    // 直接强制下一轮重新扫全部图层（层 id 可能已变）
                    layerName = null
                    lastLayerRefresh = 0L
                }
                }
                // 读不到：保持上次值（防闪烁），持续 3 秒（约 10 次）无数据才显示 --
                if (failCount < 20) {
                    // 保持上次显示（采集刚启动/层刚重建时留足 8 秒，别急着显示 --）
                } else {
                    showFps(0.0, reading = false)
                }
            } else {
                failCount = 0
                if (fpsRaw < 0.5) {
                    // 短暂 0（画面静止/层重建）→ 保持上一个值，别闪 0.0
                    // 持续 0 超过约 1.6 秒（4 次）才显示 0.0
                    idleCount++
                    if (idleCount >= 4) showFps(0.0, reading = true)
                    if (idleCount >= 3 && System.currentTimeMillis() - lastProbe > 2000L) {
                        lastProbe = System.currentTimeMillis()
                        val alt = probeLayer(10)
                        if (alt != null) {
                            layerName = alt
                            startDaemon(alt)
                            idleCount = 0
                        } else {
                            lastProbe = System.currentTimeMillis() + 8000L
                        }
                    }
                } else {
                    idleCount = 0
                }
                // 换游戏/切应用：重置 FPS+ 状态（避免旧游戏的绑核/频率残留）
                if (activePkg != lastPkg) {
                    lastPkg = activePkg
                    fpsPlusBoosted = false
                    fpsPlusLow = 0
                    fpsPlusHigh = 0
                    fpsHist.clear()
                    fpsBindStarted = false
                    refreshPkg = ""
                    sh("pkill -f fps_bind.sh 2>/dev/null; pkill -x fpsbind 2>/dev/null", 1L)
                }
                // 进入游戏：把屏幕刷新率拉到设备最高
                if (isGamePkg(activePkg) && refreshPkg != activePkg) {
                    refreshPkg = activePkg
                    // 解析 DisplayModeRecord 找最高 fps 的 sfModeId（小鱼儿同款）
                    val modes = sh("dumpsys display 2>/dev/null | grep DisplayModeRecord", 2L)
                    var bestSf = ""
                    var bestHz = 0
                    for (line in modes.lines()) {
                        val f = Regex("fps=([0-9.]+)").find(line)?.groupValues?.get(1) ?: continue
                        val sf = Regex("sfModeId=([0-9]+)").find(line)?.groupValues?.get(1) ?: ""
                        val fi = f.split(".")[0].toIntOrNull() ?: continue
                        if (fi > bestHz) { bestHz = fi; bestSf = sf }
                    }
                    if (bestSf.isNotEmpty()) {
                        // 关键：直接调 SurfaceFlinger 切模式（settings 不够）
                        sh("service call SurfaceFlinger 1035 i32 " + bestSf + " >/dev/null 2>&1", 1L)
                    }
                    if (bestHz > 0) {
                        sh("settings put system peak_refresh_rate " + bestHz + ".0; " +
                           "settings put system min_refresh_rate " + bestHz + ".0; " +
                           "settings put system user_refresh_rate " + bestHz + "; " +
                           "settings put secure miui_refresh_rate " + bestHz, 1L)
                    }
                    logLine("刷新率切换到 " + bestHz + "Hz（sfModeId=" + bestSf + "）")
                }
                // 合理性检查：游戏前台却恒定 >90 且几乎不变 → 可能读错层（系统合成层）
                if (isGamePkg(activePkg) && fpsRaw > 90f && Math.abs(fpsRaw - lastShown) < 1f) {
                    suspiciousHigh++
                    if (suspiciousHigh == 10) {
                        logLine("帧率恒定 " + fpsRaw.toInt() + "（>90）且不变，疑似选中系统合成层：" + (layerName ?: "?"))
                    }
                } else {
                    suspiciousHigh = 0
                }
                // 持续 0（层重建/切帧率后旧层失效）→ 强制重扫层自愈
                if (fpsRaw <= 0.5) {
                    zeroCount++
                    if (zeroCount >= 25) {   // 约 1 秒
                        zeroCount = 0
                        layerName = null
                        lastLayerRefresh = 0L
                        logLine("持续0，强制重扫层")
                    }
                } else {
                    zeroCount = 0
                }
                showFps(fpsRaw, reading = true)
                // FPS+ 开启 + 游戏 → 常驻 fpsbind（掉帧重绑）
                if (!fpsBindStarted && isGamePkg(activePkg)) {
                    val fpOn = try { getSharedPreferences("settings", 0).getBoolean("fps_plus", false) } catch (t: Throwable) { false }
                    if (fpOn) {
                        fpsBindStarted = true
                        startCpuBind()
                        logLine("FPS+ 开启，fpsbind 常驻监听")
                    }
                }
                // CPU 频率采样（每 5 秒）：各簇当前频率 / 上限频率
                try {
                    val nowC = System.currentTimeMillis()
                    if (nowC - lastCpuSampleMs > 10000L && isGamePkg(activePkg)) {
                        lastCpuSampleMs = nowC
                        val cur = sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do echo -n \$(cat \$p/scaling_cur_freq 2>/dev/null)/; done", 3L).trim()
                        val mx = sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do echo -n \$(cat \$p/scaling_max_freq 2>/dev/null)/; done", 3L).trim()
                        logLine("CPU频率 cur=" + cur + " max=" + mx)
                    }
                } catch (t: Throwable) {}
                // 绑核守护存活自愈：每 10 秒查一次 system_bg，没了就重新拉起
                try {
                    val nowB = System.currentTimeMillis()
                    if (nowB - lastBindCheckMs > 20000L && isGamePkg(activePkg)) {
                        lastBindCheckMs = nowB
                        val fpOnB = getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
                        if (fpOnB && fpsBindStarted && sh("pidof system_bg 2>/dev/null", 3L).trim().isEmpty()) {
                            logLine("system_bg 已退出，重新拉起绑核")
                            fpsBindStarted = false
                        }
                    }
                } catch (t: Throwable) {}
                maybeFpsPlusBoost(fpsRaw)
                // 自适应调频（FPS+ 开启 + 游戏 + 未 boost 时）
                try {
                    val fpOnA = getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
                    if (fpOnA && isGamePkg(activePkg) && !fpsPlusBoosted) adaptiveFreq(fpsRaw)
                } catch (t: Throwable) {}
                val nowT = System.currentTimeMillis()
                if (nowT - lastStatLog > 5000L) {
                    lastStatLog = nowT
                    logLine("fps=${String.format("%.1f", fpsRaw)} 层=${layerName ?: "-"} 面板=${String.format("%.0f", panelHz)}Hz fpsPlus=${fpsPlusBoosted} 绑核通道=${bindChannel}")
                }
            }
        } catch (t: Throwable) {
            logLine("tick 异常: " + t)
        }
        try { executor?.schedule({ tick() }, 50L, TimeUnit.MILLISECONDS) } catch (t: Throwable) {}  // 50ms 节拍（精度不变，CPU 更低）
    }

    // ===== 日志：帧率 + FPS+ 全链路 =====
    private var lastStatLog = 0L
    private fun logLine(msg: String) {
        try {
            val f = File(filesDir, "帧率日志.txt")
            if (f.length() > 512 * 1024) f.writeText("")
            f.appendText(
                java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
                    .format(java.util.Date()) + " " + msg + "\n"
            )
        } catch (t: Throwable) {}
    }

    // ===== FPS+：按实时帧率调节 CPU/GPU 频率 =====
    private var lastBoost = 0L
    private var fpsPlusLow = 0
    private var fpsPlusHigh = 0
    private var fpsPlusBoosted = false
    @Volatile private var panelHz = 0.0
    private var panelHzAt = 0L
    private var lastFpsgoAt = 0L
    private var lastSfFallbackAt = 0L
    private var lastSfLayer: String? = null

    // 真实屏幕刷新率（来自 dumpsys display，10 秒缓存）；读不到退回 120
    private fun refreshPanelHz() {
        val now = System.currentTimeMillis()
        if (now - panelHzAt < 10000L && panelHz > 0.0) return
        panelHzAt = now
        try {
            val out = sh("dumpsys display 2>/dev/null | grep -m1 -o 'renderFrameRate [0-9.]*'", 2L)
            val v = Regex("[0-9.]+").find(out)?.value?.toDoubleOrNull()
            if (v != null && v in 24.0..240.0) { panelHz = v; return }
        } catch (t: Throwable) {}
        try {
            val out2 = sh("dumpsys display 2>/dev/null | grep -m1 -o 'fps=[0-9.]*'", 2L)
            val v2 = Regex("[0-9.]+").find(out2)?.value?.toDoubleOrNull()
            if (v2 != null && v2 in 24.0..240.0) { panelHz = v2; return }
        } catch (t: Throwable) {}
        if (panelHz <= 0.0) panelHz = 120.0
    }
    private val fpsHist = ArrayDeque<Double>()

    private fun isGamePkg(pkg: String): Boolean {
        if (pkg.isEmpty()) return false
        return pkg.startsWith("com.tencent.tmgp.") || pkg.startsWith("com.tencent.ig") ||
            pkg.startsWith("com.tencent.rmcn") ||   // 三角洲行动
            pkg.startsWith("com.pubg.") || pkg.startsWith("com.miHoYo.") ||
            pkg.startsWith("com.mihoyo.") || pkg.startsWith("com.netease.") ||
            pkg.startsWith("com.kurogame.") || pkg.startsWith("com.papegames.") ||
            pkg.startsWith("com.garena.") || pkg.startsWith("com.supercell.") ||
            pkg.startsWith("com.riotgames.") || pkg.startsWith("com.activision.") ||
            pkg.startsWith("com.ea.") || pkg.startsWith("com.gameloft.") ||
            pkg.startsWith("com.pwrd.") || pkg.startsWith("com.rekoo.") ||
            pkg.startsWith("com.vng.") || pkg.startsWith("com.levelinfinite.") ||
            pkg.startsWith("com.mojang.") || pkg.startsWith("com.epicgames.")
    }

    // native 绑核守护（proc connector，毫秒级），按帧率启停
    private var fpsBindPkg = ""
    // 线程亲和：fpsbind（proc connector，毫秒级）+ shell 循环兜底
    private fun startCpuBind() {
        logLine("startCpuBind 进入 pkg=" + activePkg)
        if (!isGamePkg(activePkg)) { logLine("绑核：非游戏包，跳过"); return }
        // 自适应分核（通用）：优先用内核 cpu_capacity（真实算力），没有再用 cpufreq 频率
        // 步骤：① 每核 capacity ② 相同 capacity/频率合并成一档 ③ 按算力升序分成 small/mid/big
        // 注意：big 只取最高一档（避免把 X4m/A720 混进大核），small 取最低一档
        val capsOut = sh("for c in /sys/devices/system/cpu/cpu[0-9]*/cpu_capacity; do [ -f \$c ] && echo \"\$(dirname \$c | sed 's#.*/cpu##') \$(cat \$c)\"; done 2>/dev/null", 2L)
        var big = ""
        var mid = ""
        var small = ""
        val capMap = LinkedHashMap<Int, Int>()   // cpu -> capacity
        for (line in capsOut.lines()) {
            val p = line.trim().split(" ")
            if (p.size < 2) continue
            val cpu = p[0].toIntOrNull() ?: continue
            val cap = p[1].toIntOrNull() ?: continue
            if (cap > 0) capMap[cpu] = cap
        }
        if (capMap.size >= 2) {
            // 按 capacity 分档（相同 capacity 归为同一档）
            val byCap = capMap.entries.groupBy({ it.value }, { it.key }).toSortedMap()
            val tiers = byCap.values.map { it.sorted().joinToString(",") }.toMutableList()
            small = tiers.first()
            big = tiers.last()
            mid = if (tiers.size >= 3) tiers.subList(1, tiers.size - 1).joinToString(",") else big
            logLine("绑核(capacity): 档位=" + byCap.keys.joinToString("/") + " small=" + small + " mid=" + mid + " big=" + big)
        }
        if (big.isEmpty() || small.isEmpty()) {
            // 回退：按 cpufreq max_freq 分档（相同频率合并）
            val policies = sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do m=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); c=\$(cat \$p/affected_cpus 2>/dev/null); [ -n \"\$m\" ] && echo \"\$m|\$c\"; done", 2L)
            val freqTiers = LinkedHashMap<Long, MutableList<String>>()
            for (line in policies.lines()) {
                val parts = line.trim().split("|", limit = 2)
                if (parts.size < 2) continue
                val m = parts[0].toLongOrNull() ?: continue
                val cpus = parts[1].trim().split(" ").filter { it.isNotBlank() }
                freqTiers.getOrPut(m) { ArrayList() }.addAll(cpus)
            }
            if (freqTiers.size >= 2) {
                val sorted = freqTiers.entries.sortedBy { it.key }
                fun merge(list: List<Map.Entry<Long, MutableList<String>>>): String =
                    list.flatMap { it.value }.distinct().sorted().joinToString(",")
                small = merge(listOf(sorted.first()))
                big = merge(listOf(sorted.last()))
                mid = if (sorted.size >= 3) merge(sorted.subList(1, sorted.size - 1)) else big
                logLine("绑核(freq): 档位=" + sorted.map { it.key }.joinToString("/") + " small=" + small + " mid=" + mid + " big=" + big)
            }
            if (big.isEmpty() || small.isEmpty()) {
                logLine("绑核：无法识别核心结构(读到 capacity=" + capMap.size + " freqTiers=" + freqTiers.size + ")")
                return
            }
        }
        // 双通道：eBPF 优先（AppOpt），不支持则走 netlink（fpsbind）
        val hasEbpf = sh("ls /sys/fs/bpf >/dev/null 2>&1 && ls /sys/kernel/btf/vmlinux >/dev/null 2>&1 && echo yes", 6L).trim() == "yes"
        logLine("绑核：hasEbpf=" + hasEbpf)
        if (!hasEbpf) {
            // netlink 通道（fpsbind）
            val fb = File(filesDir, "fpsbind")
            if (!fb.exists()) {
                try { assets.open("fpsbind").use { i -> fb.outputStream().use { i.copyTo(it) } } } catch (t: Throwable) {}
            }
            if (fb.exists() && fb.length() > 10000) {
                fb.setExecutable(true)
                sh("pkill -x fpsbind 2>/dev/null; chmod 755 " + fb.absolutePath + "; setsid " + fb.absolutePath + " " + big + " " + small + " " + mid + " " + activePkg + " >> " + filesDir.absolutePath + "/fpsbind.log 2>&1 &", 2L)
                bindChannel = "netlink"; logLine("绑核通道=netlink(fpsbind) big=" + big + " mid=" + mid + " small=" + small)
            }
            return
        }
        // 提取 AppOpt
        val bin = File(filesDir, "system_bg")
        val ebpf = File(filesDir, "AppOpt-ebpf")
        try {
            if (!bin.exists() || bin.length() < 100000) assets.open("system_bg").use { i -> bin.outputStream().use { i.copyTo(it) } }
            if (!ebpf.exists() || ebpf.length() < 3000) assets.open("AppOpt-ebpf").use { i -> ebpf.outputStream().use { i.copyTo(it) } }
        } catch (t: Throwable) { logLine("AppOpt 提取失败: " + t); return }
        bin.setExecutable(true); ebpf.setReadable(true)
        // 生成自适应 applist.conf（精细绑核）：
        //   AppOpt 的多条匹配规则会取【并集】，所以不能写 {*} 兜底，否则所有线程都会带上兜底核
        //   base = mid（未匹配线程：GC/IO/网络杂项 → 中核）
        //   主线程：comm 是包名截断，用包名尾段匹配 → 大核
        //   渲染/音频按线程名区分
        val pkgTail = activePkg.substringAfterLast(".").ifBlank { activePkg }
        val conf = File(filesDir, "applist.conf")
        conf.writeText("# 自适应分核: big=" + big + " mid=" + mid + " small=" + small + "\n" +
            activePkg + "=" + mid + "\n" +   // 自适应：未匹配线程走中核
            activePkg + "{*" + pkgTail + "*}" + "=" + big + "\n" +
            activePkg + "{*Render*}" + "=" + big + "\n" +
            activePkg + "{*render*}" + "=" + big + "\n" +
            activePkg + "{*GL*}" + "=" + big + "\n" +
            activePkg + "{*gfx*}" + "=" + big + "\n" +
            activePkg + "{*Gfx*}" + "=" + big + "\n" +
            activePkg + "{*Unity*}" + "=" + big + "\n" +
            activePkg + "{*unity*}" + "=" + big + "\n" +
            activePkg + "{*main*}" + "=" + big + "\n" +
            activePkg + "{*Main*}" + "=" + big + "\n" +
            activePkg + "{*Script*}" + "=" + mid + "\n" +
            activePkg + "{*Audio*}" + "=" + small + "\n" +
            activePkg + "{*audio*}" + "=" + small + "\n" +
            activePkg + "{*Net*}" + "=" + small + "\n" +
            activePkg + "{*net*}" + "=" + small + "\n" +
            activePkg + "{*binder*}" + "=" + small + "\n" +
            activePkg + "{*Binder*}" + "=" + small + "\n")
        // 激进：开启内核 sched_boost（提升游戏线程调度优先级）
        sh("[ -f /proc/sys/kernel/sched_boost ] && echo 1 > /proc/sys/kernel/sched_boost 2>/dev/null; " +
           "[ -f /sys/kernel/debug/sched_features ] && echo NO_PLAN_IDLE > /sys/kernel/debug/sched_features 2>/dev/null; true", 1L)
        logLine("激进绑核：sched_boost=1")
        // 调速器（骁龙/天玑自适应）：sugov_ext（MTK 平滑）/ schedutil（高通）
        sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do av=\$(cat \$p/scaling_available_governors 2>/dev/null); " +
           "case \"\$av\" in *sugov_ext*) echo sugov_ext > \$p/scaling_governor 2>/dev/null ;; " +
           "*schedutil*) echo schedutil > \$p/scaling_governor 2>/dev/null ;; esac; done", 1L)
        // 写 AppOpt.json（cpuset 名改系统风格，防检测）
        try {
            File(filesDir, "AppOpt.json").writeText(
                "{\n  \"mode\": 0,\n  \"check_interval\": 5,\n  \"cpuset_name\": \"h-top\",\n  \"config_file\": \"" + conf.absolutePath + "\",\n  \"web_enable\": false\n}"
            )
        } catch (t: Throwable) {}
        // 启动 AppOpt（eBPF 事件驱动，常驻）
        sh("pkill -x system_bg 2>/dev/null; pkill -x AppOpt 2>/dev/null; chmod 755 " + bin.absolutePath + " " + ebpf.absolutePath + "; cd " + filesDir.absolutePath + "; setsid " + bin.absolutePath + " -c " + conf.absolutePath + " -s 5 </dev/null >> " + filesDir.absolutePath + "/system.log 2>&1 &", 3L)
        bindChannel = "eBPF"; logLine("绑核通道=eBPF big=" + big + " mid=" + mid + " small=" + small + " pkg=" + activePkg)
        // RT 优先级（学 AsoulOpt）：只给渲染/主循环线程设 SCHED_FIFO 90，音频/网络/binder 一律不碰
        Thread {
            try {
                Thread.sleep(1500)
                val pid0 = sh("pidof " + activePkg + " 2>/dev/null | tr ' ' '\\n' | head -1", 6L).trim()
                if (pid0.isEmpty()) return@Thread
                sh("P=" + pid0 + "; for t in /proc/\$P/task/*; do " +
                   "T=\${t##*/}; C=\$(cat \$t/comm 2>/dev/null); " +
                   "case \"\$C\" in " +
                   "*RenderThread*|*UnityMain*|*UnityGfx*|*SCERender*|*SHPD*|*Mainloop*|*DummyMain*|*Main*|*Rendering*) " +
                   "chrt -f 90 \$T >/dev/null 2>&1 ;; " +
                   "esac; done", 4L)
                logLine("RT 优先级已设置(SCHED_FIFO 90): 渲染/主循环线程")
            } catch (t: Throwable) {}
        }.start()
        // 把绑核守护自己的输出（system.log）带进帧率日志，便于定位它为什么没绑
        Thread {
            try {
                Thread.sleep(2500)
                val f = java.io.File(filesDir, "system.log")
                val alive = sh("pidof system_bg 2>/dev/null", 6L).trim().isNotEmpty()
                if (f.exists()) {
                    val tail = f.readLines().takeLast(6).joinToString(" | ")
                    logLine("system_bg 存活=" + alive + " 日志: " + if (tail.isBlank()) "(空)" else tail)
                } else {
                    logLine("system_bg 存活=" + alive + " 无 system.log")
                }
            } catch (t: Throwable) {}
        }.start()
        // 绑核结果校验：把主线程和渲染类线程实际落在哪几颗核写进日志（3 秒后读，给守护进程时间生效）
        Thread {
            try {
                Thread.sleep(3000)
                val pid = sh("pidof " + activePkg + " 2>/dev/null | tr ' ' '\\n' | head -1", 1L).trim()
                if (pid.isEmpty()) return@Thread
                val r = sh("P=" + pid + "; " +
                    "echo -n 'main:'; grep -m1 Cpus_allowed_list /proc/\$P/status 2>/dev/null | awk '{print \$2}'; " +
                    "for t in /proc/\$P/task/*; do C=\$(cat \$t/comm 2>/dev/null); " +
                    "case \"\$C\" in *Render*|*render*|*GL*|*Unity*|*main*|*SurfaceView*) " +
                    "echo -n \"\$C:\"; grep -m1 Cpus_allowed_list \$t/status 2>/dev/null | awk '{print \$2}';; " +
                    "esac; done | head -10", 3L)
                val summary = r.lines().filter { it.contains(":") && it.contains("-") }
                    .joinToString(" | ") { it.replace("Cpus_allowed_list:", "").trim() }
                if (summary.isNotEmpty()) logLine("绑核结果: " + summary)
            } catch (t: Throwable) {}
        }.start()
    }

    // "4-7" → "f0"
    private fun cpusToMask(cpus: String): String {
        var mask = 0L
        for (part in cpus.split(",")) {
            val p = part.trim()
            if (p.contains("-")) {
                val ab = p.split("-")
                val a = ab.getOrNull(0)?.trim()?.toIntOrNull() ?: -1
                val b = ab.getOrNull(1)?.trim()?.toIntOrNull() ?: -1
                if (a >= 0 && b >= a) for (c in a..b) mask = mask or (1L shl c)
            } else {
                val c = p.toIntOrNull() ?: continue
                mask = mask or (1L shl c)
            }
        }
        return java.lang.Long.toHexString(mask)
    }

    // 计算大核 mask（最高频两档 policy 的核），用于 FPS+ 绑核
    private fun bigCoreMask(): String {
        return try {
            val out = sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do f=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); c=\$(cat \$p/related_cpus 2>/dev/null); echo \"\$f \$c\"; done", 3L)
            val entries = out.lines().mapNotNull { line ->
                val parts = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                if (parts.size < 2) null else {
                    val f = parts[0].toLongOrNull() ?: return@mapNotNull null
                    val cpus = parts.drop(1).mapNotNull { it.toIntOrNull() }
                    if (cpus.isEmpty()) null else f to cpus
                }
            }
            if (entries.isEmpty()) return ""
            val sorted = entries.sortedByDescending { it.first }
            val mask = sorted.take(2).flatMap { it.second }.fold(0L) { acc, c -> acc or (1L shl c) }
            java.lang.Long.toHexString(mask)
        } catch (t: Throwable) { "" }
    }

    // 自适应调频（闭环）：帧率稳定降频省电，掉帧升频保帧
    private var lastAdaptMs = 0L
    private var lastAdaptLog = 0L
    private var adaptIdx = 95
    private var lockedTarget = 0.0   // 进游戏锁定的目标档位，退出游戏清零
    private var adaptUpStreak = 0
    private var adaptDownStreak = 0  // 0-100 频率比例
    // 自适应调频（Scene 风格）：2 秒周期 + 目标帧率比对 + 每次一档 + 降频迟滞
    //   fps 低于目标 95%  → 立即升档（保帧率）
    //   fps 连续 3 次高于目标 → 降一档（省电，不激进）
    //   其他情况保持，避免来回震荡
    // 稳定锁定：连续 N 个周期落在同一档位就不再调频（避免一直在边缘微调）
    private var stableTier = 0.0
    private var stableCount = 0
    // 正在逐渐升频（黄）/ 严重掉帧拉满（红）
    @Volatile private var rampingUp = false
    @Volatile private var severeDrop = false

    private fun adaptiveFreq(fpsIn: Double) {
        val now = System.currentTimeMillis()
        if (now - lastAdaptMs < 1000L) return   // 1s 调节周期
        lastAdaptMs = now
        // 用 1 秒窗口的中位数做判断，避免瞬时抖动误判（fpsgo 的 currentFPS 会跳）
        adaptHist.add(fpsIn)
        if (adaptHist.size > 20) adaptHist.removeAt(0)
        val sorted = adaptHist.sorted()
        val fps = if (sorted.isEmpty()) fpsIn else sorted[sorted.size / 2]
        // 实时感知：每周期按当前帧率重新归档（不锁定，切帧率/加载界面都能跟上）
        //   fps ≤ 65 → 60 档，≤ 95 → 90 档，≤ 125 → 120 档，≤ 149 → 144 档，≤ 170 → 165 档
        val stdTiers = listOf(60.0, 90.0, 120.0, 144.0, 165.0)
        // 死区：距离档位 3 帧以内不降档（60/90 边界抖不会来回切）
        val tierHit = stdTiers.firstOrNull { fps <= it + 3.0 }
        val target = if (tierHit != null && tierHit < panelHz - 5) {
            tierHit
        } else {
            panelHz.coerceAtLeast(60.0)
        }
        if (target <= 0.0) return
        // 稳定锁定：连续 5 个周期都在同一档位 → 保持，不再调整频率
        if (target == stableTier) {
            stableCount++
        } else {
            stableTier = target
            stableCount = 1
        }
        if (stableCount >= 5) {
            rampingUp = false
            severeDrop = false
            if (now - lastAdaptLog >= 5000L) {
                lastAdaptLog = now
                logLine("档位已稳定: fps=" + String.format("%.1f", fps) +
                    " 目标=" + String.format("%.0f", target) + "（保持，不再调频）")
            }
            return
        }
        // 三段式（快升慢降）：
        //   fps < 目标-8     → 拉满 100%（严重掉帧保底）
        //   目标-8 ≤ fps < 目标 → 每周期 +8%（往上拉，不打满）
        //   fps ≥ 目标        → 每周期 -2%（缓慢降，省电）
        val diff = fps - target
        if (diff < -8.0) {
            adaptIdx = 95
            severeDrop = true
            rampingUp = false
            if (now - lastAdaptLog >= 1500L) {
                lastAdaptLog = now
                logLine("严重掉帧拉满: fps=" + String.format("%.1f", fps) + " 目标=" + String.format("%.0f", target) +
                    " 差=" + String.format("%.1f", diff))
            }
        } else if (diff < -1.0) {
            // 容差 1 帧：119.1 也算 120 档，不拉；118.9 才算未达标
            adaptIdx = (adaptIdx + 8).coerceAtMost(95)
            rampingUp = true
            severeDrop = false
            if (now - lastAdaptLog >= 1500L) {
                lastAdaptLog = now
                logLine("未达标上拉: fps=" + String.format("%.1f", fps) + " 目标=" + String.format("%.0f", target) +
                    " 档位=" + adaptIdx + "%")
            }
        } else {
            // 降频更慢：每 2 个周期（2 秒）才降 1%
            rampingUp = false
            severeDrop = false
            adaptDownTick++
            if (adaptDownTick >= 2) {
                adaptDownTick = 0
                adaptIdx = (adaptIdx - 1).coerceAtLeast(75)
            }
        }
        val pct = adaptIdx
        sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do " +
           "mn=\$(cat \$p/cpuinfo_min_freq 2>/dev/null); mx=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); " +
           "[ -n \"\$mn\" ] && [ -n \"\$mx\" ] && echo \$(( mn + (mx - mn) * " + pct + " / 100 )) > \$p/scaling_max_freq 2>/dev/null; done", 1L)
    }

    private fun maybeFpsPlusBoost(fps: Double) {
        val on = try {
            getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
        } catch (t: Throwable) { false }
        if (!on) { fpsPlusLow = 0; return }
        // 只在游戏时生效；退出游戏 → 强制停止 boost + 停绑核
        if (!isGamePkg(activePkg)) {
            fpsPlusLow = 0
            // 退出游戏：无条件停绑核（不管有没有触发过 boost）
            if (fpsBindStarted) {
                fpsBindStarted = false
                bindChannel = "无"
                lockedTarget = 0.0
                sh("pkill -x h-top 2>/dev/null; pkill -x system_bg 2>/dev/null; pkill -x AppOpt 2>/dev/null; pkill -x fpsbind 2>/dev/null", 1L)
                logLine("退出游戏，停止绑核")
            }
            if (fpsPlusBoosted) {
                fpsPlusBoosted = false
                fpsPlusHigh = 0
                bindChannel = "无"
                lockedTarget = 0.0
                logLine("退出游戏，停止 FPS+（恢复频率+停 AppOpt）")
                sh("pkill -x h-top 2>/dev/null; pkill -x system_bg 2>/dev/null; pkill -x AppOpt 2>/dev/null; pkill -x fpsbind 2>/dev/null; " +
                   "P=\$(pidof " + activePkg + " 2>/dev/null | tr ' ' '\\n' | head -1); " +
                   "[ -n \"\$P\" ] && for t in /proc/\$P/task/*; do chrt -o \${t##*/} 2>/dev/null; done; " +
                   "[ -f /proc/sys/kernel/sched_boost ] && echo 0 > /proc/sys/kernel/sched_boost 2>/dev/null; " +
                   "rm -f ${xyFlagRoot}/fps_plus_orig ${xyFlagRoot}/fps_plus_gpu", 2L)
            }
            return
        }
        if (panelHz <= 0.0) return
        // 66 帧以下：不触发 boost；若之前触发过，这里要退出（否则 61 帧还挂着 fpsPlus=true）
        // 只恢复频率，不停绑核（绑核游戏期间一直保持）
        if (fps < 66.0) {
            fpsPlusLow = 0
            if (fpsPlusBoosted) {
                fpsPlusBoosted = false
                fpsPlusHigh = 0
                logLine("低帧退出 boost: fps=" + String.format("%.1f", fps))
                sh("[ -f ${xyFlagRoot}/fps_plus_orig ] && while read p mx mn; do echo \$mn > \$p/scaling_min_freq 2>/dev/null; echo \$mx > \$p/scaling_max_freq 2>/dev/null; done < ${xyFlagRoot}/fps_plus_orig; " +
                   "rm -f ${xyFlagRoot}/fps_plus_orig ${xyFlagRoot}/fps_plus_gpu", 2L)
            }
            return
        }
        // 固定档位：90/120/144/165。在档位（±3）不触发；掉到档位外立即触发
        val tiers = listOf(90.0, 120.0, 144.0, 165.0)
        val onTier = tiers.any { kotlin.math.abs(it - fps) <= 10.0 }
        if (onTier) {
            fpsPlusLow = 0
            fpsPlusHigh++
            if (fpsPlusBoosted && fpsPlusHigh >= 100) {  // 稳定 4 秒 → 恢复（防抖）
                fpsPlusBoosted = false
                fpsPlusHigh = 0
                logLine("FPS+ 恢复：fps=" + String.format("%.1f", fps) + " 在档位，慢降频率")
                // 慢降：先还原 min（系统可降频），2 秒后还原 max，再清文件
                sh("[ -f ${xyFlagRoot}/fps_plus_orig ] && while read p mx mn; do echo \$mn > \$p/scaling_min_freq 2>/dev/null; done < ${xyFlagRoot}/fps_plus_orig; " +
                   "sleep 2; " +
                   "[ -f ${xyFlagRoot}/fps_plus_orig ] && while read p mx mn; do echo \$mx > \$p/scaling_max_freq 2>/dev/null; done < ${xyFlagRoot}/fps_plus_orig; " +
                   "if [ -f ${xyFlagRoot}/fps_plus_gpu ]; then read go gk < ${xyFlagRoot}/fps_plus_gpu; [ -n \"\$go\" ] && [ -f /proc/gpufreqv2/fix_target_opp_index ] && echo \$go > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null; [ -n \"\$gk\" ] && [ -f /sys/class/kgsl/kgsl-3d0/devfreq/min_freq ] && echo \$gk > /sys/class/kgsl/kgsl-3d0/devfreq/min_freq 2>/dev/null; fi; " +
                   "rm -f ${xyFlagRoot}/fps_plus_orig ${xyFlagRoot}/fps_plus_gpu", 4L)
            }
            return
        }
        // 不在档位：掉帧，立即触发（连续 3 次 = 120ms 确认，过滤单帧抖动）
        fpsPlusHigh = 0
        fpsPlusLow++
        if (fpsPlusLow < 3) return
        fpsPlusLow = 0
        val now = System.currentTimeMillis()
        if (now - lastBoost < 1500L) return
        lastBoost = now
        fpsPlusBoosted = true
        logLine("FPS+ 触发：fps=${String.format("%.1f", fps)} 非档位，拉满拉频（绑核已常驻）")
        // 保存原值 + 拉频（合并成一次 su，减少开销）
        val boostLog = sh("[ -f ${xyFlagRoot}/fps_plus_orig ] || for p in /sys/devices/system/cpu/cpufreq/policy*/; do echo \"\$p \$(cat \$p/scaling_max_freq 2>/dev/null) \$(cat \$p/scaling_min_freq 2>/dev/null)\"; done > ${xyFlagRoot}/fps_plus_orig 2>/dev/null; " +
           "[ -f ${xyFlagRoot}/fps_plus_gpu ] || echo \"\$(cat /proc/gpufreqv2/fix_target_opp_index 2>/dev/null) \$(cat /sys/class/kgsl/kgsl-3d0/devfreq/min_freq 2>/dev/null)\" > ${xyFlagRoot}/fps_plus_gpu 2>/dev/null; " +
           // 频点取档：从 scaling_available_frequencies 里选 ≤95% 的最大合法档，写完回读核验，不一致回退原值
           "for p in /sys/devices/system/cpu/cpufreq/policy*/; do hw=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); lo=\$(cat \$p/cpuinfo_min_freq 2>/dev/null); [ -n \"\$hw\" ] && [ -n \"\$lo\" ] || continue; tgt=\$(( lo + (hw - lo) * 95 / 100 )); best=0; for f in \$(cat \$p/scaling_available_frequencies 2>/dev/null); do if [ \"\$f\" -le \"\$tgt\" ] && [ \"\$f\" -gt \"\$best\" ]; then best=\$f; fi; done; [ \"\$best\" -eq 0 ] && best=\$tgt; echo \$best > \$p/scaling_max_freq 2>/dev/null; echo \$best > \$p/scaling_min_freq 2>/dev/null; cur=\$(cat \$p/scaling_max_freq 2>/dev/null); if [ \"\$cur\" != \"\$best\" ]; then om=\$(grep -F \"\$p \" ${xyFlagRoot}/fps_plus_orig 2>/dev/null | head -1 | awk '{print \$2}'); [ -n \"\$om\" ] && echo \$om > \$p/scaling_max_freq 2>/dev/null; fi; echo \"boost \$p -> \$best cur=\$cur\"; done; " +
           "[ -f /proc/gpufreqv2/fix_target_opp_index ] && echo 0 > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null; " +
           "[ -f /sys/class/kgsl/kgsl-3d0/devfreq/max_freq ] && { mx=\$(cat /sys/class/kgsl/kgsl-3d0/devfreq/max_freq 2>/dev/null); [ -n \"\$mx\" ] && echo \$mx > /sys/class/kgsl/kgsl-3d0/devfreq/min_freq 2>/dev/null; }; " +
           "echo \"\$(date '+%H:%M:%S') fps+ fps=" + String.format("%.0f", fps) + "\" >> ${xyFlagRoot}/fps_plus.log 2>/dev/null", 4L)
        logLine("FPS+ 拉频结果: " + boostLog.trim().replace("\n", " | ").take(220))
    }

    private var emaFps = 0.0
    private var lastColor = 0
    private var refreshPkg = ""
    private var lastPkg = ""

    private fun showFps(fps: Double, reading: Boolean = false) {
        if (!reading && fps <= 0.0) {
            // 读不到：显示 "--"（不卡在旧值）
            fpsView?.post { try { fpsView?.text = "--" } catch (t: Throwable) {} }
            return
        }
        // 自适应 EMA：突变快跟（低延迟），平稳慢平滑（稳）
        val delta = if (emaFps <= 0.0) 1.0 else Math.abs(fps - emaFps) / Math.max(emaFps, 1.0)
        val alpha = if (delta > 0.03) 0.97 else 0.85
        emaFps = if (emaFps <= 0.0) fps else emaFps * (1 - alpha) + fps * alpha
        val v = Math.round(emaFps).toInt().coerceIn(0, 240)
        // 黑底上：平时白；逐渐升频黄；严重掉帧拉满红
        val color = when {
            severeDrop -> 0xFFFF453A.toInt()
            rampingUp -> 0xFFFFD60A.toInt()
            else -> 0xFFFFFFFF.toInt()
        }
        if (v == lastShown && color == lastColor) return
        lastShown = v
        lastColor = color
        fpsView?.post {
            try {
                fpsView?.text = v.toString()
                fpsView?.setTextColor(color)
            } catch (t: Throwable) {}
        }
    }
}


/** 开机/安装更新后，性能模式已开启就自动启动服务，不需要先打开 App。 */
class PerfBootReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: android.content.Context, intent: android.content.Intent?) {
        val action = intent?.action ?: return
        if (action != android.content.Intent.ACTION_BOOT_COMPLETED &&
            action != android.content.Intent.ACTION_MY_PACKAGE_REPLACED
        ) return
        val sp = runCatching { context.getSharedPreferences("settings", 0) }.getOrNull() ?: return
        val perfOn = sp.getBoolean("perf_mode", false)
        val leftovers = java.io.File(context.cacheDir, "perf_mode_orig").exists() ||
            java.io.File(context.cacheDir, "perf_mode_gov").exists() ||
            java.io.File(context.cacheDir, "perf_mode_ppm_max").exists() ||
            java.io.File(context.cacheDir, "perf_mode_ppm_min").exists() ||
            java.io.File(context.cacheDir, "perf_mode_frozen").exists()
        if (!perfOn && !leftovers) return
        val intent2 = android.content.Intent(context, PerfModeService::class.java)
        if (!perfOn) intent2.action = "com.tencent.THY.PERF_STOP"
        try {
            context.startForegroundService(intent2)
        } catch (t: Throwable) {
        }
    }
}

class PerfModeService : Service() {
    private var executor: ScheduledExecutorService? = null
    private var activePkg: String = ""
    private var lastPkgCheck = 0L
    private var bindStarted = false
    private var bindChannel = "无"
    private var applied = false
    private var frozen = false
    private var lastApplyAt = 0L
    private var lastLogAt = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    private fun perfPref(): Boolean = try {
        getSharedPreferences("settings", 0).getBoolean("perf_mode", false)
    } catch (t: Throwable) { false }

    private fun perfLog(msg: String) = writePerfLog(this, msg)

    // 开机自启时 FileManagerScreen 还没组合，xyFlagRoot 仍是默认值；统一用应用 cacheDir 保证前后端一致
    private fun flagDir(): String = cacheDir.absolutePath

    // 只属于性能模式的独立服务：不碰显示帧率、FPS+、FpsOverlayService
    private fun startForegroundCompat() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val ch = NotificationChannel("perf_mode", "性能模式", NotificationManager.IMPORTANCE_LOW)
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
                val stopIntent = android.content.Intent(this, PerfModeService::class.java)
                stopIntent.action = "com.tencent.THY.PERF_STOP"
                val pi = android.app.PendingIntent.getService(
                    this, 2, stopIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                val n = Notification.Builder(this, "perf_mode")
                    .setContentTitle("性能模式")
                    .setContentText("游戏运行时固定${PERF_MODE_PERCENT}%频率 + 线程优化")
                    .setSmallIcon(android.R.drawable.ic_menu_manage)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "关闭性能模式", pi)
                    .setOngoing(true)
                    .build()
                startForeground(9528, n)
            }
        } catch (t: Throwable) {}
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()
        executor = Executors.newSingleThreadScheduledExecutor { r ->
            Thread({
                try { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND) } catch (t: Throwable) {}
                r.run()
            }, "perf-mode").apply { isDaemon = true }
        }
        executor?.schedule({ tick() }, 0L, TimeUnit.MILLISECONDS)
        perfLog("性能模式服务已启动")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "com.tencent.THY.PERF_STOP") {
            try { getSharedPreferences("settings", 0).edit().putBoolean("perf_mode", false).apply() } catch (t: Throwable) {}
            cleanup()
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun isGamePkg(pkg: String): Boolean {
        if (pkg.isEmpty()) return false
        return pkg.startsWith("com.tencent.tmgp.") || pkg.startsWith("com.tencent.ig") ||
            pkg.startsWith("com.tencent.rmcn") ||
            pkg.startsWith("com.pubg.") || pkg.startsWith("com.miHoYo.") ||
            pkg.startsWith("com.mihoyo.") || pkg.startsWith("com.netease.") ||
            pkg.startsWith("com.kurogame.") || pkg.startsWith("com.papegames.") ||
            pkg.startsWith("com.garena.") || pkg.startsWith("com.supercell.") ||
            pkg.startsWith("com.riotgames.") || pkg.startsWith("com.activision.") ||
            pkg.startsWith("com.ea.") || pkg.startsWith("com.gameloft.") ||
            pkg.startsWith("com.pwrd.") || pkg.startsWith("com.rekoo.") ||
            pkg.startsWith("com.vng.") || pkg.startsWith("com.levelinfinite.") ||
            pkg.startsWith("com.mojang.") || pkg.startsWith("com.epicgames.")
    }

    private val freezePkgs = "com.oplus.games com.heytap.gamespace com.nearme.gamecenter com.xiaomi.joyose com.miui.securitycenter"

    private fun freezeMarker(): java.io.File = java.io.File(flagDir(), "perf_mode_frozen")

    private fun freezeGameAssistants() {
        if (frozen || freezeMarker().exists()) {
            frozen = true
            return
        }
        val mq = shq(freezeMarker().absolutePath)
        // 与 FPS+ 完全同款：pm hide/disable-user + 停进程 + kill -STOP，pid 写入标记文件
        sh("PKGS=\"" + freezePkgs + "\"; : > " + mq + "; for pkg in \$PKGS; do " +
            "pm hide --user 0 \$pkg >/dev/null 2>&1; pm disable-user --user 0 \$pkg >/dev/null 2>&1; " +
            "am force-stop \$pkg >/dev/null 2>&1; cmd activity stop-app \$pkg >/dev/null 2>&1; " +
            "for pid in \$(pidof \$pkg 2>/dev/null) \$(ps -A -o PID,ARGS 2>/dev/null | grep \"[c]\${pkg}\" | awk '{print \$1}'); do " +
            "kill -STOP \$pid 2>/dev/null; echo \$pid >> " + mq + "; done; done", 20L)
        frozen = true
        perfLog("性能模式：已深度冻结系统游戏助手/云控")
    }

    private fun unfreezeGameAssistants() {
        if (!frozen && !freezeMarker().exists()) return
        val mq = shq(freezeMarker().absolutePath)
        sh("PKGS=\"" + freezePkgs + "\"; for pkg in \$PKGS; do " +
            "pm enable --user 0 \$pkg >/dev/null 2>&1; pm unhide --user 0 \$pkg >/dev/null 2>&1; " +
            "am force-stop \$pkg >/dev/null 2>&1; done; " +
            "[ -f " + mq + " ] && while read pid; do kill -CONT \$pid 2>/dev/null; done < " + mq + "; rm -f " + mq, 20L)
        frozen = false
        perfLog("性能模式：已解冻系统游戏助手/云控")
    }

    private fun hasPerfBackup(): Boolean =
        java.io.File(flagDir(), "perf_mode_orig").exists() ||
            java.io.File(flagDir(), "perf_mode_gov").exists() ||
            java.io.File(flagDir(), "perf_mode_ppm_max").exists() ||
            java.io.File(flagDir(), "perf_mode_ppm_min").exists() ||
            freezeMarker().exists()

    private fun tick() {
        try {
            if (!perfPref()) {
                cleanup()
                stopSelf()
                return
            }
            // 与 FPS+ 一样：只要性能模式开着就冻结；关闭模式才解冻
            freezeGameAssistants()
            val now = System.currentTimeMillis()
            if (now - lastPkgCheck >= 2000L) {
                lastPkgCheck = now
                val np = currentForegroundPkg()
                if (np.isNotEmpty() && np != activePkg) {
                    if (bindStarted || java.io.File(flagDir(), "perf_mode_pkg").exists()) {
                        stopThreadBind("切换应用", activePkg)
                    }
                    activePkg = np
                    if (isGamePkg(np)) {
                        bindStarted = true
                        perfLog("性能模式：线程优化目标 -> " + np)
                        startCpuBind()
                        applyFixedPercent()
                    } else {
                        bindStarted = false
                        if (applied || hasPerfBackup()) {
                            restoreFreq()
                            perfLog("性能模式：离开游戏，恢复原始频率")
                        }
                        perfLog("性能模式：前台非游戏，暂停 -> " + np)
                    }
                } else if (np.isNotEmpty()) {
                    if (isGamePkg(np)) {
                        applyFixedPercent()
                    } else if (applied || hasPerfBackup()) {
                        // 游戏退出后切回桌面/其他应用：恢复并清掉备份
                        restoreFreq()
                        perfLog("性能模式：离开游戏，恢复原始频率")
                    }
                }
            }
        } catch (t: Throwable) {
            perfLog("性能模式 tick 异常: " + t)
        }
        try { executor?.schedule({ tick() }, 1000L, TimeUnit.MILLISECONDS) } catch (t: Throwable) {}
    }

    private fun applyFixedPercent() {
        val dir = flagDir()
        try { java.io.File(dir).mkdirs() } catch (t: Throwable) {}
        if (!applied) {
            sh("[ -f " + dir + "/perf_mode_orig ] || for p in /sys/devices/system/cpu/cpufreq/policy*/; do echo \"\$p \$(cat \$p/scaling_max_freq 2>/dev/null) \$(cat \$p/scaling_min_freq 2>/dev/null)\"; done > " + dir + "/perf_mode_orig 2>/dev/null; " +
                "[ -f " + dir + "/perf_mode_gov ] || for p in /sys/devices/system/cpu/cpufreq/policy*/; do echo \"\$p \$(cat \$p/scaling_governor 2>/dev/null)\"; done > " + dir + "/perf_mode_gov 2>/dev/null; " +
                "[ -f /proc/ppm/policy/hard_userlimit_max_cpu_freq ] && { [ -f " + dir + "/perf_mode_ppm_max ] || cat /proc/ppm/policy/hard_userlimit_max_cpu_freq > " + dir + "/perf_mode_ppm_max; }; " +
                "[ -f /proc/ppm/policy/hard_userlimit_min_cpu_freq ] && { [ -f " + dir + "/perf_mode_ppm_min ] || cat /proc/ppm/policy/hard_userlimit_min_cpu_freq > " + dir + "/perf_mode_ppm_min; }", 4L)
            applied = true
            lastApplyAt = 0L
            perfLog("性能模式：开始固定 CPU " + PERF_MODE_PERCENT + "%")
        }
        val now = System.currentTimeMillis()
        if (lastApplyAt != 0L && now - lastApplyAt < 2000L) return
        lastApplyAt = now
        val out = sh("i=0; for p in /sys/devices/system/cpu/cpufreq/policy*/; do hw=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); lo=\$(cat \$p/cpuinfo_min_freq 2>/dev/null); [ -n \"\$hw\" ] && [ -n \"\$lo\" ] || { i=\$((i+1)); continue; }; tgt=\$(( hw * " + PERF_MODE_PERCENT + " / 100 )); [ \"\$tgt\" -lt \"\$lo\" ] && tgt=\$lo; best=0; for f in \$(cat \$p/scaling_available_frequencies 2>/dev/null); do if [ \"\$f\" -le \"\$tgt\" ] && [ \"\$f\" -gt \"\$best\" ]; then best=\$f; fi; done; [ \"\$best\" -eq 0 ] && best=\$tgt; " +
            "if [ -f /proc/ppm/policy/hard_userlimit_max_cpu_freq ]; then echo \"\$i \$best\" > /proc/ppm/policy/hard_userlimit_max_cpu_freq 2>/dev/null; echo \"\$i \$best\" > /proc/ppm/policy/hard_userlimit_min_cpu_freq 2>/dev/null; fi; " +
            "echo \$best > \$p/scaling_max_freq 2>/dev/null; echo \$best > \$p/scaling_min_freq 2>/dev/null; cur=\$(cat \$p/scaling_max_freq 2>/dev/null); if [ \"\$cur\" != \"\$best\" ]; then echo \$best > \$p/scaling_max_freq 2>/dev/null; echo \$best > \$p/scaling_min_freq 2>/dev/null; fi; echo \"perf \$p hw=\$hw -> \$best cur=\$cur\"; i=\$((i+1)); done", 4L)
        if (now - lastLogAt > 10000L) {
            lastLogAt = now
            perfLog("性能模式：固定" + PERF_MODE_PERCENT + "%结果 " + out.trim().replace("\n", " | ").take(240))
        }
    }

    private fun restoreFreq() {
        val dir = flagDir()
        // applied 只是本进程的内存标记；服务被系统重启后也要按备份恢复
        if (!applied &&
            !java.io.File(dir, "perf_mode_orig").exists() &&
            !java.io.File(dir, "perf_mode_gov").exists() &&
            !java.io.File(dir, "perf_mode_ppm_max").exists() &&
            !java.io.File(dir, "perf_mode_ppm_min").exists()
        ) return
        sh("[ -f " + dir + "/perf_mode_ppm_max ] && cat " + dir + "/perf_mode_ppm_max > /proc/ppm/policy/hard_userlimit_max_cpu_freq 2>/dev/null; " +
            "[ -f " + dir + "/perf_mode_ppm_min ] && cat " + dir + "/perf_mode_ppm_min > /proc/ppm/policy/hard_userlimit_min_cpu_freq 2>/dev/null; " +
            "[ -f " + dir + "/perf_mode_orig ] && while read p mx mn; do echo \$mn > \$p/scaling_min_freq 2>/dev/null; echo \$mx > \$p/scaling_max_freq 2>/dev/null; done < " + dir + "/perf_mode_orig; " +
            "[ -f " + dir + "/perf_mode_gov ] && while read p gv; do [ -n \"\$gv\" ] && echo \"\$gv\" > \$p/scaling_governor 2>/dev/null; done < " + dir + "/perf_mode_gov; " +
            "rm -f " + dir + "/perf_mode_orig " + dir + "/perf_mode_gov " + dir + "/perf_mode_ppm_max " + dir + "/perf_mode_ppm_min; true", 6L)
        applied = false
        perfLog("性能模式：恢复原始频率和调速器")
    }

    private fun stopThreadBind(reason: String, pkg: String = activePkg) {
        val dir = flagDir()
        val hasSchedBackup = java.io.File(dir, "perf_mode_sched_boost").exists() ||
            java.io.File(dir, "perf_mode_plan_idle").exists() ||
            java.io.File(dir, "perf_mode_pkg").exists()
        if (!bindStarted && bindChannel == "无" && !hasSchedBackup) return
        bindStarted = false
        bindChannel = "无"
        // 服务被系统重启后 activePkg 会丢，用启动时保存的包名继续恢复
        val targetPkg = pkg.ifBlank {
            runCatching { java.io.File(dir, "perf_mode_pkg").readText().trim() }.getOrDefault("")
        }
        val fullCpus = sh("cat /sys/devices/system/cpu/possible 2>/dev/null", 1L).trim().ifBlank { "0-7" }
        val fullMask = cpusToMask(fullCpus)
        sh("pkill -x h-top 2>/dev/null; pkill -x system_bg 2>/dev/null; pkill -x AppOpt 2>/dev/null; pkill -x fpsbind 2>/dev/null; " +
           "if [ -f " + dir + "/perf_mode_sched_boost ]; then cat " + dir + "/perf_mode_sched_boost > /proc/sys/kernel/sched_boost 2>/dev/null; " +
           "else echo 0 > /proc/sys/kernel/sched_boost 2>/dev/null; fi; " +
           "if [ -f " + dir + "/perf_mode_plan_idle ] && [ -f /sys/kernel/debug/sched_features ]; then " +
           "echo PLAN_IDLE > /sys/kernel/debug/sched_features 2>/dev/null; fi; " +
           "P=\$(pidof " + targetPkg + " 2>/dev/null | tr ' ' '\\n' | head -1); " +
           "[ -n \"\$P\" ] && for t in /proc/\$P/task/*; do T=\${t##*/}; " +
           "chrt -o \$T 2>/dev/null; taskset -p " + fullMask + " \$T >/dev/null 2>&1; done; " +
           "rm -f " + dir + "/perf_mode_sched_boost " + dir + "/perf_mode_plan_idle " + dir + "/perf_mode_pkg; true", 5L)
        perfLog("性能模式：停止线程优化（" + reason + "），恢复全核 mask=" + fullMask +
            "，RT/调度恢复 SCHED_OTHER")
        logThreadCores("恢复后", targetPkg)
    }

    /** 把当前游戏进程的线程名/TID/可运行核/调度策略写入性能日志 */
    private fun logThreadCores(tag: String, pkg: String = activePkg) {
        if (pkg.isBlank()) {
            perfLog("线程绑核[" + tag + "] 无活动包")
            return
        }
        val out = sh("P=\$(pidof " + pkg + " 2>/dev/null | tr ' ' '\\n' | head -1); " +
            "[ -n \"\$P\" ] || { echo __XY_NO_THREADS__; exit 0; }; " +
            "N=\$(ls /proc/\$P/task 2>/dev/null | wc -l); echo COUNT:\$N; " +
            "for t in /proc/\$P/task/*; do T=\${t##*/}; C=\$(cat \$t/comm 2>/dev/null | tr ' ' '_'); " +
            "A=\$(grep -m1 Cpus_allowed_list \$t/status 2>/dev/null | awk '{print \$2}'); " +
            "POL=\$(chrt -p \$T 2>/dev/null | head -1 | sed 's/.*policy: //'); " +
            "echo \"\$T|\$C|\$A|\$POL\"; done | head -100", 5L)
        val lines = out.lines().filter { it.contains("|") }
        if (out.contains("__XY_NO_THREADS__") || lines.isEmpty()) {
            perfLog("线程绑核[" + tag + "] 无活动线程 pkg=" + pkg)
            return
        }
        val count = Regex("COUNT:(\\d+)").find(out)?.groupValues?.get(1) ?: lines.size.toString()
        perfLog("线程绑核[" + tag + "] pkg=" + pkg + " 线程数=" + count + " 已记录=" + lines.size)
        lines.take(100).forEach { ln -> perfLog("  线程[" + tag + "] " + ln) }
    }

    private fun cleanup() {
        try { restoreFreq() } catch (t: Throwable) {}
        try { stopThreadBind("服务停止", activePkg) } catch (t: Throwable) {}
        try { unfreezeGameAssistants() } catch (t: Throwable) {}
        activePkg = ""
    }

    override fun onDestroy() {
        try { executor?.shutdownNow() } catch (t: Throwable) {}
        cleanup()
        super.onDestroy()
    }

    private fun sh(cmd: String, timeoutSec: Long = 6L): String {
        return try {
            val pb = ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
            pb.redirectErrorStream(true)
            val pr = pb.start()
            val sb = StringBuilder()
            val th = Thread {
                try { sb.append(pr.inputStream.bufferedReader().readText()) } catch (e: Throwable) {}
            }
            th.isDaemon = true
            th.start()
            if (!pr.waitFor(timeoutSec, TimeUnit.SECONDS)) {
                try { pr.destroyForcibly() } catch (e: Throwable) {}
                th.join(200)
                sb.toString()
            } else {
                th.join(500)
                sb.toString()
            }
        } catch (e: Throwable) {
            ""
        }
    }


    private fun currentForegroundPkg(): String {
        val wout = sh("dumpsys window displays 2>/dev/null | grep -m1 mCurrentFocus", 2L)
        return Regex("([A-Za-z0-9_.]+)/[A-Za-z0-9_.]+").find(wout)?.groupValues?.get(1) ?: ""
    }

    // CPU 列表（如 "0,1,2,3" / "4-7"）转成 taskset 用的十六进制掩码
    private fun cpusToMask(cpus: String): String {
        var mask = 0L
        for (part in cpus.split(",")) {
            val p = part.trim()
            if (p.contains("-")) {
                val ab = p.split("-")
                val a = ab.getOrNull(0)?.trim()?.toIntOrNull() ?: -1
                val b = ab.getOrNull(1)?.trim()?.toIntOrNull() ?: -1
                if (a >= 0 && b >= a) for (c in a..b) mask = mask or (1L shl c)
            } else {
                val c = p.toIntOrNull() ?: continue
                mask = mask or (1L shl c)
            }
        }
        return java.lang.Long.toHexString(mask)
    }

    // AppOpt 托管不到已经存在的线程时，直接 taskset 兜底：主线程/渲染→大核，音频/网络/binder→小核，其余→中核
    private fun applyThreadAffinity(pkg: String, big: String, mid: String, small: String) {
        if (pkg.isBlank()) return
        val bm = cpusToMask(big)
        val mm = cpusToMask(mid)
        val sm = cpusToMask(small)
        val out = sh("P=\$(pidof " + pkg + " 2>/dev/null | tr ' ' '\\n' | head -1); [ -n \"\$P\" ] || exit 0; " +
            "for t in /proc/\$P/task/*; do tid=\${t##*/}; comm=\$(cat \$t/comm 2>/dev/null); " +
            "if [ \"\$tid\" = \"\$P\" ]; then mask=" + bm + "; else case \"\$comm\" in " +
            "*Render*|*render*|*GL*|*gfx*|*Gfx*|*SurfaceView*|*Unity*|*unity*|*Main*|*main*) mask=" + bm + " ;; " +
            "*Audio*|*audio*|*Net*|*net*|*binder*|*Binder*|*Script*) mask=" + sm + " ;; " +
            "*) mask=" + mm + " ;; esac; fi; " +
            "taskset -p \$mask \$tid >/dev/null 2>&1; done; echo affinity_done", 3L)
        perfLog("性能模式：直接线程亲和 " + pkg + " big=" + bm + " mid=" + mm + " small=" + sm +
            " result=" + out.trim().take(80))
    }

    private fun startCpuBind() {
        perfLog("startCpuBind 进入 pkg=" + activePkg)
        runCatching { java.io.File(flagDir(), "perf_mode_pkg").writeText(activePkg) }
        logThreadCores("绑定前", activePkg)
        // 自适应分核（通用）：优先用内核 cpu_capacity（真实算力），没有再用 cpufreq 频率
        // 步骤：① 每核 capacity ② 相同 capacity/频率合并成一档 ③ 按算力升序分成 small/mid/big
        // 注意：big 只取最高一档（避免把 X4m/A720 混进大核），small 取最低一档
        val capsOut = sh("for c in /sys/devices/system/cpu/cpu[0-9]*/cpu_capacity; do [ -f \$c ] && echo \"\$(dirname \$c | sed 's#.*/cpu##') \$(cat \$c)\"; done 2>/dev/null", 2L)
        var big = ""
        var mid = ""
        var small = ""
        val capMap = LinkedHashMap<Int, Int>()   // cpu -> capacity
        for (line in capsOut.lines()) {
            val p = line.trim().split(" ")
            if (p.size < 2) continue
            val cpu = p[0].toIntOrNull() ?: continue
            val cap = p[1].toIntOrNull() ?: continue
            if (cap > 0) capMap[cpu] = cap
        }
        if (capMap.size >= 2) {
            // 按 capacity 分档（相同 capacity 归为同一档）
            val byCap = capMap.entries.groupBy({ it.value }, { it.key }).toSortedMap()
            val tiers = byCap.values.map { it.sorted().joinToString(",") }.toMutableList()
            small = tiers.first()
            big = tiers.last()
            mid = if (tiers.size >= 3) tiers.subList(1, tiers.size - 1).joinToString(",") else big
            perfLog("绑核(capacity): 档位=" + byCap.keys.joinToString("/") + " small=" + small + " mid=" + mid + " big=" + big)
        }
        if (big.isEmpty() || small.isEmpty()) {
            // 回退：按 cpufreq max_freq 分档（相同频率合并）
            val policies = sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do m=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); c=\$(cat \$p/affected_cpus 2>/dev/null); [ -n \"\$m\" ] && echo \"\$m|\$c\"; done", 2L)
            val freqTiers = LinkedHashMap<Long, MutableList<String>>()
            for (line in policies.lines()) {
                val parts = line.trim().split("|", limit = 2)
                if (parts.size < 2) continue
                val m = parts[0].toLongOrNull() ?: continue
                val cpus = parts[1].trim().split(" ").filter { it.isNotBlank() }
                freqTiers.getOrPut(m) { ArrayList() }.addAll(cpus)
            }
            if (freqTiers.size >= 2) {
                val sorted = freqTiers.entries.sortedBy { it.key }
                fun merge(list: List<Map.Entry<Long, MutableList<String>>>): String =
                    list.flatMap { it.value }.distinct().sorted().joinToString(",")
                small = merge(listOf(sorted.first()))
                big = merge(listOf(sorted.last()))
                mid = if (sorted.size >= 3) merge(sorted.subList(1, sorted.size - 1)) else big
                perfLog("绑核(freq): 档位=" + sorted.map { it.key }.joinToString("/") + " small=" + small + " mid=" + mid + " big=" + big)
            }
            if (big.isEmpty() || small.isEmpty()) {
                perfLog("绑核：无法识别核心结构(读到 capacity=" + capMap.size + " freqTiers=" + freqTiers.size + ")")
                return
            }
        }
        // 双通道：eBPF 优先（AppOpt），不支持则走 netlink（fpsbind）
        val hasEbpf = sh("ls /sys/fs/bpf >/dev/null 2>&1 && ls /sys/kernel/btf/vmlinux >/dev/null 2>&1 && echo yes", 6L).trim() == "yes"
        perfLog("绑核：hasEbpf=" + hasEbpf)
        if (!hasEbpf) {
            // netlink 通道（fpsbind）
            val fb = File(filesDir, "fpsbind")
            if (!fb.exists()) {
                try { assets.open("fpsbind").use { i -> fb.outputStream().use { i.copyTo(it) } } } catch (t: Throwable) {}
            }
            if (fb.exists() && fb.length() > 10000) {
                fb.setExecutable(true)
                sh("pkill -x fpsbind 2>/dev/null; chmod 755 " + fb.absolutePath + "; setsid " + fb.absolutePath + " " + big + " " + small + " " + mid + " " + activePkg + " >> " + filesDir.absolutePath + "/fpsbind.log 2>&1 &", 2L)
                bindChannel = "netlink"; perfLog("绑核通道=netlink(fpsbind) big=" + big + " mid=" + mid + " small=" + small)
                applyThreadAffinity(activePkg, big, mid, small)
            }
            return
        }
        // 提取 AppOpt
        val bin = File(filesDir, "system_bg")
        val ebpf = File(filesDir, "AppOpt-ebpf")
        try {
            if (!bin.exists() || bin.length() < 100000) assets.open("system_bg").use { i -> bin.outputStream().use { i.copyTo(it) } }
            if (!ebpf.exists() || ebpf.length() < 3000) assets.open("AppOpt-ebpf").use { i -> ebpf.outputStream().use { i.copyTo(it) } }
        } catch (t: Throwable) { perfLog("AppOpt 提取失败: " + t); return }
        bin.setExecutable(true); ebpf.setReadable(true)
        // 生成自适应 applist.conf（精细绑核）：
        //   AppOpt 的多条匹配规则会取【并集】，所以不能写 {*} 兜底，否则所有线程都会带上兜底核
        //   base = mid（未匹配线程：GC/IO/网络杂项 → 中核）
        //   主线程：comm 是包名截断，用包名尾段匹配 → 大核
        //   渲染/音频按线程名区分
        val pkgTail = activePkg.substringAfterLast(".").ifBlank { activePkg }
        val conf = File(filesDir, "applist.conf")
        conf.writeText("# 自适应分核: big=" + big + " mid=" + mid + " small=" + small + "\n" +
            activePkg + "=" + mid + "\n" +   // 自适应：未匹配线程走中核
            activePkg + "{*" + pkgTail + "*}" + "=" + big + "\n" +
            activePkg + "{*Render*}" + "=" + big + "\n" +
            activePkg + "{*render*}" + "=" + big + "\n" +
            activePkg + "{*GL*}" + "=" + big + "\n" +
            activePkg + "{*gfx*}" + "=" + big + "\n" +
            activePkg + "{*Gfx*}" + "=" + big + "\n" +
            activePkg + "{*Unity*}" + "=" + big + "\n" +
            activePkg + "{*unity*}" + "=" + big + "\n" +
            activePkg + "{*main*}" + "=" + big + "\n" +
            activePkg + "{*Main*}" + "=" + big + "\n" +
            activePkg + "{*Script*}" + "=" + mid + "\n" +
            activePkg + "{*Audio*}" + "=" + small + "\n" +
            activePkg + "{*audio*}" + "=" + small + "\n" +
            activePkg + "{*Net*}" + "=" + small + "\n" +
            activePkg + "{*net*}" + "=" + small + "\n" +
            activePkg + "{*binder*}" + "=" + small + "\n" +
            activePkg + "{*Binder*}" + "=" + small + "\n")
        // 先备份原始 sched_boost / NO_PLAN_IDLE 状态，关闭性能模式时恢复
        val perfDirBackup = flagDir()
        sh("[ -f " + perfDirBackup + "/perf_mode_sched_boost ] || cat /proc/sys/kernel/sched_boost > " + perfDirBackup + "/perf_mode_sched_boost 2>/dev/null; " +
           "if [ -f /sys/kernel/debug/sched_features ] && ! grep -q 'NO_PLAN_IDLE' /sys/kernel/debug/sched_features 2>/dev/null; then " +
           "[ -f " + perfDirBackup + "/perf_mode_plan_idle ] || echo 1 > " + perfDirBackup + "/perf_mode_plan_idle; fi; true", 3L)
        // 激进：开启内核 sched_boost（提升游戏线程调度优先级）
        sh("[ -f /proc/sys/kernel/sched_boost ] && echo 1 > /proc/sys/kernel/sched_boost 2>/dev/null; " +
           "[ -f /sys/kernel/debug/sched_features ] && echo NO_PLAN_IDLE > /sys/kernel/debug/sched_features 2>/dev/null; true", 1L)
        perfLog("激进绑核：sched_boost=1")
        // 调速器（骁龙/天玑自适应）：sugov_ext（MTK 平滑）/ schedutil（高通）
        sh("for p in /sys/devices/system/cpu/cpufreq/policy*/; do av=\$(cat \$p/scaling_available_governors 2>/dev/null); " +
           "case \"\$av\" in *sugov_ext*) echo sugov_ext > \$p/scaling_governor 2>/dev/null ;; " +
           "*schedutil*) echo schedutil > \$p/scaling_governor 2>/dev/null ;; esac; done", 1L)
        // 写 AppOpt.json（cpuset 名改系统风格，防检测）
        try {
            File(filesDir, "AppOpt.json").writeText(
                "{\n  \"mode\": 0,\n  \"check_interval\": 5,\n  \"cpuset_name\": \"h-top\",\n  \"config_file\": \"" + conf.absolutePath + "\",\n  \"web_enable\": false\n}"
            )
        } catch (t: Throwable) {}
        // 启动 AppOpt（eBPF 事件驱动，常驻）
        sh("pkill -x system_bg 2>/dev/null; pkill -x AppOpt 2>/dev/null; chmod 755 " + bin.absolutePath + " " + ebpf.absolutePath + "; cd " + filesDir.absolutePath + "; setsid " + bin.absolutePath + " -c " + conf.absolutePath + " -s 5 </dev/null >> " + filesDir.absolutePath + "/system.log 2>&1 &", 3L)
        bindChannel = "eBPF"; perfLog("绑核通道=eBPF big=" + big + " mid=" + mid + " small=" + small + " pkg=" + activePkg)
        applyThreadAffinity(activePkg, big, mid, small)
        // RT 优先级（学 AsoulOpt）：只给渲染/主循环线程设 SCHED_FIFO 90，音频/网络/binder 一律不碰
        Thread {
            try {
                Thread.sleep(1500)
                val pid0 = sh("pidof " + activePkg + " 2>/dev/null | tr ' ' '\\n' | head -1", 6L).trim()
                if (pid0.isEmpty()) return@Thread
                sh("P=" + pid0 + "; for t in /proc/\$P/task/*; do " +
                   "T=\${t##*/}; C=\$(cat \$t/comm 2>/dev/null); " +
                   "case \"\$C\" in " +
                   "*RenderThread*|*UnityMain*|*UnityGfx*|*SCERender*|*SHPD*|*Mainloop*|*DummyMain*|*Main*|*Rendering*) " +
                   "chrt -f 90 \$T >/dev/null 2>&1 ;; " +
                   "esac; done", 4L)
                perfLog("RT 优先级已设置(SCHED_FIFO 90): 渲染/主循环线程")
            } catch (t: Throwable) {}
        }.start()
        // 把绑核守护自己的输出（system.log）带进帧率日志，便于定位它为什么没绑
        Thread {
            try {
                Thread.sleep(2500)
                val f = java.io.File(filesDir, "system.log")
                val alive = sh("pidof system_bg 2>/dev/null", 6L).trim().isNotEmpty()
                if (f.exists()) {
                    val tail = f.readLines().takeLast(6).joinToString(" | ")
                    perfLog("system_bg 存活=" + alive + " 日志: " + if (tail.isBlank()) "(空)" else tail)
                } else {
                    perfLog("system_bg 存活=" + alive + " 无 system.log")
                }
            } catch (t: Throwable) {}
        }.start()
        // 绑核结果校验：3 秒后把全部线程的名字/TID/实际核/调度策略写进日志
        Thread {
            try {
                Thread.sleep(3000)
                logThreadCores("绑定后", activePkg)
            } catch (t: Throwable) {}
        }.start()
    }

    // "4-7" → "f0"
}


// SurfaceFlinger --latency 算出的扩展指标（对齐 Metric：延迟 / jank / 1% low）
object SfStats {
    @Volatile var latencyMs = -1.0     // present - desired 平均延迟
    @Volatile var jank = 0             // 超过 1.5 倍刷新周期的帧间隔数
    @Volatile var onePercentLow = -1.0 // 最长 1% 帧间隔的倒数（1% low fps）
    @Volatile var jankMs = -1.0        // jank 总时长（对齐 Metric 的 jankTimeNanos）
    @Volatile var discard = 0          // 丢帧数（间隔 > 2 倍刷新周期，对应 Scene 的 BigJank）
    @Volatile var maxFrameMs = -1.0    // 最大帧耗时（对应 Scene 的 MaxFrameTime）
}

internal fun parseLatencyText(out: String): Double? {
        if (out.isBlank()) return null
        val lines = out.lines()
        if (lines.size < 3) return null
        val times = ArrayList<Long>(lines.size)
        var latSum = 0L
        var latCnt = 0
        for (k in 1 until lines.size) {
            val line = lines[k]
            if (line.isBlank()) continue
            val parts = line.split('\t')
            if (parts.size < 2) continue
            val v = parts[1].trim().toLongOrNull() ?: continue
            // 过滤空槽位（Long.MAX_VALUE）和未呈现的帧
            if (v <= 0L || v == Long.MAX_VALUE) continue
            times.add(v)
            // 延迟 = present(第2列) - desired(第1列)
            val desired = parts[0].trim().toLongOrNull()
            if (desired != null && desired > 0L && desired != Long.MAX_VALUE && v > desired) {
                latSum += (v - desired)
                latCnt++
            }
        }
        SfStats.latencyMs = if (latCnt > 0) latSum.toDouble() / latCnt / 1_000_000.0 else -1.0
        if (times.size < 3) return null
        times.sort()
        // 去重：同一帧的时间戳重复出现会把帧率算高
        val uniq = ArrayList<Long>(times.size)
        var prevT = -1L
        for (t in times) { if (t != prevT) { uniq.add(t); prevT = t } }
        times.clear(); times.addAll(uniq)
        if (times.size < 3) return null
        val end = times[times.size - 1]
        if (System.nanoTime() - end > 1_500_000_000L) return 0.0
        // 对齐 Scene 的 1 秒口径：窗口默认 1000ms（60/90/120Hz 都能取满）。
        // 144Hz 下 1 秒 = 144 帧，超过 --latency 的 128 帧缓存，所以按 120 帧封顶（833ms）。
        val refreshNs = lines[0].trim().toLongOrNull()?.takeIf { it in 1_000_000L..50_000_000L } ?: 16_666_667L
        // 窗口 400ms：比 250ms 更稳（120Hz≈48 帧），延迟仍可接受
        val winNs = minOf(300_000_000L, refreshNs * 120).coerceAtLeast(200_000_000L)
        var start = end - winNs
        var n = times.count { it >= start }
        if (n < 4) {
            // 帧率很低时窗口不够，放宽到缓存允许的 1/2
            start = end - 1_200_000_000L
            n = times.count { it >= start }
        }
        val first = times.firstOrNull { it >= start } ?: return 0.0
        if (n < 2 || end <= first) return 0.0
        // 无偏公式：n 帧之间有 n-1 个间隔，用真实跨度算，消除窗口边界误差
        val fps = (n - 1).toDouble() * 1_000_000_000.0 / (end - first).toDouble()
        // 上限 = 面板刷新率（--latency 第一行），防止极端情况算出超过面板的假值
        // 上限固定 240：高刷屏（144/165）不得被面板刷新率误压到 120
        val maxFps = 240.0
        // jank：相邻 present 间隔超过 1.5 倍刷新周期；1% low：最长 1% 间隔的倒数
        val gaps = ArrayList<Long>(n)
        var prevBtn = -1L
        for (i in times.indices) {
            val tt = times[i]
            if (tt < start) continue
            if (prevBtn > 0) gaps.add(tt - prevBtn)
            prevBtn = tt
        }
        if (gaps.isNotEmpty()) {
            val jankTh = (refreshNs * 1.5).toLong()
            val discardTh = (refreshNs * 2).toLong()
            SfStats.jank = gaps.count { it > jankTh }
            SfStats.jankMs = gaps.filter { it > jankTh }.sum().toDouble() / 1_000_000.0
            SfStats.discard = gaps.count { it > discardTh }
            SfStats.maxFrameMs = gaps.max().toDouble() / 1_000_000.0
            gaps.sort()
            val idx = ((gaps.size - 1) * 0.99).toInt().coerceIn(0, gaps.size - 1)
            val worst = gaps[idx].coerceAtLeast(1L)
            SfStats.onePercentLow = 1_000_000_000.0 / worst
        } else {
            SfStats.jank = 0
            SfStats.onePercentLow = -1.0
        }
        return if (fps > maxFps) maxFps else fps
    }

// 去掉机型名的【品牌】前缀
fun stripBrand(s: String): String = s.substringAfter("】", s).trim()

// ANSI 颜色 → AnnotatedString（终端彩色输出）
fun ansiToAnnotated(src: String): androidx.compose.ui.text.AnnotatedString {
    val b = androidx.compose.ui.text.AnnotatedString.Builder()
    var i = 0
    var color: androidx.compose.ui.graphics.Color? = null
    while (i < src.length) {
        if (src[i] == '\u001b' && i + 1 < src.length && src[i + 1] == '[') {
            val end = src.indexOf('m', i + 2)
            if (end > 0) {
                val nums = src.substring(i + 2, end).split(';')
                for (n in nums) {
                    val v = n.toIntOrNull() ?: continue
                    color = when (v) {
                        0 -> null
                        30 -> androidx.compose.ui.graphics.Color(0xFF1C1C1E)
                        31 -> androidx.compose.ui.graphics.Color(0xFFD70000)
                        32 -> androidx.compose.ui.graphics.Color(0xFF00A300)
                        33 -> androidx.compose.ui.graphics.Color(0xFFB8860B)
                        34 -> androidx.compose.ui.graphics.Color(0xFF007AFF)
                        35 -> androidx.compose.ui.graphics.Color(0xFFAF52DE)
                        36 -> androidx.compose.ui.graphics.Color(0xFF00BCD4)
                        37 -> androidx.compose.ui.graphics.Color(0xFF6B6B6B)
                        90 -> androidx.compose.ui.graphics.Color(0xFF8E8E93)
                        91 -> androidx.compose.ui.graphics.Color(0xFFFF3B30)
                        92 -> androidx.compose.ui.graphics.Color(0xFF34C759)
                        93 -> androidx.compose.ui.graphics.Color(0xFFFFCC00)
                        94 -> androidx.compose.ui.graphics.Color(0xFF5AC8FA)
                        95 -> androidx.compose.ui.graphics.Color(0xFFFF2D55)
                        96 -> androidx.compose.ui.graphics.Color(0xFF32ADE6)
                        97 -> androidx.compose.ui.graphics.Color(0xFF1C1C1E)
                        else -> color
                    }
                }
                i = end + 1
                continue
            }
        }
        // 和列表抽屉同款浅底，默认文字用深色
        b.pushStyle(androidx.compose.ui.text.SpanStyle(color = color ?: androidx.compose.ui.graphics.Color(0xFF1C1C1E)))
        b.append(src[i])
        b.pop()
        i++
    }
    return b.toAnnotatedString()
}

// iOS 风格字体：Inter（最接近 SF Pro）
// 默认用 res/font；运行时若解析失败，会切到 assets/fonts 版本（见 FileManagerScreen 里的 LaunchedEffect）
var AppFontFamily by androidx.compose.runtime.mutableStateOf(
    // 默认就是 MiSans（res/font，构建时必然下载成功，失败则构建失败）
    androidx.compose.ui.text.font.FontFamily(
        androidx.compose.ui.text.font.Font(com.tencent.THY.R.font.misans_regular, androidx.compose.ui.text.font.FontWeight.Normal),
        androidx.compose.ui.text.font.Font(com.tencent.THY.R.font.misans_semibold, androidx.compose.ui.text.font.FontWeight.SemiBold)
    )
)
val AppTypography = androidx.compose.material3.Typography(
    bodyLarge = androidx.compose.material3.Typography().bodyLarge.copy(fontFamily = AppFontFamily),
    bodyMedium = androidx.compose.material3.Typography().bodyMedium.copy(fontFamily = AppFontFamily),
    bodySmall = androidx.compose.material3.Typography().bodySmall.copy(fontFamily = AppFontFamily),
    titleLarge = androidx.compose.material3.Typography().titleLarge.copy(fontFamily = AppFontFamily),
    titleMedium = androidx.compose.material3.Typography().titleMedium.copy(fontFamily = AppFontFamily),
    titleSmall = androidx.compose.material3.Typography().titleSmall.copy(fontFamily = AppFontFamily),
    labelLarge = androidx.compose.material3.Typography().labelLarge.copy(fontFamily = AppFontFamily),
    labelMedium = androidx.compose.material3.Typography().labelMedium.copy(fontFamily = AppFontFamily),
    labelSmall = androidx.compose.material3.Typography().labelSmall.copy(fontFamily = AppFontFamily),
    headlineLarge = androidx.compose.material3.Typography().headlineLarge.copy(fontFamily = AppFontFamily),
    headlineMedium = androidx.compose.material3.Typography().headlineMedium.copy(fontFamily = AppFontFamily),
    headlineSmall = androidx.compose.material3.Typography().headlineSmall.copy(fontFamily = AppFontFamily),
    displayLarge = androidx.compose.material3.Typography().displayLarge.copy(fontFamily = AppFontFamily),
    displayMedium = androidx.compose.material3.Typography().displayMedium.copy(fontFamily = AppFontFamily),
    displaySmall = androidx.compose.material3.Typography().displaySmall.copy(fontFamily = AppFontFamily)
)



// ─────────────────────────────────────────────────────────────
// 伪终端执行（openpty + fork/exec），和 MT 管理器同款交互环境
// 内联在 FileManager.kt 里，避免新增文件不被构建源集包含
// ─────────────────────────────────────────────────────────────
object PtyExec {
    private val loaded: Boolean by lazy {
        runCatching { System.loadLibrary("ptyexec"); true }.getOrDefault(false)
    }

    private external fun nativeOpenPty(cmd: String, rows: Int, cols: Int): Int
    private external fun nativeRead(fd: Int, buf: ByteArray): Int
    private external fun nativeWrite(fd: Int, buf: ByteArray): Int
    private external fun nativeClose(fd: Int)
    private external fun nativeIsAlive(): Boolean

    @Volatile private var availCache: Boolean? = null
    fun isAvailable(): Boolean {
        availCache?.let { return it }
        val r = try {
            if (!loaded) false else nativeOpenPty("true", 24, 80) >= 0
        } catch (t: Throwable) {
            android.util.Log.e("PtyExec", "isAvailable failed: ${t.javaClass.simpleName} ${t.message}")
            false
        }
        availCache = r
        return r
    }
    fun libLoaded(): Boolean = loaded

    fun open(cmd: String, rows: Int = 24, cols: Int = 80): Int =
        if (!loaded) -1 else runCatching { nativeOpenPty(cmd, rows, cols) }.getOrDefault(-1)

    fun read(fd: Int, buf: ByteArray): Int =
        runCatching { nativeRead(fd, buf) }.getOrDefault(-1)

    fun write(fd: Int, data: String): Int =
        runCatching { nativeWrite(fd, data.toByteArray()) }.getOrDefault(-1)

    fun close(fd: Int) {
        runCatching { nativeClose(fd) }
    }

    /** 子进程是否还活着（决定 PTY 读取循环何时结束） */
    fun isAlive(): Boolean = runCatching { nativeIsAlive() }.getOrDefault(false)
}


// 安装内核：两个按钮（直接安装 / 选择修补）——样式同应用操作菜单
private const val KERNEL_RISK_WARNING =
    "内核操作风险较高，可能导致无法开机、数据丢失或设备损坏。请确认已备份，出现问题不负责。"

@androidx.compose.runtime.Composable
private fun KernelChoiceDialog(
    onDismiss: () -> Unit,
    onDirect: () -> Unit,
    onPatch: () -> Unit,
    onInactiveSlot: () -> Unit
) {
    val kcScale = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.84f) }
    val kcAlpha = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kcScale.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 380f))
    }
    androidx.compose.runtime.LaunchedEffect(Unit) { kcAlpha.animateTo(1f, tween(140)) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val popView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(popView) } }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x33000000)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = kcScale.value
                        scaleY = kcScale.value
                        alpha = kcAlpha.value
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f)
                    }
                    .then(
                        if (kcAlpha.value < 0.995f) Modifier.blur(((1f - kcAlpha.value) * 4f).dp)
                        else Modifier
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { }
                    .width(240.dp)
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "安装内核",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onDirect() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("直接安装", fontSize = 16.sp, color = Color(0xFF1C1C1E), textAlign = TextAlign.Center)
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onPatch() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("选择修补", fontSize = 16.sp, color = Color(0xFF1C1C1E), textAlign = TextAlign.Center)
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onInactiveSlot() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("安装到未使用的槽位", fontSize = 16.sp, color = Color(0xFF1C1C1E), textAlign = TextAlign.Center)
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable { onDismiss() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// 选择修补第一步：选择内核（我们 APK 里的那几个 ko）——样式同应用操作菜单
@androidx.compose.runtime.Composable
private fun KernelKoDialog(
    names: List<String>,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    val kkScale = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.84f) }
    val kkAlpha = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kkScale.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 380f))
    }
    androidx.compose.runtime.LaunchedEffect(Unit) { kkAlpha.animateTo(1f, tween(140)) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val popView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(popView) } }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x33000000)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = kkScale.value
                        scaleY = kkScale.value
                        alpha = kkAlpha.value
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f)
                    }
                    .then(
                        if (kkAlpha.value < 0.995f) Modifier.blur(((1f - kkAlpha.value) * 4f).dp)
                        else Modifier
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { }
                    .width(240.dp)
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "选择内核",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Column {
                    names.forEach { n ->
                        val label = n.removeSuffix("_lkm.ko")
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable { onPick(n) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(label, fontSize = 16.sp, color = Color(0xFF1C1C1E), textAlign = TextAlign.Center)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable { onDismiss() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// 选择修补第二步：输入文件路径（重命名同款）
@androidx.compose.runtime.Composable
private fun KernelPathDialog(
    path: String,
    onPathChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onOk: () -> Unit
) {
    val pop = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.92f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        pop.animateTo(1f, androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val popView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { applyImmersiveToDialog(popView) } }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().background(Color(0x33000000)).imePadding(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .width(240.dp)
                    .graphicsLayer {
                        scaleX = pop.value; scaleY = pop.value
                        alpha = ((pop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(IosAlertCardColor)
            ) {
                Text(
                    "文件路径",
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(30.dp)
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0x11000000))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = path,
                        onValueChange = onPathChange,
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { onOk() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("确定", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                    }
                }
            }
        }
    }
}

// 公用确认弹窗：与文件页 pickConfirm 弹窗一比一（磨砂白边/28dp 投影/模糊缩放动画/38dp 按钮行）
@androidx.compose.runtime.Composable
fun AppConfirmDialog(
    title: String,
    accentWord: String? = null,
    accentColor: Long = 0xFF007AFF,
    okText: String = "确定",
    onCancel: () -> Unit,
    onOk: () -> Unit,
    body: String? = null,
    stacked: Boolean = false
) {
    val pop = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0.92f) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val popView = androidx.compose.ui.platform.LocalView.current
        // 动画：之前删玻璃时把这段一起删了，pop 停在 0.92 → alpha 恒为 0，弹窗内容看不见
        androidx.compose.runtime.LaunchedEffect(Unit) {
            runCatching {
                val w = (popView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                w?.setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            applyImmersiveToDialog(popView)
            pop.animateTo(1f, androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x33000000)),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .width(240.dp)
                    .then(
                        if (pop.value < 0.995f) {
                            Modifier.blur(((1f - pop.value) * 30f).coerceIn(0f, 4f).dp)
                        } else Modifier
                    )
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                        alpha = ((pop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .shadow(14.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(14.dp))
                    // 不透明的 iOS 浅灰（不做玻璃）
                    .background(IosAlertCardColor)
            ) {
                val commaAt = title.indexOf('，')
                val splitTitleBody = commaAt in 1..12 && commaAt < title.length - 1
                val spaceAt = title.indexOf(' ')
                val titlePrefixes = listOf(
                    "确认删除", "安装", "重置", "签名", "卸载", "重启", "下载", "搜索",
                    "恢复默认", "恢复", "设置", "设为", "删除", "执行", "移动", "复制",
                    "解压", "压缩", "保存", "分享"
                )
                val prefixTitle = titlePrefixes.firstOrNull { title.startsWith(it) }
                    ?: if (spaceAt in 1..8) title.substring(0, spaceAt) else null
                val confirmTitle = when {
                    body != null && !splitTitleBody -> title
                    splitTitleBody -> title.substring(0, commaAt)
                    else -> prefixTitle ?: "提示"
                }
                val confirmBody = body ?: if (splitTitleBody) title.substring(commaAt + 1) else title
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        val w = accentWord
                        if (w != null && confirmTitle.contains(w)) {
                            val idx = confirmTitle.indexOf(w)
                            append(confirmTitle.substring(0, idx))
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(accentColor)))
                            append(w)
                            pop()
                            append(confirmTitle.substring(idx + w.length))
                        } else {
                            append(confirmTitle)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        val w = accentWord
                        if (w != null && confirmBody.contains(w)) {
                            val idx = confirmBody.indexOf(w)
                            append(confirmBody.substring(0, idx))
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(accentColor)))
                            append(w)
                            pop()
                            append(confirmBody.substring(idx + w.length))
                        } else {
                            append(confirmBody)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                    fontSize = 13.sp,
                    color = Color(0xFF3C3C43),
                    textAlign = TextAlign.Center
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                if (stacked) {
                    androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(44.dp).clickable { onOk() },
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Text(okText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(44.dp).clickable { onCancel() },
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                    }
                } else {
                    androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable { onCancel() },
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Text("取消", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                        Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().clickable { onOk() },
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Text(okText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A84FF))
                        }
                    }
                }
            }
        }
    }
}


// ===== 背景毛玻璃工具（截屏 + 高斯近似 + 饱和度）=====
// 浏览器 backdrop-filter: blur(r) saturate(s) 在 Android 上只能自己算：
// 1) 先降采样加速；2) 三次 box blur 近似高斯；3) ColorMatrix 拉饱和度；4) 放回原尺寸
internal fun xyFindActivity(ctx: android.content.Context): android.app.Activity? {
    var c: android.content.Context? = ctx
    while (c is android.content.ContextWrapper) {
        if (c is android.app.Activity) return c
        c = c.baseContext
    }
    return null
}

private fun xyBoxBlur(src: IntArray, w: Int, h: Int, r: Int) {
    if (r <= 0) return
    val tmp = IntArray(w * h)
    // 横向
    for (y in 0 until h) {
        var sumA = 0; var sumR = 0; var sumG = 0; var sumB = 0
        val row = y * w
        for (i in -r..r) {
            val x = i.coerceIn(0, w - 1)
            val p = src[row + x]
            sumA += (p ushr 24) and 0xFF; sumR += (p ushr 16) and 0xFF
            sumG += (p ushr 8) and 0xFF; sumB += p and 0xFF
        }
        val div = 2 * r + 1
        for (x in 0 until w) {
            tmp[row + x] = ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)
            val outX = (x - r).coerceIn(0, w - 1)
            val inX = (x + r + 1).coerceIn(0, w - 1)
            val po = src[row + outX]; val pi = src[row + inX]
            sumA += ((pi ushr 24) and 0xFF) - ((po ushr 24) and 0xFF)
            sumR += ((pi ushr 16) and 0xFF) - ((po ushr 16) and 0xFF)
            sumG += ((pi ushr 8) and 0xFF) - ((po ushr 8) and 0xFF)
            sumB += (pi and 0xFF) - (po and 0xFF)
        }
    }
    // 纵向
    for (x in 0 until w) {
        var sumA = 0; var sumR = 0; var sumG = 0; var sumB = 0
        for (i in -r..r) {
            val y = i.coerceIn(0, h - 1)
            val p = tmp[y * w + x]
            sumA += (p ushr 24) and 0xFF; sumR += (p ushr 16) and 0xFF
            sumG += (p ushr 8) and 0xFF; sumB += p and 0xFF
        }
        val div = 2 * r + 1
        for (y in 0 until h) {
            src[y * w + x] = ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)
            val outY = (y - r).coerceIn(0, h - 1)
            val inY = (y + r + 1).coerceIn(0, h - 1)
            val po = tmp[outY * w + x]; val pi = tmp[inY * w + x]
            sumA += ((pi ushr 24) and 0xFF) - ((po ushr 24) and 0xFF)
            sumR += ((pi ushr 16) and 0xFF) - ((po ushr 16) and 0xFF)
            sumG += ((pi ushr 8) and 0xFF) - ((po ushr 8) and 0xFF)
            sumB += (pi and 0xFF) - (po and 0xFF)
        }
    }
}

/**
 * 截取当前 Activity 背景并做「模糊 + 饱和度」，返回原尺寸位图（失败返回 null）。
 * radius 建议 8~14（对应浏览器 blur(18~22px) 的观感），saturation 1.8 对齐 saturate(180%)
 */
/** 只截屏（必须在主线程调用），分辨率减半 */
internal fun xyCaptureActivityBitmap(activity: android.app.Activity): android.graphics.Bitmap? {
    return try {
        if (activity.isFinishing || activity.isDestroyed) return null
        val decor = activity.window.decorView
        if (!decor.isAttachedToWindow) return null
        val w = decor.width
        val h = decor.height
        if (w <= 0 || h <= 0) return null
        val capW = (w / 2).coerceAtLeast(1)
        val capH = (h / 2).coerceAtLeast(1)
        val bmp = android.graphics.Bitmap.createBitmap(capW, capH, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(bmp)
        c.scale(0.5f, 0.5f)
        decor.draw(c)
        bmp
    } catch (t: Throwable) {
        null
    }
}

/** 模糊 + 饱和度（纯计算，可放后台线程） */
internal fun xyBlurBitmap(src: android.graphics.Bitmap, radius: Int = 10, saturation: Float = 1.8f): android.graphics.Bitmap? {
    return try {
        val capW = src.width
        val capH = src.height
        if (capW <= 0 || capH <= 0) return null
        val small0 = src
        val full = small0
        // 降采样 2 倍再模糊
        val sw = (capW / 2).coerceAtLeast(1)
        val sh = (capH / 2).coerceAtLeast(1)
        val small = android.graphics.Bitmap.createScaledBitmap(full, sw, sh, true)
        val pixels = IntArray(sw * sh)
        small.getPixels(pixels, 0, sw, 0, 0, sw, sh)
        val r = radius.coerceIn(1, 24)
        repeat(3) { xyBoxBlur(pixels, sw, sh, r) }   // 三次 box blur ≈ 高斯
        small.setPixels(pixels, 0, sw, 0, 0, sw, sh)
        // 放大回原尺寸
        val big = android.graphics.Bitmap.createScaledBitmap(small, capW, capH, true)
        // 饱和度（输出按 capW×capH，卡片绘制时会放大，内存省一半以上）
        val out = android.graphics.Bitmap.createBitmap(capW, capH, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(out)
        val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
        val cm = android.graphics.ColorMatrix()
        cm.setSaturation(saturation)
        paint.colorFilter = android.graphics.ColorMatrixColorFilter(cm)
        canvas.drawBitmap(big, 0f, 0f, paint)
        full.recycle(); small.recycle(); big.recycle()
        out
    } catch (t: Throwable) {
        null
    }
}
