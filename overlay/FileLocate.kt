package me.weishu.kernelsu.ui.screen

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.topjohnwu.superuser.Shell

/** Path requested by another app (view/send), consumed by the file manager. */
object FileLocate {
    var path by mutableStateOf<String?>(null)
    // 多产物定位：解压/多选操作后一起高亮
    var paths by mutableStateOf<List<String>>(emptyList())
    var tick by mutableStateOf(0)
    /** "L" 左区域 / "R" 右区域（定位到哪个 pane） */
    var side by mutableStateOf("L")
    /** 用户最近滑动/点击的活跃区域；外部应用打开时定位跟随它 */
    var activeSide by mutableStateOf("L")

    /** 读取当前活跃面板；优先用内存值，冷启动时读存档，保证定位分到正确的左右栏 */
    fun currentActiveSide(): String {
        val saved = runCatching {
            me.weishu.kernelsu.ksuApp.getSharedPreferences("yx_mode", 0)
                .getString("active_side", activeSide) ?: activeSide
        }.getOrDefault(activeSide)
        return if (saved == "R") "R" else "L"
    }

    fun request(target: String) {
        // 外部打开：定位到当前活跃的面板（用户刚滑过哪边就定位到哪边）
        side = currentActiveSide()
        path = target
        tick += 1
    }
}

/** 定位过程的详细日志，写 filesDir/定位日志.txt，方便排查哪一步失败 */
private fun locLog(context: Context, msg: String) {
    try {
        val f = java.io.File(context.filesDir, "定位日志.txt")
        if (f.length() > 256 * 1024) f.writeText("")
        val ts = java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
            .format(java.util.Date())
        f.appendText(ts + " " + msg + "\n")
    } catch (t: Throwable) {
    }
}

// ======================== URI → 真实路径 ========================

/**
 * documentId → 绝对路径。
 * primary:Download/x.zip → /storage/emulated/0/Download/x.zip
 * raw:/storage/...        → 原样
 * 1234ABCD:Download/x     → /storage/1234ABCD/Download/x（SD 卡卷）
 */
private fun documentIdToPath(docId: String): String? {
    val id = docId.trim()
    if (id.isEmpty()) return null
    if (id.startsWith("raw:")) {
        val p = id.removePrefix("raw:")
        return p.takeIf { it.startsWith("/") && java.io.File(it).exists() }
    }
    val idx = id.indexOf(':')
    if (idx <= 0) return null
    val vol = id.substring(0, idx)
    val rel = id.substring(idx + 1).trimStart('/')
    val root = when {
        vol.equals("primary", true) -> "/storage/emulated/0"
        vol.equals("home", true) -> "/storage/emulated/0"
        vol.equals("downloads", true) -> "/storage/emulated/0/Download"
        else -> "/storage/$vol"
    }
    val p = if (rel.isEmpty()) root else "$root/$rel"
    return p.takeIf { java.io.File(it).exists() }
}

/**
 * 尽最大努力把 content:// 还原成真实文件路径。
 * 顺序：_data 列 → fd 的真实路径 → DocumentsContract → URI 字符串里的绝对路径 → documentId 段。
 */
private fun pathFromProvider(context: Context, uri: Uri): String? {
    // 1) _data 列（老 provider 直接给路径）
    runCatching {
        context.contentResolver.query(uri, arrayOf("_data"), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val i = c.getColumnIndex("_data")
                if (i >= 0) {
                    val p = c.getString(i)
                    if (!p.isNullOrEmpty() && p.startsWith("/") && java.io.File(p).exists()) return p
                }
            }
        }
    }
    // 2) 打开 fd 看内核给的规范路径（最可靠，但只有 open 成功时才有）
    runCatching {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            val real = java.io.File("/proc/self/fd/" + pfd.fd).canonicalPath
            if (real.startsWith("/") && !real.startsWith("/proc/") && !real.startsWith("/dev/")) return real
        }
    }
    // 3) DocumentsContract 的 documentId
    runCatching {
        val id = android.provider.DocumentsContract.getDocumentId(uri)
        if (!id.isNullOrEmpty()) documentIdToPath(id)?.let { return it }
    }
    // 4) URI 字符串里直接写着绝对路径（QQ/迅雷的 external_files/... 就是这样）
    runCatching {
        val q = Uri.decode(uri.toString())
        for (marker in listOf("/storage/emulated/0/", "/storage/", "/data/media/0/")) {
            var from = 0
            while (true) {
                val at = q.indexOf(marker, from)
                if (at < 0) break
                val tail = q.substring(at).substringBefore('?')
                // Android/data、Android/obb、/data/* 这些 App 没权限 exists()，但 root 能读
                // 直接放行，让上层用 root 去验证/打开
                val rootOnly = tail.contains("/Android/data/") || tail.contains("/Android/obb/") ||
                    tail.startsWith("/data/")
                if (rootOnly || java.io.File(tail).exists()) return tail
                from = at + 1
            }
        }
    }
    // 5) path 段里带冒号的（document/primary%3ADownload%2Fx.zip）
    runCatching {
        for (seg in (uri.pathSegments ?: emptyList()).asReversed()) {
            val dec = Uri.decode(seg)
            if (dec.contains(':')) documentIdToPath(dec)?.let { return it }
        }
    }
    return null
}

