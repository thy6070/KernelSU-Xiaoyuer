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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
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
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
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
var xyWorkRoot: String = "/data/local/tmp"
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
    // 检查结果（远端 versionCode 更大时填充）
    val updateVer: String = "",
    val updateZip: String = "",
    val updateChangelog: String = ""
)

data class SuApp(val pkg: String, val label: String, val uid: Int, val allowed: Boolean, val icon: android.graphics.Bitmap? = null)

data class FsEntry(val name: String, val isDir: Boolean, val sizeText: String = "", val timeText: String = "")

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
    // 启动清理：撤销回收站里超过 1 天的备份（避免占用空间）
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                // ① 回收站：只留 1 天
                ProcessBuilder(suBin(), "--mount-master", "-c",
                    "find " + xyWorkRoot + "/xy_trash -mindepth 1 -mtime +1 -exec rm -rf {} + 2>/dev/null || true")
                    .redirectErrorStream(true).start().waitFor()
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
    // 预加载提示音：启动即准备好，弹窗出现瞬间就能响（不再有延迟/首次静音）
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching { ensurePopPlayer(appCtx) }
        }
    }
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
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            CardLoginSheet(appCtx) {
                showCardSheet = false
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
                    val f = java.io.File(fp)
                    if (f.isDirectory) {
                        leftPath = fp
                        FileLocate.path = fp
                        FileLocate.tick += 1
                    } else {
                        val pdir = f.parent
                        if (!pdir.isNullOrBlank()) {
                            leftPath = pdir
                            FileLocate.path = fp
                            FileLocate.tick += 1
                        }
                    }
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
    var showSearch by remember { mutableStateOf(false) }
    var searchQ by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<String>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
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
    // 长按背景截图（模拟 iOS 背景模糊）
    var ctxBlurBmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val ctxMenuView = androidx.compose.ui.platform.LocalView.current
    var forceSoPanelTick by remember { mutableStateOf(0) }
    var shareFailTick by remember { mutableStateOf(0) }
    var longPressFromRight by remember { mutableStateOf(false) }
    var editPath by remember { mutableStateOf<String?>(null) }
    var editText by remember { mutableStateOf("") }
    LaunchedEffect(FileLocate.tick) {
        val target = FileLocate.path ?: return@LaunchedEffect
        val dir = target.substringBeforeLast('/', "/")
        if (FileLocate.side == "R") {
            if (rightPath == dir) refreshTick += 1 else rightPath = dir
            rightHighlight = target
            longPressFromRight = true
        } else {
            if (leftPath == dir) refreshTick += 1 else leftPath = dir
            leftHighlight = target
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
                    // 直接执行清理（不经过列表 action，也不需要重新读应用列表）
                    val appsNow = runCatching { suAppsGlobal }.getOrNull() ?: emptyList()
                    withContext(Dispatchers.IO) { runCatching { performGameReset(appCtx, label, appsNow) } }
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
                    termDrawer = (termDrawer ?: "") + "重置 " + label + " .OK\n已完成 .OK\n"
                    val askResetReboot: () -> Unit = {
                        runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                        pickConfirmOk = "重启"; pickConfirmAccentWord = "重启"; pickConfirmAccentColor = 0xFF007AFF
                        pickConfirm = "重启完全生效" to {
                            uiScope.launch { withContext(Dispatchers.IO) { runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "reboot")).waitFor() } } }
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
                pickConfirmOk = "确定"; pickConfirmAccentWord = null
                pickConfirm = "重置 " + label + "？" to { doReset() }
            }
            // 进入即自动弹「重置 X ？」（取消时连抽屉一起收）
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching {
                    pickCancelClosesDrawer = true
                    pickConfirmOk = "确定"; pickConfirmAccentWord = null
                    pickConfirm = "重置 " + label + "？" to { doReset() }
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
            termDrawer = (termDrawer ?: "") + "提取完成 .OK\n已完成 .OK\n"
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
        // 已有 PTY 在跑：输入写进伪终端（su/vi 交互可用）
        val pfd = activePtyFd
        if (pfd >= 0) {
            runCatching { PtyExec.write(pfd, cmd + "\n") }
            termText = termText + cmd + "\n"
            return
        }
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
                    val fd = PtyExec.open(cmd)
                    if (fd >= 0) {
                        activePtyFd = fd
                        withContext(Dispatchers.IO) {
                            try {
                                val b = ByteArray(4096)
                                var idleMs = 0L
                                while (true) {
                                    val n = PtyExec.read(fd, b)
                                    if (n > 0) {
                                        idleMs = 0L
                                        val chunk = String(b, 0, n)
                                        withContext(Dispatchers.Main) { termText = termText + chunk }
                                    } else if (n == 0) break
                                    else {
                                        kotlinx.coroutines.delay(30); idleMs += 30
                                        if (!PtyExec.isAlive() && idleMs > 300L) break
                                        if (idleMs > 300000L) break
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

    // 目录滚动位置（根层共享，避免 key 重建丢状态）
    val dirScroll = remember { mutableStateMapOf<String, Int>() }
    val dirScrollOff = remember { mutableStateMapOf<String, Int>() }

    // 纯白背景（已删除自定义背景功能）
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(
                    // 面板/终端/编辑/预览：背景模糊 15dp
                    if (panel || termFull || editPath != null || previewPath != null) 15.dp else 0.dp
                )
        ) {
    Row(modifier = Modifier.fillMaxSize()) {
        key(leftPath) {
            BrowserPane(
                path = leftPath,
                dirScroll = dirScroll,
                dirScrollOff = dirScrollOff,
                pathAlignRight = false,
                pressedPath = longPressPath,
                onLongPressRow = { _, idx -> ctxMenuRow = idx },
                onRowPos = { p, y -> rowYs[p] = y },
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
                multiSel = leftMultiSel,
                onMultiSelect = { p6 -> leftMultiSel = leftMultiSel + p6 },
                onMultiDeselect = { p6 -> leftMultiSel = leftMultiSel - p6 },
                onActivate = { longPressFromRight = false },
                onZipExtractTo = { vp ->
                    val (zip, innerRaw) = ZipView.parse(vp)
                    val inner = innerRaw.trimEnd('/')
                    val name = inner.substringAfterLast('/')
                    // 判断是目录还是文件：entries 里有 "inner/..." 即为目录
                    val isDir = ZipView.entries.any { it == inner + "/" || it.startsWith(inner + "/") }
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
                                suNow("cd " + qt + " && unzip -o " + qz + " " + pat + " 2>&1", 120000L)
                            }.getOrDefault("")
                        }
                        out.lines().filter { it.isNotBlank() }.forEach { ln ->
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
                                                suNow("cd " + qt + " && unzip -o -P " + qp + " " + qz + " " + pat + " 2>&1", 120000L)
                                            }.getOrDefault("")
                                        }
                                        out2.lines().filter { it.isNotBlank() }.forEach { ln ->
                                            termDrawer = (termDrawer ?: "") + ln + "\n"
                                        }
                                        val ok2 = !(out2.contains("password", true) || out2.contains("incorrect", true))
                                        termDrawer = (termDrawer ?: "") + (if (ok2) "解压完成 .OK\n已完成 .OK\n" else "密码错误 .NO\n已完成 .NO\n")
                                        refreshTick += 1
                                    }
                                }
                            }
                            zipPwdVisible = true
                            return@launch
                        }
                        termDrawer = (termDrawer ?: "") + "解压完成 .OK\n已完成 .OK\n"
                        termDrawerConfirm = { termDrawerConfirm = null }
                        refreshTick += 1
                    }
                },
                modifier = Modifier.weight(1f),

            )
        }
        Column(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF4A4A4A))) {}
        key(rightPath) {
            BrowserPane(
                path = rightPath,
                dirScroll = dirScroll,
                dirScrollOff = dirScrollOff,
                pathAlignRight = true,
                pressedPath = longPressPath,
                onLongPressRow = { _, idx -> ctxMenuRow = idx },
                onRowPos = { p, y -> rowYs[p] = y },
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
                multiSel = rightMultiSel,
                onMultiSelect = { p6 -> rightMultiSel = rightMultiSel + p6 },
                onMultiDeselect = { p6 -> rightMultiSel = rightMultiSel - p6 },
                onActivate = { longPressFromRight = true },
                onZipExtractTo = { vp ->
                    val (zip, innerRaw) = ZipView.parse(vp)
                    val inner = innerRaw.trimEnd('/')
                    val name = inner.substringAfterLast('/')
                    // 判断是目录还是文件：entries 里有 "inner/..." 即为目录
                    val isDir = ZipView.entries.any { it == inner + "/" || it.startsWith(inner + "/") }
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
                                suNow("cd " + qt + " && unzip -o " + qz + " " + pat + " 2>&1", 120000L)
                            }.getOrDefault("")
                        }
                        out.lines().filter { it.isNotBlank() }.forEach { ln ->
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
                                                suNow("cd " + qt + " && unzip -o -P " + qp + " " + qz + " " + pat + " 2>&1", 120000L)
                                            }.getOrDefault("")
                                        }
                                        out2.lines().filter { it.isNotBlank() }.forEach { ln ->
                                            termDrawer = (termDrawer ?: "") + ln + "\n"
                                        }
                                        val ok2 = !(out2.contains("password", true) || out2.contains("incorrect", true))
                                        termDrawer = (termDrawer ?: "") + (if (ok2) "解压完成 .OK\n已完成 .OK\n" else "密码错误 .NO\n已完成 .NO\n")
                                        refreshTick += 1
                                    }
                                }
                            }
                            zipPwdVisible = true
                            return@launch
                        }
                        termDrawer = (termDrawer ?: "") + "解压完成 .OK\n已完成 .OK\n"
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
                                val probeApk = java.io.File(appCtx.cacheDir, "apk_probe.apk")
                                runCatching {
                                    if (!java.io.File(p).canRead()) {
                                        suNow("cp -f '" + p.replace("'", "'\\''") + "' '" + probeApk.absolutePath + "' ; chmod 644 '" + probeApk.absolutePath + "'")
                                    }
                                }
                                val readPath = if (probeApk.exists() && probeApk.length() > 0) probeApk.absolutePath else p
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
                                }.getOrNull()
                                termDrawer = nm0 + "  v" + (info0?.versionName ?: "") + "  " + (info0?.packageName ?: "") + "\n准备将此程序加载至桌面\n"
                                val askInstallApk: () -> Unit = {
                                    pickConfirmOk = "安装"
                                    pickConfirmAccentWord = null
                                    pickConfirm = "安装 " + nm0 + " ？" to {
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
                                                pickConfirmOk = "打开"
                                                pickConfirmAccentWord = "完成"
                                                pickConfirmAccentColor = 0xFF007AFF
                                                pickConfirm = nm + " 完成" to {
                                                    // 先用 root 打开（普通权限常因后台限制/冻结打不开）
                                                    uiScope.launch {
                                                        val launched = withContext(Dispatchers.IO) {
                                                            runCatching {
                                                                val li = appCtx.packageManager.getLaunchIntentForPackage(pkgNow)
                                                                val comp = li?.component
                                                                if (comp == null) false else {
                                                                    // 先解冻（有些 ROM 会冻结新装应用）
                                                                    Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                        "cmd package set-enabled-setting " + pkgNow + " default 2>/dev/null ; " +
                                                                        "am start -n " + comp.flattenToString() + " 2>&1")).waitFor()
                                                                    true
                                                                }
                                                            }.getOrDefault(false)
                                                        }
                                                        if (!launched) {
                                                            runCatching {
                                                                val it2 = appCtx.packageManager.getLaunchIntentForPackage(pkgNow)
                                                                if (it2 != null) appCtx.startActivity(it2.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                                                            }
                                                        }
                                                    }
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
                                withContext(Dispatchers.Main) {
                                    termDrawerTitle = file
                                    termDrawer = file + "\n" +
                                        "安装包：".padEnd(0) + p + "\n" +
                                        "模块 id：" + (zipId.ifEmpty { "（无法读取 module.prop）" }) + "\n" +
                                        "方式：ksud module install（/data/adb/ksud 优先，回退 libksud.so）\n" +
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
                                    // 和 MT 管理器一致：ELF 直接执行，文本脚本才用 sh
                                    // 绑小核 + 最低 nice + background cgroup，避免抢游戏 CPU
                                    "cd " + shq(dir) + " 2>/dev/null ; " +
                                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; export TERM=xterm-256color ; " +
                                        "EL=\$(for _c in /sys/devices/system/cpu/cpu[0-9]*; do _f=\$(cat \"\$_c/cpu_capacity\" 2>/dev/null); [ -n \"\$_f\" ] && echo \"\$_f,\${_c##*/}\"; done | sort -t, -n | awk -F, 'NR==1{m=\$1} \$1==m{printf \"%s,\",\$2}' | sed 's/,\$//') ; " +
                                        "[ -z \"\$EL\" ] && EL=\$(for _c in /sys/devices/system/cpu/cpu[0-9]*; do _f=\$(cat \"\$_c/cpufreq/cpuinfo_max_freq\" 2>/dev/null); [ -n \"\$_f\" ] && echo \"\$_f,\${_c##*/}\"; done | sort -t, -n | awk -F, 'NR==1{m=\$1} \$1==m{printf \"%s,\",\$2}' | sed 's/,\$//') ; " +
                                        "[ -z \"\$EL\" ] && EL=0,1,2,3 ; " +
                                        "ELM=0; for _n in \$(echo \"\$EL\" | tr ',' ' '); do ELM=\$((ELM | (1 << _n))); done; " +
                                        "taskset -p \$(printf '0x%x' \$ELM) \$\$ >/dev/null 2>&1; " +
                                        "echo \"[exec] 绑核=\$EL nice=19 cgroup=background\" >> " + shq(appCtx.filesDir.absolutePath + "/执行日志.txt") + " 2>/dev/null ; " +
                                        "[ -d /dev/cpuctl/background ] && echo \$\$ > /dev/cpuctl/background/cgroup.procs 2>/dev/null ; " +
                                        "if head -c 4 " + shq(p) + " 2>/dev/null | grep -q ELF ; then " +
                                        "chmod 755 " + shq(p) + " 2>/dev/null ; nice -n 19 " + shq(p) + " 2>&1 ; " +
                                        "else nice -n 19 sh " + shq(p) + " 2>&1 ; fi"
                                lower.endsWith(".zip") -> {
                                    // 模块 zip：走官方 ksud（/data/adb/ksud 优先）
                                    // 用 shell 判断（root 能查 /data/adb）；app 的 canExecute 会误判
                                    val libKsud = appCtx.applicationInfo.nativeLibraryDir + "/libksud.so"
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
                                    val key = soKey.trim()
                                    "cp -f \"$p\" /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                        "chmod 755 /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; " +
                                        (if (key.isEmpty()) "/data/local/tmp/xy_exec.so" else "/data/local/tmp/xy_exec.so -k \"$key\"") +
                                        " 2>&1 ; rm -f /data/local/tmp/xy_exec.so"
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
                                    if (elfMagic) {
                                        "cp -f " + shq(p) + " /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                            "chmod 755 /data/local/tmp/xy_exec.so 2>/dev/null ; " +
                                            "export TERM=xterm-256color ; /data/local/tmp/xy_exec.so 2>&1 ; " +
                                            "rm -f /data/local/tmp/xy_exec.so"
                                    } else {
                                        // 完全按 #1320 原样（那版实测能执行）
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
                            xlog("执行策略: 小核亲和(cpu_capacity) + nice 19 + background cgroup，ELF 优先")
                            // 脚本优先走真 PTY（openpty，和 MT 同款交互环境）
                            // 脚本执行走普通管道（和 MT 一致）：PTY 的 stdin 行为会和脚本里的 gzip 等命令冲突
                            if (!lower.endsWith(".zip") && !isApk(p) && PtyExec.isAvailable()) {
                                // 关键：PTY 里必须再套一层 su！execv 直接起 sh 是 App 身份（uid 10xxx），
                                // 会读不了源文件、写不了 /data/local/tmp（日志里 kworker: Permission denied 就是这个）
                                val suCmd = suBin() + " -c \"" + cmd.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""
                                val ptyFd = PtyExec.open(suCmd)
                                xlog("PTY open 结果 fd=" + ptyFd)
                                if (ptyFd >= 0) {
                                    activePtyFd = ptyFd
                                    try {
                                        val pbuf = ByteArray(4096)
                                        // 只要子进程还活着就一直等；退出才结束（不再用 4s 静止超时）
                                        var idleMs = 0L
                                        while (true) {
                                            val n = PtyExec.read(ptyFd, pbuf)
                                            if (n > 0) {
                                                idleMs = 0L
                                                val chunk = String(pbuf, 0, n)
                                                withContext(Dispatchers.Main) { termText = termText + chunk }
                                            } else if (n == 0) {
                                                break
                                            } else {
                                                kotlinx.coroutines.delay(30)
                                                idleMs += 30
                                                // 只有进程已退出或长时间(5min)无任何输出才收尾
                                                if (!PtyExec.isAlive() && idleMs > 300L) break
                                                if (idleMs > 300000L) break
                                            }
                                        }
                                    } finally {
                                        activePtyFd = -1
                                        PtyExec.close(ptyFd)
                                    }
                                    xlog("PTY 读取结束，输出长度=" + termText.length)
                                    // 把实际输出前 500 字也记下来（定位脚本为什么秒退）
                                    xlog("输出内容=" + termText.take(500).replace("\n", " ⏎ "))
                                    refreshTick += 1
                                    // 已用 PTY 跑完，跳过下面的 ProcessBuilder 分支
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
    val fileOp: (String, String) -> Unit = { op, arg ->
    // 多选批量：delete/copy/move 对选中列表一起执行
    val multi = leftMultiSel + rightMultiSel
    // >= 1 都走批量（多选模式只选 1 个时，selectedFile 是 null，走 else 分支会什么都不做）
    if (multi.isNotEmpty()) {
        val paths = multi.toList()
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
                                "n=\$(basename \"\$f\"); n=\${n%.zip}; " +
                                "echo \"-- 解压 \$n --\"; " +
                                "mkdir -p " + q(base) + "/\"\$n\" 2>/dev/null; " +
                                "unzip -o \"\$f\" -d " + q(base) + "/\"\$n\" 2>&1 | sed 's/^/  /'; " +
                                "[ -d " + q(base) + "/\"\$n\" ] && echo \"解压 \$n .OK\" || echo \"解压 \$n .NO\"; done"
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
                            // 只保留本次备份：先清空回收站再备份
                            val trash = xyWorkRoot + "/xy_trash/last"
                            // 逐个备份：必须显式指定目标路径（只给目录会让目录嵌套成 trash/name/name，撤回就对不上）
                            val prep = "rm -rf " + q(trash) + " ; mkdir -p " + q(trash) + " ; " +
                                "for f in " + list + "; do " +
                                "n=\$(basename \"\$f\"); t=" + q(trash) + "/\"\$n\" ; " +
                                "rm -rf \"\$t\" 2>/dev/null ; " +
                                "if cp -a \"\$f\" \"\$t\" 2>/dev/null; then echo \"备份 \$n .OK\"; " +
                                "else echo \"备份 \$n .NO\"; fi; done ; " +
                                "echo '--回收站内容--' ; ls -la " + q(trash) + " 2>&1"
                            val prepOut = ProcessBuilder(suBin(), "--mount-master", "-c", prep)
                                .redirectErrorStream(true).start()
                            val prepTxt = prepOut.inputStream.bufferedReader().readText()
                            prepOut.waitFor()
                            runCatching {
                                java.io.File("/sdcard/撤回日志.txt").appendText(
                                    java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                                    " 备份(" + paths.size + "项): " + prepTxt.replace("\n", " | ") + "\n")
                            }
                        }
                        // 删除不弹抽屉（撤回靠胶囊图标）；其他操作才显示日志
                        val opName = when (op) {
                            "delete" -> "删除"; "move" -> "移动"; "copy" -> "复制"; "unzip" -> "解压"; else -> op
                        }
                        if (op != "delete") {
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                termDrawerTitle = opName + " " + paths.size + " 项"
                                termDrawer = opName + " " + paths.size + " 项 → " + arg + "\n"
                            }
                        }
                        val proc = ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                            .redirectErrorStream(true).start()
                        // 逐行读：每个条目立即出现 .OK / .NO
                        val sbAll = StringBuilder()
                        proc.inputStream.bufferedReader().useLines { lines ->
                            lines.forEach { ln ->
                                if (ln.isNotBlank()) {
                                    sbAll.append(ln).append("\n")
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        termDrawer = (termDrawer ?: "") + ln + "\n"
                                    }
                                }
                            }
                        }
                        proc.waitFor()
                        if (op != "delete") {
                            // 统计失败数（输出里的 .NO 行数）
                            val failN = sbAll.lines().count { it.contains(".NO") }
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
                                    // 有失败 → 「N 处失败」+ 取消 / 重试
                                    pickConfirmOk = "重试"
                                    pickConfirmAccentWord = failN.toString()
                                    pickConfirmAccentColor = 0xFFFF3B30
                                    pickConfirmSingle = false
                                    pickConfirm = (failN.toString() + " 处失败") to {
                                        pickConfirmSingle = false
                                        // 重试：再跑一次同一命令
                                        uiScope.launch {
                                            withContext(Dispatchers.IO) {
                                                runCatching {
                                                    ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                                                        .redirectErrorStream(true).start().waitFor()
                                                }
                                            }
                                            refreshTick += 1
                                        }
                                    }
                                }
                            }
                        }
                        when (op) {
                            "delete" -> pendingUndo = UndoOp("delete", paths)
                            "move" -> pendingUndo = UndoOp("move", paths, listOf(arg))
                            "copy" -> pendingUndo = UndoOp("copy", paths, listOf(arg))
                            "unzip" -> {
                                // 解压撤回 = 删掉刚解出来的子目录
                                pendingUndo = UndoOp("delete", paths.map {
                                    arg.trimEnd('/') + "/" + it.substringAfterLast('/').removeSuffix(".zip")
                                })
                                // 在对面目录里高亮第一个解出来的
                                val firstOut = arg.trimEnd('/') + "/" + paths.first().substringAfterLast('/').removeSuffix(".zip")
                                FileLocate.side = if (longPressFromRight) "L" else "R"
                                FileLocate.path = firstOut
                                FileLocate.tick += 1
                            }
                            else -> pendingUndo = null
                        }
                    }
                } catch (t: Throwable) {}
            }
            leftMultiSel = emptySet()
            rightMultiSel = emptySet()
            // 多选批量结束后：清掉单击选中/长按态，否则会残留一行看着像"自动选中一个"
            selectedFile = null
            longPressPath = null
            refreshTick += 1
        }
    } else run {
    val srcPath = longPressPath ?: selectedFile
    if (srcPath != null) {
        uiScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                    val dir = srcPath.substringBeforeLast('/', "/")
                    val name = srcPath.substringAfterLast('/')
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
                                lp2.endsWith(".tar.bz2") -> "tar -xjf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".tar") -> "tar -xf " + q(srcPath) + " -C " + q(dst)
                                lp2.endsWith(".7z") -> "7z x -y -o" + q(dst) + " " + q(srcPath)
                                lp2.endsWith(".rar") -> "unrar x -o+ " + q(srcPath) + " " + q(dst)
                                else -> "unzip -o " + q(srcPath) + " -d " + q(dst)
                            }
                        }
                        "rename" -> "mv -f " + q(srcPath) + " " + q(dir + "/" + arg)
                        // 备份 + 删除合并到同一条 su -c 里（原来分两次启动 su，延迟 400ms+）
                        "delete" -> "rm -rf " + q(xyWorkRoot + "/xy_trash/last") + " ; mkdir -p " + q(xyWorkRoot + "/xy_trash/last") + " ; " +
                            "cp -a " + q(srcPath) + " " + q(xyWorkRoot + "/xy_trash/last") + "/ 2>/dev/null ; rm -rf " + q(srcPath)
                        "install" -> "cp -f " + q(srcPath) + " /data/local/tmp/xy_install.apk && chmod 644 /data/local/tmp/xy_install.apk && pm install -r -d -g --user 0 /data/local/tmp/xy_install.apk 2>&1 | tail -n 5 ; rm -f /data/local/tmp/xy_install.apk"
                        "edit" -> "chmod 644 " + q(srcPath)
                        else -> ""
                    }
                    var ok = true
                    if (cmd.isNotEmpty()) {
                        if (op == "delete") {
                            // 备份已在 delete 命令里合并完成，这里不再单独启动 su
                        }
                        // 移动/复制：iOS 弹窗进度（真进度：先统计源条目数，执行中轮询目标条目数）
                        val isMoveLike = op == "move" || op == "copy"
                        // 解压也要逐行显示（unzip 会输出每个 inflating:）
                        val isVerbose = isMoveLike || op == "unzip"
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
                            val baseText = (if (op == "move") "移动：" else "复制：") + srcPath + "\n" +
                                "目标：" + arg + "\n" +
                                "共 " + total + " 项\n"
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                termDrawerTitle = name
                                termDrawer = baseText
                            }
                            // 逐行输出（每移动/复制一个文件就一行 .OK/.NO），不再轮询
                        }
                        val proc = ProcessBuilder(suBin(), "--mount-master", "-c", cmd)
                            .redirectErrorStream(true).start()
                        val txt: String
                        if (isVerbose) {
                            // 逐行读：每个条目立即出现在抽屉里
                            val sbTxt = StringBuilder()
                            proc.inputStream.bufferedReader().useLines { lines ->
                                lines.forEach { ln ->
                                    if (ln.isNotBlank()) {
                                        sbTxt.append(ln).append("\n")
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            termDrawer = (termDrawer ?: "") + ln + "\n"
                                        }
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
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                val baseText = termDrawer?.substringBefore("进度：") ?: ""
                                termDrawer = baseText + (if (arrived) vOut + " .OK\n" else "目标不存在 .NO\n") +
                                    (if (op == "move") "移动完成 .OK\n" else "复制完成 .OK\n") +
                                    "已完成 " + (if (arrived) ".OK\n" else ".NO\n")
                                termDrawerConfirm = { termDrawerConfirm = null }
                            }
                            if (!arrived) ok = false
                        }
                        when (op) {
                            "delete" -> pendingUndo = UndoOp("delete", listOf(srcPath))
                            "move" -> pendingUndo = UndoOp("move", listOf(srcPath), listOf(arg))
                            "copy" -> pendingUndo = UndoOp("copy", listOf(srcPath), listOf(arg))
                            "rename" -> pendingUndo = UndoOp("rename", listOf(srcPath), listOf(dir + "/" + arg))
                            else -> pendingUndo = null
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
            if (op == "move" || op == "copy") {
                val dest = arg.trimEnd('/') + "/" + srcPath.substringAfterLast('/')
                if (arg.trimEnd('/') == leftPath.trimEnd('/')) leftHighlight = dest
                else if (arg.trimEnd('/') == rightPath.trimEnd('/')) rightHighlight = dest
            }
            refreshTick += 1
            longPressPath = null
            if (op == "delete") selectedFile = null   // 删除后清掉选中，否则快捷条还挂着
            runOk = true
            runMessage = if (op == "share") null else ("已完成")

        }
    }
    }
}

    androidx.compose.material3.MaterialTheme(typography = AppTypography) {
    ProMaxIsland(
        onNavigate = onNavigate,
        panelOpen = panel,
        selectedFile = selectedFile,
        onClearSelection = { selectedFile = null },
        onGoLeft = { pth ->
            val f = java.io.File(pth)
            if (f.isFile) {
                leftPath = f.parent ?: "/"
                leftHighlight = pth
                refreshTick += 1
            } else {
                leftPath = pth
                leftHighlight = null
            }
        },
        onGoRight = { pth ->
            val f = java.io.File(pth)
            if (f.isFile) {
                rightPath = f.parent ?: "/"
                rightHighlight = pth
                refreshTick += 1
            } else {
                rightPath = pth
                rightHighlight = null
            }
        },
        onExtractPick = {
            // 打开抽屉选应用（后台加载列表）
            uiPickerTitle = "选择要提取的应用"
            uiPickerSelected = null
            uiPicker = emptyList()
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
                    }
                    uiPickerAction = { label ->
                        val pkg = pairs.firstOrNull { it.second == label }?.first ?: ""
                        appMenuLabel = label
                        appMenuPkg = pkg
                        // 抽屉保持打开，操作菜单叠在上面
                    }
                } catch (t: Throwable) {}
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
                    termDrawer = (termDrawer ?: "") + "读取授权信息：" + (if (hasProfile) "已存在 " + pkg + " 的 profile" else "无 profile，将新建 " + pkg + " 的 profile") + (if (hasProfile) " .OK" else " .NO") + "\n"
                    termDrawer = (termDrawer ?: "") + "当前授权：allowSu=" + before + "，目标：allowSu=" + (!signed) + " .OK\n"
                    termDrawer = (termDrawer ?: "") + "构造 Profile(name=" + pkg + ", currentUid=" + uid + ", allowSu=" + (!signed) + ") .OK\n"
                    termDrawer = (termDrawer ?: "") + "写入位置：/data/adb/ksu/profile 对应包名 " + pkg + " .OK\n"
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
                            pickConfirm = label + " 完成" to {
                                // 用 root 打开（普通权限可能被冻结/后台限制挡住）
                                uiScope.launch {
                                    val done = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val li = appCtx.packageManager.getLaunchIntentForPackage(pkg)
                                            val comp = li?.component ?: return@runCatching false
                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                "am start -n " + comp.flattenToString() + " 2>&1")).waitFor()
                                            true
                                        }.getOrDefault(false)
                                    }
                                    if (!done) runCatching {
                                        val it2 = appCtx.packageManager.getLaunchIntentForPackage(pkg)
                                        if (it2 != null) appCtx.startActivity(it2.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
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
                    pickConfirm = (if (signed) "卸载 " + label + " 签名？" else "签名 " + label + "？") to {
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
                termDrawer = (termDrawer ?: "") + "提取完成 .OK\n已完成 .OK\n"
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
            // 分岛点击：打开模式面板（FPS+/禁用温控/执行此文件）
            uiScope.launch {
                panelP.snapTo(0f)
                panel = true
                panelP.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
        },
        termText = termText,
        termInput = termInput,
        onTermInput = { termInput = it },
        onTermRun = {
            val cmd = termInput
            // 允许空输入（发送换行给等待中的脚本）
            if (true) {
                termInput = ""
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
                    uiScope.launch {
                        val out = withContext(Dispatchers.IO) { Shell.cmd(cmd).exec() }
                        termText = termText + out.out.joinToString("\n") + out.err.joinToString("\n") + "\n"
                    }
                }
            }
        },
        onAction = doActionFile,
        onTermClose = {
            // 岛内终端关闭：岛收起 + 摇摆（expanded 在这个作用域不可见，用 swayTick 驱动）
            showTerminal = false
            termHideTick += 1
            swayTick += 1
        },
        onSearch = { showSearch = true },
        fromRight = longPressFromRight,
        onArchiveEnter = {
            // 定位（高亮）时没有选中态，回退用 leftHighlight 路径
            val p0 = longPressPath ?: selectedFile ?: leftHighlight
            // 校验：必须真实存在（用 root 判断，App 读不到 Android/data 下文件但 root 能）
            val p = if (p0 != null && runCatching {
                    suNow("test -f '" + p0.replace("'", "'\\''") + "' && echo ok 2>/dev/null").contains("ok")
                }.getOrDefault(false)) p0 else null
            if (p != null) {
                // 各种压缩包：MT 式虚拟浏览（只列条目，点文件才解压那一个）
                val lpArc = p.lowercase()
                val isTarLike = lpArc.endsWith(".tar") || lpArc.endsWith(".tar.gz") || lpArc.endsWith(".tgz") ||
                    lpArc.endsWith(".tar.xz") || lpArc.endsWith(".txz") || lpArc.endsWith(".tar.bz2") ||
                    lpArc.endsWith(".tbz2") || lpArc.endsWith(".tar.zst")
                val isZipView = lpArc.endsWith(".zip") || isTarLike || lpArc.endsWith(".7z") || lpArc.endsWith(".rar")
                if (isZipView) {
                    uiScope.launch {
                        val list = withContext(Dispatchers.IO) {
                            val qz = "'" + p.replace("'", "'\\''") + "'"
                            // tar 系列 / 7z / rar 只列条目
                            if (isTarLike) {
                                var out = runCatching { suNow("tar -tf " + qz + " 2>/dev/null") }.getOrDefault("")
                                if (out.isBlank()) out = runCatching { suNow("tar -tJf " + qz + " 2>/dev/null") }.getOrDefault("")
                                if (out.isBlank()) out = runCatching { suNow("tar -tjf " + qz + " 2>/dev/null") }.getOrDefault("")
                                val e0 = out.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                if (e0.isNotEmpty()) return@withContext e0.distinct()
                            }
                            if (lpArc.endsWith(".7z")) {
                                val out = runCatching { suNow("7z l -ba " + qz + " 2>/dev/null") }.getOrDefault("")
                                val e0 = out.lines().mapNotNull { ln ->
                                    val parts = ln.trim().split(Regex("\\s+"))
                                    if (parts.size >= 6) parts.drop(5).joinToString(" ") else null
                                }.filter { it.isNotEmpty() }
                                if (e0.isNotEmpty()) return@withContext e0.distinct()
                            }
                            if (lpArc.endsWith(".rar")) {
                                var out = runCatching { suNow("unrar lb " + qz + " 2>/dev/null") }.getOrDefault("")
                                if (out.isBlank()) out = runCatching { suNow("7z l -ba " + qz + " 2>/dev/null") }.getOrDefault("")
                                val e0 = out.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("Archive") }
                                if (e0.isNotEmpty()) return@withContext e0.distinct()
                            }
                            // 多级回退：unzip -Z1（Info-ZIP）→ unzip -l 解析 → 7z → busybox
                            var out = runCatching { suNow("unzip -Z1 " + qz + " 2>/dev/null") }.getOrDefault("")
                            var entries = out.lines().map { it.trim() }
                                .filter { it.isNotEmpty() && !it.startsWith("Archive:") && !it.contains("End-of-central") }
                            if (entries.isEmpty()) {
                                out = runCatching { suNow("unzip -l " + qz + " 2>/dev/null") }.getOrDefault("")
                                entries = out.lines().mapNotNull { ln ->
                                    // unzip -l:  "  Length      Date    Time    Name"
                                    val m = Regex("^\\s*\\d+\\s+\\S+\\s+\\S+\\s+(.+)$").find(ln)
                                    m?.groupValues?.get(1)?.trim()
                                }.filter { it.isNotEmpty() && it != "Name" && !it.startsWith("----") && !it.contains("files") }
                            }
                            if (entries.isEmpty()) {
                                out = runCatching { suNow("7z l -ba " + qz + " 2>/dev/null") }.getOrDefault("")
                                entries = out.lines().mapNotNull { ln ->
                                    val parts = ln.trim().split(Regex("\\s+"))
                                    if (parts.size >= 6) parts.drop(5).joinToString(" ") else null
                                }.filter { it.isNotEmpty() }
                            }
                            if (entries.isEmpty()) {
                                out = runCatching { suNow("busybox unzip -l " + qz + " 2>/dev/null") }.getOrDefault("")
                                entries = out.lines().mapNotNull { ln ->
                                    val m = Regex("^\\s*\\d+\\s+\\S+\\s+\\S+\\s+(.+)$").find(ln)
                                    m?.groupValues?.get(1)?.trim()
                                }.filter { it.isNotEmpty() && it != "Name" }
                            }
                            entries.distinct()
                        }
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
                                lp2.endsWith(".tar.bz2") -> "tar -xjf " + q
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
                termDrawer = p.substringAfterLast('/') + "\n准备安装此模块\n"
                val doMountModule: () -> Unit = {
                    termDrawerConfirm = null
                uiScope.launch {
                    running = true
                    runMessage = null
                    
                    // 和 KSU 管理器一致：读 id → 清理残留 → ksud 原版安装 → 验证
                    termDrawer = (termDrawer ?: "") + "读取模块信息：" + p.substringAfterLast('/') + " .OK\n"
                    val q = "'" + p.replace("'", "'\''") + "'"
                    val cmd = "ZID=$(unzip -p " + q + " module.prop 2>/dev/null | grep '^id=' | cut -d= -f2 | tr -d '\r') ; " +
                        "[ -n \"\$ZID\" ] && { rm -rf \"/data/adb/modules/\$ZID\" \"/data/adb/modules_update/\$ZID\" ; } ; " +
                        "export HOME=" + xyWorkRoot + " ; export TMPDIR=" + xyWorkRoot + " ; " +
                        "KSUD=" + shq(appCtx.applicationInfo.nativeLibraryDir + "/libksud.so") + " ; [ -x \"\$KSUD\" ] || KSUD=/data/adb/ksud ; " +
                        "\"\$KSUD\" module install " + q + " 2>&1 ; " +
                        "echo '--- verify:' ; " +
                        "if [ -f \"/data/adb/modules/\$ZID/module.prop\" ] || [ -f \"/data/adb/modules_update/\$ZID/module.prop\" ]; then " +
                        "echo \"[OK] \$ZID installed\" ; else echo \"[FAIL] \$ZID incomplete\" ; fi"
                    kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                    termDrawer = (termDrawer ?: "") + "清理旧版本残留并调用 ksud 执行安装 .OK\n"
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
                            proc.inputStream.bufferedReader().useLines { lines ->
                                lines.forEach { line ->
                                    withContext(Dispatchers.Main) {
                                        termDrawer = ((termDrawer ?: "") + line + "\n")
                                    }
                                }
                            }
                            proc.waitFor()
                            withContext(Dispatchers.Main) {
                                termDrawer = ((termDrawer ?: "") + "已结束 .OK\n")
                                termDrawer = ((termDrawer ?: "") + "已完成 .OK\n")
                                // 模块安装完成 → 自动弹「重启完全生效」
                                val askRebootMod: () -> Unit = {
                                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                                    pickConfirmOk = "重启"
                                    pickConfirmAccentWord = "重启"
                                    pickConfirmAccentColor = 0xFF007AFF
                                    pickConfirm = "重启完全生效" to {
                                        uiScope.launch {
                                            withContext(Dispatchers.IO) {
                                                runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "reboot")).waitFor() }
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
                    } catch (t: Throwable) {
                        termDrawer = ((termDrawer ?: "") + "挂载失败: " + (t.message ?: "") + "\n已结束 .NO\n")
                    }
                    activeProc = null
                    running = false
                    try {
                        Shell.getShell().close()
                    } catch (t: Throwable) {
                    }
                }
            }
                // 模块安装：进入等待界面后自动弹「安装此模块 ？」
                val askMountModule: () -> Unit = {
                    pickConfirmOk = "安装"
                    pickConfirmAccentWord = null
                    pickConfirm = "安装此模块 ？" to { doMountModule() }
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
                    .shadow(24.dp, SmoothCornerShape(20.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(20.dp))
                    .background(Color(0xFFF2F2F7))
                    .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(20.dp))
            ) {
                Text(
                    "压缩包密码",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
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
                        .height(34.dp)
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
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .clickable { zipPwdVisible = false; zipPwdOnOk = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, color = Color(0xFFFF3B30))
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
                        Text("解压", fontSize = 15.sp, color = Color(0xFF007AFF))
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
                    .shadow(24.dp, SmoothCornerShape(20.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(20.dp))
                    .background(Color(0xFFF2F2F7))
                    .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(20.dp))
            ) {
                Text(
                    text = "重命名",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(34.dp)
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
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { cmRenamePath = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, color = Color(0xFFFF3B30))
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
                        Text("确定", fontSize = 15.sp, color = Color(0xFF007AFF))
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
    // 改机型：独立 Dialog（叠在超级用户列表之上，不顶掉它）
    if (dfPickOpen) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { dfPickOpen = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF2F2F7), SmoothCornerShape(16.dp))
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "改机型 · " + dfPickLabel,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.heightIn(max = 480.dp)
                ) {
                    items(dfPickNames.size) { i ->
                        val o = dfPickObjs[i]
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val pkg0 = dfPickPkg
                                        val label0 = dfPickLabel
                                        // 机型列表不关，日志 Dialog 叠在它上面
                                        dfLogTitle = label0
                                        dfLogIcon = runCatching {
                                            val d: android.graphics.drawable.Drawable =
                                                appCtx.packageManager.getApplicationIcon(pkg0)
                                            val w = d.intrinsicWidth.coerceAtLeast(1)
                                            val h = d.intrinsicHeight.coerceAtLeast(1)
                                            val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                                            val c = android.graphics.Canvas(bmp)
                                            d.setBounds(0, 0, w, h)
                                            d.draw(c)
                                            bmp.asImageBitmap()
                                        }.getOrNull()
                                        dfLogText = ""
                                        dfLogOpen = true
                                        Thread {
                                            dfApplyModel(appCtx, pkg0, label0, o) { line ->
                                                (appCtx as? android.app.Activity)?.runOnUiThread {
                                                    dfLogText = dfLogText + line + "\n"
                                                }
                                            }
                                        }.start()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = o.optString("name", o.optString("id")),
                                    fontSize = 15.sp,
                                    color = Color(0xFF1C1C1E),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(0.33.dp).background(Color(0x14000000)))
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                Text(
                    text = "取消",
                    modifier = Modifier.fillMaxWidth().clickable { dfPickOpen = false }.padding(vertical = 14.dp),
                    fontSize = 15.sp,
                    color = Color(0xFFFF3B30),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // 改机型日志：独立 Dialog，叠在机型列表之上
    if (dfLogOpen) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { dfLogOpen = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF2F2F7), SmoothCornerShape(16.dp))
                    .padding(vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val ic = dfLogIcon
                    if (ic != null) {
                        androidx.compose.foundation.Image(
                            bitmap = ic,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp).clip(SmoothCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = dfLogTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C1C1E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                androidx.compose.foundation.rememberScrollState().let { sc ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(sc)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        dfLogText.split("\n").filter { it.isNotEmpty() }.forEach { line ->
                            Text(
                                text = line,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = when {
                                    line.endsWith(".OK") -> Color(0xFF0A84FF)
                                    line.endsWith(".NO") -> Color(0xFFFF3B30)
                                    else -> Color(0xFF1C1C1E)
                                },
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                Text(
                    text = "完成",
                    modifier = Modifier.fillMaxWidth().clickable {
                        dfLogOpen = false
                        dfPickOpen = false
                    }.padding(vertical = 14.dp),
                    fontSize = 15.sp,
                    color = Color(0xFF0A84FF),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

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
                    .background(Color(0x66000000))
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
                    .width(260.dp)
                    .shadow(20.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x2E000000), spotColor = Color(0x2E000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(Color(0xFFF2F2F7))
                    .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(14.dp))
            ) {
                // 标题：应用名（居中，与长按菜单同字号）
                Text(
                    text = appMenuLabel,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
                    "改机型" to {
                        val pkgTmp = amPkg
                        val labelTmp = appMenuLabel
                        appMenuPkg = null
                        dfOpenPicker(appCtx, pkgTmp, labelTmp) { line ->
                            (appCtx as? android.app.Activity)?.runOnUiThread {
                                termDrawer = (termDrawer ?: "") + line + "\n"
                            }
                        }
                    },
                    "重置" to {
                        val pkgTmp = amPkg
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
                            .height(42.dp)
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

    // iOS 风格长按菜单（白色圆角卡片 + 选项行 + 图标）
    val cmPath = ctxMenuPath
    if (cmPath != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { ctxMenuPath = null },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = true,
                dismissOnBackPress = true,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val cmView = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.LaunchedEffect(Unit) {
                applyImmersiveToDialog(cmView)
                // 去掉系统变暗遮罩（背景由模糊呈现，不再压暗）
                try {
                    (cmView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.setDimAmount(0f)
                } catch (t: Throwable) {}
            }
            val isDirCm = longPressIsDir
            val cmName = cmPath.substringAfterLast('/')
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) { ctxMenuClosing = true }
            ) {
            // 不铺截图/不压暗（长按时只放大那一行，背景保持原样清晰）
            // 菜单贴在长按行的分割线附近：优先下方，空间不够则上方，避免遮住放大的行
            // 从长按位置（右下角）展开：scale 0.86 → 1 + 淡入
            val cmScale = remember { androidx.compose.animation.core.Animatable(0.84f) }
            val cmAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(Unit) {
                // iOS 那种丝滑：轻阻尼弹簧，从左下角向右上弹出
                cmScale.animateTo(
                    1f,
                    androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 380f)
                )
            }
            LaunchedEffect(Unit) {
                cmAlpha.animateTo(1f, tween(140))
            }
            // 关闭：ease-in 150ms 缩回淡出后再关（点空白/返回也走这里）
            LaunchedEffect(ctxMenuClosing) {
                if (ctxMenuClosing) {
                    // 收起：iOS 式干脆（160ms，轻微加速）
                    kotlinx.coroutines.coroutineScope {
                        launch {
                            cmScale.animateTo(
                                0.7f,
                                tween(160, easing = androidx.compose.animation.core.FastOutLinearInEasing)
                            )
                        }
                        launch {
                            cmAlpha.animateTo(0f, tween(160, easing = androidx.compose.animation.core.FastOutLinearInEasing))
                        }
                    }
                    ctxMenuClosing = false
                    ctxMenuPath = null
                }
            }
            Column(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { }
                    // 直接屏幕中间
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp)
                    .width(260.dp)
                    .graphicsLayer {
                        scaleX = cmScale.value
                        scaleY = cmScale.value
                        alpha = cmAlpha.value
                        // 动画原点：菜单靠近长按文件的那一侧的底角
                        // 锚点固定左下角：展开向右上弹出，收起向左下缩回
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f)
                    }
                    .then(
                        if (cmAlpha.value < 0.995f) Modifier.blur(((1f - cmAlpha.value) * 4f).dp)
                        else Modifier
                    )
                    .shadow(20.dp, SmoothCornerShape(14.dp), clip = false, ambientColor = Color(0x2E000000), spotColor = Color(0x2E000000))
                    .clip(SmoothCornerShape(14.dp))
                    .background(Color(0xFFF2F2F7))
                    .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(14.dp))
            ) {
                // 顶部：文件名（居中）
                Text(
                    text = cmName,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x22000000)))
                // 操作行
                data class CmItem(val label: String, val red: Boolean = false, val act: () -> Unit)
                val items = ArrayList<CmItem>()
                // 菜单项：复用原面板的 fileOp 实现
                fun cmPanel() { longPressPath = cmPath; longPressIsDir = isDirCm; ctxMenuPath = null; longPressTick += 1 }
                fun cmFile(op: String, arg: String = "") {
                    longPressPath = cmPath
                    longPressIsDir = isDirCm
                    ctxMenuClosing = true
                    fileOp(op, arg)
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
                                    // 和主入口一致：>2MB 脚本绑小核 + 最低优先级，不抢游戏大核
                                    val qp = "'" + p.replace("'", "'\\''") + "'"
                                    val cmd = "SZ=\$(stat -c%s " + qp + " 2>/dev/null || echo 0); " +
                                        "NC=\$(nproc 2>/dev/null || echo 8); " +
                                        "if [ \"\$SZ\" -gt 2097152 ]; then " +
                                        "  LAST=\$(( NC >= 8 ? 3 : (NC >= 4 ? NC/2 - 1 : 0) )); " +
                                        "  MASK=\$(seq -s, 0 \$LAST); " +
                                        "  if command -v taskset >/dev/null 2>&1; then nice -n 19 taskset -c \"\$MASK\" sh " + qp + " 2>/dev/null; " +
                                        "  else nice -n 19 sh " + qp + " 2>/dev/null; fi; " +
                                        "else sh " + qp + " 2>/dev/null; fi"
                                    Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", cmd)).waitFor()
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
                val cmIsArchive = cmLower.endsWith(".zip") || cmLower.endsWith(".tar") ||
                    cmLower.endsWith(".gz") || cmLower.endsWith(".7z") || cmLower.endsWith(".rar") || cmLower.endsWith(".xz")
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
                val otherDir = if (cmPath.startsWith(leftPath.trimEnd('/') + "/")) rightPath else leftPath
                // 移动/复制（直接移到/复制到另一侧目录）
                // 压缩包内：文件不在磁盘上 → 「移动」改为「解压到对面」
                if (ZipView.isZipPath(cmPath)) {
                    items.add(CmItem("解压") {
                        val vp = cmPath
                        val (zipP, innerRaw) = ZipView.parse(vp)
                        val inner = innerRaw.trimEnd('/')
                        val nm = inner.substringAfterLast('/')
                        val isDirE = ZipView.entries.any { it == inner + "/" || it.startsWith(inner + "/") }
                        val dstDir = otherDir
                        ctxMenuPath = null
                        uiScope.launch {
                            termDrawerTitle = nm
                            termDrawerIcon = null
                            termDrawer = "解压：" + nm + (if (isDirE) "/（整个目录）" else "") + "\n" +
                                "源压缩包：" + zipP + "\n" +
                                "目标目录：" + dstDir + "\n"
                            var out = withContext(Dispatchers.IO) {
                                runCatching {
                                    val qz = "'" + zipP.replace("'", "'\\''") + "'"
                                    val qt = "'" + dstDir.replace("'", "'\\''") + "'"
                                    val pat = if (isDirE) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                    suNow("cd " + qt + " && unzip -o " + qz + " " + pat + " 2>&1", 120000L)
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
                                            out = withContext(Dispatchers.IO) {
                                                runCatching {
                                                    val qz = "'" + zipP.replace("'", "'\\''") + "'"
                                                    val qt = "'" + dstDir.replace("'", "'\\''") + "'"
                                                    val qp = "'" + pwd.replace("'", "'\\''") + "'"
                                                    val pat = if (isDirE) "'" + (inner + "/").replace("'", "'\\''") + "*'" else "'" + inner.replace("'", "'\\''") + "'"
                                                    suNow("cd " + qt + " && unzip -o -P " + qp + " " + qz + " " + pat + " 2>&1", 120000L)
                                                }.getOrDefault("")
                                            }
                                            needPwd = out.contains("password", true) || out.contains("incorrect", true)
                                            out.lines().filter { it.isNotBlank() }.forEach { ln ->
                                                termDrawer = (termDrawer ?: "") + ln + "\n"
                                            }
                                            termDrawer = (termDrawer ?: "") + (if (needPwd) "密码错误 .NO\n已完成 .NO\n" else "解压完成 .OK\n已完成 .OK\n")
                                            termDrawerConfirm = { termDrawerConfirm = null }
                                            refreshTick += 1
                                        }
                                    }
                                }
                                zipPwdVisible = true
                                termDrawer = (termDrawer ?: "") + "该压缩包需要密码\n"
                                return@launch
                            }
                            out.lines().filter { it.isNotBlank() }.forEach { ln ->
                                termDrawer = (termDrawer ?: "") + ln + "\n"
                            }
                            termDrawer = (termDrawer ?: "") + "解压完成 .OK\n已完成 .OK\n"
                            termDrawerConfirm = { termDrawerConfirm = null }
                            refreshTick += 1
                        }
                    })
                } else {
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
                    val fromLeft = archSrc.startsWith(leftPath.trimEnd('/') + "/")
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
                if (isDirCm) {
                    items.add(CmItem("删除", red = true) {
                        val p = cmPath
                        val nm = cmPath.substringAfterLast('/')
                        ctxMenuClosing = true
                        // 与"重置应用"同款确认弹窗
                        pickConfirm = "确认删除 $nm" to {
                            longPressPath = p
                            longPressIsDir = true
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
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 16.sp,
                            color = if (it.red) Color(0xFFFF3B30) else Color(0xFF1C1C1E),
                            textAlign = TextAlign.Center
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

    // ===== 搜索文件 =====
    if (showSearch) {
        // 搜索：底部半屏面板（与卡密登录同风格：白色、直角）
        val searchSheetState = androidx.compose.material3.rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showSearch = false },
            sheetState = searchSheetState,
            containerColor = Color(0xFFF2F2F7),
            // 与卡密登录同款：小连续曲率、全宽
            shape = SmoothCornerShape(12.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                var searchFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = searchQ,
                    onValueChange = { searchQ = it },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { searchFocused = it.isFocused }
                        .shadow(
                            elevation = if (searchFocused) 8.dp else 3.dp,
                            shape = SmoothCornerShape(12.dp),
                            clip = false,
                            ambientColor = Color(0x44000000),
                            spotColor = Color(0x44000000)
                        )
                        .clip(SmoothCornerShape(12.dp))
                        .background(if (searchFocused) Color(0xFFFFFFFF) else Color(0xFFFAFAFC))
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
                        .clip(SmoothCornerShape(10.dp))
                        .background(Color(0xFF007AFF))
                        .clickable {
                        if (searchQ.isBlank() || searching) return@clickable
                        searching = true
                        searchResults = emptyList()
                        uiScope.launch {
                            val q = searchQ.replace("'", "'\''")
                            withContext(Dispatchers.IO) {
                                try {
                                    val pb = ProcessBuilder(suBin(), "--mount-master", "-c",
                                        "find /storage/emulated/0 -maxdepth 8 -iname '*" + q + "*' -type f 2>/dev/null; " +
                                        "find /data -maxdepth 6 -iname '*" + q + "*' -type f 2>/dev/null")
                                    pb.redirectErrorStream(true)
                                    val pr = pb.start()
                                    pr.inputStream.bufferedReader().useLines { lines ->
                                        lines.forEach { line ->
                                            if (line.isNotBlank() && searchResults.size < 300) {
                                                withContext(Dispatchers.Main) {
                                                    searchResults = searchResults + line
                                                }
                                            }
                                        }
                                    }
                                    pr.waitFor()
                                } catch (t: Throwable) {}
                            }
                            searching = false
                        }
                    }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(if (searching) "搜索中…" else "搜索", color = Color.White, fontSize = 15.sp)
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
    var updateVer by remember { mutableStateOf<String?>(null) }
    var updateUrl by remember { mutableStateOf("") }
    var updateProgress by remember { mutableStateOf(-1) }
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
                                apkUrl = "https://api.github.com/repos/thy6070/KernelSU-Xiaoyuer/releases/assets/" + a.optLong("id")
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
    if (updateVer != null) {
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
            val upPop = remember { androidx.compose.animation.core.Animatable(0.92f) }
            LaunchedEffect(Unit) {
                upPop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .then(
                        if (upPop.value < 0.995f) Modifier.blur(((1f - upPop.value) * 30f).coerceIn(0f, 4f).dp)
                        else Modifier
                    )
                    .graphicsLayer {
                        scaleX = upPop.value
                        scaleY = upPop.value
                        alpha = ((upPop.value - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    }
                    .clip(SmoothCornerShape(20.dp))
                    .background(Color(0xFFF2F2F7))
                    // 描边与灵动岛同款：0.5dp 细边
                    .border(0.5.dp, Color(0x33000000), SmoothCornerShape(20.dp))
            ) {
                // 内容：只保留「发现新版本」（删掉「提示」标题和版本号小字）
                Text(
                    text = "发现新版本",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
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
                                .background(Color(0xFF007AFF))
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
                    Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { updateVer = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("取消", fontSize = 15.sp, color = Color(0xFFFF3B30))
                        }
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .fillMaxHeight()
                                .background(Color(0x33000000))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {

                    if (updateProgress < 0) {
                        updateProgress = 0
                        uiScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            try {
                                val conn = (java.net.URL(updateUrl).openConnection() as java.net.HttpURLConnection)
                                conn.instanceFollowRedirects = true
                                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)")
                                conn.setRequestProperty("Accept", "application/octet-stream")
                                conn.connectTimeout = 10000
                                conn.readTimeout = 30000
                                val total = conn.contentLengthLong
                                val dlDir = updCtx.getExternalFilesDir(null) ?: updCtx.cacheDir
                                val dst = java.io.File(dlDir, "update.apk")
                                var done = 0L
                                conn.inputStream.use { ins ->
                                    dst.outputStream().use { out ->
                                        val buf = ByteArray(16384)
                                        var n = ins.read(buf)
                                        while (n > 0) {
                                            out.write(buf, 0, n)
                                            done += n
                                            if (total > 0) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                updateProgress = ((done * 100) / total).toInt()
                                            }
                                            n = ins.read(buf)
                                        }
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
                                    runMessage = "下载失败: " + t
                                }
                            }
                        }
                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("更新", fontSize = 15.sp, color = Color(0xFF007AFF))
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
            containerColor = Color(0xFFF2F2F7),
            shape = SmoothCornerShape(12.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            sheetGesturesEnabled = true,
            contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
            dragHandle = null
        ) {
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
                            if (pickTitle == "选择机型") "恢复" else "取消",
                            modifier = Modifier.clickable {
                                if (pickTitle == "选择机型") {
                                    pickConfirm = "恢复默认机型" to {
                                        uiPickerAction?.invoke("恢复原样")
                                        uiPicker = null
                                        uiPickerIcons = null
                                    }
                                } else {
                                    closePick()
                                }
                            },
                            fontSize = 15.sp,
                            color = Color(0xFFFF3B30)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = pickTitle ?: "选择",
                            fontSize = 15.sp,
                            color = Color(0xFF8E8E93),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            "确定",
                            modifier = Modifier.clickable {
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
                                            termDrawerTitle = stripBrand(selKeep)
                                            termDrawer = "目标机型：" + stripBrand(selKeep) + "\n"
                                            val askConfirmModel: () -> Unit = {
                                                pickConfirmOk = "确定"
                                                pickConfirmAccentWord = null
                                                pickConfirm = "设为 " + stripBrand(selKeep) + " ？" to {
                                            uiScope.launch {
                                                kotlinx.coroutines.delay(1000)   // 先让抽屉展开
                                                // 先读当前机型（修改前）：逐项详细
                                                val curProps = withContext(Dispatchers.IO) {
                                                    runCatching {
                                                        Shell.cmd(
                                                            "for k in ro.product.model ro.product.brand ro.product.device ro.product.manufacturer ro.product.name ro.soc.model ro.soc.manufacturer; do " +
                                                                "printf '%s=%s\\n' \"\$k\" \"\$(getprop \$k)\"; done"
                                                        ).exec().out
                                                    }.getOrDefault(emptyList())
                                                }
                                                if (curProps.isEmpty()) {
                                                    termDrawer = (termDrawer ?: "") + "读取当前机型失败 .NO\n"
                                                } else {
                                                    curProps.filter { it.isNotBlank() }.forEach { pr ->
                                                        val kv = pr.split("=", limit = 2)
                                                        termDrawer = (termDrawer ?: "") + "当前 " + kv[0] + "：" + (kv.getOrNull(1) ?: "") + " .OK\n"
                                                    }
                                                }
                                                // 具体写哪些值由 setModel 内部计算，这里不重复猜；
                                                // 执行完直接 getprop 读回真实结果对比，显示永远和实际一致
                                                val cur = curProps.filter { it.isNotBlank() }.associate { pr ->
                                                    val kv = pr.split("=", limit = 2)
                                                    kv[0].trim() to (kv.getOrNull(1) ?: "").trim()
                                                }
                                                // 落地：service.d 开机脚本（不进模块列表），不是模块
                                                termDrawer = (termDrawer ?: "") + "写入 /data/adb/service.d/xy_model.sh .OK\n"
                                                withContext(Dispatchers.IO) {
                                                    try { setAct?.invoke(sel) } catch (t: Throwable) {}
                                                }
                                                // 执行后读回实际值，逐项对比（只比对真正会改的 5 条）
                                                val afterProps = withContext(Dispatchers.IO) {
                                                    runCatching {
                                                        Shell.cmd(
                                                            "for k in ro.product.model ro.product.brand ro.product.manufacturer ro.soc.model ro.soc.manufacturer; do " +
                                                                "printf '%s=%s\\n' \"\$k\" \"\$(getprop \$k)\"; done"
                                                        ).exec().out
                                                    }.getOrDefault(emptyList())
                                                }
                                                afterProps.filter { it.isNotBlank() }.forEach { pr ->
                                                    val kv = pr.split("=", limit = 2)
                                                    val k = kv[0].trim()
                                                    val v = (kv.getOrNull(1) ?: "").trim()
                                                    val oldV = cur[k] ?: "?"
                                                    val mark = if (v != oldV && v.isNotBlank()) " .OK" else "（未变）"
                                                    termDrawer = (termDrawer ?: "") + k + "：" + oldV + " → " + v + mark + "\n"
                                                }
                                                termDrawer = (termDrawer ?: "") + "立即生效 .OK\n"
                                                termDrawer = (termDrawer ?: "") + "设置机型 " + stripBrand(sel) + " .OK\n"
                                                termDrawer = (termDrawer ?: "") + "已完成 .OK\n"
                                                val askReboot: () -> Unit = {
                                                    runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm) }
                                                    pickConfirmOk = "重启"
                                                    pickConfirmAccentWord = "重启"
                                                    pickConfirmAccentColor = 0xFF007AFF
                                                    pickConfirm = "重启完全生效" to {
                                                        uiScope.launch {
                                                            withContext(Dispatchers.IO) {
                                                                runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "reboot")).waitFor() }
                                                            }
                                                        }
                                                    }
                                                }
                                                termDrawerConfirm = {
                                                    termDrawerConfirm = null
                                                    askReboot()
                                                }
                                                // 改机型完成 → 自动收起抽屉并弹「重启完全生效」
                                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                    runCatching { askReboot() }
                                                }, 800)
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
                                            val desc0 = sel.substringAfter("  ·  ", "").trim()
                                            if (repo0 != null) {
                                                // 和改机型同一套：抽屉终端 + 逐级确认弹窗，成功 .OK / 失败 .NO（带原因）
                                                pickCancelClosesDrawer = false
                                                termDrawerTitle = name0
                                                var baseLog = "模块：" + name0 + "\n" +
                                                    "仓库：" + repo0 + "\n" +
                                                    (if (desc0.isNotBlank()) "说明：" + desc0 + "\n" else "")
                                                var zipFile: java.io.File? = null
                                                var displayName = name0
                                                fun log2(s: String) { baseLog += s + "\n"; termDrawer = baseLog }

                                                fun askRestart() {
                                                    pickConfirmOk = "重启"
                                                    pickConfirmAccentWord = "重启"
                                                    pickConfirmAccentColor = 0xFF007AFF
                                                    pickConfirm = displayName + " 完成" to {
                                                        uiScope.launch {
                                                            withContext(Dispatchers.IO) {
                                                                runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "reboot")).waitFor() }
                                                            }
                                                        }
                                                    }
                                                }

                                                fun doInstall() {
                                                    val z = zipFile
                                                    if (z == null) { log2("没有下载文件 .NO"); return }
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
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            pickConfirm = "安装失败" to { doInstall() }
                                                        }
                                                    }
                                                }

                                                fun startDownload() {
                                                    uiScope.launch {
                                                        zipFile = null
                                                        log2("检查最新版…")
                                                        val info = withContext(Dispatchers.IO) { repoLatestZip(repo0) }
                                                        if (!info.ok) {
                                                            log2("检查失败 .NO（" + info.err + "）")
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            pickConfirm = "下载失败" to { startDownload() }
                                                            return@launch
                                                        }
                                                        log2("最新版 " + info.tag + " .OK")
                                                        val dest = java.io.File(appCtx.cacheDir, info.asset.ifBlank { "repo_download" })
                                                        val dl = withContext(Dispatchers.IO) {
                                                            repoDownload(info.url, dest) { done, total ->
                                                                val pct = if (total > 0) (done * 100 / total).toInt() else 0
                                                                val fill = (pct / 5).coerceIn(0, 20)
                                                                val bar = "下载 [" + "█".repeat(fill) + "░".repeat(20 - fill) + "] " +
                                                                    pct + "%  " + (done / 1024) + " KB"
                                                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                                    termDrawer = baseLog + bar + "\n"
                                                                }
                                                            }
                                                        }
                                                        termDrawer = baseLog
                                                        if (!dl.ok) {
                                                            log2("下载失败 .NO（" + dl.err + "）")
                                                            pickConfirmOk = "重试"
                                                            pickConfirmAccentWord = null
                                                            pickConfirm = "下载失败" to { startDownload() }
                                                            return@launch
                                                        }
                                                        zipFile = dest
                                                        log2("下载完成 " + info.asset + " " + (dl.bytes / 1024) + " KB .OK")
                                                        val prop = withContext(Dispatchers.IO) { repoReadModuleProp(dest) }
                                                        if (prop != null) {
                                                            displayName = prop.first
                                                            log2("模块：" + prop.first + (if (prop.second.isNotBlank()) " " + prop.second else "") + " .OK")
                                                        }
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
                                            if ((pickTitle ?: "").startsWith("改机型")) {
                                                val pkg0 = dfPickPkg
                                                val label0 = dfPickLabel.ifBlank { pkg0 }
                                                uiPicker = null
                                                uiPickerIcons = null
                                                termDrawerTitle = label0
                                                termDrawerIcon = runCatching {
                                                    val d: android.graphics.drawable.Drawable =
                                                        appCtx.packageManager.getApplicationIcon(pkg0)
                                                    val w = d.intrinsicWidth.coerceAtLeast(1)
                                                    val h = d.intrinsicHeight.coerceAtLeast(1)
                                                    val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                                                    val c = android.graphics.Canvas(bmp)
                                                    d.setBounds(0, 0, w, h)
                                                    d.draw(c)
                                                    bmp.asImageBitmap()
                                                }.getOrNull()
                                                termDrawer = "应用：" + label0 + "  " + pkg0 + "\n目标机型：" + sel + "\n"
                                                pickCancelClosesDrawer = true
                                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                    pickConfirmOk = "确定"
                                                    pickConfirmAccentWord = null
                                                    pickConfirm = "设为 " + sel + " ？" to {
                                                        uiPickerAction?.invoke(sel)
                                                    }
                                                }, 700)
                                                return@clickable
                                            }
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
                                                termDrawer = (termDrawer ?: "") + "重置 " + sel + " .OK\n"
                                                termDrawer = (termDrawer ?: "") + "已完成 .OK\n"
                                                termDrawerConfirm = {
                                                    termDrawerConfirm = null
                                                    pickConfirmOk = "重启"
                                                    pickConfirmAccentWord = "重启"
                                                    pickConfirmAccentColor = 0xFF007AFF
                                                    pickConfirm = "重启完全生效" to {
                                                        uiScope.launch {
                                                            withContext(Dispatchers.IO) {
                                                                runCatching { Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "reboot")).waitFor() }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            }   // pickConfirm to { 结束
                                        }
                                    }
                                }
                            },
                            fontSize = 15.sp,
                            color = Color(0xFF007AFF)
                        )
                    }
                    val listAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(70)
                        listAlpha.animateTo(1f, tween(200))
                    }
                    androidx.compose.foundation.lazy.LazyColumn(
                        // 半屏再低一点；内容加载后高度变化走动画（不突兀长高）
                        modifier = Modifier
                            // 列表抽屉加高：约屏幕 80%
                            .heightIn(
                                min = 200.dp,
                                // 整体 80%：扣掉标题栏+按钮行（约 44dp）
                                max = if ((pickTitle ?: "").startsWith("改机型"))
                                    (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.75f - 44f).dp
                                else (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.80f - 44f).dp
                            )
                            .animateContentSize(animationSpec = tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                            .graphicsLayer { alpha = listAlpha.value }
                    ) {
                        items(pickList.size, key = { pickList[it] }) { i ->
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
                                        .clickable {
                                            // 点击只选中（高亮），点顶部「确定」才应用
                                            uiPickerSelected = item
                                        }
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
                                        fontSize = 15.sp,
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




    // 抽屉终端：用原本的抽屉样式（ModalBottomSheet），只显示输出
    val td = termDrawer
    if (td != null) {
        val termSheetState = androidx.compose.material3.rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
        val termScope = androidx.compose.runtime.rememberCoroutineScope()
        val closeTerm = {
            termScope.launch {
                try { termSheetState.hide() } catch (t: Throwable) {}
                termDrawer = null
                termDrawerIcon = null        // 清空图标，避免下次显示上一个的
                termDrawerConfirm = null
                termHideTick += 1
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
            containerColor = Color(0xFFF2F2F7),
            shape = SmoothCornerShape(12.dp),
            sheetMaxWidth = androidx.compose.ui.unit.Dp.Unspecified,
            sheetGesturesEnabled = true,
            contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
            dragHandle = null
        ) {
          androidx.compose.foundation.layout.Box(
              modifier = Modifier
                  .fillMaxWidth()
                  .shadow(28.dp, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp), clip = false,
                      ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
                  .background(Color(0xFFF2F2F7))
          ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF2F2F7))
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
                        fontSize = 17.sp,
                        modifier = Modifier.clickable { closeTerm() }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    val dlgConfirm = termDrawerConfirm
                    if (dlgConfirm != null) {
                        Text(
                            "确定",
                            color = Color(0xFF007AFF),
                            fontFamily = AppFontFamily,
                            fontSize = 17.sp,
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
                            fontSize = 17.sp,
                            modifier = Modifier.clickable { closeTerm() }
                        )
                    }
                }
                val termListState = androidx.compose.foundation.lazy.rememberLazyListState()
                val termLines = td.split("\n")
                LaunchedEffect(termLines.size) {
                    try {
                        // 输出很密时用即时滚动（animate 会排队卡顿）
                        termListState.scrollToItem((termLines.size - 1).coerceAtLeast(0))
                    } catch (t: Throwable) {}
                }
                androidx.compose.foundation.lazy.LazyColumn(
                    state = termListState,
                    modifier = Modifier.fillMaxWidth().background(Color(0xFFF2F2F7)).height(
                        // 固定高度（整体 73% - 顶栏 44dp），避免内容多少导致时高时低
                        (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.73f - 44f).dp
                    )
                ) {
                    val lines = termLines
                    items(lines.size) { i ->
                        val ln = lines[i]
                        val okMark = ln.endsWith(".OK")
                        val noMark = ln.endsWith(".NO")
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
                            Text(
                                text = ansiToAnnotated(if (okMark || noMark) ln.dropLast(3) else ln),
                                color = if (ln.startsWith("▶")) Color(0xFF34C759) else Color.Unspecified,
                                fontSize = 13.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (okMark || noMark) {
                                Text(
                                    text = if (okMark) "  .OK" else "  .NO",
                                    fontSize = 13.5.sp,
                                    color = if (okMark) Color(0xFF007AFF) else Color(0xFFFF3B30),
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            }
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
                                .clip(SmoothCornerShape(8.dp))
                                .background(Color(0xFFFFFFFF))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 13.sp, color = Color(0xFF1C1C1E),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "执行",
                            color = Color(0xFF007AFF),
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
                                            val fd = PtyExec.open("su -c \"" + c.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                                            if (fd >= 0) {
                                                done = true
                                                withContext(Dispatchers.IO) {
                                                    try {
                                                        val b = ByteArray(4096)
                                                        var idleMs = 0L
                                                        while (true) {
                                                            val n = PtyExec.read(fd, b)
                                                            if (n > 0) {
                                                                idleMs = 0L
                                                                val chunk = String(b, 0, n)
                                                                withContext(Dispatchers.Main) {
                                                                    termDrawer = (termDrawer ?: "") + chunk
                                                                }
                                                            } else if (n == 0) break
                                                            else {
                                                                kotlinx.coroutines.delay(30); idleMs += 30
                                                                if (!PtyExec.isAlive() && idleMs > 300L) break
                                                                if (idleMs > 300000L) break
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
                                                runCatching { suNow(c) }.getOrDefault("")
                                            }
                                            if (out.isNotBlank()) {
                                                termDrawer = (termDrawer ?: "") + out.trimEnd() + "\n"
                                            }
                                        }
                                        termDrawer = (termDrawer ?: "") + "已完成 .OK\n"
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
                applyImmersiveToDialog(popView)
                pop.animateTo(1f, tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            // 全屏变暗遮罩（点外面关闭）
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000)),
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
                        .shadow(28.dp, SmoothCornerShape(20.dp), clip = false, ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
                        .clip(SmoothCornerShape(20.dp))
                        .background(Color(0xF2F2F2F7))
                        .border(0.6.dp, Color(0x66FFFFFF), SmoothCornerShape(20.dp))
                ) {
                Text(
                    text = run {
                        val w = pickConfirmAccentWord
                        androidx.compose.ui.text.buildAnnotatedString {
                            if (w != null && pc.first.contains(w)) {
                                val i = pc.first.indexOf(w)
                                append(pc.first.substring(0, i))
                                pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(pickConfirmAccentColor)))
                                append(w)
                                pop()
                                append(pc.first.substring(i + w.length))
                            } else {
                                append(pc.first)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.33.dp)
                        .background(Color(0x33000000))
                )
                Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                    if (!pickConfirmSingle) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                runCatching { hp(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Reject) }
                                pickConfirm = null
                                // 第一层（进入流程自动弹的确认）取消 → 连抽屉一起收
                                if (pickCancelClosesDrawer) {
                                    termHideTick += 1
                                }
                                pickCancelClosesDrawer = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("取消", fontSize = 15.sp, color = Color(0xFFFF3B30))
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
                            .clickable {
                                val action = pc.second
                                pickConfirm = null
                                pickCancelClosesDrawer = false   // 点确定 = 继续执行，不收抽屉
                                action()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(pickConfirmOk, fontSize = 15.sp, color = Color(0xFF007AFF))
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
                            if (!tmp.exists()) {
                                try {
                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                        "cp '" + pv.replace("'", "'\\''") + "' '" + tmp.absolutePath + "'"))
                                    pr.waitFor()
                                } catch (t: Throwable) {}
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
                            if (!tmp.exists()) {
                                try {
                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                        "cp '" + pv.replace("'", "'\\''") + "' '" + tmp.absolutePath + "'"))
                                    pr.waitFor()
                                } catch (t: Throwable) {}
                            }
                            setImageBitmap(android.graphics.BitmapFactory.decodeFile(tmp.absolutePath))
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
                // 等 TerminalOverlay 的退出动画（260ms）走完、岛真正露出来再摇，否则摇晃被盖住看不到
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
        // 查找：高亮 + 滚动定位（原生 EditText）
        val doFind: () -> Unit = {
            val et = editView
            if (et != null && findQ.isNotEmpty()) {
                val text = et.text
                val ms = findAllMatches(text.toString(), findQ)
                text.getSpans(0, text.length, android.text.style.BackgroundColorSpan::class.java)
                    .forEach { text.removeSpan(it) }
                ms.forEachIndexed { i, r ->
                    text.setSpan(
                        android.text.style.BackgroundColorSpan(
                            if (i == findIdx.coerceIn(0, ms.size - 1)) 0xFFFFCC00.toInt() else 0x66FFCC00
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000))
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
                        color = Color(0xFF0A84FF),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val et = editView
                                if (et != null) {
                                    val ms = findAllMatches(et.text.toString(), findQ)
                                    if (ms.isNotEmpty()) findIdx = (findIdx + 1).coerceAtMost(ms.size - 1)
                                }
                                doFind()
                            }
                            .padding(horizontal = 4.dp, vertical = 3.dp)
                    )
                    Text(
                        "上一个",
                        color = Color(0xFFAAAAAA),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val et = editView
                                if (et != null) {
                                    val ms = findAllMatches(et.text.toString(), findQ)
                                    if (ms.isNotEmpty()) findIdx = (findIdx - 1 + ms.size) % ms.size
                                }
                                doFind()
                            }
                            .padding(horizontal = 3.dp, vertical = 3.dp)
                    )
                    Text(
                        "下一个",
                        color = Color(0xFFAAAAAA),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                val et = editView
                                if (et != null) {
                                    val ms = findAllMatches(et.text.toString(), findQ)
                                    if (ms.isNotEmpty()) findIdx = (findIdx + 1) % ms.size
                                }
                                doFind()
                            }
                            .padding(horizontal = 3.dp, vertical = 3.dp)
                    )
                    Text(
                        text = "取消",
                        color = Color(0xFFAAAAAA),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { editPath = null }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "保存",
                        color = Color(0xFF0A84FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable {
                                val target = editPath
                                editText = editView?.text?.toString() ?: editText
                                if (target != null) {
                                    uiScope.launch {
                                        withContext(Dispatchers.IO) {
                                            try {
                                                val b64 = android.util.Base64.encodeToString(
                                                    editText.toByteArray(),
                                                    android.util.Base64.NO_WRAP
                                                )
                                                Shell.cmd(
                                                    "echo '" + b64 + "' | base64 -d > '" +
                                                        target.replace("'", "'\\''") + "'"
                                                ).exec()
                                            } catch (t: Throwable) {
                                            }
                                        }
                                        editPath = null
                                        refreshTick += 1
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                // 原生 EditText：大文件也能编辑（BasicTextField 会卡死）
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { vctx ->
                        // 左侧行号栏 + 右侧 EditText（行号随内容行数更新，并跟着滚动同步）
                        val rootLay = android.widget.LinearLayout(vctx).apply {
                            orientation = android.widget.LinearLayout.HORIZONTAL
                        }
                        val gutter = android.widget.TextView(vctx).apply {
                            typeface = android.graphics.Typeface.MONOSPACE
                            setTextColor(android.graphics.Color.parseColor("#66FFFFFF"))
                            textSize = 12f * editFontScale
                            setPadding(12, 10, 12, 10)
                            gravity = android.view.Gravity.TOP or android.view.Gravity.END
                            includeFontPadding = false
                        }
                        val et = android.widget.EditText(vctx).apply {
                            editView = this
                            setText(editText)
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
                            val sg = android.view.ScaleGestureDetector(vctx,
                                object : android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                                    override fun onScale(d: android.view.ScaleGestureDetector): Boolean {
                                        editFontScale = (editFontScale * d.scaleFactor).coerceIn(0.6f, 3f)
                                        textSize = 12f * editFontScale
                                        // 行号栏字号跟着一起缩放（否则行号和内容对不齐）
                                        gutter.textSize = 12f * editFontScale
                                        return true
                                    }
                                })
                            setOnTouchListener { v, ev ->
                                sg.onTouchEvent(ev)
                                false
                            }
                            setTextColor(android.graphics.Color.WHITE)
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            textSize = 12f * editFontScale
                            typeface = android.graphics.Typeface.MONOSPACE
                            setPadding(10, 10, 10, 10)
                            gravity = android.view.Gravity.TOP or android.view.Gravity.START
                            // 编辑中不同步状态（会触发重组跳顶），保存时再取
                            // 行号：行数变化就重建（最多 9999 行，避免超大文件卡）
                            fun rebuildGutter() {
                                // 只有「有内容的行」才显示行号；空行留空（保持行位置对齐）
                                val lines = text?.toString()?.split('\n') ?: emptyList()
                                val sb = StringBuilder()
                                var num = 0
                                lines.take(9999).forEachIndexed { idx, ln ->
                                    if (idx > 0) sb.append('\n')
                                    if (ln.isNotBlank()) { num++; sb.append(num) } else { sb.append(' ') }
                                }
                                gutter.text = sb
                            }
                            addTextChangedListener(object : android.text.TextWatcher {
                                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { rebuildGutter() }
                                override fun afterTextChanged(s: android.text.Editable?) {}
                            })
                            post { rebuildGutter() }
                            // 滚动联动行号栏
                            setOnScrollChangeListener { _, _, _, _, _ -> gutter.scrollTo(0, scrollY) }
                        }
                        rootLay.addView(gutter, android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT
                        ))
                        rootLay.addView(et, android.widget.LinearLayout.LayoutParams(
                            0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 1f
                        ))
                        rootLay
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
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


// 弹窗出现：播放音效 + 轻微振动
// 预加载一个 MediaPlayer（prepare 完成后再播，避免每次 prepareAsync 的延迟）
private var popPlayer: android.media.MediaPlayer? = null
private var popPlayerReady = false
private fun ensurePopPlayer(ctx: android.content.Context): android.media.MediaPlayer? {
    val p = popPlayer
    if (p != null && popPlayerReady) return p
    if (p != null) return null
    return try {
        val tmp = java.io.File(ctx.cacheDir, "popup_sound.mp4")
        if (!tmp.exists() || tmp.length() == 0L) {
            ctx.assets.open("sound.mp4").use { input -> tmp.outputStream().use { input.copyTo(it) } }
        }
        val mp = android.media.MediaPlayer()
        mp.setDataSource(tmp.absolutePath)
        mp.setOnPreparedListener {
            popPlayerReady = true
            it.start()
        }
        mp.setOnCompletionListener { popPlayerReady = true }
        mp.prepareAsync()
        popPlayer = mp
        mp
    } catch (t: Throwable) {
        null
    }
}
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
    try {
        val mp = ensurePopPlayer(ctx) ?: return
        if (!popPlayerReady) {
            // 还没准备好：注册一次性回调，准备好了立刻响
            mp.setOnPreparedListener { p ->
                runCatching {
                    p.seekTo(0)
                    p.start()
                }
            }
            return
        }
        mp.seekTo(0)
        mp.start()
    } catch (t: Throwable) {}
}

// 让 Dialog 自己的窗口也保持沉浸式（否则弹窗出现时会唤出系统栏）
private fun applyImmersiveToDialog(view: android.view.View) {
    try {
        // 1) Dialog 自己的窗口（必须单独设，Dialog window 不继承 Activity）
        val w = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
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
                            when (params) {
                                "0", "" -> color = Color.White
                                "31" -> color = Color(0xFFFF3B30)
                                "32" -> color = Color(0xFF34C759)
                                "33" -> color = Color(0xFFFFCC00)
                                "34" -> color = Color(0xFF0A84FF)
                                "35" -> color = Color(0xFFFF2D95)
                                "36" -> color = Color(0xFF32ADE6)
                                "37" -> color = Color.White
                                "91" -> color = Color(0xFFFF6961)
                                "92" -> color = Color(0xFF34C759)
                                "93" -> color = Color(0xFFFFD60A)
                                "94" -> color = Color(0xFF0A84FF)
                                "95" -> color = Color(0xFFFF2D95)
                                "96" -> color = Color(0xFF32ADE6)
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
    onRefresh: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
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
        while (true) {
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { suNow("id 2>/dev/null").contains("uid=0") }.getOrDefault(false)
            }
            rootOk = ok
            rootChecked = true
            kotlinx.coroutines.delay(6000)
        }
    }

    var modules by remember { mutableStateOf<List<ModItem>>(emptyList()) }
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
                    val ids = Shell.cmd("ls -1 /data/adb/modules 2>/dev/null").exec().out
                        // 不再过滤 oh_my_keymint，显示全部模块
                        .filter { it.isNotBlank() }
                    ids.mapNotNull { id ->
                        val prop = Shell.cmd("cat /data/adb/modules/$id/module.prop 2>/dev/null").exec().out
                        if (prop.isEmpty()) null else {
                            val map = prop.mapNotNull { line ->
                                val i = line.indexOf('=')
                                if (i > 0) line.substring(0, i).trim() to line.substring(i + 1).trim() else null
                            }.toMap()
                            val disabled = Shell.cmd("test -e /data/adb/modules/$id/disable && echo yes").exec()
                                .out.joinToString("").contains("yes")
                            ModItem(
                                id = id,
                                name = map["name"] ?: id,
                                version = map["version"] ?: "",
                                desc = map["description"] ?: "",
                                disabled = disabled,
                                author = map["author"] ?: "",
                                updateJson = map["updateJson"] ?: "",
                                versionCode = (map["versionCode"] ?: "0").toIntOrNull() ?: 0
                            )
                        }
                    }
                } catch (t: Throwable) {
                    emptyList()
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
        // 收起时清掉撤回记录，避免下次展开还显示"撤回上一个…"
        pendingUndo = null
        undoPanelOnly = false   // 清掉「只显示撤回面板」标记，否则下次删除会自己弹出来
        reopenScope.launch {
            navClosing = true
            navMode = false
            expanded = false
            // 立即重置，避免收起过程中先闪回上一级面板（多收一层的观感）
            navTarget = null
            jumpStep = 0
            jumpInput = ""
            onClearLongPress()
            kotlinx.coroutines.delay(180)
            navClosing = false
        }
    }

    fun switchStep(target: Int) {
        reopenScope.launch {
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
            // 打开导航/步骤面板前先收起终端，避免重叠
            onTermClose()
            navClosing = true
            kotlinx.coroutines.delay(150)
            navMode = true
            navTarget = target
            navClosing = false
            expanded = true
        }
    }

    // iOS 风格收放：晃动时轻微放大再回弹（3 个振荡，幅度递减，带一点上浮）
    val bounce = remember { Animatable(0f) }
    LaunchedEffect(expanded, selectedFile, swayTick) {
        // 只在动画已结束（或基本结束）时重置；中断时从当前进度平滑接上，避免跳变
        if (bounce.value > 0.96f || bounce.value < 0.02f) bounce.snapTo(0f)
        // iOS 手感：阻尼更高（不过冲）、刚度略降（更从容）
        bounce.animateTo(
            1f,
            spring(dampingRatio = 0.86f, stiffness = 46f)
        )
    }
    val bt = bounce.value
    // 放大包络：前 20% 静止 → 峰值 1.06 → 缓慢回落（比之前更克制）
    val bumpPhase = ((bt - 0.20f) / 0.80f).coerceIn(0f, 1f)
    val bumpEnv = if (bumpPhase <= 0.5f) bumpPhase * 2f else (1f - bumpPhase) * 2f
    val bump = 1f + 0.06f * bumpEnv
    // 左右晃：幅度收紧到 7dp，周期拉长、二次衰减，尾部更软（iOS 是"弹一下就收"，不反复甩）
    val sway = 7f * sin(bt * 4.2f) * (1f - bt) * (1f - bt) +
        2f * sin(bt * 8.4f) * (1f - bt) * (1f - bt) * (1f - bt)
    // 轻微上浮
    val lift = -4f * sin(bt * PI.toFloat())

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
    val wingHidden = selectedFile != null || navMode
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
        lowerSel.endsWith(".zip") || lowerSel.endsWith(".tar") || lowerSel.endsWith(".gz") ||
            lowerSel.endsWith(".7z") || lowerSel.endsWith(".rar") || lowerSel.endsWith(".xz") -> "更多"
        else -> "编辑"
    }
    val actionColor = Color(0xFF0A84FF)

    val zyEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)


    Box(
        modifier = Modifier.fillMaxWidth().offset(y = 10.dp),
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
                    if (pendingUndo != null) {
                        // 有撤销事件：展开胶囊（只显示撤回）
                        undoPanelOnly = true
                        reopenScope.launch {
                            navMode = true
                            navTarget = null
                            navClosing = false
                            expanded = true
                        }
                    } else if (wingIconExpanded) {
                        // 先关岛内终端 + 清长按/选中 + 收岛，再由全屏终端接管
                        onTermClose()
                        onClearLongPress()
                        onClearSelection()
                        closeIsland()
                        onOpenTerminal()
                    } else {
                        undoPanelOnly = false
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
                .clip(RoundedCornerShape(34.dp))
                .background(Color.Black)
                .border(0.5.dp, Color(0x47FFFFFF), RoundedCornerShape(34.dp))
                .combinedClickable(
                    onClick = {
                        if (terminalMode) onTermClose()
                        // 收起时清空撤销事件
                        pendingUndo = null
                        // let the panels shrink before the pill settles, so closing keeps its animation
                        val hadNav = navMode || navTarget != null
                        navMode = false
                        expanded = false
                        onClearLongPress()
                        if (hadNav) {
                            navClosing = true
                            reopenScope.launch {
                                kotlinx.coroutines.delay(180)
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
                            kotlinx.coroutines.delay(300)
                            jumpStep = 0
                            jumpInput = ""
                        }
                    },
                    // 长按展开导航栏（点击只做收起/清状态）
                    onLongClick = { openNav(null) }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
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
                Image(
                    painter = painterResource(id = me.weishu.kernelsu.R.mipmap.ic_modules_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(percent = 22))
                )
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
                            color = if (extractFailed) Color(0xFFFF3B30) else Color(0xFF0A84FF)
                        )
                    }
                } else if (terminalMode || (running && expanded)) {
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
                    Icon(
                        imageVector = if (!rootChecked || rootOk) Icons.Rounded.TaskAlt
                                      else Icons.Rounded.Lock,
                        contentDescription = if (rootChecked && !rootOk) "root unavailable" else "install",
                        tint = if (rootChecked && !rootOk) Color(0xFFFF3B30) else Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onNavigate("install") }
                    )
                }
            }

            // 撤回按钮：独立浮层（不放进导航栏面板，收起只收它自己）
            AnimatedVisibility(
                // 只在展开面板时显示（删除后收起面板不直接弹撤回按钮）
                visible = undoPanelOnly && pendingUndo != null,
                // 与其他按钮/面板同一套：高度伸缩 + 淡入淡出
                enter = androidx.compose.animation.expandVertically(
                    animationSpec = tween(320, easing = zyEase),
                    expandFrom = Alignment.Bottom
                ) + fadeIn(tween(200)),
                exit = androidx.compose.animation.shrinkVertically(
                    animationSpec = tween(320, easing = zyEase),
                    shrinkTowards = Alignment.Bottom
                ) + fadeOut(tween(200))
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
                            .background(Color(0xFF007AFF))
                            .clickable {
                                val op = pendingUndo
                                // 和导航面板切换同款：navClosing 过渡 → 面板带回弹地收起
                                pendingUndo = null
                                undoPanelOnly = false
                                reopenScope.launch {
                                    navClosing = true
                                    kotlinx.coroutines.delay(110)
                                    navMode = false
                                    navTarget = null
                                    navClosing = false
                                    expanded = false
                                }
                                if (op != null) {
                                    navScope.launch {
                                        withContext(Dispatchers.IO) {
                                            try {
                                                fun q(s: String) = "'" + s.replace("'", "'\''") + "'"
                                                val trash = xyWorkRoot + "/xy_trash/last"
                                                when (op.kind) {
                                                    "delete" -> {
                                                        // 逐个恢复并记录（之前 || true 会吞掉失败，看起来"只恢复了一个"）
                                                        var okN = 0
                                                        var failN = 0
                                                        val failed = StringBuilder()
                                                        val detail = StringBuilder()
                                                        op.src.forEach { src ->
                                                            val name = src.substringAfterLast('/')
                                                            val dir = src.substringBeforeLast('/', "/")
                                                            val r = try {
                                                                ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                    "cp -a " + q(trash + "/" + name) + " " + q(dir + "/") +
                                                                        " 2>&1; test -e " + q(src) + " && echo __OK__")
                                                                    .redirectErrorStream(true).start()
                                                            } catch (t: Throwable) { null }
                                                            val outTxt = r?.let {
                                                                val o = it.inputStream.bufferedReader().readText(); it.waitFor(); o
                                                            } ?: ""
                                                            if (outTxt.contains("__OK__")) {
                                                                okN++
                                                                detail.append("恢复" + name + "←" + trash + "/" + name + "→" + dir + "/ .OK; ")
                                                            } else {
                                                                failN++
                                                                failed.append(name).append(" ")
                                                                detail.append("恢复" + name + "←" + trash + "/" + name + "→" + dir + "/ .NO(" + outTxt.take(80).replace("\n", " ") + "); ")
                                                            }
                                                        }
                                                        // 只有全部成功才清回收站（否则保留，能再试）
                                                        if (failN == 0) {
                                                            ProcessBuilder(suBin(), "--mount-master", "-c",
                                                                "rm -rf " + q(trash))
                                                                .redirectErrorStream(true).start().waitFor()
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
                                        // 不调用 onRefresh：它的尾随 lambda 是"打开 ModePanel"，会误开面板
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
                    // 出现：ease-out 250ms
                    animationSpec = tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    expandFrom = Alignment.Bottom
                ) + fadeIn(tween(180)),
                // 关闭：ease-in 150ms
                exit = shrinkVertically(
                    animationSpec = tween(150, easing = androidx.compose.animation.core.FastOutLinearInEasing),
                    shrinkTowards = Alignment.Bottom
                ) + fadeOut(tween(150))
            ) {
                // 内容入场动画已回退（只用 AnimatedVisibility 的 expandVertically + fadeIn）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = tween(320, easing = zyEase))
                ) {

                if (navTarget == null && pendingUndo == null) Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavIcon(Icons.Rounded.InsertDriveFile) { openNav("home") }
                    NavIcon(Icons.Rounded.AdminPanelSettings) { onSuOpen() }
                    NavIcon(Icons.Rounded.Layers) { openNav("module") }
                    NavIcon(Icons.Rounded.Tune) {
                        // 只改这一个图标：先完整收起，再展开到设置
                        reopenScope.launch {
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
                                    Text(text = "打开", fontSize = 12.sp, color = Color(0xFF0A84FF))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable { changeDeviceModel(navCtx) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "改机型\n伪装机型给部分游戏/应用识别",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(text = "设置", fontSize = 12.sp, color = Color(0xFF0A84FF))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            softReboot = !softReboot
                                            navCtx.getSharedPreferences("settings", 0).edit()
                                                .putBoolean("soft_reboot", softReboot).apply()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "使用软重启代替重启\n安装、更新或开关模块时使用软重启代替完整重启",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "开", fontSize = 12.sp,
                                            color = if (softReboot) Color.White else Color(0xFF5A5A5E))
                                        Text(text = " | ", fontSize = 12.sp, color = Color(0xFF5A5A5E))
                                        Text(text = "关", fontSize = 12.sp,
                                            color = if (softReboot) Color(0xFF5A5A5E) else Color.White)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "防止设备标记\n隐藏 Widevine 设备证书，阻止游戏通过 DRM 设备 ID 识别本机（重启自动恢复）",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "开", fontSize = 12.sp,
                                            color = if (drmHide) Color.White else Color(0xFF5A5A5E),
                                            modifier = Modifier.clickable {
                                                drmHide = true
                                                navCtx.getSharedPreferences("settings", 0).edit().putBoolean("drm_hide", true).apply()
                                                Thread {
                                                    runCatching {
                                                        ProcessBuilder(suBin(), "-c",
                                                            "echo 1 > /data/adb/.xy_drm_hide; " +
                                                                "mkdir -p /data/adb/service.d; " +
                                                                "printf '#!/system/bin/sh\\n[ -f /data/adb/.xy_drm_hide ] || exit 0\\nmount | grep -q \" /data/vendor/mediadrm \" || { mount -t tmpfs -o mode=000 tmpfs /data/vendor/mediadrm 2>/dev/null; setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; setprop ctl.restart drm 2>/dev/null; }\\n' > /data/adb/service.d/xy_drm_hide.sh; " +
                                                                "chmod 755 /data/adb/service.d/xy_drm_hide.sh; " +
                                                                "mount -t tmpfs -o mode=000 tmpfs /data/vendor/mediadrm 2>/dev/null; " +
                                                                "setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; " +
                                                                "setprop ctl.restart drm 2>/dev/null").redirectErrorStream(true).start().waitFor()
                                                    }
                                                }.start()
                                                android.widget.Toast.makeText(navCtx, "DRM 目录已隐藏（重启后自动恢复）", android.widget.Toast.LENGTH_SHORT).show()
                                            })
                                        Text(text = " | ", fontSize = 12.sp, color = Color(0xFF5A5A5E))
                                        Text(text = "关", fontSize = 12.sp,
                                            color = if (drmHide) Color(0xFF5A5A5E) else Color.White,
                                            modifier = Modifier.clickable {
                                                drmHide = false
                                                navCtx.getSharedPreferences("settings", 0).edit().putBoolean("drm_hide", false).apply()
                                                Thread {
                                                    runCatching {
                                                        ProcessBuilder(suBin(), "-c",
                                                            "rm -f /data/adb/.xy_drm_hide /data/adb/service.d/xy_drm_hide.sh; " +
                                                                "umount /data/vendor/mediadrm 2>/dev/null; " +
                                                                "setprop ctl.restart vendor.drm-widevine-hal 2>/dev/null; " +
                                                                "setprop ctl.restart drm 2>/dev/null").redirectErrorStream(true).start().waitFor()
                                                    }
                                                }.start()
                                                android.widget.Toast.makeText(navCtx, "DRM 目录已恢复", android.widget.Toast.LENGTH_SHORT).show()
                                            })
                                    }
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
                                    Text(text = "打开", fontSize = 12.sp, color = Color(0xFF0A84FF))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            selinuxHide = !selinuxHide
                                            setFeature("selinux_hide", selinuxHide)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "隐藏 SELinux 修改\n阻止应用检测 SELinux 修改",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "开", fontSize = 12.sp,
                                            color = if (selinuxHide) Color.White else Color(0xFF5A5A5E))
                                        Text(text = " | ", fontSize = 12.sp, color = Color(0xFF5A5A5E))
                                        Text(text = "关", fontSize = 12.sp,
                                            color = if (selinuxHide) Color(0xFF5A5A5E) else Color.White)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(Color(0x33FFFFFF), SmoothCornerShape(8.dp))
                                        .clickable {
                                            kernelUmount = !kernelUmount
                                            setFeature("kernel_umount", kernelUmount)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "卸载模块（内核级）\n在内核给需要的应用卸载模块",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "开", fontSize = 12.sp,
                                            color = if (kernelUmount) Color.White else Color(0xFF5A5A5E))
                                        Text(text = " | ", fontSize = 12.sp, color = Color(0xFF5A5A5E))
                                        Text(text = "关", fontSize = 12.sp,
                                            color = if (kernelUmount) Color(0xFF5A5A5E) else Color.White)
                                    }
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
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp)
                                                    .background(
                                                        if (chosen) Color(0xFF00BCD4) else Color(0x33FFFFFF),
                                                        SmoothCornerShape(10.dp)
                                                    )
                                                    .padding(1.dp)
                                                    .background(Color(0xFF16161A), SmoothCornerShape(10.dp))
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
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = if (m.disabled) "已禁用" else "启用",
                                                        fontSize = 10.sp,
                                                        color = if (m.disabled) Color(0xFFFF9800) else Color(0xFF4CAF50)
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
                                                // 官方同款：每个模块直接显示「执行 / 打开UI」（左移 + 灰色圆球）
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                    horizontalArrangement = Arrangement.Start,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(RoundedCornerShape(percent = 50))
                                                            .background(Color(0xFF0D0D10))
                                                            .clickable {
                                                                navScope.launch {
                                                                    val exists = withContext(Dispatchers.IO) {
                                                                        runCatching {
                                                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                                "test -f \"/data/adb/modules/${m.id}/action.sh\" && echo y")).let { pr ->
                                                                                val o = pr.inputStream.bufferedReader().readText()
                                                                                pr.waitFor()
                                                                                o.trim() == "y"
                                                                            }
                                                                        }.getOrDefault(false)
                                                                    }
                                                                    if (!exists) {
                                                                        withContext(Dispatchers.Main) {
                                                                            android.widget.Toast.makeText(navCtx, "该模块没有 action.sh", android.widget.Toast.LENGTH_SHORT).show()
                                                                        }
                                                                    } else {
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
                                                                                pr.waitFor()
                                                                                val fin = acc
                                                                                withContext(Dispatchers.Main) {
                                                                                    onShowTermDrawer("模块：${m.id}\n" + fin + "已完成 .OK\n")
                                                                                }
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
                                                            tint = Color(0xFF0A84FF),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    // 只查一次（避免每帧 shell 导致卡顿）
                                                    val hasWeb = remember(m.id) {
                                                        runCatching {
                                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                "test -d \"/data/adb/modules/${m.id}/webroot\" && echo y")).let { pr ->
                                                                val o = pr.inputStream.bufferedReader().readText()
                                                                pr.waitFor()
                                                                o.trim() == "y"
                                                            }
                                                        }.getOrDefault(false)
                                                    }
                                                    if (hasWeb) {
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
                                                                tint = Color(0xFF0A84FF),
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
                                                                    navScope.launch {
                                                                        withContext(Dispatchers.Main) {
                                                                            onShowTermDrawer("模块：${m.id}\n下载更新：v${m.updateVer}\n")
                                                                        }
                                                                        val zipPath = withContext(Dispatchers.IO) {
                                                                            runCatching {
                                                                                val dst = java.io.File(navCtx.cacheDir, "${m.id}_update.zip")
                                                                                val c = java.net.URL(m.updateZip).openConnection() as java.net.HttpURLConnection
                                                                                c.connectTimeout = 10000
                                                                                c.readTimeout = 20000
                                                                                c.instanceFollowRedirects = true
                                                                                c.inputStream.use { ins -> dst.outputStream().use { outs -> ins.copyTo(outs) } }
                                                                                dst.absolutePath
                                                                            }.getOrNull()
                                                                        }
                                                                        if (zipPath == null) {
                                                                            withContext(Dispatchers.Main) {
                                                                                onShowTermDrawer("模块：${m.id}\n下载更新：v${m.updateVer}\n下载失败 .NO\n已完成 .NO\n")
                                                                            }
                                                                        } else {
                                                                            val outText = withContext(Dispatchers.IO) {
                                                                                runCatching {
                                                                                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                                        "/data/adb/ksud module install '" + zipPath + "' 2>&1 ; rm -f '" + zipPath + "'"))
                                                                                    val out = pr.inputStream.bufferedReader().readText()
                                                                                    pr.waitFor()
                                                                                    out
                                                                                }.getOrDefault("")
                                                                            }
                                                                            val sb = StringBuilder()
                                                                            sb.append("模块：").append(m.id).append("\n")
                                                                            sb.append("下载地址：").append(m.updateZip).append("\n")
                                                                            sb.append("版本：").append(m.version).append(" → v").append(m.updateVer).append("\n")
                                                                            sb.append("目标：").append(zipPath).append("\n")
                                                                            sb.append("方式：/data/adb/ksud module install（root）\n")
                                                                            outText.split("\n").filter { it.isNotBlank() }.forEach { sb.append(it).append("\n") }
                                                                            sb.append("更新完成 .OK\n已完成 .OK\n")
                                                                            withContext(Dispatchers.Main) {
                                                                                onShowTermDrawer(sb.toString())
                                                                            }
                                                                        }
                                                                    }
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
                                                            // 与官方一致：走 ksud 正规卸载流程
                                                            Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                                                                "/data/adb/ksud module uninstall \"${mod.id}\""))
                                                                .waitFor()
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
                                        IslandActionButton(
                                            if (curMod?.disabled == true) "启用" else "禁用",
                                            Color(0xFF0A84FF)
                                        ) {
                                            val mod = curMod
                                            if (mod != null) {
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
                                            IslandActionButton("进入", Color(0xFF0A84FF)) {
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
                                    val isArchive = lowerLp.endsWith(".zip") || lowerLp.endsWith(".tar") ||
                                        lowerLp.endsWith(".gz") || lowerLp.endsWith(".7z") ||
                                        lowerLp.endsWith(".rar") || lowerLp.endsWith(".xz")
                                    val isApkFile = isApk(lp.substringAfterLast('/'))
                                    val isExec = lowerLp.endsWith(".sh") || lowerLp.endsWith(".so") ||
                                        lowerLp.endsWith(".rc")
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IslandActionButton("移动/复制", Color(0xFF0A84FF)) {
                                            switchStep(10)
                                        }
                                        IslandActionButton(
                                            if (isArchive) "解压" else "压缩",
                                            Color(0xFF0A84FF)
                                        ) {
                                            if (isArchive) onArchiveEnter()   // 虚拟浏览，不整包解压
                                            else onFileOp("zip", "")
                                            closeIsland()
                                        }
                                        IslandActionButton("重命名", Color(0xFF0A84FF)) {
                                            switchStep(11)
                                        }
                                        IslandActionButton("复制路径", Color(0xFF0A84FF)) {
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
                                            IslandActionButton("分享", Color(0xFF0A84FF)) {
                                                onFileOp("share", "")
                                                closeIsland()
                                            }
                                        }
                                        if (!longPressIsDir) {
                                            IslandActionButton(
                                                when {
                                                    isApkFile -> "安装"
                                                    isArchive -> "进入"
                                                    isExec -> "编辑"
                                                    else -> "执行"
                                                },
                                                Color(0xFF0A84FF)
                                            ) {
                                                when {
                                                    isApkFile -> onAction("")   // 走 doActionFile：抽屉终端 + 确认弹窗
                                                    isArchive -> onArchiveEnter()
                                                    isExec -> onFileOp("edit", "")
                                                    else -> { swayTick += 1; onAction("") }
                                                }
                                                closeIsland()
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
                                            IslandActionButton("复制", Color(0xFF0A84FF)) {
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
                                            IslandActionButton("确定", Color(0xFF0A84FF)) {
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
                                    GradientActionButton("data/储存", Color(0xFF0A84FF), 0) { switchStep(2) }
                                    GradientActionButton("文件/文件夹", Color(0xFF0A84FF), 2) { switchStep(1) }
                                    GradientActionButton("跳转", Color(0xFF0A84FF), 3) { switchStep(4) }
                                    GradientActionButton("搜索", Color(0xFF0A84FF), 4) { onSearch() }
                                }
                                1 -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("创建文件", Color(0xFF3A3A3C)) {
                                                createIsDir = false
                                                switchStep(6)
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            IslandActionButton("创建文件夹", Color(0xFF0A84FF)) {
                                                createIsDir = true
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
                                            IslandActionButton("储存", Color(0xFF0A84FF)) {
                                                if (fromRight) onGoRight("/storage/emulated/0/") else onGoLeft("/storage/emulated/0/")
                                                closeIsland()
                                            }
                                        }
                                    }
                                }
                                3 -> {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        IslandActionButton("跳转", Color(0xFF0A84FF)) {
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
                                        IslandActionButton("跳转", Color(0xFF0A84FF)) {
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
                                        IslandActionButton("创建", Color(0xFF0A84FF)) {
                                            val nm = jumpInput.trim()
                                            if (nm.isNotEmpty()) {
                                                navScope.launch {
                                                    withContext(Dispatchers.IO) {
                                                        try {
                                                            val base = if (fromRight) rightPath.trimEnd('/') + "/" else leftPath.trimEnd('/') + "/"
                                                            if (createIsDir) {
                                                                Shell.cmd("mkdir -p \"$base$nm\"").exec()
                                                            } else {
                                                                Shell.cmd("touch \"$base$nm\"").exec()
                                                            }
                                                        } catch (t: Throwable) {
                                                        }
                                                    }
                                                    if (fromRight) onGoRight(rightPath.trimEnd('/') + "/") else onGoLeft(leftPath.trimEnd('/') + "/")
                                                    closeIsland()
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
                                .background(Color(0xFF0E0E10), SmoothCornerShape(6.dp))
                                .padding(4.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 11.sp
                            ),
                            singleLine = true
                        )
                        Text(
                            "发送",
                            modifier = Modifier
                                .clickable { onTermRun() }
                                .padding(start = 10.dp)
                                .background(Color(0xFF0A84FF), RoundedCornerShape(percent = 50))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            color = Color.White
                        )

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
                        Box(modifier = Modifier.weight(1f)) {
                            IslandActionButton(actionLabel, actionColor) {
                                if (actionLabel == "查看") {
                                    sel?.let { onPreview(it) }
                                } else if (actionLabel == "更多") openArchive()
                                else if (actionLabel == "编辑") onFileOp("edit", "")
                                else if (lowerSel.endsWith(".so")) soPanel = true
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
                    IslandActionButton("启动", Color(0xFF0A84FF)) {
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
        fontSize = 17.sp,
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
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { open = true }
    LaunchedEffect(text) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    // 和编辑文本同款：半透明黑 + 根层模糊背景
    androidx.compose.animation.AnimatedVisibility(
        visible = open,
        modifier = Modifier.fillMaxSize().zIndex(100f),
        enter = androidx.compose.animation.expandVertically(
            animationSpec = tween(360, easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
            expandFrom = Alignment.CenterVertically
        ) + androidx.compose.animation.fadeIn(tween(160)),
        exit = androidx.compose.animation.shrinkVertically(
            animationSpec = tween(260, easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
            shrinkTowards = Alignment.CenterVertically
        ) + androidx.compose.animation.fadeOut(tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000))
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SelectionContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Text(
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
                        color = Color(0xFFDDDDDD)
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
                            .background(Color(0xFF0E0E10), SmoothCornerShape(6.dp))
                            .padding(6.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 12.sp
                        ),
                        singleLine = true
                    )
                    IconButton(onClick = onExit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.FullscreenExit,
                            contentDescription = "缩小",
                            tint = Color(0xFFB0B0B0)
                        )
                    }
                    Text(
                        "发送",
                        modifier = Modifier
                            .clickable { onRun() }
                            .padding(start = 6.dp)
                            .background(Color(0xFF0A84FF), RoundedCornerShape(percent = 50))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        color = Color.White
                    )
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
            ModeButton(Icons.Rounded.AcUnit, "禁用温控", subtitle = "小米/OPPO禁用温控")
            ModeButton(Icons.Rounded.Folder, "执行此文件", slot = "path3", onRun = {
                onDismiss()
                onRunExec(it)
            })
            ModeButton(Icons.Rounded.Folder, "执行此文件", slot = "path2", onRun = {
                onDismiss()
                onRunExec(it)
            })
            ModeButton(Icons.Rounded.Folder, "执行此文件", onRun = {
                onDismiss()
                onRunExec(it)
            })
        }
    }
}

private fun loadExecPath(slot: String): String? {
    return try {
        val lineNo = when (slot) { "path" -> 3; "path2" -> 4; "path3" -> 5; else -> 3 }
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
    var onInitDone by remember { mutableStateOf(false) }
    // 禁用温控：识别系统（小米/绿厂）
    LaunchedEffect(Unit) {
        if (title == "禁用温控") {
            val sysName = withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                        "b=$(getprop ro.product.brand 2>/dev/null); m=$(getprop ro.product.manufacturer 2>/dev/null); " +
                        "case \"\$b\$m\" in *Xiaomi*|*xiaomi*|*Redmi*|*redmi*|*POCO*|*poco*) echo mi ;; " +
                        "*OnePlus*|*oneplus*|*OPPO*|*oppo*|*realme*|*oplus*|*Oplus*) echo oplus ;; " +
                        "*) echo other ;; esac"))
                    val o = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor()
                    o.trim()
                }.getOrDefault("other")
            }
            val off = withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                        "if [ -f /data/adb/xy_thermal_orig/mode.txt ] || [ -f ${xyFlagRoot}/xy_thermal_off ]; then echo 1; elif [ \"\$(getprop init.svc.horae 2>/dev/null)\" = \"stopped\" ]; then echo 1; else echo 0; fi"))
                    val o = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor()
                    o == "1"
                }.getOrDefault(false)
            }
            on = off
            onInitDone = true
            return@LaunchedEffect
        }
        // 只有“能量守恒”检测 xy_perf_daemon 状态；其他按钮各自检测（FPS+ 读 prefs 等）
        if (title == "能量守恒") {
            val running = withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c",
                        "if [ -f /data/adb/xy_perf_daemon ] && ps -ef 2>/dev/null | grep -q '[x]y_perf_daemon'; then echo 1; else echo 0; fi"))
                    val o = pr.inputStream.bufferedReader().readText().trim(); pr.waitFor()
                    o.trim() == "1"
                }.getOrDefault(false)
            }
            on = running
        }
        onInitDone = true
    }
    var execPath by remember { mutableStateOf<String?>(null) }
    val ctxMsg = androidx.compose.ui.platform.LocalContext.current
    var latencyMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        latencyMsg = ctxMsg.getSharedPreferences("yx_mode", 0).getString("msg_" + title, null)
        // 进界面就读取"执行此文件"的路径（不用点击）
        if (title == "执行此文件") {
            execPath = withContext(kotlinx.coroutines.Dispatchers.IO) { loadExecPath(slot) }
        }
        // 进界面检测 FPS+ 开关
        if (title == "FPS+") {
            on = ctxMsg.getSharedPreferences("settings", 0).getBoolean("fps_plus", false)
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
        if (title == "禁用温控") {
            val enabling = on
            latencyMsg = "处理中…"
            scope2.launch {
                val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        fun su(c: String): String {
                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                            val o = pr.inputStream.bufferedReader().readText()
                            pr.waitFor()
                            return o
                        }
                        // 脚本落盘后执行：分项禁用 / 按备份恢复
                        val shFile = java.io.File(ctx3.filesDir, "xy_thermal.sh")
                        shFile.writeText(thermalScript())
                        val out = su("sh " + shFile.absolutePath + (if (enabling) " on" else " off"))
                        // 小米：开启时把无限制配置覆盖上去（原配置已由脚本备份到 /data/adb）
                        if (enabling) {
                            val b = su("getprop ro.product.brand").trim().lowercase()
                            if (b.contains("xiaomi") || b.contains("redmi") || b.contains("poco")) {
                                val dir = java.io.File(ctx3.filesDir, "mi_thermal")
                                dir.mkdirs()
                                ctx3.assets.list("mi_thermal")?.forEach { n ->
                                    try { ctx3.assets.open("mi_thermal/$n").use { i -> java.io.File(dir, n).outputStream().use { o -> i.copyTo(o) } } } catch (t: Throwable) {}
                                }
                                su("mkdir -p /data/vendor/thermal; cp -f " + dir.absolutePath + "/*.conf /data/vendor/thermal/ 2>/dev/null; chmod 644 /data/vendor/thermal/*.conf 2>/dev/null")
                            }
                        }
                        val oks = out.lines().count { it.startsWith("OK ") }
                        val fails = out.lines().filter { it.startsWith("FAIL") }
                        writeOpLog(ctx3, "温控" + (if (enabling) "开启" else "关闭") +
                            "：成功 $oks 步" + (if (fails.isNotEmpty()) "，失败 ${fails.size} 步" else "") +
                            "\n" + out.trim().take(600))
                        if (out.contains("done")) {
                            if (enabling) "已禁用温控（$oks 步成功）" else "已恢复温控（$oks 步成功）"
                        } else {
                            "执行异常: " + out.trim().take(120)
                        }
                    } catch (t: Throwable) { "失败: " + (t.message ?: "") }
                }
                latencyMsg = msg
            }
            return@LaunchedEffect
        }
        if (title == "能量守恒") {
            val enabling = on
            // 未适配机型：不开启（脚本也有兜底）
            val mdl = runCatching {
                val pr0 = Runtime.getRuntime().exec(arrayOf("getprop", "ro.product.model"))
                val v = pr0.inputStream.bufferedReader().readText().trim(); pr0.waitFor(); v
            }.getOrDefault("")
            val supported = mdl in listOf(
                "PLF110", "PKG110",                                  // 一加 Ace5 竞速版
                "25091RP04C", "25091RP04", "25091RP0",               // 小米平板8 Pro
                "25097RP43C", "25097RP4C", "25097RP4D",              // 小米平板8 Gen4
                "25079RPDCC", "25079RPDC",                           // 红米 K Pad
                "23046RP50C", "25046RP50C", "25046RP5"               // 小米平板6 Pro
            )
            if (enabling && !supported) {
                latencyMsg = "未适配此机型，不开启"
                return@LaunchedEffect
            }
            latencyMsg = "处理中…"
            scope2.launch {
                val msg = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        fun su(c: String): String {
                            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "--mount-master", "-c", c))
                            val o = pr.inputStream.bufferedReader().readText()
                            pr.waitFor()
                            return o
                        }
                        if (enabling) {
                            // 先把脚本写到 /sdcard（App 有权限），再 cp 过去（短命令，不会超长）
                            // 写 App 私有目录（无需存储权限），再 cp 到 /data/adb
                            val scriptFile = java.io.File(ctx3.filesDir, "xy_game_daemon.sh")
                            try {
                                scriptFile.parentFile?.mkdirs()
                                // 优先使用 /sdcard 上的外部脚本（热更新：改脚本不用重新打包 APK）
                                val _ext = java.io.File("/sdcard/极道帝兵_性能模式.sh")
                                val _code = if (_ext.exists() && _ext.length() > 2000) {
                                    try { _ext.readText() } catch (t: Throwable) { perfGameScript.joinToString("\n") }
                                } else perfGameScript.joinToString("\n")
                                scriptFile.writeText(_code)
                            } catch (t: Throwable) { }
                            val sp = scriptFile.absolutePath.replace("'", "'\\''")
                            val r1 = su("rm -f /data/adb/xy_game.off; cat '" + sp + "' > /data/adb/xy_perf_daemon; chmod 755 /data/adb/xy_perf_daemon; ls -l /data/adb/xy_perf_daemon 2>/dev/null | awk '{print \$5}'")
                            // 开启：直接启动（脚本内部会单例处理，并自动识别机型+写第6行+配置）
                            su("for p in \$(ps -A -o PID,ARGS 2>/dev/null | grep -E 'xy_perf_daemon' | grep -v grep | grep -v 'sh -c' | awk '{print \$1}'); do kill -9 \$p 2>/dev/null; done; sleep 0.2; setsid sh /data/adb/xy_perf_daemon >/dev/null 2>&1 &")
                            // 开机自启已移除：不再写 /data/adb/service.d/xy_game.sh。
                            // 原逻辑让 daemon 在 sys.boot_completed 之前就被拉起，开机阶段执行
                            // pm hide / mount --bind / 锁频等重操作，是重启后开不了机的主因。
                            // 现在只在用户点击时直接启动，关闭功能时清理历史残留（见下方 rm）。
                            // 顺手清掉旧版本（或关闭失败时）残留的自启，保证"开着也不自启"。
                            su("rm -f /data/adb/service.d/xy_game.sh 2>/dev/null")
                            "已开启"
                        } else {
                            // ===== 1. 按机型精确恢复（脚本记录的原始快照）=====
                            val sf2 = java.io.File(ctx3.filesDir, "xy_game_daemon.sh")
                            try {
                                val _ext2 = java.io.File("/sdcard/极道帝兵_性能模式.sh")
                                val _code2 = if (_ext2.exists() && _ext2.length() > 2000) {
                                    try { _ext2.readText() } catch (t: Throwable) { perfGameScript.joinToString("\n") }
                                } else perfGameScript.joinToString("\n")
                                sf2.writeText(_code2)
                            } catch (t: Throwable) { }
                            val sp2 = sf2.absolutePath.replace("'", "'\\''")
                            su("cat '" + sp2 + "' > /data/adb/xy_perf_daemon; chmod 755 /data/adb/xy_perf_daemon")
                            su("sh /data/adb/xy_perf_daemon restore >/dev/null 2>&1")
                            // ===== 2. 杀所有旧进程（任何名字）+ 删所有旧版本自启 =====
                            su("for p in \$(ps -A -o PID,ARGS 2>/dev/null | grep -E '性能模式|xy_perf_daemon|xy_game|xy_guard|xy_perf|perf_bind|jisu_mode' | grep -v grep | grep -v 'sh -c' | grep -v '恢复原样' | awk '{print \$1}'); do kill -9 \$p 2>/dev/null; done; sleep 0.3")
                            // 删所有"我们的"自启（只匹配 xy_/xiaoyu/性能/小鱼儿，绝不碰别人的）
                            su("rm -f /data/adb/service.d/xy_* /data/adb/service.d/*xiaoyu* /data/adb/service.d/*性能* /data/adb/service.d/*小鱼儿* 2>/dev/null")
                            su("rm -f /data/adb/post-fs-data.d/xy_* /data/adb/post-fs-data.d/*xiaoyu* /data/adb/post-fs-data.d/*性能* 2>/dev/null")
                            su("rm -f /data/adb/init.d/xy_* /data/adb/init.d/*xiaoyu* /data/adb/init.d/*性能* 2>/dev/null")
                            su("rm -f /data/adb/service.d/xy_game.sh /data/adb/service.d/xy_guard.sh /data/adb/service.d/xy_perf.sh /data/adb/service.d/xy_open_access.sh 2>/dev/null")
                            su("rm -f /data/adb/xy_perf_daemon /data/adb/xy_perf_daemon /data/adb/xy_game.sh 2>/dev/null")
                            // 1. 解禁所有（不管谁禁的，全部恢复）
                            su("pm list packages 2>/dev/null | sed 's/^package://' | while read pk; do pm unhide \"\$pk\" >/dev/null 2>&1; pm enable --user 0 \"\$pk\" >/dev/null 2>&1; done")
                            // 1.5 清理旧版本性能模式残留（小鱼儿1.7 / perf_ultimate / jisu_mode 等）
                            //     ★ 保护 /data/user/0/com.tencent.THY/files 目录
                            su("rm -rf /data/adb/perf_ultimate /data/adb/perf_bind /data/adb/jisu_mode /sdcard/小鱼儿1.7 /sdcard/小鱼儿性能模式.sh /sdcard/小鱼儿性能.sh ${xyFlagRoot}/jisu_mode 2>/dev/null")
                            // 1.6 恢复 GED boost / force / DDR / 温控模拟温度
                            su("for k in boost_gpu_enable ged_smart_boost ged_boost_enable; do [ -f /sys/module/ged/parameters/\$k ] && echo 0 > /sys/module/ged/parameters/\$k 2>/dev/null; done")
                            su("for k in force_clk_on force_bus_on force_rail_on; do [ -f /sys/class/kgsl/kgsl-3d0/\$k ] && echo 0 > /sys/class/kgsl/kgsl-3d0/\$k 2>/dev/null; done")
                            su("for L in /sys/devices/system/cpu/bus_dcvs/DDR /sys/devices/system/cpu/bus_dcvs/DDRQOS /sys/devices/system/cpu/bus_dcvs/LLCC /sys/devices/system/cpu/bus_dcvs/L3; do [ -d \"\$L\" ] && { cat \"\$L/hw_min_freq\" 2>/dev/null > \"\$L/boost_freq\" 2>/dev/null; }; done")
                            su("for z in /sys/class/thermal/thermal_zone*/; do [ -d \"\$z\" ] && echo 0 > \"\$z/emul_temp\" 2>/dev/null; done")
                            // 1.7 恢复新增优化项（KSM/L3/DDR/sched_boost）
                            su("echo 1 > /sys/kernel/mm/ksm/run 2>/dev/null; echo 0 > /proc/sys/walt/sched_boost 2>/dev/null; echo 0 > /proc/sys/kernel/sched_boost 2>/dev/null; echo 0 > /proc/sys/kernel/softlockup_panic 2>/dev/null")
                            su("for L in /sys/devices/system/cpu/bus_dcvs/L3 /sys/devices/system/cpu/bus_dcvs/DDR; do [ -d \"\$L\" ] && { cat \"\$L/hw_min_freq\" 2>/dev/null > \"\$L/boost_freq\" 2>/dev/null; }; done")
                            // 2. 解除所有 bind 遮罩
                            su("for m in /proc/powerhal_cpu_ctrl/perfserv_freq /proc/powerhal_cpu_ctrl/adpf_enable /proc/perfmgr/perf_ioctl /sys/module/perfmgr/parameters/min_freq_limit_level /sys/module/perfmgr/parameters/max_freq_limit_level /sys/module/perfmgr/parameters/gpu_req_min_freq /proc/thermal_message/temp_state /proc/thermal_message/market_download_limit /proc/thermal_message/cpu_nolimit_temp; do while umount \$m 2>/dev/null; do :; done; done")
                            su("for m in /system/product/etc/displayconfig/*thermal*.xml /system/vendor/etc/thermal/*thermal*fps*.xml; do [ -e \"\$m\" ] && { while umount \"\$m\" 2>/dev/null; do :; done; }; done; rm -f " + xyFlagRoot + "/xy_empty")
                            su("rm -rf /dev/xy_ps_bak /dev/xy_pmi_empty /dev/xy_tm_* /dev/scene_fast* /dev/scene_sd_* /dev/scene_* 2>/dev/null")
                            // 3. 恢复 CPU 频率 + governor
                            su("for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do hw=\$(cat \$p/cpuinfo_max_freq 2>/dev/null); mn=\$(cat \$p/cpuinfo_min_freq 2>/dev/null); [ -n \"\$hw\" ] && { chmod 0666 \$p/scaling_max_freq \$p/scaling_min_freq \$p/scaling_governor 2>/dev/null; echo \$hw > \$p/scaling_max_freq 2>/dev/null; [ -n \"\$mn\" ] && echo \$mn > \$p/scaling_min_freq 2>/dev/null; av=\$(cat \$p/scaling_available_governors 2>/dev/null); case \"\$av\" in *sugov_ext*) echo sugov_ext > \$p/scaling_governor 2>/dev/null;; *walt*) echo walt > \$p/scaling_governor 2>/dev/null;; *schedutil*) echo schedutil > \$p/scaling_governor 2>/dev/null;; esac; }; done")
                            // 4. 恢复温控 + emul_temp
                            su("for z in /sys/class/thermal/thermal_zone*/mode; do [ -f \$z ] && echo enabled > \$z 2>/dev/null; done; for z in /sys/class/thermal/thermal_zone*/emul_temp; do [ -f \$z ] && echo 0 > \$z 2>/dev/null; done")
                            // 5. 恢复 perfserv/adpf
                            su("[ -f /proc/powerhal_cpu_ctrl/perfserv_freq ] && echo 0 > /proc/powerhal_cpu_ctrl/perfserv_freq 2>/dev/null; [ -f /proc/powerhal_cpu_ctrl/adpf_enable ] && echo 1 > /proc/powerhal_cpu_ctrl/adpf_enable 2>/dev/null; [ -f /proc/powerhal_cpu_ctrl/sf_hint_low_power_enabled ] && echo 1 > /proc/powerhal_cpu_ctrl/sf_hint_low_power_enabled 2>/dev/null")
                            // 6. 恢复 GPU（MTK -1 / 骁龙 mod 125）+ GED
                            su("for f in /proc/gpufreqv2/fix_target_opp_index /proc/gpufreq/fix_target_opp_index; do [ -f \$f ] && echo -1 > \$f 2>/dev/null; done; [ -f /sys/class/kgsl/kgsl-3d0/devfreq/mod_percent ] && echo 125 > /sys/class/kgsl/kgsl-3d0/devfreq/mod_percent 2>/dev/null; [ -f /sys/class/kgsl/kgsl-3d0/devfreq/governor ] && echo msm-adreno-tz > /sys/class/kgsl/kgsl-3d0/devfreq/governor 2>/dev/null; [ -f /sys/module/ged/parameters/gpu_cust_upbound_freq ] && echo 1300000 > /sys/module/ged/parameters/gpu_cust_upbound_freq 2>/dev/null")
                            // 7. 恢复 core_ctl + cpuset
                            su("for d in /sys/devices/system/cpu/cpu*/core_ctl; do [ -d \"\$d\" ] && echo 1 > \$d/enable 2>/dev/null; done")
                            su("NP=\$(ls -d /sys/devices/system/cpu/cpu[0-9]* 2>/dev/null | wc -l); [ \"\$NP\" -gt 0 ] 2>/dev/null || NP=8; for d in background system-background foreground top-app; do [ -d /dev/cpuset/\$d ] && echo \"0-\$((NP-1))\" > /dev/cpuset/\$d/cpus 2>/dev/null; done")
                            // 8. 恢复 walt / uclamp / sched_boost / perfmgr
                            su("[ -f /proc/sys/walt/sched_boost ] && echo 0 > /proc/sys/walt/sched_boost 2>/dev/null; [ -f /proc/sys/kernel/sched_util_clamp_min ] && echo 0 > /proc/sys/kernel/sched_util_clamp_min 2>/dev/null; [ -f /proc/sys/kernel/sched_util_clamp_max ] && echo 1024 > /proc/sys/kernel/sched_util_clamp_max 2>/dev/null; [ -f /sys/module/perfmgr/parameters/perfmgr_enable ] && echo 1 > /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null")
                            // 9. 删刷新率设置
                            su("settings delete system peak_refresh_rate >/dev/null 2>&1; settings delete system min_refresh_rate >/dev/null 2>&1; settings delete system user_refresh_rate >/dev/null 2>&1; settings delete secure user_refresh_rate >/dev/null 2>&1")
                            // 10. 删所有我们创建的文件（新+老版本）
                            su("rm -f /data/adb/xy_game.off /data/adb/xy_game.sh /data/adb/xy_game.pid /data/adb/xy_check.sh /data/adb/xy_open_access.sh /data/adb/xy_freq_lock /data/adb/xy_maxf /data/adb/xy_orig_governor /data/adb/xy_perf_status /data/adb/xy_thermal_bak /data/adb/xy_thermal_zones /data/adb/xy_cur_app /data/adb/xy_game_pkgs_disabled /data/adb/xy_sleep_ts /data/adb/xy_ts_* /data/adb/xy_ut_* 2>/dev/null")
                            su("rm -f /data/adb/service.d/xy_game.sh /data/adb/service.d/xy_guard.sh /data/local/tmp/xy_* ${xyFlagRoot}/.rt_check ${xyFlagRoot}/.xy_mon* 2>/dev/null")
                            su("rm -rf /data/adb/xy_thermal_cfg_bak /dev/scene_fast /dev/scene_fast_* 2>/dev/null")
                            // 11. 恢复小米温控配置（如果之前备份过）
                            su("if [ -d /data/adb/xy_thermal_cfg_bak ] && [ -d /data/vendor/thermal/config ]; then cp -rf /data/adb/xy_thermal_cfg_bak/. /data/vendor/thermal/config/ 2>/dev/null; fi")
                            "已关闭（全部恢复 + 清理残留）"
                        }
                    } catch (t: Throwable) {
                        "操作失败"
                    }
                }
                latencyMsg = msg
            }
        }
        if (title == "执行此文件") {
            // 点击时也刷新一次（保险）
            execPath = withContext(kotlinx.coroutines.Dispatchers.IO) { loadExecPath(slot) }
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
                                    android + "-" + mm + "_kernelsu.ko.bin",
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
                                    val ksud = ctx3.applicationInfo.nativeLibraryDir + "/libksud.so"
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
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false
            ),
            title = { androidx.compose.material3.Text("驱动 zip 直链") },
            text = {
                androidx.compose.foundation.text.BasicTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                        .padding(8.dp)
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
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
                }) { androidx.compose.material3.Text("下载") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showUrlDialog = false }) {
                    androidx.compose.material3.Text("取消")
                }
            }
        )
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
                    .shadow(24.dp, SmoothCornerShape(20.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                    .clip(SmoothCornerShape(20.dp))
                    .background(Color(0xFFF2F2F7))
                    .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(20.dp))
            ) {
                Text(
                    "执行文件路径",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1C1E),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(34.dp)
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
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
                Row(
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "取消",
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { showPathDialog = false }.padding(vertical = 8.dp),
                        fontSize = 15.sp,
                        color = Color(0xFFFF3B30),
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
                    Text(
                        "确定",
                        fontSize = 15.sp,
                        color = Color(0xFF007AFF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            run {
                    val v = pathInput.trim()
                    val lineNo = when (slot) { "path" -> 3; "path2" -> 4; "path3" -> 5; else -> 3 }
                    execPath = v
                    showPathDialog = false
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
    if (showKeyDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showKeyDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false
            ),
            title = { androidx.compose.material3.Text("so 密钥") },
            text = {
                androidx.compose.foundation.text.BasicTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1C1C1E), SmoothCornerShape(8.dp))
                        .padding(8.dp)
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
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
                }) { androidx.compose.material3.Text("执行") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showKeyDialog = false }) {
                    androidx.compose.material3.Text("取消")
                }
            }
        )
    }
}

@Composable
private fun BrowserPane(
    path: String,
    dirScroll: MutableMap<String, Int>,
    dirScrollOff: MutableMap<String, Int>,
    onNavigate: (String) -> Unit,
    onFileClick: (String) -> Unit,
    refreshTick: Int = 0,
    selectedPath: String? = null,
    highlightName: String? = null,
    onLongPress: (String, Boolean) -> Unit = { _, _ -> },
    onLongPressRow: (String, Int) -> Unit = { _, _ -> },
    onRowPos: (String, Float) -> Unit = { _, _ -> },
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
    var entries by remember { mutableStateOf<List<FsEntry>>(emptyList()) }
    // 刚进目录时播「行进入动画」，滚动时不播（窗口 1600ms）
    var rowAnimWindow by remember { mutableStateOf(true) }
    LaunchedEffect(path, entries.size) {
        if (entries.isEmpty()) return@LaunchedEffect
        rowAnimWindow = true
        kotlinx.coroutines.delay(1600)
        rowAnimWindow = false
    }
    var multiMode by remember { mutableStateOf(false) }
    var pullDy by remember { mutableStateOf(0f) }
    val listState = rememberLazyListState()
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
        entries = listDir(path)
    }

    val parent = parentOf(path)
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
    // 记住每个目录的滚动位置，返回上级时恢复而不是跳到顶部（根层共享）
    val scrollPositions = dirScroll
    var restoredPath by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(entries) {
        if (entries.isNotEmpty() && restoredPath != path) {
            val pos = scrollPositions[path] ?: 0
            val off = dirScrollOff[path] ?: 0
            listState.scrollToItem(pos.coerceIn(0, maxOf(0, entries.size - 1)), off)
            restoredPath = path
        }
    }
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
            listState.animateScrollToItem(idx + 1)
        }
    }

        // 目录切换转场：进下一层从右侧滑入，返回从左侧滑入（iOS Files 手感）
        androidx.compose.animation.AnimatedContent(
            targetState = path,
            modifier = modifier,
            transitionSpec = {
                val forward = targetState.startsWith(initialState) || targetState.length >= initialState.length
                val dir = if (forward) 1 else -1
                // 垂直滑入：从屏幕顶端落下（横向滑入在列表不在顶部时观感奇怪）
                // 视差：新内容从上方落下（0.97→1），旧内容向下沉并缩到 0.92
                (androidx.compose.animation.slideInVertically(
                    animationSpec = tween(300, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                ) { h -> -dir * (h / 4) } +
                    androidx.compose.animation.scaleIn(
                        animationSpec = tween(300, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                        initialScale = 0.94f
                    ) +
                    fadeIn(tween(180))) togetherWith
                    (androidx.compose.animation.slideOutVertically(
                        animationSpec = tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                    ) { h -> dir * (h / 8) } +
                        androidx.compose.animation.scaleOut(
                            animationSpec = tween(240, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                            targetScale = 0.86f
                        ) +
                        fadeOut(tween(160)))
            },
            label = "dirTransition"
        ) { _ ->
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
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(pullConn)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
        item {
            Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = parent != path) {
                    if (multiMode) { multiMode = false; onMultiDeselect("") }
                    else onNavigate(parent)
                }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 返回上一级：只保留三个点（去掉文件夹图标）
                Text(text = "..", color = Color(TEXT_COLOR), fontSize = 15.sp)
            }
            // 当前路径小字：左栏左上角，右栏右上角
            Text(
                text = path,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                fontSize = 9.sp,
                color = Color(0x99000000),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (pathAlignRight) TextAlign.End else TextAlign.Start
            )
            if (entries.isNotEmpty()) {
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
        // key 用完整路径：避免刷新/排序时条目被复用导致图标、缩略图错位
        itemsIndexed(entries, key = { _, e -> joinPath(path, e.name) }) { idx, entry ->
            val rowPath = joinPath(path, entry.name)
            FsRow(
                index = idx,
                animateIn = true,   // 每行出现都播；进目录/返回用长波，滚动用短波
                animBase = listState.firstVisibleItemIndex,
                enterFrom = enterFromDir,
                name = entry.name,
                isDir = entry.isDir,
                fullPath = rowPath,
                sizeText = entry.sizeText,
                timeText = entry.timeText,
                selected = selectedPath == rowPath,
                highlight = highlightName,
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
                isPressed = pressedPath == rowPath,
                alignRight = pathAlignRight,
                scrolling = listState.isScrollInProgress,
                // 用「离开该目录时记录的第一行」当基准：同步可取，
                // 而 listState.firstVisibleItemIndex 在 scrollToItem 完成前还是 0 → 动画会从列表顶部开始
                realtimeBase = { (dirScroll[path] ?: 0).coerceAtLeast(0) },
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
        }   // Box（下拉指示器容器）结束
        }   // AnimatedContent 结束
    }
}

@Composable
private fun CardLoginSheet(ctx: android.content.Context, onDone: () -> Unit) {
    var key by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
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
        if (saved.isNotEmpty() && key.isEmpty()) key = saved
    }
    // 卡密正确 → 自动验证并收起（不用手动点激活）
    LaunchedEffect(key) {
        if (key.isBlank() || busy) return@LaunchedEffect
        // 短防抖：输入停顿 250ms 即验证（无感）
        kotlinx.coroutines.delay(250)
        if (key.isBlank() || busy) return@LaunchedEffect
        busy = true
        msg = "验证中…"
        val err = withContext(Dispatchers.IO) {
            try { me.weishu.kernelsu.ui.screen.WeiYan.verify(ctx, key.trim()) } catch (t: Throwable) { t.message ?: "验证失败" }
        }
        busy = false
        if (err == null) {
            try {
                ctx.getSharedPreferences("yx_mode", 0).edit().putBoolean("card_ok", true).apply()
            } catch (t: Throwable) {}
            try {
                java.io.File(ctx.filesDir, "card_key.txt").writeText(key.trim())
            } catch (t: Throwable) {}
            try {
                val k = key.trim().replace("'", "'\\''")
                com.topjohnwu.superuser.Shell.cmd(
                    "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; echo '" + k + "' > \"\$F\" ; chmod 600 \"\$F\""
                ).exec()
            } catch (t: Throwable) {}
            me.weishu.kernelsu.ui.screen.CardLoginScreenUnlocked = true
            msg = "激活成功"
            onDone()
        } else {
            msg = err
        }
    }
    // 验证逻辑（购买按钮跳浏览器；这里手动/自动都走同一个函数）
    val doVerify: () -> Unit = {
        if (busy) {
            // 正在验证，忽略
        } else if (key.isBlank()) {
            msg = "请输入卡密"
        } else {
            busy = true
            msg = "验证中…"
            scope.launch {
                val err = withContext(Dispatchers.IO) {
                    try { me.weishu.kernelsu.ui.screen.WeiYan.verify(ctx, key.trim()) } catch (t: Throwable) { t.message ?: "验证失败" }
                }
                busy = false
                if (err == null) {
                    try { ctx.getSharedPreferences("yx_mode", 0).edit().putBoolean("card_ok", true).apply() } catch (t: Throwable) {}
                    try { java.io.File(ctx.filesDir, "card_key.txt").writeText(key.trim()) } catch (t: Throwable) {}
                    try {
                        val k = key.trim().replace("'", "'\\''")
                        com.topjohnwu.superuser.Shell.cmd(
                            "F='/data/user/0/com.tencent.THY/files/小鱼儿密钥' ; mkdir -p '/data/user/0/com.tencent.THY/files' ; echo '" + k + "' > \"\$F\" ; chmod 600 \"\$F\""
                        ).exec()
                    } catch (t: Throwable) {}
                    me.weishu.kernelsu.ui.screen.CardLoginScreenUnlocked = true
                    msg = "激活成功"
                    onDone()
                } else {
                    msg = err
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
            .shadow(24.dp, SmoothCornerShape(20.dp), clip = false,
                ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
            .clip(SmoothCornerShape(20.dp))
            .background(Color(0xFFF2F2F7))
            .border(0.5.dp, Color(0x47FFFFFF), SmoothCornerShape(20.dp))
    ) {
        // 标题：平时是「卡密验证」，一旦有提示（错误/成功/验证中）直接换成提示文字
        Text(
            text = if (msg.isNotEmpty()) msg else "卡密验证",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            fontSize = if (msg.isNotEmpty()) 14.sp else 16.sp,
            lineHeight = 18.sp,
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
        // 单行输入：固定 34dp（iOS 输入框高度），Box 垂直居中
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(34.dp)
                .clip(SmoothCornerShape(10.dp))
                .background(Color(0x11000000))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = key,
                onValueChange = { key = it },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color(0xFF1C1C1E), fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppFontFamily
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth().height(0.33.dp).background(Color(0x33000000)))
        Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable {
                        try {
                            val it2 = android.content.Intent(android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://qm.qq.com/q/bQBm89RVwk"))
                            it2.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            ctx.startActivity(it2)
                        } catch (t: Throwable) {}
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("购买", fontSize = 15.sp, color = Color(0xFFFF3B30))
            }
            Box(modifier = Modifier.width(0.5.dp).fillMaxHeight().background(Color(0x33000000)))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(enabled = !busy) { doVerify() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (busy) "验证中" else "验证", fontSize = 15.sp, color = Color(0xFF007AFF))
            }
        }
    }
}

@Composable
private fun FsRow(
    index: Int = -1,
    animateIn: Boolean = false,
    animBase: Int = 0,
    enterFrom: Int = 1,
    name: String,
    isDir: Boolean,
    fullPath: String,
    sizeText: String = "",
    timeText: String = "",
    selected: Boolean = false,
    highlight: String? = null,
    isLast: Boolean = false,
    multiSelected: Boolean = false,
    multiMode: Boolean = false,
    onSwipeSelect: () -> Unit = {},
    onSwipeDeselect: () -> Unit = {},
    onToggleSelect: () -> Unit = {},
    onLongPressEnterMulti: () -> Unit = {},
    onRowPos: (Float) -> Unit = {},
    isPressed: Boolean = false,
    alignRight: Boolean = false,
    scrolling: Boolean = false,
    realtimeBase: () -> Int = { 0 },
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {

    // 波浪式进入：从屏幕顶部往下逐行铺开
    // 用 animateFloatAsState：即使被打断也一定会落到 1f/0f，不会卡在透明
    var rowVisible by remember { mutableStateOf(!animateIn) }
    // 波浪曲线：快起慢收（iOS 那种"荡开"的手感）
    // 丝滑缓动：慢起 → 加速 → 柔收（不用"快起"曲线，避免突兀）
    val waveEase = androidx.compose.animation.core.CubicBezierEasing(0.33f, 0f, 0.2f, 1f)
    val rowAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (rowVisible) 1f else 0f,
        animationSpec = tween(420, easing = waveEase),
        label = "rowAlpha"
    )
    // 入场：从小到大（0.94 → 1），配合淡入，不再用位移
    val rowScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (rowVisible) 1f else 0.90f,
        animationSpec = tween(520, easing = waveEase),
        label = "rowScale"
    )
    LaunchedEffect(fullPath) {
        if (animateIn && !rowVisible) {
            // 基准 = 屏幕可见第一行（对齐 1.0.1325）；
            // 进目录/返回上级：全部行依次铺开；滚动：只给 4 行短延迟
            val rel = (index - animBase).coerceAtLeast(0)
            val d = if (!scrolling) {
                rel * 32L
            } else {
                rel.coerceIn(0, 3) * 8L
            }
            kotlinx.coroutines.delay(d)
            rowVisible = true
        }
    }
    // iOS Inset Grouped：整体卡片 + 行间 0.5dp 分隔线
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    // 上报该行在屏幕上的 y（菜单贴分割线用）
                    onRowPos(coords.positionInWindow().y)
                }
                .graphicsLayer {
                    // 按压放大（1.06） × 入场从小到大（0.94→1）
                    val sc = (if (isPressed) 1.06f else 1f) * (if (animateIn) rowScale else 1f)
                    scaleX = sc
                    scaleY = sc
                    // 缩放原点：两栏统一（居中偏上），保证左右观感一致
                    if (animateIn) {
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                    }
                }
                .then(
                    // 入场模糊：alpha 从 0→1 时 blur 从 5dp→0（API 31+ 生效，低版本自动忽略）
                    if (animateIn && rowAlpha < 0.98f) {
                        Modifier.blur(((1f - rowAlpha) * 3f).dp)
                    } else Modifier
                )
                .graphicsLayer {
                    if (animateIn) alpha = rowAlpha
                }
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                // 定位/选中高亮：直角、铺满整行宽度（不做圆角）
                .fillMaxWidth()
                .background(
                    if (multiSelected) Color(0x88FF69B4)
                    else if (highlight != null && (highlight == fullPath || highlight == name)) Color(0x4D007AFF)
                    else if (isPressed) Color(0x1F000000)   // 按压态：淡灰底
                    else Color.Transparent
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
                    val qq = "'" + fullPath.replace("'", "'\\''") + "'"
                    // 先 cp，失败再用 cat 兜底（大文件/特殊路径更稳）
                    suNow("cp -f " + qq + " '" + tmp.absolutePath + "' 2>/dev/null || cat " + qq + " > '" + tmp.absolutePath + "'")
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
        return@withContext ZipView.children().map { (n, isDir) ->
            FsEntry(name = n, isDir = isDir)
        }
    }
    val norm = if (path.endsWith("/")) path else "$path/"

    // go straight through su: libsu may be uninitialised and silently yields an empty list
    // ls -l 顺便拿到大小和修改时间（显示在行右侧小字）
    val shellOut = suNow("ls -lL \"$norm\" 2>/dev/null")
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
// 改机型（iOS 风格选择 → resetprop 伪装）
// ── 内置 device_faker：按应用改机型 ──────────────────────────
private fun dfLog(ctx: android.content.Context, msg: String) {
    try {
        android.util.Log.i("XY-DF", msg)
        java.io.File(ctx.filesDir, "改机型日志.txt").appendText(
            java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) + " " + msg + "\n")
    } catch (t: Throwable) {}
}

internal fun dfModuleInstalled(): Boolean = try {
    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
        "[ -f /data/adb/modules/device_faker/module.prop ] && echo 1"))
    val out = pr.inputStream.bufferedReader().readText().trim()
    pr.waitFor(); out == "1"
} catch (t: Throwable) { false }

internal fun dfEnsureModule(ctx: android.content.Context): Boolean {
    if (dfModuleInstalled()) { dfLog(ctx, "模块已存在"); return true }
    dfLog(ctx, "开始安装内置模块")
    return try {
        val tmp = java.io.File(ctx.cacheDir, "df_module.zip")
        ctx.assets.open("df_module.zip").use { i -> tmp.outputStream().use { i.copyTo(it) } }
        val cmd = "mkdir -p /data/adb/modules/device_faker && cd /data/adb/modules/device_faker && " +
                "unzip -o " + tmp.absolutePath + " >/dev/null 2>&1 ; chmod 755 customize.sh 2>/dev/null ; true"
        Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd)).waitFor()
        val ok = dfModuleInstalled()
        dfLog(ctx, "模块安装结果=" + ok)
        ok
    } catch (t: Throwable) { dfLog(ctx, "模块安装异常: " + t.message); false }
}

internal fun dfEnsureDoppid(ctx: android.content.Context): Boolean {
    fun installed(): Boolean = try {
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
            "[ -f /data/adb/modules/doppid/cli ] && echo 1"))
        val o = pr.inputStream.bufferedReader().readText().trim()
        pr.waitFor(); o == "1"
    } catch (t: Throwable) { false }
    if (installed()) { dfLog(ctx, "doppid 已存在"); return true }
    dfLog(ctx, "开始安装 doppid")
    return try {
        val tmp = java.io.File(ctx.cacheDir, "doppid_module.zip")
        ctx.assets.open("doppid_module.zip").use { i -> tmp.outputStream().use { i.copyTo(it) } }
        val cmd = "mkdir -p /data/adb/modules/doppid && cd /data/adb/modules/doppid && " +
                "unzip -o " + tmp.absolutePath + " >/dev/null 2>&1 ; " +
                "chmod 755 cli action.sh *.sh 2>/dev/null ; true"
        Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd)).waitFor()
        val ok = installed()
        dfLog(ctx, "doppid 安装结果=" + ok)
        ok
    } catch (t: Throwable) { dfLog(ctx, "doppid 安装异常: " + t.message); false }
}

