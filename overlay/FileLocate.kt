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
    var tick by mutableStateOf(0)
    /** "L" 左区域 / "R" 右区域（定位到哪个 pane） */
    var side by mutableStateOf("L")

    fun request(target: String) {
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
    } catch (t: Throwable) {}
}

/** Resolve a content:// uri back to a real file path (provider, fd, then document id). */
internal fun contentPath(context: Context, uri: Uri): String? {
    if (uri.scheme == "file") return uri.path
    try {
        context.contentResolver.query(uri, arrayOf("_data"), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex("_data")
                if (index >= 0) {
                    val path = cursor.getString(index)
                    if (!path.isNullOrEmpty()) return path
                }
            }
        }
    } catch (t: Throwable) {
    }
    try {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            val real = java.io.File("/proc/self/fd/" + pfd.fd).canonicalPath
            if (!real.isNullOrEmpty() && real.startsWith("/") && !real.startsWith("/proc/")) {
                return real
            }
        }
    } catch (t: Throwable) {
    }
    try {
        val docId = android.provider.DocumentsContract.getDocumentId(uri)
        if (!docId.isNullOrEmpty()) {
            val guess = if (docId.startsWith("raw:")) docId.removePrefix("raw:")
            else "/storage/emulated/0/" + docId.substringAfter(':', docId)
            return guess
        }
    } catch (t: Throwable) {
    }
    return null
}

internal fun contentName(context: Context, uri: Uri): String? {
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    val name = cursor.getString(index)
                    if (!name.isNullOrEmpty()) return name
                }
            }
        }
    } catch (t: Throwable) {
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}

/** Per-app candidate roots: private data dirs plus each app's public download folder. */
internal fun appRoots(pkg: String): List<String> {
    val base = mutableListOf(
        "/storage/emulated/0/Android/data/$pkg",
        "/storage/emulated/0/Android/media/$pkg"
    )
    val extra = when {
        pkg.contains("xunlei") -> listOf("/storage/emulated/0/迅雷下载", "/storage/emulated/0/ThunderDownload", "/storage/emulated/0/Thunder")
        pkg.contains("baidu.netdisk") -> listOf("/storage/emulated/0/BaiduNetdisk", "/storage/emulated/0/百度网盘")
        pkg.contains("alicloud") -> listOf("/storage/emulated/0/阿里云盘", "/storage/emulated/0/AliyunDrive")
        pkg.contains("quark") -> listOf("/storage/emulated/0/Quark", "/storage/emulated/0/夸克", "/storage/emulated/0/QuarkDownloads")
        pkg.contains("ucmobile") -> listOf("/storage/emulated/0/UCDownloads", "/storage/emulated/0/UC Downloads")
        pkg.contains("tencent.mobileqq") -> listOf("/storage/emulated/0/tencent/QQfile_recv")
        pkg.contains("tencent.mm") -> listOf("/storage/emulated/0/tencent/MicroMsg/Download")
        pkg.contains("telegram") -> listOf("/storage/emulated/0/Telegram")
        pkg.contains("pikpak") -> listOf("/storage/emulated/0/PikPak")
        pkg.contains("115") -> listOf("/storage/emulated/0/115")
        else -> emptyList()
    }
    base.addAll(extra)
    base.addAll(listOf("/storage/emulated/0/Download", "/storage/emulated/0/Downloads"))
    return base
}