// ======================== 文件名 ========================

internal fun contentName(context: Context, uri: Uri): String? {
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    val name = cursor.getString(index)
                    if (!name.isNullOrEmpty()) return Uri.decode(name)
                }
            }
        }
    } catch (t: Throwable) {
    }
    val seg = uri.lastPathSegment ?: return null
    return Uri.decode(seg).substringAfterLast('/').takeIf { it.isNotEmpty() }
}

// ======================== 来源应用的候选目录 ========================

/** Per-app candidate roots: private data dirs plus each app's public download folder. */
internal fun appRoots(pkg: String): List<String> {
    val roots = mutableListOf(
        "/storage/emulated/0/Android/data/$pkg",
        "/storage/emulated/0/Android/media/$pkg",
        "/storage/emulated/0/Android/obb/$pkg"
    )
    roots += when {
        pkg.contains("xunlei") || pkg.contains("thunder") -> listOf(
            "/storage/emulated/0/迅雷下载", "/storage/emulated/0/ThunderDownload",
            "/storage/emulated/0/Thunder", "/storage/emulated/0/Xunlei"
        )
        pkg.contains("baidu.netdisk") -> listOf(
            "/storage/emulated/0/BaiduNetdisk", "/storage/emulated/0/百度网盘"
        )
        pkg.contains("alicloud") || pkg.contains("alipan") -> listOf(
            "/storage/emulated/0/阿里云盘", "/storage/emulated/0/AliyunDrive"
        )
        pkg.contains("quark") -> listOf(
            "/storage/emulated/0/Quark", "/storage/emulated/0/夸克", "/storage/emulated/0/QuarkDownloads"
        )
        pkg.contains("ucmobile") -> listOf("/storage/emulated/0/UCDownloads", "/storage/emulated/0/UC Downloads")
        pkg.contains("tencent.mobileqq") -> listOf(
            "/storage/emulated/0/tencent/QQfile_recv", "/storage/emulated/0/QQfile_recv"
        )
        pkg.contains("tencent.mm") -> listOf(
            "/storage/emulated/0/tencent/MicroMsg/Download", "/storage/emulated/0/Download/WeiXin"
        )
        pkg.contains("telegram") -> listOf(
            "/storage/emulated/0/Telegram", "/storage/emulated/0/Android/data/$pkg/files"
        )
        pkg.contains("pikpak") -> listOf("/storage/emulated/0/PikPak")
        pkg.contains("115") -> listOf("/storage/emulated/0/115")
        pkg.contains("browser") || pkg.contains("chrome") || pkg.contains("firefox") ||
            pkg.contains("edge") || pkg.contains("microsoft.emmx") -> listOf(
            "/storage/emulated/0/Download", "/storage/emulated/0/Browser", "/storage/emulated/0/browser"
        )
        pkg.contains("dingtalk") -> listOf("/storage/emulated/0/DingTalk")
        pkg.contains("wework") || pkg.contains("wxwork") -> listOf("/storage/emulated/0/WeWork")
        else -> emptyList()
    }
    roots += listOf("/storage/emulated/0/Download", "/storage/emulated/0/Downloads")
    return roots
}

// ======================== 并行查找 ========================

/** 在所有存在的目录里并行 find，命中即返回（一次 su 进程） */
private fun parallelFind(roots: List<String>, name: String, depth: Int): String? {
    val existing = roots.filter { runCatching { java.io.File(it).isDirectory }.getOrDefault(false) }
    if (existing.isEmpty()) return null
    val safe = name.replace("'", "")
    val sb = StringBuilder()
    existing.forEach { r ->
        sb.append("find '").append(r).append("' -maxdepth ").append(depth)
            .append(" -iname '").append(safe).append("' -print -quit 2>/dev/null & ")
    }
    sb.append("wait")
    return runCatching {
        Shell.cmd(sb.toString()).exec().out
            .firstOrNull { it.isNotBlank() && it.trim().startsWith("/") }?.trim()
    }.getOrNull()
}

/**
 * 只在给定目录里并行 find（一次 su 进程）。每个 find 命中第一个就退出。
 */
private fun parallelFindIn(roots: List<String>, name: String, depth: Int): String? {
    val safe = name.replace("'", "")
    if (roots.isEmpty()) return null
    val sb = StringBuilder("{ ")
    roots.filter { runCatching { java.io.File(it).isDirectory }.getOrDefault(false) }.forEach { r ->
        sb.append("find '").append(r).append("' -maxdepth ").append(depth)
            .append(" -iname '").append(safe).append("' -print -quit 2>/dev/null & ")
    }
    sb.append("wait; }")
    return runCatching {
        Shell.cmd(sb.toString()).exec().out
            .firstOrNull { it.isNotBlank() && it.trim().startsWith("/") }?.trim()
    }.getOrNull()
}