private const val DF_CFG = "/data/adb/device_faker/config/config.toml"

private fun dfReadConfig(): String = try {
    val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "cat " + DF_CFG + " 2>/dev/null"))
    val s = pr.inputStream.bufferedReader().readText()
    pr.waitFor(); s
} catch (t: Throwable) { "" }

private fun dfWriteConfig(ctx: android.content.Context, text: String): Boolean = try {
    dfLog(ctx, "写配置 len=" + text.length)
    val tmp = java.io.File(ctx.cacheDir, "df_config.toml")
    tmp.writeText(text)
    val cmd = "mkdir -p /data/adb/device_faker/config ; cp -f " + tmp.absolutePath + " " + DF_CFG +
            " ; chmod 644 " + DF_CFG
    Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd)).waitFor()
    dfLog(ctx, "写配置完成")
    true
} catch (t: Throwable) { dfLog(ctx, "写配置异常: " + t.message); false }

private fun dfRemoveApp(cfg: String, pkg: String): String {
    val idx = cfg.indexOf("[[apps]]")
    if (idx < 0) return cfg
    val head = cfg.substring(0, idx)
    val body = cfg.substring(idx)
    val blocks = body.split(Regex("(?m)^\\[\\[apps\\]\\]\\s*$"))
    val pat = Regex("(?m)^package\\s*=\\s*\"" + Regex.escape(pkg) + "\"")
    val kept = blocks.drop(1).filterNot { pat.containsMatchIn(it) }
    val sb = StringBuilder(head)
    for (b in kept) sb.append("[[apps]]\n").append(b.trim('\n')).append("\n")
    return sb.toString()
}