/** Resolve with fallbacks: provider path, then a name search across storage. */
internal fun resolveUri(context: Context, uri: Uri, referrerPackage: String? = null): String? {
    locLog(context, "=== 定位开始 uri=" + uri + " 来源=" + (referrerPackage ?: "未知"))
    val direct = contentPath(context, uri)
    locLog(context, "1 直读路径=" + (direct ?: "无"))
    if (direct != null) return direct
    val name = contentName(context, uri)
    locLog(context, "2 文件名=" + (name ?: "取不到"))
    if (name == null) { locLog(context, "失败：拿不到文件名，无法继续"); return null }
    val atRoot = java.io.File("/storage/emulated/0/" + name)
    if (atRoot.isFile) { locLog(context, "3 根目录命中=" + atRoot.absolutePath); return atRoot.absolutePath }
    val safe = name.replace("'", "")
    // the app that handed us the file keeps it in its own folders
    val fromApp = referrerPackage?.let { appRoots(it) } ?: emptyList()
    locLog(context, "4 来源目录候选=" + fromApp.size + " 个：" + fromApp.joinToString(" | "))
    for (root in fromApp) {
        val hit = runCatching {
            Shell.cmd("find '$root' -maxdepth 7 -name '$safe' 2>/dev/null | head -n1")
                .exec().out.firstOrNull { it.isNotBlank() }?.trim()
        }.getOrNull()
        locLog(context, "  扫 " + root + " -> " + (hit?.ifEmpty { null } ?: "未命中"))
        if (!hit.isNullOrEmpty()) { locLog(context, "命中：" + hit); return hit }
    }
    // apps like QQ keep the shared file in their private cache (root can see it)
    referrerPackage?.let { pkg ->
        val hit = runCatching {
            Shell.cmd("find /data/data/$pkg -maxdepth 7 -name '$safe' 2>/dev/null | head -n1")
                .exec().out.firstOrNull { it.isNotBlank() }?.trim()
        }.getOrNull()
        locLog(context, "5 私有目录 /data/data/" + pkg + " -> " + (hit?.ifEmpty { null } ?: "未命中"))
        if (!hit.isNullOrEmpty()) { locLog(context, "命中：" + hit); return hit }
    }
    // shallow scan of the usual download spots first, then a bounded deep scan
    val quick = listOf(
        "/storage/emulated/0/Download",
        "/storage/emulated/0/tencent",
        "/storage/emulated/0/Android/data/com.tencent.mobileqq",
        "/storage/emulated/0/Android/data/com.tencent.mm",
        "/storage/emulated/0/Telegram",
        "/storage/emulated/0/Android/data/org.telegram.messenger",
        "/storage/emulated/0/Android/media/org.telegram.messenger",
        "/storage/emulated/0/UCDownloads",
        "/data/user/0/com.tencent.THY/files"
    )
    for (root in quick) {
        val hit = runCatching {
            Shell.cmd("find '$root' -maxdepth 5 -name '$safe' 2>/dev/null | head -n1")
                .exec().out.firstOrNull { it.isNotBlank() }?.trim()
        }.getOrNull()
        if (!hit.isNullOrEmpty()) { locLog(context, "6 常用目录命中 " + root + " -> " + hit); return hit }
    }
    locLog(context, "6 常用目录全部未命中")
    val deep = try {
        Shell.cmd("timeout 6 find /storage/emulated/0 -maxdepth 6 -name '$safe' 2>/dev/null | head -n1")
            .exec().out.firstOrNull { it.isNotBlank() }?.trim()
    } catch (t: Throwable) {
        null
    }
    locLog(context, "7 全局深扫 -> " + (deep?.ifEmpty { null } ?: "未命中"))
    if (!deep.isNullOrEmpty()) return deep
    // last resort: copy the stream into our own cache so the file is still usable
    return try {
        val dir = java.io.File(context.cacheDir, "locate").apply { mkdirs() }
        val target = java.io.File(dir, name.replace("/", "_"))
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { out -> input.copyTo(out) }
        }
        if (target.isFile && target.length() > 0) {
            locLog(context, "8 兜底复制成功 -> " + target.absolutePath)
            target.absolutePath
        } else {
            locLog(context, "8 兜底复制失败：文件为空")
            null
        }
    } catch (t: Throwable) {
        locLog(context, "8 兜底复制异常: " + (t.message ?: ""))
        null
    }
}