/**
 * 所有候选目录 + 全盘同时扫（一次 su 进程）。
 * 每个 find 命中第一个就退出（-print -quit），全盘带 timeout 兜底。
 */
private fun parallelFindWithFullScan(roots: List<String>, name: String, depth: Int): String? {
    val safe = name.replace("'", "")
    val sb = StringBuilder("{ ")
    roots.filter { runCatching { java.io.File(it).isDirectory }.getOrDefault(false) }.forEach { r ->
        sb.append("find '").append(r).append("' -maxdepth ").append(depth)
            .append(" -iname '").append(safe).append("' -print -quit 2>/dev/null & ")
    }
    sb.append("timeout 12 find /storage/emulated/0 -maxdepth 8 -iname '").append(safe)
        .append("' -print -quit 2>/dev/null & ")
    sb.append("wait; }")
    return runCatching {
        Shell.cmd(sb.toString()).exec().out
            .firstOrNull { it.isNotBlank() && it.trim().startsWith("/") }?.trim()
    }.getOrNull()
}

// ======================== 主入口 ========================

/**
 * 把 content:// 还原成真实文件路径。
 * 只做「找到文件实际位置」，找不到就返回 null —— 不再复制到 cache 充数。
 */
internal fun resolveUri(context: Context, uri: Uri, referrerPackage: String? = null): String? {
    locLog(context, "=== 定位开始 uri=" + uri + " 来源=" + (referrerPackage ?: "未知"))

    // 1) URI 自带的信息里能不能直接推出真实路径
    val direct = pathFromProvider(context, uri)
    locLog(context, "1 直读路径=" + (direct ?: "无"))
    if (direct != null) return direct

    // 2) 文件名（后续所有扫描都靠它）
    val name = contentName(context, uri)
    locLog(context, "2 文件名=" + (name ?: "取不到"))
    if (name.isNullOrBlank()) {
        locLog(context, "失败：拿不到文件名")
        return null
    }

    // 3) 根目录同名文件
    val atRoot = java.io.File("/storage/emulated/0/" + name)
    if (atRoot.isFile) {
        locLog(context, "3 根目录命中=" + atRoot.absolutePath)
        return atRoot.absolutePath
    }

    // 4) 来源目录 + 私有目录 + 常用目录 + 全盘，一次 su 全部并行扫
    //    谁先命中就返回谁：总耗时是最慢的那个，不是所有步骤相加
    val fromApp = referrerPackage?.let { appRoots(it) } ?: emptyList()
    val priv = if (!referrerPackage.isNullOrBlank()) listOf(
        "/data/user/0/$referrerPackage",
        "/data/data/$referrerPackage",
        "/data/media/0/Android/data/$referrerPackage"
    ) else emptyList()
    val quick = listOf(
        "/storage/emulated/0/Download",
        "/storage/emulated/0/Downloads",
        "/storage/emulated/0/tencent",
        "/storage/emulated/0/Android/data/com.tencent.mobileqq",
        "/storage/emulated/0/Android/data/com.tencent.mm",
        "/storage/emulated/0/Android/media/com.tencent.mm",
        "/storage/emulated/0/Telegram",
        "/storage/emulated/0/UCDownloads",
        "/storage/emulated/0/迅雷下载",
        "/storage/emulated/0/ThunderDownload",
        "/storage/emulated/0/BaiduNetdisk",
        "/storage/emulated/0/Quark"
    )
    // 4) 第一优先：打开我们的那个应用自己的目录，全盘扫（root 权限，深度拉满）
    if (!referrerPackage.isNullOrBlank()) {
        val srcRoots = (fromApp + priv).distinct()
        locLog(context, "4 优先扫来源应用目录 " + srcRoots.size + " 个（包=" + referrerPackage + "）")
        val hitSrc = parallelFindIn(srcRoots, name, 20)
        locLog(context, "4 来源应用扫描 -> " + (hitSrc ?: "未命中"))
        if (hitSrc != null) return hitSrc
    }

    // 5) 第二优先：共用下载目录
    locLog(context, "5 扫共用目录 " + quick.size + " 个")
    val hitQuick = parallelFindIn(quick, name, 9)
    locLog(context, "5 共用目录扫描 -> " + (hitQuick ?: "未命中"))
    if (hitQuick != null) return hitQuick

    // 6) 最后：全盘（限时 12s）
    locLog(context, "6 全盘扫描（限时 12s）")
    val hit = parallelFindWithFullScan(emptyList(), name, 9)
    locLog(context, "6 全盘扫描 -> " + (hit ?: "未命中"))
    if (hit != null) return hit

    locLog(context, "定位失败：文件不在设备上（可能还在下载或已被移动/删除）")
    return null
}