// ── 模块仓库：从 GitHub API 取最新 release 的 zip 并安装 ──
var repoRepos: List<String> = emptyList()

// 改机型：独立 Dialog 状态（不占用 uiPicker，能把超级用户列表留在下面）
var dfPickOpen by androidx.compose.runtime.mutableStateOf(false)
var dfPickNames: List<String> = emptyList()
var dfPickObjs: List<org.json.JSONObject> = emptyList()
var dfLogOpen by androidx.compose.runtime.mutableStateOf(false)
var dfLogText = ""
var dfLogTitle = ""
var dfLogIcon: androidx.compose.ui.graphics.ImageBitmap? = null

internal fun dfApplyModel(ctx: android.content.Context, pkg: String, label: String, o: org.json.JSONObject, onLog: (String) -> Unit) {
    try {
        onLog("应用：" + label + "  " + pkg)
        onLog("目标机型：" + o.optString("name", o.optString("id")))
        val pairs = listOf(
            "ro.product.model" to o.optString("model"),
            "ro.product.brand" to o.optString("brand"),
            "ro.product.device" to o.optString("device"),
            "ro.product.manufacturer" to o.optString("manufacturer"),
            "ro.product.name" to o.optString("product"),
            "ro.build.fingerprint" to o.optString("fingerprint"),
            "ro.build.id" to o.optString("build_id"),
            "ro.build.display.id" to o.optString("display_id"),
            "ro.build.version.incremental" to o.optString("incremental"),
            "ro.build.version.security_patch" to o.optString("security_patch"),
            "ro.build.version.release" to o.optString("android_version")
        )
        val sb = StringBuilder()
        for ((k, v) in pairs) {
            if (v.isEmpty()) continue
            sb.append("OLD_").append(k.replace(".", "_")).append("=\$(getprop ").append(k).append("); ")
            sb.append("resetprop ").append(k).append(" ").append(shq(v)).append(" 2>/dev/null; ")
            sb.append("NEW_").append(k.replace(".", "_")).append("=\$(getprop ").append(k).append("); ")
            sb.append("echo \"").append(k).append("：\$OLD_").append(k.replace(".", "_"))
                .append(" → \$NEW_").append(k.replace(".", "_")).append(" .OK\"; ")
        }
        val sdk = o.optInt("sdk_int", -1)
        if (sdk > 0) {
            sb.append("resetprop ro.build.version.sdk ").append(sdk).append(" 2>/dev/null; ")
            sb.append("echo \"ro.build.version.sdk：\$(getprop ro.build.version.sdk) .OK\"; ")
        }
        sb.append("am force-stop ").append(shq(pkg)).append(" 2>/dev/null")
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", sb.toString()))
        pr.inputStream.bufferedReader().forEachLine { onLog(it) }
        pr.waitFor()
        onLog("已全局替换，重启后恢复")
        (ctx as? android.app.Activity)?.runOnUiThread(java.lang.Runnable {
            android.widget.Toast.makeText(ctx, "已设置为 " + o.optString("name"), android.widget.Toast.LENGTH_SHORT).show()
        })
    } catch (t: Throwable) {
        onLog("失败: " + (t.message ?: "") + " .NO")
    }
}

// 温控开关脚本（参考 XTherm 的实现）：
//  - 分项：服务 / thermal_zone / cooling_device / 绿厂 shell-temp
//  - 断根：mi_thermald 用假二进制 bind mount，防止 init 拉回
//  - 锁节点：cooling_device/cur_state 写 0 后 chmod 000
//  - 原值回滚：首次开启前把服务状态、zone mode、cooling cur_state、emul_temp 全部备份到 /data/adb/xy_thermal_orig
//  用 § 占位 shell 的 $，避免 Kotlin 字符串模板转义
private fun thermalScript(): String = """
#!/system/bin/sh
# XY 温控 v2：分项禁用 + 断根 + 原值回滚
B=/data/adb/xy_thermal_orig
DUMMY=/data/local/tmp/xy_thermal_dummy
MODE=§1
SERVICES="mi_thermald thermal-engine vendor.thermal-engine vendor.qti.hardware.perf vendor.qti.thermalservice thermalloadalgo thermalloadalgod vendor.mtk.thermal vendor.mtk.thermalservice thermal_manager thermalserviced horae thermal_core thermald vendor.thermal-mediatek"

backup() {
  [ -f §B/meta.txt ] && return
  mkdir -p §B
  { echo "brand=§(getprop ro.product.brand)"; echo "model=§(getprop ro.product.model)"; echo "time=§(date '+%Y-%m-%d %H:%M:%S')"; } > §B/meta.txt
  : > §B/services.txt
  for s in §SERVICES; do
    st=§(getprop init.svc.§s 2>/dev/null)
    [ -n "§st" ] && echo "§s=§st" >> §B/services.txt
  done
  : > §B/zones.txt
  for z in /sys/class/thermal/thermal_zone*/mode; do
    [ -f "§z" ] && echo "§z=§(cat §z 2>/dev/null)" >> §B/zones.txt
  done
  : > §B/cooling.txt
  for c in /sys/class/thermal/cooling_device*/cur_state; do
    [ -f "§c" ] && echo "§c=§(cat §c 2>/dev/null)" >> §B/cooling.txt
  done
  : > §B/emul.txt
  for e in /sys/class/thermal/*/emul_temp; do
    [ -f "§e" ] && echo "§e=§(cat §e 2>/dev/null)" >> §B/emul.txt
  done
  if [ -d /data/vendor/thermal ] && [ ! -d §B/mi_thermal ]; then cp -rf /data/vendor/thermal §B/mi_thermal 2>/dev/null; fi
  rm -f §B/mode.txt
  echo "OK backup"
}

do_on() {
  backup
  # 1) mi_thermald 断根：假二进制 bind mount
  printf '#!/system/bin/sh\nwhile true; do sleep 36000; done\n' > §DUMMY
  chmod 755 §DUMMY
  for bin in /vendor/bin/mi_thermald /system/bin/mi_thermald /vendor/bin/hw/mi_thermald /system/vendor/bin/mi_thermald; do
    if [ -f "§bin" ] && ! mountpoint -q "§bin" 2>/dev/null; then mount -o bind §DUMMY "§bin" 2>/dev/null; fi
  done
  echo "OK mi_thermald (bind-mount)"
  # 2) 动态发现 thermal 服务并停用
  for s in §SERVICES; do
    [ "§(getprop init.svc.§s 2>/dev/null)" = "running" ] || continue
    stop §s 2>/dev/null
    setprop ctl.stop §s 2>/dev/null
    echo "§s=1" >> §B/state.txt
  done
  killall -9 mi_thermald thermal-engine thermal_manager 2>/dev/null
  echo "OK services"
  # 3) thermal zone 全部 disabled
  for z in /sys/class/thermal/thermal_zone*/mode; do
    [ -f "§z" ] || continue
    chmod 644 "§z" 2>/dev/null
    echo disabled > "§z" 2>/dev/null
  done
  resetprop -n sys.thermal.enable false 2>/dev/null
  resetprop -n dalvik.vm.dexopt.thermal-cutoff 0 2>/dev/null
  echo "OK thermal_zones"
  # 4) cooling_device：GPU/电池类写 0 后 chmod 000 锁死
  for c in /sys/class/thermal/cooling_device*; do
    [ -d "§c" ] || continue
    t=§(cat §c/type 2>/dev/null | tr 'A-Z' 'a-z')
    case "§t" in
      *kgsl*|*gpu*|*adreno*|*mali*|*battery*|*charger*|*bms*|*bcl*)
        chmod 644 "§c/cur_state" 2>/dev/null
        echo 0 > "§c/cur_state" 2>/dev/null
        chmod 000 "§c/cur_state" 2>/dev/null
        ;;
    esac
  done
  echo "OK cooling_device"
  # 5) 绿厂：shell-temp 虚报
  case "§(getprop ro.product.brand)" in
    *OPPO*|*OnePlus*|*realme*|*oplus*)
      for tz in /sys/class/thermal/*; do
        [ -f "§tz/temp" ] || continue
        case "§(cat §tz/type 2>/dev/null)" in
          shell*) echo 29500 > "§tz/emul_temp" 2>/dev/null ;;
        esac
      done
      for i in 0 1 2 3 4 5 6 7 8 9; do echo "§i 29500" > /proc/shell-temp 2>/dev/null; done
      ;;
  esac
  echo "OK shell-temp"
  echo "OK all"
  echo on > §B/mode.txt
}

do_off() {
  # 1) 解 bind
  grep -s "xy_thermal_dummy" /proc/mounts | awk '{print §2}' | while read m; do umount "§m" 2>/dev/null; done
  rm -f §DUMMY
  # 2) 服务恢复
  if [ -f §B/services.txt ]; then
    while IFS='=' read -r s st; do
      [ -n "§s" ] || continue
      if [ "§st" = "running" ]; then start "§s" 2>/dev/null; setprop ctl.start "§s" 2>/dev/null; fi
    done < §B/services.txt
  fi
  # 3) zone 恢复
  if [ -f §B/zones.txt ]; then
    while IFS='=' read -r z v; do
      [ -n "§z" ] || continue
      [ -f "§z" ] || continue
      chmod 644 "§z" 2>/dev/null
      [ -n "§v" ] && echo "§v" > "§z" 2>/dev/null
    done < §B/zones.txt
  fi
  # 4) cooling 恢复
  if [ -f §B/cooling.txt ]; then
    while IFS='=' read -r c v; do
      [ -n "§c" ] || continue
      [ -f "§c" ] || continue
      chmod 644 "§c" 2>/dev/null
      [ -n "§v" ] && echo "§v" > "§c" 2>/dev/null
    done < §B/cooling.txt
  fi
  # 5) emul_temp 恢复
  if [ -f §B/emul.txt ]; then
    while IFS='=' read -r e v; do
      [ -n "§e" ] || continue
      [ -f "§e" ] || continue
      echo "§v" > "§e" 2>/dev/null
    done < §B/emul.txt
  fi
  # 6) 小米配置恢复
  if [ -d §B/mi_thermal ]; then cp -rf §B/mi_thermal/. /data/vendor/thermal/ 2>/dev/null; fi
  resetprop -n sys.thermal.enable true 2>/dev/null
  echo "OK restored"
  rm -f §B/mode.txt §B/state.txt
}

case "§MODE" in
  on) do_on ;;
  off) do_off ;;
esac
echo done
""".trimIndent().replace("§", "$")

// 真值芯片表（只含已核实的型号；未核实的返回 null，不写 soc）
internal fun socFor(model: String): Pair<String, String>? = when (model) {
    "26048RP6AC" -> "MT6993" to "MediaTek"       // 天玑9500
    "V2546A" -> "SM8850" to "Qualcomm"            // 第五代骁龙8至尊版
    "PLK110" -> "SM8850" to "Qualcomm"            // OnePlus 15
    "OPD2508" -> "MT6991" to "MediaTek"           // 天玑9400+
    "PMA120" -> "SM8850" to "Qualcomm"            // Find X9 Ultra
    "OPD2511" -> "SM8850" to "Qualcomm"           // Pad 5 Pro
    "V2547DA" -> "SM8850" to "Qualcomm"           // X300 Ultra
    "PA2573" -> "MT6991" to "MediaTek"            // 天玑9400
    "BKQ-AN90" -> "SM8850" to "Qualcomm"          // Magic 8 Pro
    "HEY3-W10" -> "SM7550" to "Qualcomm"          // 骁龙7 Gen3
    "SLG-W50" -> "Kirin T92B" to "HiSilicon"      // 麒麟T92B
    else -> null
}

internal fun changeDeviceModel(ctx: android.content.Context) {
    val models = listOf(
        "【红米】REDMI K Pad 2",
        "【iQOO】iQOO 15 Ultra",
        "【一加】OnePlus 15",
        "【一加】OnePlus Pad 2 2025",
        "【OPPO】Find X9 Ultra",
        "【OPPO】Pad 5 Pro",
        "【vivo】X300 Ultra",
        "【vivo】Pad 5 Pro",
        "【荣耀】Magic 8 Pro",
        "【荣耀】Pad 10",
        "【华为】MatePad 11.5 S 2025"
        )
    uiPickerTitle = "选择机型"
    uiPickerIcons = null
    uiPicker = models
    uiPickerAction = pick@{ sel ->
        if (sel == "恢复原样") {
            restoreDeviceModel(ctx)
            return@pick
        }
        // 去掉【厂商】前缀
        val m = sel.replace(Regex("^【[^】]*】"), "").trim()
        try {
            val sp = ctx.getSharedPreferences("settings", 0)
            // ── 原厂备份：只采集一次，永久存 /data/adb/xy_orig.prop（卸载 App 也不丢）──
            // 采集时 build.prop 文件优先：resetprop -n 只改内存属性区、不改文件，
            // 所以文件里永远是原厂值。此后再改机型都用这份，不会把伪装值备份进去。
            val backupFile = "/data/adb/xy_orig.prop"
            fun readBackupFile(): String = runCatching {
                val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "cat $backupFile 2>/dev/null"))
                val s = pr.inputStream.bufferedReader().readText()
                pr.waitFor()
                s
            }.getOrDefault("")
            fun validBackup(s: String): Boolean =
                s.lines().count { it.contains("=") && it.substringAfter("=").isNotBlank() } >= 3
            val fileBackup = readBackupFile()
            if (validBackup(fileBackup) && !sp.contains("orig_props")) {
                // 文件里有，SP 里没有（比如重装过 App）：直接把文件内容同步进 SP，不再重新采集
                sp.edit().putString("orig_props", fileBackup).apply()
            }
            if (!validBackup(fileBackup) && !sp.contains("orig_props")) {
                val ks = listOf(
                    "ro.product.model", "ro.product.brand", "ro.product.device",
                    "ro.product.manufacturer", "ro.product.name", "ro.build.fingerprint",
                    "ro.build.id", "ro.build.display.id", "ro.build.version.incremental",
                    "ro.build.version.security_patch", "ro.build.version.release",
                    "ro.product.board", "ro.soc.model", "ro.soc.manufacturer", "ro.hardware"
                )
                val dump = """
                    for k in ${ks.joinToString(" ")}; do
                      v=''
                      for f in /system/build.prop /system_ext/build.prop /product/build.prop /vendor/build.prop /odm/build.prop; do
                        [ -f "${'$'}f" ] || continue
                        x=${'$'}(grep -m1 "^${'$'}k=" "${'$'}f" 2>/dev/null | cut -d= -f2-)
                        [ -n "${'$'}x" ] && v="${'$'}x"
                      done
                      [ -z "${'$'}v" ] && v=${'$'}(getprop "${'$'}k")
                      printf '%s=%s\n' "${'$'}k" "${'$'}v"
                    done
                """.trimIndent()
                val pr0 = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", dump))
                val out = pr0.inputStream.bufferedReader().readText()
                pr0.waitFor()
                // 持久化一份到 /data/adb（600 权限），以后永远用这份
                runCatching {
                    val w = Runtime.getRuntime().exec(arrayOf(suBin(), "-c",
                        "printf '%s' " + shq(out) + " > $backupFile; chmod 600 $backupFile"))
                    w.waitFor()
                }
                sp.edit().putString("orig_props", out).apply()
                val mp = out.lines().filter { it.contains("=") }
                    .associate { it.substringBefore("=") to it.substringAfter("=") }
                sp.edit()
                    .putString("orig_model", mp["ro.product.model"] ?: "")
                    .putString("orig_brand", mp["ro.product.brand"] ?: "")
                    .putString("orig_fingerprint", mp["ro.build.fingerprint"] ?: "")
                    .apply()
                writeOpLog(ctx, "已备份原厂属性 → " + backupFile)
            }
            // 品牌优先取显示名里【】中的厂商（"【OPPO】Find X10 Pro Max" → OPPO），
            // 没有再退回型号首词（"Redmi K Pad 2" → Redmi）
            val brandTag = Regex("^【([^】]+)】").find(sel)?.groupValues?.getOrNull(1) ?: ""
            val brand = if (brandTag.isNotEmpty()) brandTag else m.substringBefore(" ")
            // 显示名 -> 真实型号（游戏按 ro.product.model 识别）
            val realModel = when (m) {
                // 已验证的真实型号
                "REDMI K Pad 2" -> "26048RP6AC"
                "Redmi K Pad 2" -> "26048RP6AC"
                "iQOO 15 Ultra" -> "V2546A"
                "OnePlus 15" -> "PLK110"
                "OnePlus Pad 2 2025" -> "OPD2508"
                "Find X9 Ultra" -> "PMA120"
                "X300 Ultra" -> "V2547DA"
                "vivo Pad 5 Pro" -> "PA2573"
                "Magic 8 Pro" -> "BKQ-AN90"
                "Pad 10" -> "HEY3-W10"
                "MatePad 11.5 S 2025" -> "SLG-W50"
                // 全局机型模拟包里的真实型号
                "Find X10 Pro Max" -> "PMX110"
                "Pad 5 Pro" -> "OPD2511"
                "Pad Mini" -> "OPD2515"
                "15 Ultra" -> "V2546A"
                "iQOO 16" -> "V2606A"
                "Pad Ultra" -> "iPA2691"
                "X500 Pro" -> "V2608A"
                "一加 16" -> "PYB110"
                "16" -> "PYB110"
                "平板 3 Pro" -> "OPD2513"
                "Mate 90 Pro Max" -> "CMM-AL10"
                "18 Pro Max" -> "M962FA"
                "K100 Pro Max" -> "M098FE"
                "电竞平板3 Pro" -> "NP05J"
                "Magic 9 Pro Max" -> "WKL-AN20"
                "Magic Pad 4" -> "MLA-W09"
                "Redmi K Pad" -> "25079RPDCC"
                "Xiaomi Pad 8 Pro" -> "25091RP04C"
                "Xiaomi 15 Ultra" -> "25010PN30C"
                "Xiaomi 15 Pro" -> "25010PN30G"
                "Xiaomi 15" -> "25010PN30G"
                "Redmi K80 Pro" -> "24117RK2CC"
                "Redmi K80" -> "24122RK2CC"
                "Redmi K70 Pro" -> "23117RK66C"
                "Xiaomi 14 Ultra" -> "24030PN60C"
                else -> m
            }
            // ── 属性计算：brand 用厂商官方写法、manufacturer 填真厂商 ──
            // 只处理信息属性；ro.hardware 这类硬件属性一律不碰（之前就是改了它卡开机）
            val brandNorm = when (brand.lowercase()) {
                "oppo" -> "OPPO"
                "vivo" -> "vivo"
                "iqoo" -> "iQOO"
                "一加", "oneplus" -> "OnePlus"
                "华为", "huawei" -> "HUAWEI"
                "小米", "xiaomi" -> "Xiaomi"
                "红米", "redmi" -> "REDMI"
                "红魔", "nubia" -> "nubia"
                "荣耀", "honor" -> "HONOR"
                "真我", "realme" -> "realme"
                "三星", "samsung" -> "samsung"
                else -> brand
            }
            // 注意：key 必须和上面 brandNorm 的输出完全一致（之前用中文 key，永远匹配不上）
            val (spoofBrand, spoofMfr) = when (brandNorm) {
                "REDMI" -> "REDMI" to "Xiaomi"
                "Xiaomi" -> "Xiaomi" to "Xiaomi"
                "HUAWEI" -> "HUAWEI" to "HUAWEI"
                "OPPO" -> "OPPO" to "OPPO"
                "vivo" -> "vivo" to "vivo"
                "iQOO" -> "iQOO" to "vivo"
                "realme" -> "realme" to "realme"
                "OnePlus" -> "OnePlus" to "OnePlus"
                "nubia" -> "REDMAGIC" to "nubia"
                "HONOR" -> "HONOR" to "HONOR"
                "samsung" -> "samsung" to "samsung"
                "ASUS" -> "ASUS" to "ASUS"
                else -> brandNorm to brandNorm
            }
            // ── service.d 脚本：不进模块列表，开机后（late_start service）才执行 ──
            // 只写 5 条信息属性（3 条机型 + 2 条 SoC）。
            // 严禁写 ro.hardware / ro.board.platform / ro.product.board / ro.serialno：
            // 那些是 HAL 与密钥链依赖的硬件属性，在开机早期改会直接卡开机（已踩过坑）。
            val scriptPath = "/data/adb/service.d/xy_model.sh"
            val spoofSoc = socFor(realModel)
            val script = "#!/system/bin/sh\n" +
                    "# 机型模拟：KernelSU 在 late_start service 阶段执行，只改信息属性\n" +
                    "K=/data/adb/ksud\n" +
                    "[ -x \"\$K\" ] || K=/data/adb/ksu/bin/ksud\n" +
                    "\"\$K\" resetprop -n ro.product.brand " + shq(spoofBrand) + "\n" +
                    "\"\$K\" resetprop -n ro.product.manufacturer " + shq(spoofMfr) + "\n" +
                    "\"\$K\" resetprop -n ro.product.model " + shq(realModel) + "\n" +
                    (spoofSoc?.let {
                        "\"\$K\" resetprop -n ro.soc.model " + shq(it.first) + "\n" +
                                "\"\$K\" resetprop -n ro.soc.manufacturer " + shq(it.second) + "\n"
                    } ?: "")
            // 脚本整体 base64 写入，避免值里的空格/引号在 shell 里被拆坏
            val b64 = android.util.Base64.encodeToString(
                script.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
            val cmd = "mkdir -p /data/adb/service.d; " +
                    "printf '%s' '" + b64 + "' | base64 -d > " + scriptPath + "; " +
                    "chmod 755 " + scriptPath + "; " +
                    // 清掉旧实现留下的文件（post-fs-data.d 版本会改 ro.hardware，必须删）
                    "rm -f /data/adb/post-fs-data.d/xy_spoof.sh /data/adb/service.d/xy_spoof.sh; " +
                    "rm -rf /data/adb/modules/xy_spoof; " +
                    // 立即生效：跑同一份脚本（只动这 5 条信息属性）
                    "sh " + scriptPath + "; " +
                    "true"
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
            pr.waitFor()
            writeOpLog(ctx, "改机型 → " + m + " | model=" + realModel)
            android.widget.Toast.makeText(ctx, "已设置机型: " + m + "\n重启后生效", android.widget.Toast.LENGTH_LONG).show()
        } catch (t: Throwable) {
            android.widget.Toast.makeText(ctx, "失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

// 安装 OhMyKeymint（内置 zip → ksud install，模块列表不显示）

internal fun repoOpenPicker(ctx: android.content.Context) {
    val arr = try {
        org.json.JSONArray(ctx.assets.open("repo.json").bufferedReader().readText())
    } catch (t: Throwable) { org.json.JSONArray() }
    val names = ArrayList<String>()
    val repos = ArrayList<String>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        names.add(o.optString("name") + "  ·  " + o.optString("desc"))
        repos.add(o.optString("repo"))
    }
    repoRepos = repos
    uiPickerTitle = "模块仓库"
    uiPickerIcons = null
    uiPicker = names
    uiPickerAction = null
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
        conn.connectTimeout = 15000
        conn.readTimeout = 20000
        val code = conn.responseCode
        if (code != 200) {
            val body = runCatching { conn.errorStream?.bufferedReader()?.readText()?.take(120) }.getOrNull() ?: ""
            return RepoInfo(false, "", "", "", "HTTP " + code + (if (body.isNotBlank()) "（" + body + "）" else ""))
        }
        val o = org.json.JSONObject(conn.inputStream.bufferedReader().readText())
        val tag = o.optString("tag_name", "")
        val assets = o.optJSONArray("assets") ?: return RepoInfo(false, tag, "", "", "release " + tag + " 没有 assets")
        var zipBest = ""; var zipZygisk = ""; var apkBest = ""
        var urlBest = ""; var urlZygisk = ""; var urlApk = ""
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            val n = a.optString("name", "")
            val u = a.optString("browser_download_url", "")
            if (n.endsWith(".zip", true)) {
                if (n.contains("zygisk", true)) {
                    if (zipZygisk.isEmpty()) { zipZygisk = n; urlZygisk = u }
                } else if (zipBest.isEmpty()) { zipBest = n; urlBest = u }
            } else if (n.endsWith(".apk", true)) {
                if (apkBest.isEmpty()) { apkBest = n; urlApk = u }
            }
        }
        when {
            zipZygisk.isNotEmpty() -> RepoInfo(true, tag, urlZygisk, zipZygisk, "")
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

internal fun repoDownload(url: String, dest: java.io.File, onProgress: (Long, Long) -> Unit): RepoDl {
    var conn: java.net.HttpURLConnection? = null
    return try {
        conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        conn.setRequestProperty("User-Agent", "xy-manager")
        conn.connectTimeout = 15000
        conn.readTimeout = 60000
        val code = conn.responseCode
        if (code !in 200..299) return RepoDl(false, 0, "HTTP " + code)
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
                    if (now - last > 200L) { last = now; onProgress(done, total) }
                }
                onProgress(done, total)
            }
        }
        val len = dest.length()
        if (len <= 1024) RepoDl(false, len, "文件只有 " + len + " 字节，不是有效 zip")
        else RepoDl(true, len, "")
    } catch (t: Throwable) {
        RepoDl(false, 0, "下载异常: " + (t.message ?: t.javaClass.simpleName))
    } finally {
        runCatching { conn?.disconnect() }
    }
}

// 模块仓库：安装 apk（Xposed 模块走这里，pm install）
internal fun repoInstallApk(ctx: android.content.Context, apk: java.io.File, onLine: (String) -> Unit): Boolean {
    return try {
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "pm install -r " + shq(apk.absolutePath) + " 2>&1"))
        val out = pr.inputStream.bufferedReader().readText()
        pr.waitFor()
        out.lines().filter { it.isNotBlank() }.forEach { onLine(it) }
        out.contains("Success", true)
    } catch (t: Throwable) {
        onLine("[FAIL] apk 安装异常: " + (t.message ?: t.javaClass.simpleName))
        false
    }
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

// 模块仓库：安装 zip（libksud.so 优先，装完验证），回调每行输出
internal fun repoInstallZip(ctx: android.content.Context, zip: java.io.File, onLine: (String) -> Unit): Boolean {
    return try {
        val libKsud = ctx.applicationInfo.nativeLibraryDir + "/libksud.so"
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
        out.lines().filter { it.isNotBlank() }.forEach { onLine(it) }
        if (code != 0) onLine("[FAIL] 命令退出码 " + code)
        out.contains("[OK]")
    } catch (t: Throwable) {
        onLine("[FAIL] 安装异常: " + (t.message ?: t.javaClass.simpleName))
        false
    }
}

internal fun dfOpenPicker(ctx: android.content.Context, pkg: String, label: String, onLog: (String) -> Unit) {
    val arr = try {
        org.json.JSONArray(ctx.assets.open("df_models.json").bufferedReader().readText())
    } catch (t: Throwable) { org.json.JSONArray() }
    val names = ArrayList<String>()
    val objs = ArrayList<org.json.JSONObject>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        names.add(o.optString("name", o.optString("id")))
        objs.add(o)
    }
    val prevTitle = uiPickerTitle
    val prevList = uiPicker
    val prevIcons = uiPickerIcons
    val prevAction = uiPickerAction
    dfPickPkg = pkg
    dfPickLabel = label
    uiPickerTitle = "改机型 · " + label
    uiPickerIcons = null
    uiPicker = names
    uiPickerAction = { sel ->
        val idx = names.indexOf(sel)
        if (idx >= 0) {
            val o = objs[idx]
            uiPicker = null
            uiPickerIcons = null
            Thread { dfApplyModel(ctx, pkg, label, o, onLog) }.start()
        }
    }
}

internal fun restoreDeviceModel(ctx: android.content.Context) {
    try {
        val sp = ctx.getSharedPreferences("settings", 0)
        val om = sp.getString("orig_model", "") ?: ""
        val ob = sp.getString("orig_brand", "") ?: ""
        // 备份来源：优先 /data/adb/xy_orig.prop（重装 App 也不丢），其次 SP。
        // 这份备份只会在第一次改机型时采集，之后永远复用，不会混入伪装值。
        val backupFile = "/data/adb/xy_orig.prop"
        val fileBackup = runCatching {
            val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", "cat $backupFile 2>/dev/null"))
            val s = pr.inputStream.bufferedReader().readText()
            pr.waitFor()
            s
        }.getOrDefault("")
        val spBackup = sp.getString("orig_props", "") ?: ""
        val all = if (fileBackup.lines().count { it.contains("=") && it.substringAfter("=").isNotBlank() } >= 3)
            fileBackup else spBackup
        val pairs = all.lines().filter { it.contains("=") && it.substringAfter("=").isNotBlank() }
        val restoreCmd = if (pairs.isNotEmpty()) {
            pairs.joinToString("; ") {
                val k = it.substringBefore("=")
                val v = it.substringAfter("=")
                // ro.* 是只读属性，必须 -n 直写属性区，否则 property_service 会拒绝
                "resetprop -n " + k + " " + shq(v) + " 2>/dev/null"
            }
        } else {
            (if (om.isNotEmpty()) "resetprop -n ro.product.model " + shq(om) + "; " else "") +
                (if (ob.isNotEmpty()) "resetprop -n ro.product.brand " + shq(ob) + "; resetprop -n ro.product.manufacturer " + shq(ob) + "; " else "")
        }
        // 删模块 + 清掉旧版本遗留的持久脚本（老实现写在 post-fs-data.d，必须一起删）
        val cmd = "rm -rf /data/adb/modules/xy_spoof; " +
                "rm -f /data/adb/post-fs-data.d/xy_spoof.sh /data/adb/service.d/xy_spoof.sh /data/adb/service.d/xy_model.sh; " +
                restoreCmd + "; true"
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
        pr.waitFor()
        writeOpLog(ctx, "恢复机型 → " + om + " | " + ob)
        android.widget.Toast.makeText(ctx, "已移除机型伪装（重启后彻底还原）", android.widget.Toast.LENGTH_LONG).show()
    } catch (t: Throwable) {
        android.widget.Toast.makeText(ctx, "恢复失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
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
    uiPickerTitle = title
    uiPicker = emptyList()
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
                uiPicker = apps.map { it.label }
                uiPickerIcons = icons
                onLoaded(apps, icons)
            }
        } catch (t: Throwable) {
            runCatching {
                java.io.File(ctx.cacheDir, "xy_su_log.txt").appendText("ERR " + title + " " + t + "\n")
            }
        }
    }.start()
}


// 模块云更新（对齐 KSU 官方 checkUpdate）：
// GET module.prop 里的 updateJson → 解析 version/versionCode/zipUrl/changelog
// 只要远端 versionCode 更大且 zipUrl 非空，就认为有更新
internal suspend fun checkModuleUpdateOnce(m: ModItem): ModItem = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    if (m.updateJson.isBlank() || m.disabled) return@withContext m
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
    uiPickerTitle = "超级用户"
    uiPicker = emptyList()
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
                uiPicker = labels
                uiPickerIcons = icons
                uiPickerMarks = apps.filter { it.allowed }.associate { it.label to "已签名" }
                uiPickerAction = { sel ->
                    val app = apps.firstOrNull { it.label == sel }
                    // 和「提取」一样：弹应用菜单（提取/打开普通目录/打开根目录 + 签名）
                    suMenuHandler?.invoke(app?.pkg ?: "", sel, app?.allowed == true)
                }
            }
        } catch (t: Throwable) {
            runCatching { java.io.File(ctx.cacheDir, "xy_su_log.txt").appendText("ERR " + t + "\n") }
        }
    }.start()
}

internal fun gameCleanCache(ctx: android.content.Context, silent: Boolean = false) {
    // 立即打开抽屉（先空列表，加载完再填）；silent=true 时只装 action，不碰列表
    if (!silent) {
        uiPickerTitle = "选择要重置的应用"
        uiPicker = emptyList()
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
            if (!silent) {
                uiPicker = labels
                uiPickerIcons = icons
            }
        }
        uiPickerAction = { label ->
            performGameReset(ctx, label, apps)
        }

    } catch (t: Throwable) {
        android.widget.Toast.makeText(ctx, "失败: " + (t.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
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
internal fun performGameReset(ctx: android.content.Context, label: String, apps: List<SuApp>, sink: ((String) -> Unit)? = null) {
    try {
        val pkg = apps.firstOrNull { it.label == label }?.pkg
            ?: runCatching {
                val pm0 = ctx.packageManager
                pm0.getInstalledApplications(0)
                    .firstOrNull { it.loadLabel(pm0).toString() == label }?.packageName
            }.getOrNull() ?: label
        sink?.invoke("包名：" + pkg)
        val dirs = listOf(
            "/storage/emulated/0/Android/obb/" + pkg,
            "/storage/emulated/0/Android/data/" + pkg,
            "/data/user/0/" + pkg
        )
        val cmd = "for D in " + dirs.joinToString(" ") { "'" + it + "'" } + "; do " +
            "if [ -d \"\$D\" ]; then " +
            "for IT in \"\$D\"/* \"\$D\"/.[!.]*; do " +
            "[ -e \"\$IT\" ] || continue; " +
            "rm -rf \"\$IT\" 2>/dev/null; " +
            "if [ -e \"\$IT\" ]; then echo \"删除 \$IT .NO\"; else echo \"删除 \$IT .OK\"; fi; " +
            "done; " +
            "echo \"清空 \$D .OK\"; " +
            "else echo \"跳过 \$D（不存在）\"; fi; done; " +
            "for F in /data/local/tmp/ace_*.mark /data/local/tmp/*.ban /data/local/tmp/magisk* /data/local/tmp/ksud*; do " +
            "[ -e \"\$F\" ] || continue; " +
            "rm -f \"\$F\" 2>/dev/null; " +
            "if [ -e \"\$F\" ]; then echo \"删除 \$F .NO\"; else echo \"删除 \$F .OK\"; fi; " +
            "done; " +
            "for F in /data/local/tmp/tp* /data/local/tmp/*tencent* /data/local/tmp/*tmgp* /storage/emulated/0/Android/data/com.tencent.gcloud.ace; do " +
            "[ -e \"\$F\" ] || continue; " +
            "rm -rf \"\$F\" 2>/dev/null; " +
            "if [ -e \"\$F\" ]; then echo \"删除 \$F .NO\"; else echo \"删除 \$F .OK\"; fi; " +
            "done; " +
            "for F in /storage/emulated/0/Download/*; do " +
            "[ -e \"\$F\" ] || continue; " +
            "rm -rf \"\$F\" 2>/dev/null; " +
            "if [ -e \"\$F\" ]; then echo \"删除 \$F .NO\"; else echo \"删除 \$F .OK\"; fi; " +
            "done"
        val pr = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd))
        pr.inputStream.bufferedReader().forEachLine { sink?.invoke(it) }
        pr.waitFor()
        // Android ID：内置脚本直接改 settings_ssaid.xml（无模块，重启生效）
        val newId = buildString { repeat(16) { append("0123456789abcdef"[java.util.Random().nextInt(16)]) } }
        val sdir = java.io.File(ctx.filesDir, "idtools")
        sdir.mkdirs()
        try {
            for (nm in listOf("ssaid.sh", "files.sh", "values.sh")) {
                ctx.assets.open(nm).use { i -> java.io.File(sdir, nm).outputStream().use { o -> i.copyTo(o) } }
            }
        } catch (t: Throwable) { sink?.invoke("内置 ID 脚本解压 .NO") }
        val cmd2 = "DOPP_DIR=/data/local/tmp/xy_id; " +
            ". " + shq(sdir.absolutePath + "/values.sh") + "; " +
            ". " + shq(sdir.absolutePath + "/files.sh") + "; " +
            ". " + shq(sdir.absolutePath + "/ssaid.sh") + "; " +
            "dopp_ssaid_apply " + shq(pkg) + " " + newId + " 2>&1; " +
            "echo \"Android ID：" + newId + " .OK\""
        val pr2 = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", cmd2))
        pr2.inputStream.bufferedReader().forEachLine { sink?.invoke(it) }
        pr2.waitFor()
        sink?.invoke("Android ID：内置脚本（重启生效） .OK")
        // 广告 ID：删掉让 GMS 重新生成
        try {
            val adCmd = "settings delete secure advertising_id 2>/dev/null; " +
                "settings delete secure limit_ad_tracking 2>/dev/null; echo AD-ok"
            val pr3 = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", adCmd))
            val adOut = pr3.inputStream.bufferedReader().readText().trim()
            pr3.waitFor()
            sink?.invoke(if (adOut.contains("AD-ok")) "广告 ID 重置 .OK" else "广告 ID 重置 .NO")
        } catch (t: Throwable) { sink?.invoke("广告 ID 重置 .NO") }
        // 指纹：改成模拟器样式（北海 bh_clean 的做法）
        try {
            val fpCmd = "NEW_FP=\"google/sdk_gphone_x86/generic_x86:9/PSR1.180720.012/\$(date +%s):user/release-keys\"; " +
                "resetprop -f -n ro.build.fingerprint \"\$NEW_FP\" 2>/dev/null; " +
                "echo \"指纹：\$(getprop ro.build.fingerprint)\""
            val pr4 = Runtime.getRuntime().exec(arrayOf(suBin(), "-c", fpCmd))
            val fpOut = pr4.inputStream.bufferedReader().readText().trim()
            pr4.waitFor()
            sink?.invoke(if (fpOut.contains("sdk_gphone")) fpOut + " .OK" else "指纹替换 .NO")
        } catch (t: Throwable) { sink?.invoke("指纹替换 .NO") }
        sink?.invoke("清理完成 .OK")
    } catch (t: Throwable) {
        sink?.invoke("清理失败: " + (t.message ?: "") + " .NO")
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

// 加密压缩包：密码输入弹窗（iOS 重命名同款）
var pickCancelClosesDrawer by androidx.compose.runtime.mutableStateOf(false)
// 单按钮模式（如「提取完成」只有一个「好」）
var pickConfirmSingle by androidx.compose.runtime.mutableStateOf(false)
// 请求收起终端抽屉（走 ModalBottomSheet 下滑动画）
var termHideTick by androidx.compose.runtime.mutableIntStateOf(0)
// 单独触发灵动岛摇摆（不影响 expanded，用于全屏终端收起等场景）
var swayTick by androidx.compose.runtime.mutableIntStateOf(0)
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
object ZipView {
    const val SCHEME = "zipview://"
    var zipPath: String = ""                 // 真实 zip 路径
    var inner: String = ""                   // 内部路径，如 "" 或 "res/" 
    var entries: List<String> = emptyList()  // 全量条目名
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
var dfPickPkg by androidx.compose.runtime.mutableStateOf("")
var dfPickLabel by androidx.compose.runtime.mutableStateOf("")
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
data class UndoOp(val kind: String, val src: List<String>, val dst: List<String> = emptyList())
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

/** Runs a root command with a bounded wait so a hidden grant dialog cannot stall the UI. */
internal fun suNow(cmd: String, timeoutMs: Long = 20000L): String {
    return try {
        val pr = ProcessBuilder(suBin(), "--mount-master", "-c", cmd).redirectErrorStream(true).start()
        val done = java.util.concurrent.Executors.newSingleThreadExecutor().submit<Boolean> {
            pr.waitFor(); true
        }.get(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        val out = pr.inputStream.bufferedReader().readText()
        if (done) out else ""
    } catch (t: Throwable) {
        ""
    }
}

// ===== 性能模式脚本（v13，机型识别 + 按机型配置）=====
private val perfGameScript = listOf(
    "#!/system/bin/sh",
    "# ============================================================",
    "#  能量守恒",
    "#  步骤：1. 识别机型写小鱼儿密钥第6行  2. 适配机型先移除温控",
    "# ============================================================",
    "",
    "LOG=/storage/emulated/0/能量守恒日志.txt",
    "RULES_FILE=/data/adb/per_app_rules.txt",
    "",
    "# 规则文件不存在时自动写入（内嵌，方便打包进 APK）",
    "if [ ! -f \"\$RULES_FILE\" ]; then",
    "  cat > \"\$RULES_FILE\" <<'RULES_EOF'",
    "# ============================================================",
    "#  线程绑核规则",
    "#  格式：包名=核        或   包名{线程名}=核",
    "#  核：e-core / p-core / hp-core / p-core,hp-core",
    "#  # 开头为注释",
    "# ============================================================",
    "",
    "# ---------- 腾讯 ----------",
    "com.tencent.tmgp.sgame=hp-core",
    "com.tencent.tmgp.sgamece=hp-core",
    "com.tencent.tmgp.dfm=p-core,hp-core",
    "# 失控进化（Unity 引擎）：主线程 UnityMain、渲染 UnityGfxDeviceW",
    "com.tencent.rmcn=hp-core",
    "com.tencent.rmcn{UnityMain}=hp-core",
    "com.tencent.rmcn{UnityGfxDeviceW}=hp-core",
    "com.tencent.rmcn{IL2CPP Threadpo}=p-core",
    "com.tencent.rmcn{CodecLooper}=e-core",
    "com.tencent.rmcn{NDK MediaCodec_}=e-core",
    "com.tencent.rmcn{AssetGarbageCol}=e-core",
    "com.tencent.rmcn{Background Job.}=e-core",
    "com.tencent.tmgp.pubgmhd{RenderThread}=hp-core",
    "com.tencent.tmgp.pubgmhd=hp-core",
    "# PUBG Mobile 各服",
    "com.tencent.ig=hp-core",
    "com.pubg.imobile=hp-core",
    "com.pubg.krmobile=hp-core",
    "com.rekoo.pubgm=hp-core",
    "com.vng.pubgmobile=hp-core",
    "com.pubg.newstate=hp-core",
    "com.tencent.lolm=hp-core",
    "com.tencent.tmgp.cf=hp-core",
    "com.tencent.tmgp.cod=p-core,hp-core",
    "com.tencent.mf.uam=p-core,hp-core",
    "com.tencent.tmgp.nzfuture=p-core,hp-core",
    "",
    "# ---------- 米哈游 ----------",
    "com.miHoYo.Yuanshen=p-core,hp-core",
    "com.miHoYo.GenshinImpact=p-core,hp-core",
    "com.miHoYo.hkrpg=p-core,hp-core",
    "com.miHoYo.Nap=p-core,hp-core",
    "com.miHoYo.bh3=p-core,hp-core",
    "",
    "# ---------- 网易 ----------",
    "com.netease.yjwujian=p-core,hp-core",
    "com.netease.tieshu=p-core,hp-core",
    "com.netease.mrzh=hp-core",
    "com.netease.dwrg=hp-core",
    "com.netease.mc.mi=hp-core",
    "",
    "# ---------- 其他 ----------",
    "com.kurogame.mingchao=p-core,hp-core",
    "com.kurogame.haru=p-core,hp-core",
    "com.papegames.wutheringwaves=p-core,hp-core",
    "# 无畏契约（Valorant）",
    "com.tencent.tmgp.valorant=hp-core",
    "com.riotgames.valorant=hp-core",
    "com.riotgames.league.wildrift=hp-core",
    "com.supercell.brawlstars=hp-core",
    "com.supercell.clashofclans=e-core,p-core",
    "com.mojang.minecraftpe=hp-core",
    "com.pwrd.hotta=hp-core",
    "RULES_EOF",
    "  chmod 644 \"\$RULES_FILE\" 2>/dev/null",
    "fi",
    "MODEL=\$(getprop ro.product.model 2>/dev/null)",
    "SOC=\$(getprop ro.board.platform 2>/dev/null)",
    "",
    "# ---------- 1. 机型识别（不按具体型号硬编码）----------",
    "NAME=\"\${MODEL:-通用}\"",
    "",
    "KEY=/data/user/0/com.tencent.THY/files/小鱼儿密钥",
    "mkdir -p \"\$(dirname \"\$KEY\")\" 2>/dev/null",
    "if [ -f \"\$KEY\" ]; then",
    "  awk -v n=6 -v v=\"\$NAME\" '",
    "    NR==n { print v; done=1; next }",
    "    { print }",
    "    END { if (!done) for (i=NR+1; i<=n; i++) print (i==n ? v : \"\") }",
    "  ' \"\$KEY\" > \"\$KEY.tmp\" 2>/dev/null && mv -f \"\$KEY.tmp\" \"\$KEY\"",
    "else",
    "  printf '\\n\\n\\n\\n\\n%s\\n' \"\$NAME\" > \"\$KEY\" 2>/dev/null",
    "fi",
    "chmod 600 \"\$KEY\" 2>/dev/null",
    "",
    "echo \"机型: \$MODEL (\$SOC) -> \$NAME\"",
    "",
    "# ---------- 机型参数（CPU min 百分比 / 刷新率 / GPU 类型）----------",
    "CPU_MIN_PCT=30",
    "HZ_TARGET=0",
    "GPU_TYPE=\"auto\"",
    "# 参数全部走通用默认值（CPU 下限 30%，刷新率取面板最高，GPU 自动探测）",
    "# GPU 类型自动兜底",
    "if [ \"\$GPU_TYPE\" = \"auto\" ]; then",
    "  if ls /sys/class/devfreq/*mali* >/dev/null 2>&1; then GPU_TYPE=\"mali\"",
    "  elif [ -d /sys/class/kgsl/kgsl-3d0 ]; then GPU_TYPE=\"kgsl\"",
    "  elif [ -f /proc/gpufreqv2/fix_target_opp_index ] && ! grep -qi disabled /proc/gpufreqv2/fix_target_opp_index 2>/dev/null; then GPU_TYPE=\"mtk\"",
    "  elif [ -f /proc/gpufreq/gpufreq_opp_freq ]; then GPU_TYPE=\"mtk\"",
    "  fi",
    "fi",
    "echo \"参数: CPU下限=\${CPU_MIN_PCT}%  刷新率=\${HZ_TARGET}Hz  GPU=\${GPU_TYPE}\"",
    "echo \"\$(date '+%H:%M:%S') 启动 机型=\$NAME 内核=\$(uname -r) 目标刷新率=\$HZ_TARGET 当前=\$(settings get system peak_refresh_rate 2>/dev/null)\" >> \"\$LOG\"",
    "",

    "# ---------- 2. 冻结系统游戏助手/管家/云控 ----------",
    "# 单个包：禁用 + 强制停止 + 杀进程（冻结期间不允许它做任何事）",
    "freeze_one() {",
    "  _p=\"\$1\"",
    "  _base=\"\${_p%%:*}\"          # 去掉 :ui / :cache，得到基础包名",
    "  BK=/data/user/0/com.tencent.THY/files/fps_backup; mkdir -p \"\$BK\" 2>/dev/null; ",
    "  _apk=\$(pm path \"\$_base\" 2>/dev/null | head -1 | cut -d: -f2); ",
    "  [ -n \"\$_apk\" ] && cp -f \"\$_apk\" \"\$BK/\$_base.apk\" 2>/dev/null && echo \"  备份APK: \$_base\"; ",
    "  pm list packages -d 2>/dev/null | grep -q \"package:\$_base\$\" && echo \"\$_base\" >> \"\$BK/disabled.txt\"; ",
    "  # 1. 深度禁用：直接 pm hide（小米对 disable-user 有保护，hide 才有效）",
    "  pm hide --user 0 \"\$_base\" >/dev/null 2>&1 || pm hide \"\$_base\" >/dev/null 2>&1",
    "  # 同时补 disable-user（部分系统 hide 后仍可 disable）",
    "  pm disable-user --user 0 \"\$_base\" >/dev/null 2>&1",
    "  # 校验：还在列表里说明 hide 成功（hidden 的包不显示在 pm list packages）",
    "  _vis=\$(pm list packages \"\$_base\" 2>/dev/null | grep -c \"package:\$_base\$\")",
    "  [ \"\$_vis\" = \"0\" ] && echo \"  \$_base 已隐藏\" || echo \"  \$_base 隐藏失败\"",
    "  # 2. 强制停止",
    "  am force-stop \"\$_base\" >/dev/null 2>&1",
    "  # 3. 杀掉包下所有进程（含 :ui / :cache 子进程）",
    "  for _pid in \$(pidof \"\$_base\" 2>/dev/null) \\",
    "              \$(ps -A -o PID,ARGS 2>/dev/null | grep \"[c]\${_base}\" | awk '{print \$1}'); do",
    "    [ -n \"\$_pid\" ] && kill -9 \"\$_pid\" 2>/dev/null",
    "  done",
    "  # 4. 清后台任务栈",
    "  cmd activity stop-app \"\$_base\" >/dev/null 2>&1",
    "  echo \"\$_base\" >> /data/adb/nc_frozen 2>/dev/null",
    "  sync 2>/dev/null",
    "  echo \"  深度禁用: \$_p\"",
    "}",
    "",
    "freeze_pkgs() {",
    "  : > /data/adb/nc_frozen 2>/dev/null",
    "  BRAND=\$(getprop ro.product.brand 2>/dev/null)",
    "  MANU=\$(getprop ro.product.manufacturer 2>/dev/null)",
    "  echo \"品牌: \$BRAND / \$MANU\"",
    "",
    "  case \"\$BRAND\$MANU\" in",
    "    *OnePlus*|*oneplus*|*OPPO*|*oppo*|*realme*|*oplus*|*Oplus*)",
    "      # 绿厂：游戏助手 / 游戏空间 / 游戏中心",
    "      for p in com.oplus.games com.heytap.gamespace com.nearme.gamecenter; do",
    "        freeze_one \"\$p\"",
    "      done ;;",
    "    *Xiaomi*|*xiaomi*|*Redmi*|*redmi*|*POCO*|*poco*|*Xiaomi*)",
    "      # 小米：云控 joyose + 安全中心的 ui/cache 子进程",
    "      for p in com.xiaomi.joyose \\",
    "               com.miui.securitycenter:ui com.miui.securitycenter:cache; do",
    "        freeze_one \"\$p\"",
    "      done ;;",
    "    *)",
    "      echo \"  未识别的系统，跳过冻结\" ;;",
    "  esac",
    "}",
    "",
    "",
    "# 解冻：恢复记录里的包；已经被卸载的，用备份 APK 重装",
    "unfreeze_pkgs() {",
    "  BK=/data/user/0/com.tencent.THY/files/fps_backup",
    "  if [ -f /data/adb/nc_frozen ]; then",
    "    while read -r _p; do",
    "      [ -n \"\$_p\" ] || continue",
    "      pm enable --user 0 \"\$_p\" >/dev/null 2>&1",
    "      pm unhide --user 0 \"\$_p\" >/dev/null 2>&1 || pm unhide \"\$_p\" >/dev/null 2>&1",
    "      if ! pm list packages 2>/dev/null | grep -q \"package:\$_p\$\"; then",
    "        if [ -f \"\$BK/\$_p.apk\" ]; then",
    "          if pm install -r \"\$BK/\$_p.apk\" >/dev/null 2>&1; then echo \"  重装: \$_p .OK\"; else echo \"  重装: \$_p .NO\"; fi",
    "        else",
    "          echo \"  缺失: \$_p（无备份 APK） .NO\"",
    "        fi",
    "      else",
    "        echo \"  恢复: \$_p .OK\"",
    "      fi",
    "    done < /data/adb/nc_frozen",
    "    rm -f /data/adb/nc_frozen 2>/dev/null",
    "  fi",
    "}",
    "",
    "# ---------- 3. 移除温控 ----------",
    "remove_thermal() {",
    "  echo \"移除温控...\"",
    "  TB=/data/user/0/com.tencent.THY/files/fps_backup/thermal; mkdir -p \"\$TB\"; ",
    "  getprop 2>/dev/null | sed -n 's/^\\[init\\.svc\\.\\([^]]*\\)\\]: \\[running\\]/\\1/p' | grep -Ei 'therm' > \"\$TB/services.txt\"; ",
    "  : > \"\$TB/zones.txt\"; for _z in /sys/class/thermal/thermal_zone*/mode; do [ -f \"\$_z\" ] && echo \"\$_z:\$(cat \"\$_z\" 2>/dev/null)\" >> \"\$TB/zones.txt\"; done; ",
    "  echo \"  已备份温控状态\"",
    "",
    "  # 3.1 停 init 服务（停掉后不会被自动重启）",
    "  for s in \$(getprop 2>/dev/null | sed -n 's/^\\[init\\.svc\\.\\([^]]*\\)\\]: \\[running\\]/\\1/p' | grep -Ei 'therm'); do",
    "    stop \"\$s\" 2>/dev/null && echo \"  停止服务: \$s\"",
    "  done",
    "",
    "  # 3.2 杀残留进程",
    "  killall thermald mi_thermald thermal-engine thermal-engine-64 thermalserviced 2>/dev/null",
    "",
    "  # 3.3 关闭所有热区模式",
    "  for z in /sys/class/thermal/thermal_zone*/; do",
    "    [ -d \"\$z\" ] || continue",
    "    chmod 0666 \"\$z/mode\" 2>/dev/null",
    "    echo disabled > \"\$z/mode\" 2>/dev/null",
    "  done",
    "",
    "  # 3.4 关闭 cooling device",
    "  for cd in /sys/class/thermal/cooling_device*/cur_state; do",
    "    [ -f \"\$cd\" ] && { chmod 0666 \"\$cd\" 2>/dev/null; echo 0 > \"\$cd\" 2>/dev/null; }",
    "  done",
    "",
    "  # 3.5 覆盖漏网温控配置（bind 空文件）",
    "  : > " + xyFlagRoot + "/.nc_empty",
    "  for f in /vendor/etc/thermal/* /vendor/etc/*thermal* /system/etc/*thermal* /vendor/etc/.tp/*; do",
    "    [ -f \"\$f\" ] || continue",
    "    mount --bind " + xyFlagRoot + "/.nc_empty \"\$f\" 2>/dev/null",
    "  done",
    "",
    "  echo \"温控已移除\"",
    "}",
    "",
    "# restore 模式跳过拉满（避免先开再关）",
    "case \"\$1\" in",
    "  restore|--restore) ;;",
    "  *) remove_thermal ;;",
    "esac",
    "",
    "# ---------- 4. 性能拉满（文档方法，不含温控）----------",
    "push_perf() {",
    "  echo \"应用性能参数...\"",
    "",
    "  # 4.1 perfmgr：1 = 应用启动瞬间给 boost（骁龙专属）",
    "  if [ -f /sys/module/perfmgr/parameters/perfmgr_enable ]; then",
    "    chmod 0666 /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null",
    "    echo 1 > /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null && echo \"  perfmgr_enable=1\"",
    "  fi",
    "",
    "  # 4.2 load_scaling_y 修正为 1（会异常变成 -1）",
    "  if [ -f /sys/module/perfmgr/parameters/load_scaling_y ]; then",
    "    chmod 0666 /sys/module/perfmgr/parameters/load_scaling_y 2>/dev/null",
    "    echo 1 > /sys/module/perfmgr/parameters/load_scaling_y 2>/dev/null && echo \"  load_scaling_y=1\"",
    "  fi",
    "",
    "  # 4.3 GPU：按机型类型处理",
    "  case \"\$GPU_TYPE\" in",
    "    kgsl)",
    "      K=/sys/class/kgsl/kgsl-3d0",
    "      _mx=\$(cat \"\$K/devfreq/max_freq\" 2>/dev/null)",
    "      if [ -n \"\$_mx\" ]; then",
    "        chmod 0666 \"\$K/devfreq/min_freq\" \"\$K/devfreq/max_freq\" 2>/dev/null",
    "        echo \"\$_mx\" > \"\$K/devfreq/min_freq\" 2>/dev/null",
    "        echo \"\$_mx\" > \"\$K/devfreq/max_freq\" 2>/dev/null",
    "        echo \"  GPU(kgsl) 锁定 \$_mx\"",
    "      fi ;;",
    "    mtk)",
    "      if [ -f /proc/gpufreqv2/fix_target_opp_index ]; then",
    "        chmod 0666 /proc/gpufreqv2/fix_target_opp_index 2>/dev/null",
    "        echo 0 > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null",
    "        echo \"  GPU(MTK) 目标 OPP 0\"",
    "      fi ;;",
    "    mali)",
    "      [ -f /proc/mali/dvfs_governor ] && echo performance > /proc/mali/dvfs_governor 2>/dev/null",
    "      for _g in /sys/class/devfreq/*mali*; do",
    "        [ -d \"\$_g\" ] || continue",
    "        _mx=\$(cat \"\$_g/max_freq\" 2>/dev/null)",
    "        [ -n \"\$_mx\" ] && { echo \"\$_mx\" > \"\$_g/min_freq\" 2>/dev/null; echo \"  GPU(mali) 锁定 \$_mx\"; }",
    "      done ;;",
    "  esac",
    "",
    "  # 4.4 CPU：max = 硬件最高，min 抬高到 35%（减少爬坡）",
    "  for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do",
    "    [ -d \"\$p\" ] || continue",
    "    hw=\$(cat \"\$p/cpuinfo_max_freq\" 2>/dev/null)",
    "    [ -n \"\$hw\" ] || continue",
    "    mn=\$((hw * CPU_MIN_PCT / 100))",
    "    chmod 0666 \"\$p/scaling_max_freq\" \"\$p/scaling_min_freq\" 2>/dev/null",
    "    echo \"\$hw\" > \"\$p/scaling_max_freq\" 2>/dev/null",
    "    echo \"\$mn\" > \"\$p/scaling_min_freq\" 2>/dev/null",
    "    echo \"  \$(basename \"\$p\"): max=\$hw min=\$mn\"",
    "  done",
    "",
    "  # 4.5 刷新率：优先机型目标值，没有则取面板最高",
    "  F=\"\$HZ_TARGET\"",
    "  case \"\$F\" in ''|0|*[!0-9]*) F=\$(dumpsys display 2>/dev/null | grep -oE 'fps=[0-9.]+' | grep -oE '[0-9]+' | sort -n | tail -1) ;; esac",
    "  case \"\$F\" in ''|null|*[!0-9]*) F=120 ;; esac",
    "  [ \"\$F\" -gt 0 ] 2>/dev/null || F=120",
    "  settings put system peak_refresh_rate \"\$F\" 2>/dev/null",
    "  settings put system min_refresh_rate \"\$F\" 2>/dev/null",
    "  [ \"\$(settings get system peak_refresh_rate 2>/dev/null | cut -d. -f1)\" = \"\$F\" ] || echo \"\$(date '+%H:%M:%S') 刷新率写入未生效(HyperOS限制)\" >> \"\$LOG\"",
    "  echo \"  刷新率 \$F\"",
    "",
    "  echo \"性能参数已应用\"",
    "}",
    "",
    "case \"\$1\" in",
    "  restore|--restore) ;;",
    "  *) push_perf ;;",
    "esac",
    "",
    "# ---------- 6. 前台轮询：游戏=高性能 / 非游戏=降温省电 ----------",
    "# ---------- 消除周期性卡顿：禁用 CPU 深睡 ----------",
    "idle_deep_off() {",
    "  for c in /sys/devices/system/cpu/cpu[0-9]*; do",
    "    for s in \"\$c\"/cpuidle/state*; do",
    "      [ -f \"\$s/latency\" ] || continue",
    "      _lat=\$(cat \"\$s/latency\" 2>/dev/null)",
    "      case \"\$_lat\" in ''|*[!0-9]*) continue ;; esac",
    "      # 延迟 > 400us 的深度状态禁掉（浅睡 WFI 保留）",
    "      if [ \"\$_lat\" -gt 400 ]; then",
    "        chmod 0666 \"\$s/disable\" 2>/dev/null",
    "        echo 1 > \"\$s/disable\" 2>/dev/null",
    "      fi",
    "    done",
    "  done",
    "}",
    "",
    "idle_deep_on() {",
    "  for c in /sys/devices/system/cpu/cpu[0-9]*; do",
    "    for s in \"\$c\"/cpuidle/state*; do",
    "      [ -f \"\$s/disable\" ] || continue",
    "      chmod 0666 \"\$s/disable\" 2>/dev/null",
    "      echo 0 > \"\$s/disable\" 2>/dev/null",
    "    done",
    "  done",
    "}",
    "",
    "# ---------- 锁高内存带宽（DDR/L3/LLCC）----------",
    "ddr_lock_high() {",
    "  # MTK：devfreq 里的 dvfsrc",
    "  for d in /sys/class/devfreq/*/; do",
    "    _n=\$(basename \"\$d\")",
    "    case \"\$_n\" in",
    "      *ddr*|*DDR*|*dvfsrc*|*l3*|*llcc*|*bus*)",
    "        _mx=\$(cat \"\$d/max_freq\" 2>/dev/null)",
    "        [ -n \"\$_mx\" ] || continue",
    "        chmod 0666 \"\$d/max_freq\" \"\$d/min_freq\" \"\$d/governor\" 2>/dev/null",
    "        echo userspace > \"\$d/governor\" 2>/dev/null",
    "        echo \"\$_mx\" > \"\$d/min_freq\" 2>/dev/null",
    "        echo \"\$_mx\" > \"\$d/max_freq\" 2>/dev/null",
    "        echo \"  DDR 锁高(devfreq): \$_n -> \$_mx\" ;;",
    "    esac",
    "  done",
    "  # 高通：/sys/devices/system/cpu/bus_dcvs/ 下的 DDR 与 LLCC",
    "  for d in /sys/devices/system/cpu/bus_dcvs/DDR/*/ /sys/devices/system/cpu/bus_dcvs/LLCC/*/; do",
    "    [ -d \"\$d\" ] || continue",
    "    _mx=\$(cat \"\$d/max_freq\" 2>/dev/null)",
    "    [ -n \"\$_mx\" ] || continue",
    "    chmod 0666 \"\$d/max_freq\" \"\$d/min_freq\" 2>/dev/null",
    "    echo \"\$_mx\" > \"\$d/min_freq\" 2>/dev/null",
    "    echo \"  DDR/LLCC 锁高(bus_dcvs): \$(basename \"\$d\") -> \$_mx\"",
    "  done",
    "}",
    "",
    "ddr_release() {",
    "  for d in /sys/class/devfreq/*/; do",
    "    _n=\$(basename \"\$d\")",
    "    case \"\$_n\" in",
    "      *ddr*|*DDR*|*dvfsrc*|*l3*|*llcc*|*bus*)",
    "        _mn=\$(cat \"\$d/available_frequencies\" 2>/dev/null | tr ' ' '\\n' | sort -n | head -1)",
    "        chmod 0666 \"\$d/min_freq\" \"\$d/governor\" 2>/dev/null",
    "        [ -n \"\$_mn\" ] && echo \"\$_mn\" > \"\$d/min_freq\" 2>/dev/null",
    "        echo simple_ondemand > \"\$d/governor\" 2>/dev/null ;;",
    "    esac",
    "  done",
    "  # 高通 bus_dcvs 恢复：min_freq 放回最低",
    "  for d in /sys/devices/system/cpu/bus_dcvs/DDR/*/ /sys/devices/system/cpu/bus_dcvs/LLCC/*/; do",
    "    [ -d \"\$d\" ] || continue",
    "    _mn=\$(cat \"\$d/min_freq\" 2>/dev/null)",
    "    [ -n \"\$_mn\" ] || continue",
    "    chmod 0666 \"\$d/min_freq\" 2>/dev/null",
    "    # 用 freq_map 的最低档",
    "    _low=\$(cat \"\$d/freq_map\" 2>/dev/null | tr ' ' '\\n' | sort -n | head -1)",
    "    [ -n \"\$_low\" ] && echo \"\$_low\" > \"\$d/min_freq\" 2>/dev/null",
    "  done",
    "}",
    "",
    "apply_game_mode() {",
    "  # 冻结游戏助手/管家/云控",
    "  freeze_pkgs",
    "  # CPU 满频 + 下限抬高",
    "  for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do",
    "    [ -d \"\$p\" ] || continue",
    "    hw=\$(cat \"\$p/cpuinfo_max_freq\" 2>/dev/null); [ -n \"\$hw\" ] || continue",
    "    chmod 0666 \"\$p/scaling_max_freq\" \"\$p/scaling_min_freq\" 2>/dev/null",
    "    echo \"\$hw\" > \"\$p/scaling_max_freq\" 2>/dev/null",
    "    echo \$((hw * CPU_MIN_PCT / 100)) > \"\$p/scaling_min_freq\" 2>/dev/null",
    "  done",
    "  # GPU 锁满（min 和 max 都要写）",
    "  K=/sys/class/kgsl/kgsl-3d0",
    "  if [ -d \"\$K\" ]; then",
    "    _mx=\$(cat \"\$K/devfreq/max_freq\" 2>/dev/null)",
    "    if [ -n \"\$_mx\" ]; then",
    "      chmod 0666 \"\$K/devfreq/min_freq\" \"\$K/devfreq/max_freq\" 2>/dev/null",
    "      echo \"\$_mx\" > \"\$K/devfreq/min_freq\" 2>/dev/null",
    "      echo \"\$_mx\" > \"\$K/devfreq/max_freq\" 2>/dev/null",
    "      [ -f \"\$K/devfreq/mod_percent\" ] && { chmod 0666 \"\$K/devfreq/mod_percent\" 2>/dev/null; echo 110 > \"\$K/devfreq/mod_percent\" 2>/dev/null; }",
    "      # pwrlevel 才是 msm-adreno-tz 真正认的接口：min=max=0 锁最高档",
    "      [ -f \"\$K/min_pwrlevel\" ] && { chmod 0666 \"\$K/min_pwrlevel\" 2>/dev/null; echo 0 > \"\$K/min_pwrlevel\" 2>/dev/null; }",
    "      [ -f \"\$K/max_pwrlevel\" ] && { chmod 0666 \"\$K/max_pwrlevel\" 2>/dev/null; echo 0 > \"\$K/max_pwrlevel\" 2>/dev/null; }",
    "    fi",
    "  fi",
    "  # 禁用 CPU 深睡（消除周期性卡顿）",
    "  idle_deep_off",
    "  # 锁高内存带宽",
    "  ddr_lock_high",
    "  # core_ctl 锁核：min_cpus = max_cpus（防止系统关核）",
    "  for d in /sys/devices/system/cpu/cpu*/core_ctl; do",
    "    [ -d \"\$d\" ] || continue",
    "    _mx=\$(cat \"\$d/max_cpus\" 2>/dev/null)",
    "    if [ -n \"\$_mx\" ]; then",
    "      chmod 0666 \"\$d/min_cpus\" 2>/dev/null",
    "      echo \"\$_mx\" > \"\$d/min_cpus\" 2>/dev/null",
    "    fi",
    "  done",
    "  # 温控关闭",
    "  for z in /sys/class/thermal/thermal_zone*/mode; do",
    "    [ -f \"\$z\" ] && { chmod 0666 \"\$z\" 2>/dev/null; echo disabled > \"\$z\" 2>/dev/null; }",
    "  done",
    "  # 刷新率恢复机型目标（peak 和 min 都要检查，只比 peak 会漏掉 min=60 的情况）",
    "  if [ \"\$HZ_TARGET\" -gt 0 ] 2>/dev/null; then",
    "    _cur=\$(settings get system peak_refresh_rate 2>/dev/null | cut -d. -f1)",
    "    _curmin=\$(settings get system min_refresh_rate 2>/dev/null | cut -d. -f1)",
    "    # 切档时无条件写一次（system + user 0 双写，兼容 HyperOS）",
    "    settings put system peak_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    settings put system min_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    settings put system user_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    settings --user 0 put system peak_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    settings --user 0 put system min_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    settings --user 0 put system user_refresh_rate \"\$HZ_TARGET\" 2>/dev/null",
    "    # 读回验证",
    "    _after=\$(settings get system peak_refresh_rate 2>/dev/null)",
    "    echo \"\$(date '+%H:%M:%S') 刷新率 -> \$HZ_TARGET（写前 peak=\$_cur min=\$_curmin，写后 peak=\$_after）\" >> \"\$LOG\"",
    "  fi",
    "}",
    "",
    "apply_power_mode() {",
    "  # 恢复被冻结的包",
    "  unfreeze_pkgs",
    "  # CPU 上限 50%，下限放开",
    "  for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do",
    "    [ -d \"\$p\" ] || continue",
    "    hw=\$(cat \"\$p/cpuinfo_max_freq\" 2>/dev/null); [ -n \"\$hw\" ] || continue",
    "    mn=\$(cat \"\$p/cpuinfo_min_freq\" 2>/dev/null)",
    "    chmod 0666 \"\$p/scaling_max_freq\" \"\$p/scaling_min_freq\" 2>/dev/null",
    "    echo \$((hw * 50 / 100)) > \"\$p/scaling_max_freq\" 2>/dev/null",
    "    [ -n \"\$mn\" ] && echo \"\$mn\" > \"\$p/scaling_min_freq\" 2>/dev/null",
    "  done",
    "  # GPU 恢复动态：min_pwrlevel 放回最低档，允许降频",
    "  K=/sys/class/kgsl/kgsl-3d0",
    "  if [ -d \"\$K\" ]; then",
    "    _pn=\$(cat \"\$K/num_pwrlevels\" 2>/dev/null)",
    "    _mn=\$(cat \"\$K/devfreq/available_frequencies\" 2>/dev/null | tr ' ' '\\n' | sort -n | head -1)",
    "    chmod 0666 \"\$K/devfreq/min_freq\" 2>/dev/null",
    "    [ -n \"\$_mn\" ] && echo \"\$_mn\" > \"\$K/devfreq/min_freq\" 2>/dev/null",
    "    if [ -n \"\$_pn\" ]; then",
    "      chmod 0666 \"\$K/min_pwrlevel\" 2>/dev/null",
    "      echo \$((_pn - 1)) > \"\$K/min_pwrlevel\" 2>/dev/null",
    "    fi",
    "  fi",
    "  # 恢复 CPU 深睡",
    "  idle_deep_on",
    "  # 释放内存带宽",
    "  ddr_release",
    "  # core_ctl 恢复 min=0（允许省电关核）",
    "  for d in /sys/devices/system/cpu/cpu*/core_ctl; do",
    "    [ -d \"\$d\" ] || continue",
    "    chmod 0666 \"\$d/min_cpus\" 2>/dev/null",
    "    echo 0 > \"\$d/min_cpus\" 2>/dev/null",
    "  done",
    "  # 温控恢复启用（降温）",
    "  for z in /sys/class/thermal/thermal_zone*/mode; do",
    "    [ -f \"\$z\" ] && { chmod 0666 \"\$z\" 2>/dev/null; echo enabled > \"\$z\" 2>/dev/null; }",
    "  done",
    "  # 日常降刷新率到 60（省电）",
    "  _cur=\$(settings get system peak_refresh_rate 2>/dev/null | cut -d. -f1)",
    "  if [ \"\$_cur\" != \"60\" ]; then",
    "    settings put system peak_refresh_rate 60 2>/dev/null",
    "    settings put system min_refresh_rate 60 2>/dev/null",
    "    settings put system user_refresh_rate 60 2>/dev/null",
    "    echo \"\$(date '+%H:%M:%S') 刷新率 -> 60（原 \$_cur）\" >> \"\$LOG\"",
    "  fi",
    "}",
    "",
    "# ---------- 防覆盖：每轮校验并修正被改回的值 ----------",
    "verify_game() {",
    "  # CPU max + min",
    "  for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do",
    "    [ -d \"\$p\" ] || continue",
    "    hw=\$(cat \"\$p/cpuinfo_max_freq\" 2>/dev/null); [ -n \"\$hw\" ] || continue",
    "    want_min=\$((hw * CPU_MIN_PCT / 100))",
    "    cur_max=\$(cat \"\$p/scaling_max_freq\" 2>/dev/null)",
    "    cur_min=\$(cat \"\$p/scaling_min_freq\" 2>/dev/null)",
    "    [ \"\$cur_max\" = \"\$hw\" ] || { chmod 0666 \"\$p/scaling_max_freq\" 2>/dev/null; echo \"\$hw\" > \"\$p/scaling_max_freq\" 2>/dev/null; }",
    "    [ \"\$cur_min\" = \"\$want_min\" ] || { chmod 0666 \"\$p/scaling_min_freq\" 2>/dev/null; echo \"\$want_min\" > \"\$p/scaling_min_freq\" 2>/dev/null; }",
    "  done",
    "  # GPU min_freq（只校验 min，max 一般不会被压）",
    "  K=/sys/class/kgsl/kgsl-3d0",
    "  if [ -d \"\$K\" ]; then",
    "    mx=\$(cat \"\$K/devfreq/max_freq\" 2>/dev/null)",
    "    mn=\$(cat \"\$K/devfreq/min_freq\" 2>/dev/null)",
    "    if [ -n \"\$mx\" ] && [ \"\$mn\" != \"\$mx\" ]; then",
    "      chmod 0666 \"\$K/devfreq/min_freq\" 2>/dev/null",
    "      echo \"\$mx\" > \"\$K/devfreq/min_freq\" 2>/dev/null",
    "    fi",
    "  fi",
    "  # GPU pwrlevel（apply_game_mode 设的 min_pwrlevel=0，被改回就修）",
    "  if [ -d \"\$K\" ] && [ -f \"\$K/min_pwrlevel\" ]; then",
    "    _pv=\$(cat \"\$K/min_pwrlevel\" 2>/dev/null)",
    "    [ \"\$_pv\" = \"0\" ] || { chmod 0666 \"\$K/min_pwrlevel\" 2>/dev/null; echo 0 > \"\$K/min_pwrlevel\" 2>/dev/null; }",
    "  fi",
    "  # DDR/LLCC（高通 bus_dcvs）",
    "  for _d in /sys/devices/system/cpu/bus_dcvs/DDR/*/ /sys/devices/system/cpu/bus_dcvs/LLCC/*/; do",
    "    [ -d \"\$_d\" ] || continue",
    "    _m=\$(cat \"\$_d/max_freq\" 2>/dev/null)",
    "    _n=\$(cat \"\$_d/min_freq\" 2>/dev/null)",
    "    if [ -n \"\$_m\" ] && [ \"\$_n\" != \"\$_m\" ]; then",
    "      chmod 0666 \"\$_d/min_freq\" 2>/dev/null",
    "      echo \"\$_m\" > \"\$_d/min_freq\" 2>/dev/null",
    "    fi",
    "  done",
    "  # DDR（MTK dvfsrc）",
    "  if [ -d /sys/class/devfreq/mtk-dvfsrc-devfreq ]; then",
    "    _m=\$(cat /sys/class/devfreq/mtk-dvfsrc-devfreq/max_freq 2>/dev/null)",
    "    _n=\$(cat /sys/class/devfreq/mtk-dvfsrc-devfreq/min_freq 2>/dev/null)",
    "    if [ -n \"\$_m\" ] && [ \"\$_n\" != \"\$_m\" ]; then",
    "      chmod 0666 /sys/class/devfreq/mtk-dvfsrc-devfreq/min_freq 2>/dev/null",
    "      echo \"\$_m\" > /sys/class/devfreq/mtk-dvfsrc-devfreq/min_freq 2>/dev/null",
    "    fi",
    "  fi",
    "  # 刷新率不在这里校验（每轮写 settings 会让 SurfaceFlinger 重配 → 周期性卡顿），只在切档时设",
    "  # perfmgr",
    "  [ -f /sys/module/perfmgr/parameters/perfmgr_enable ] && {",
    "    v=\$(cat /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null)",
    "    [ \"\$v\" = \"1\" ] || { chmod 0666 /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null; echo 1 > /sys/module/perfmgr/parameters/perfmgr_enable 2>/dev/null; }",
    "  }",
    "}",
    "",
    "BIND_ON=1   # 默认开启线程级绑核；传 -n 关闭",
    "",
    "# ---------- 线程级绑核（仿鱼蛋二改版，纯 shell）----------",
    "# 主线程 → hp-core（超大核）",
    "# 渲染/图形 → 性能核（p+h）",
    "# 音频/网络 → e-core（小核，不抢渲染）",
    "# 进程级规则：包名=核（只用于主线程）",
    "rule_main() {",
    "  [ -f \"\$RULES_FILE\" ] || return 1",
    "  _r=\$(grep -m1 \"^\$1=\" \"\$RULES_FILE\" 2>/dev/null | cut -d= -f2)",
    "  [ -n \"\$_r\" ] && { echo \"\$_r\"; return 0; }",
    "  return 1",
    "}",
    "",
    "# 线程级规则：包名{线程名}=核",
    "rule_thread() {",
    "  [ -f \"\$RULES_FILE\" ] || return 1",
    "  _r=\$(grep -m1 \"^\$1{\$2}=\" \"\$RULES_FILE\" 2>/dev/null | cut -d= -f2)",
    "  [ -n \"\$_r\" ] && { echo \"\$_r\"; return 0; }",
    "  return 1",
    "}",
    "",
    "# 语义核 -> hex 掩码",
    "sem_to_mask() {",
    "  _sm=0",
    "  for _ss in \$(echo \"\$1\" | tr ',' ' '); do",
    "    case \"\$_ss\" in",
    "      e-core)  _sm=\$((_sm | E_MASK)) ;;",
    "      p-core)  _sm=\$((_sm | P_BIND_MASK)) ;;",
    "      hp-core) _sm=\$((_sm | H_MASK)) ;;",
    "    esac",
    "  done",
    "  [ \"\$_sm\" -gt 0 ] && printf '%x' \"\$_sm\"",
    "}",
    "",
    "bind_threads_detail() {",
    "  _pkg=\"\$1\"",
    "  _pids=\$(pidof \"\$_pkg\" 2>/dev/null)",
    "  [ -n \"\$_pids\" ] || return 0",
    "",
    "  for _pid in \$_pids; do",
    "    [ -d \"/proc/\$_pid/task\" ] || continue",
    "",
    "    # 主线程（优先进程级规则）",
    "    _mr=\$(rule_main \"\$_pkg\")",
    "    _mm=\$(sem_to_mask \"\${_mr:-hp-core}\")",
    "    [ -n \"\$_mm\" ] && taskset -p \"0x\$_mm\" \"\$_pid\" 2>/dev/null",
    "",
    "    # 逐个线程按名字绑",
    "    for _t in /proc/\$_pid/task/*; do",
    "      _tid=\${_t##*/}",
    "      _nm=\$(cat \"\$_t/comm\" 2>/dev/null)",
    "      [ -n \"\$_nm\" ] || continue",
    "      # 子线程只认线程级规则（进程级规则只管主线程，避免音频/网络被绑大核）",
    "      _r=\$(rule_thread \"\$_pkg\" \"\$_nm\")",
    "      if [ -n \"\$_r\" ]; then",
    "        _m=\$(sem_to_mask \"\$_r\")",
    "        [ -n \"\$_m\" ] && taskset -p \"0x\$_m\" \"\$_tid\" 2>/dev/null",
    "        continue",
    "      fi",
    "      case \"\$_nm\" in",
    "        # 渲染/图形/游戏主线程 → 超大核",
    "        RenderThread|RHIThread|GameThread|UnityMain|UnityGfxDeviceW|RHIThread|TaskGraphNP*)",
    "          taskset -p \"0x\$(printf '%x' \$H_MASK)\" \"\$_tid\" 2>/dev/null ;;",
    "        # 音频/解码/网络/IO/GC/后台 → 小核（不抢渲染）",
    "        *Audio*|*audio*|*Codec*|*codec*|*MediaCodec*|*Net*|*net*|*IoThread*|*io_thread*|*GarbageCol*|*Background*|*Job.*)",
    "          taskset -p \"0x\$(printf '%x' \$E_MASK)\" \"\$_tid\" 2>/dev/null ;;",
    "        # 其他线程 → 绑 P+H，避免被系统丢到小核拖慢",
    "        *)",
    "          taskset -p \"0x\$PERF_MASK\" \"\$_tid\" 2>/dev/null ;;",
    "      esac",
    "    done",
    "  done",
    "  # 自检：200ms 后回读主线程允许核，确认绑定没被系统改回",
    "  sleep 0.2",
    "  _chk=\$(awk '/Cpus_allowed_list/{print \$2}' /proc/\$(echo \$_pids | awk '{print \$1}')/status 2>/dev/null)",
    "  [ -n \"\$_chk\" ] && echo \"\$(date '+%H:%M:%S') [绑核自检] \$_pkg 允许核=\$_chk\" >> \"\$LOG\"",
    "}",
    "",
    "game_loop() {",
    "  # 拓扑分簇（一次）",
    "  _flist=\"\"",
    "  _cap_ok=0",
    "  for c in /sys/devices/system/cpu/cpu[0-9]*/cpu_capacity; do",
    "    [ -f \"\$c\" ] || continue",
    "    _n=\$(echo \"\$c\" | sed 's|.*/cpu\\([0-9]*\\)/.*|\\1|')",
    "    _f=\$(cat \"\$c\" 2>/dev/null)",
    "    case \"\$_f\" in ''|*[!0-9]*) continue ;; esac",
    "    [ \"\$_f\" -gt 0 ] || continue",
    "    _flist=\"\$_flist \$_f:\$_n\"",
    "    _cap_ok=1",
    "  done",
    "  if [ \"\$_cap_ok\" = \"0\" ] || [ -z \"\$_flist\" ]; then",
    "    for c in /sys/devices/system/cpu/cpu[0-9]*/cpufreq/cpuinfo_max_freq; do",
    "      [ -f \"\$c\" ] || continue",
    "      _n=\$(echo \"\$c\" | sed 's|.*/cpu\\([0-9]*\\)/.*|\\1|')",
    "      _f=\$(cat \"\$c\" 2>/dev/null)",
    "      case \"\$_f\" in ''|*[!0-9]*) continue ;; esac",
    "      [ \"\$_f\" -gt 0 ] || continue",
    "      _flist=\"\$_flist \$_f:\$_n\"",
    "    done",
    "  fi",
    "  _low=\$(echo \"\$_flist\" | tr ' ' '\\n' | sed '/^\$/d' | cut -d: -f1 | sort -n | head -1)",
    "  _high=\$(echo \"\$_flist\" | tr ' ' '\\n' | sed '/^\$/d' | cut -d: -f1 | sort -n | tail -1)",
    "  E_MASK=0; P_MASK=0; H_MASK=0; P_BIND_MASK=0",
    "  for pair in \$_flist; do",
    "    _f=\${pair%%:*}; _n=\${pair##*:}",
    "    _bit=\$(( 1 << _n ))",
    "    if [ \"\$_f\" = \"\$_low\" ]; then E_MASK=\$(( E_MASK | _bit ))",
    "    elif [ \"\$_f\" = \"\$_high\" ]; then H_MASK=\$(( H_MASK | _bit ))",
    "    else P_MASK=\$(( P_MASK | _bit )); fi",
    "  done",
    "  # 2 档架构没有独立中核，P_MASK=0 时“其他线程”回退到小核组",
    "  P_BIND_MASK=\$P_MASK",
    "  [ \"\$P_BIND_MASK\" = \"0\" ] && P_BIND_MASK=\$E_MASK",
    "  # 按频率档数决定绑核范围：",
    "  #   3 档以上 → 排除最小核簇（小核拖慢渲染）",
    "  #   2 档     → 绑全核（8 Elite 的\"小核组\"其实是 6 个性能核，排掉只剩 2 核）",
    "  _cnt=\$(echo \"\$_flist\" | tr ' ' '\\n' | sed '/^\$/d' | cut -d: -f1 | sort -u | wc -l)",
    "  if [ \"\$_cnt\" -ge 3 ]; then",
    "    PERF_MASK=\$(printf '%x' \$(( P_MASK | H_MASK )))",
    "    echo \"拓扑: e=0x\$(printf '%x' \$E_MASK) p=0x\$(printf '%x' \$P_MASK) h=0x\$(printf '%x' \$H_MASK) | \${_cnt}档 -> 绑 P+H（排除小核）\"",
    "  else",
    "    PERF_MASK=\$(printf '%x' \$(( E_MASK | P_MASK | H_MASK )))",
    "    echo \"拓扑: e=0x\$(printf '%x' \$E_MASK) p=0x\$(printf '%x' \$P_MASK) h=0x\$(printf '%x' \$H_MASK) | \${_cnt}档 -> 绑全核\"",
    "  fi",
    "",
    "  _last=\"\"",
    "  _same=0",
    "  _v=0",
    "  while true; do",
    "    _fg=\$(dumpsys activity activities 2>/dev/null | grep -m1 -E 'topResumedActivity|mResumedActivity' | sed -n 's/.*[[:space:]]\\([a-zA-Z][a-zA-Z0-9._]*\\)\\/[a-zA-Z0-9_.]*.*/\\1/p' | head -1)",
    "    # 防抖：空值跳过；前台连续 2 次（20 秒）相同才认，避免 dumpsys 抖动误切",
    "    [ -z \"\$_fg\" ] && { sleep 10; continue; }",
    "    if [ \"\$_fg\" != \"\$_last\" ]; then",
    "      _same=\$((_same + 1))",
    "      if [ \"\$_same\" -lt 2 ]; then sleep 10; continue; fi",
    "      _same=0",
    "    fi",
    "    if [ -n \"\$_fg\" ] && [ \"\$_fg\" != \"\$_last\" ]; then",
    "      case \"\$_fg\" in",
    "        # 先排除腾讯的社交/工具类（极道帝兵 com.tencent.THY 不排除，按游戏处理）",
    "        com.tencent.mm|com.tencent.mobileqq|com.tencent.tim|com.tencent.wework|com.tencent.qqmusic|com.tencent.qqlive|com.tencent.news|com.tencent.qqmail|com.tencent.weread)",
    "          if [ \"\$_mode\" != \"power\" ]; then",
    "            _mode=\"power\"",
    "            apply_power_mode",
    "          fi",
    "          echo \"\$(date '+%H:%M:%S') [日常] \$_fg（非游戏） 刷新率=60\" | tee -a \"\$LOG\" ;;",
    "        com.tencent.*|com.miHoYo.*|com.mihoyo.*|com.netease.*|com.mojang.*|com.kurogame.*|com.papegames.*|com.garena.*|com.supercell.*|com.riotgames.*|com.activision.*|com.ea.*|com.gameloft.*|com.pwrd.*|com.pubg.*|com.rekoo.*|com.vng.*|com.levelinfinite.*)",
    "          # 已经处于游戏模式时（游戏 A → 游戏 B），只重新绑核，不重做冻结/调频",
    "          if [ \"\$_mode\" != \"game\" ]; then",
    "            _mode=\"game\"",
    "            apply_game_mode",
    "            # 首次进游戏清一次后台（会卡约 1 秒，只在进游戏那一刻）",
    "            am kill-all >/dev/null 2>&1",
    "            echo \"\$(date '+%H:%M:%S') 已清后台\" >> \"\$LOG\"",
    "          fi",
    "          if [ \"\$BIND_ON\" = \"1\" ]; then",
    "            bind_threads_detail \"\$_fg\"",
    "          fi",
    "          echo \"\$(date '+%H:%M:%S') [游戏] \$_fg -> 满频+绑核 刷新率=\$HZ_TARGET\" | tee -a \"\$LOG\" ;;",
    "        *)",
    "          if [ \"\$_mode\" != \"power\" ]; then",
    "            _mode=\"power\"",
    "            apply_power_mode",
    "          fi",
    "          echo \"\$(date '+%H:%M:%S') [省电] \$_fg -> 50%频率+温控启用 刷新率=60\" | tee -a \"\$LOG\" ;;",
    "      esac",
    "      _last=\"\$_fg\"",
    "    fi",
    "    # 按模式校验，防止被系统改回（每 3 轮 = 30 秒一次，减少轮询开销）",
    "    _v=\$((_v + 1))",
    "    if [ \"\$_mode\" = \"game\" ] && [ -n \"\$_fg\" ]; then",
    "      [ \$((_v % 3)) -eq 0 ] && verify_game",
    "      # 游戏内监控：温度 / CPU 频率 / GPU 频率（每轮）",
    "      _t=0",
    "      for _z in /sys/class/thermal/thermal_zone*; do",
    "        case \"\$(cat \"\$_z/type\" 2>/dev/null)\" in",
    "          soc*|*cpu*|gpuss*) _t=\$(cat \"\$_z/temp\" 2>/dev/null); break ;;",
    "        esac",
    "      done",
    "      case \"\$_t\" in ''|*[!0-9]*) _t=0 ;; esac",
    "      _c=\$(cat /sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq 2>/dev/null)",
    "      _g=\$(cat /sys/class/devfreq/*mali*/cur_freq 2>/dev/null | head -1)",
    "      [ -z \"\$_g\" ] && _g=\$(cat /sys/class/kgsl/kgsl-3d0/devfreq/cur_freq 2>/dev/null)",
    "      _gb=0",
    "      echo \"\$(date '+%H:%M:%S') [监控] 温度=\$((_t/1000))℃ CPU=\$_c GPU=\$_g GPU负载=\${_gb:-0}%\" >> \"\$LOG\"",
    "    fi",
    "    # 桌面模式不做每轮校验（频繁写 settings 会导致 SurfaceFlinger 反复重配 → 卡死）",
    "    sleep 10",
    "  done",
    "}",
    "",
    "# 默认执行完自动进入守护（游戏/省电双档切换）",
    "#   -n --once    只执行一次，不驻留",
    "#   -B --nobind  驻留但不绑核",
    "# ---------- 完整恢复（APK 关闭时调用 restore）----------",
    "restore_all() {",
    "  echo \"开始恢复...\"",
    "  # 1. 解冻",
    "  unfreeze_pkgs",
    "  # 2. 温控恢复（优先按备份还原）",
    "  idle_deep_on",
    "  TB=/data/user/0/com.tencent.THY/files/fps_backup/thermal; ",
    "  if [ -f \"\$TB/zones.txt\" ]; then",
    "    while IFS=: read -r _z _v; do [ -f \"\$_z\" ] && { chmod 0666 \"\$_z\" 2>/dev/null; echo \"\$_v\" > \"\$_z\" 2>/dev/null; }; done < \"\$TB/zones.txt\"",
    "    echo \"  温控模式已按备份恢复\"",
    "  else",
    "    for z in /sys/class/thermal/thermal_zone*/mode; do",
    "      [ -f \"\$z\" ] && { chmod 0666 \"\$z\" 2>/dev/null; echo enabled > \"\$z\" 2>/dev/null; }",
    "    done",
    "  fi",
    "  for z in /sys/class/thermal/thermal_zone*/emul_temp; do",
    "    [ -f \"\$z\" ] && { chmod 0666 \"\$z\" 2>/dev/null; echo 0 > \"\$z\" 2>/dev/null; }",
    "  done",
    "  for f in /vendor/etc/thermal/* /vendor/etc/*thermal* /system/etc/*thermal* /vendor/etc/.tp/*; do",
    "    [ -f \"\$f\" ] || continue",
    "    while umount \"\$f\" 2>/dev/null; do :; done",
    "  done",
    "  if [ -f \"\$TB/services.txt\" ]; then",
    "    while read -r _sv; do [ -n \"\$_sv\" ] && start \"\$_sv\" 2>/dev/null && echo \"  恢复服务: \$_sv\"; done < \"\$TB/services.txt\"",
    "  fi",
    "  for sv in thermald mi_thermald thermal-engine thermalserviced; do",
    "    start \"\$sv\" 2>/dev/null",
    "  done",
    "  # 3. CPU 恢复默认",
    "  for p in /sys/devices/system/cpu/cpufreq/policy[0-9]*/; do",
    "    [ -d \"\$p\" ] || continue",
    "    hw=\$(cat \"\$p/cpuinfo_max_freq\" 2>/dev/null)",
    "    mn=\$(cat \"\$p/cpuinfo_min_freq\" 2>/dev/null)",
    "    chmod 0666 \"\$p/scaling_max_freq\" \"\$p/scaling_min_freq\" 2>/dev/null",
    "    [ -n \"\$hw\" ] && echo \"\$hw\" > \"\$p/scaling_max_freq\" 2>/dev/null",
    "    [ -n \"\$mn\" ] && echo \"\$mn\" > \"\$p/scaling_min_freq\" 2>/dev/null",
    "  done",
    "  # 4. GPU 恢复",
    "  K=/sys/class/kgsl/kgsl-3d0",
    "  if [ -d \"\$K\" ]; then",
    "    _pn=\$(cat \"\$K/num_pwrlevels\" 2>/dev/null)",
    "    [ -n \"\$_pn\" ] && { chmod 0666 \"\$K/min_pwrlevel\" 2>/dev/null; echo \$((_pn-1)) > \"\$K/min_pwrlevel\" 2>/dev/null; }",
    "    _mn=\$(cat \"\$K/devfreq/available_frequencies\" 2>/dev/null | tr ' ' '\\n' | sort -n | head -1)",
    "    [ -n \"\$_mn\" ] && { chmod 0666 \"\$K/devfreq/min_freq\" 2>/dev/null; echo \"\$_mn\" > \"\$K/devfreq/min_freq\" 2>/dev/null; }",
    "    [ -f \"\$K/devfreq/mod_percent\" ] && echo 100 > \"\$K/devfreq/mod_percent\" 2>/dev/null",
    "  fi",
    "  [ -f /proc/gpufreqv2/fix_target_opp_index ] && echo -1 > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null",
    "  # 5. DDR 释放",
    "  ddr_release",
    "  # 6. core_ctl 恢复",
    "  for d in /sys/devices/system/cpu/cpu*/core_ctl; do",
    "    [ -d \"\$d\" ] || continue",
    "    chmod 0666 \"\$d/min_cpus\" 2>/dev/null",
    "    echo 0 > \"\$d/min_cpus\" 2>/dev/null",
    "  done",
    "  # 7. 刷新率恢复为面板最高",
    "  _f=\$(dumpsys display 2>/dev/null | grep -oE 'fps=[0-9.]+' | grep -oE '[0-9]+' | sort -n | tail -1)",
    "  case \"\$_f\" in ''|*[!0-9]*) _f=120 ;; esac",
    "  settings put system peak_refresh_rate \"\$_f\" 2>/dev/null",
    "  settings put system min_refresh_rate \"\$_f\" 2>/dev/null",
    "  echo \"恢复完成（刷新率 \$_f）\"",
    "}",
    "",
    "case \"\$1\" in",
    "  restore|--restore)",
    "    restore_all",
    "    exit 0",
    "    ;;",
    "  -n|--once)",
    "    freeze_pkgs",
    "    ;;",
    "  -B|--nobind)",
    "    BIND_ON=0",
    "    echo \"线程优化: 已关闭\"",
    "    game_loop",
    "    ;;",
    "  *)",
    "    BIND_ON=1",
    "    echo \"线程优化: shell 线程级绑核（仿鱼蛋版）\"",
    "    game_loop",
    "    ;;",
    "esac"
)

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
                setTextColor(android.graphics.Color.parseColor("#9A7420"))  // 深金棕
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(26, 8, 26, 8)
                // 胶囊：深色底 + 细金边
                val bg = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                    intArrayOf(
                        android.graphics.Color.parseColor("#F8F4EA"),
                        android.graphics.Color.parseColor("#EDE2C8")
                    )
                )
                bg.shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                bg.cornerRadius = 999f
                bg.setStroke(1, android.graphics.Color.parseColor("#C9A227"))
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

    private fun readDaemonFps(): Double? {
        // 数据源优先级（按准度排）：
        //   ① SurfaceFlinger --latency：真实呈现帧，60/120 不会错
        //   ② MTK fpsgo：滑动平均，有滞后（兜底）
        //   ③ fpsbinder2 / dumpsys：全品牌兜底
        val sf = readSfLatencyFps()
        if (sf != null && sf > 0.5) return sf
        val go = readFpsgoFps()
        if (go != null && go > 0.5) return go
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
        return raw ?: go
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
        }
        // 任何前台 App 都采集（不再用游戏白名单限制，否则小厂游戏/模拟器一律不显示）
        if (activePkg.isEmpty()) {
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

    private fun tick() {
        try {
            applyFpsFreeze()
            if (layerName == null || System.currentTimeMillis() - lastLayerRefresh > 5000L) {
                lastLayerRefresh = System.currentTimeMillis()
                refreshLayer()
                val ln = layerName
                // 只在层名变化时启停 daemon；同名层重建后 --latency 仍按名字查得到
                // measured_fps 可用时不起 native daemon（省电），否则才回退 fpsbinder2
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
            refreshFpsgoFile() // root 拉一次 fpsgo 缓存（fpsbinder2 不稳定时兜底）
            // 四级降级：measured_fps → timestats → native daemon(fpsbinder2) → 无
            val mFps = readMeasuredFps()
            val tFps = if (mFps == null) readTimestatsFps() else null
            val dFps = if (mFps == null && tFps == null) readDaemonFps() else null
            val fpsRaw0 = mFps ?: tFps ?: dFps
            val srcNow = when {
                mFps != null -> "measured_fps"
                tFps != null -> "timestats"
                dFps != null -> "daemon"
                else -> "none"
            }
            if (srcNow != lastFpsSrc) {
                lastFpsSrc = srcNow
                logLine("fps 数据源 -> " + srcNow)
            }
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

    // ===== FPS+：独立于能量守恒，按实时帧率调节 =====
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
        // 三段式（快升慢降）：
        //   fps < 目标-8     → 拉满 100%（严重掉帧保底）
        //   目标-8 ≤ fps < 目标 → 每周期 +8%（往上拉，不打满）
        //   fps ≥ 目标        → 每周期 -2%（缓慢降，省电）
        val diff = fps - target
        if (diff < -8.0) {
            adaptIdx = 95
            if (now - lastAdaptLog >= 1500L) {
                lastAdaptLog = now
                logLine("严重掉帧拉满: fps=" + String.format("%.1f", fps) + " 目标=" + String.format("%.0f", target) +
                    " 差=" + String.format("%.1f", diff))
            }
        } else if (diff < -1.0) {
            // 容差 1 帧：119.1 也算 120 档，不拉；118.9 才算未达标
            adaptIdx = (adaptIdx + 8).coerceAtMost(95)
            if (now - lastAdaptLog >= 1500L) {
                lastAdaptLog = now
                logLine("未达标上拉: fps=" + String.format("%.1f", fps) + " 目标=" + String.format("%.0f", target) +
                    " 档位=" + adaptIdx + "%")
            }
        } else {
            // 降频更慢：每 2 个周期（2 秒）才降 1%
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
        val color = if (fpsPlusBoosted) 0xFFC0392B.toInt() else 0xFF9A7420.toInt()  // 深金棕 / 警示红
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

internal fun parseLatencyText(out: String): Double? {
        if (out.isBlank()) return null
        val lines = out.lines()
        if (lines.size < 3) return null
        val times = ArrayList<Long>(lines.size)
        for (k in 1 until lines.size) {
            val line = lines[k]
            if (line.isBlank()) continue
            val parts = line.split('\t')
            if (parts.size < 2) continue
            val v = parts[1].trim().toLongOrNull() ?: continue
            // 过滤空槽位（Long.MAX_VALUE）和未呈现的帧
            if (v <= 0L || v == Long.MAX_VALUE) continue
            times.add(v)
        }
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
        val winNs = minOf(400_000_000L, refreshNs * 120).coerceAtLeast(300_000_000L)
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
