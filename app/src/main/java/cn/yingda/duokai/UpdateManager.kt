package cn.yingda.duokai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * 版本更新：从仓库里的 update/version.json 读最新版本号，比本地大就提示下载。
 * 全部走明文 HTTPS 直连，不依赖第三方 SDK。
 */
object UpdateManager {
    /** 仓库里的版本清单，发版时同步改这里。 */
    const val MANIFEST_URL = "https://cnb.cool/huoxingciwei/yddk/-/git/raw/main/update/version.json"

    data class UpdateInfo(
        val versionCode: Int,
        val versionName: String,
        val apkUrl: String,
        val notes: String,
        val sizeBytes: Long,
    )

    /** 当前安装包的版本号，读不到就给 0。 */
    fun currentVersionCode(context: Context): Int = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).let {
            @Suppress("DEPRECATION")
            it.versionCode
        }
    }.getOrDefault(0)

    fun currentVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    }.getOrDefault("")

    /** 拉取版本清单，返回比本地新的那一版；网络或解析失败返回 null。 */
    fun check(context: Context): UpdateInfo? {
        val body = runCatching { httpGet(MANIFEST_URL) }.getOrNull() ?: return null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val info = UpdateInfo(
            versionCode = json.optInt("versionCode", 0),
            versionName = json.optString("versionName", ""),
            apkUrl = json.optString("apkUrl", ""),
            notes = json.optString("notes", ""),
            sizeBytes = json.optLong("sizeBytes", 0L),
        )
        if (info.versionCode <= currentVersionCode(context)) return null
        if (info.apkUrl.isBlank()) return null
        return info
    }

    private fun httpGet(url: String, timeoutMs: Int = 15000): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = timeoutMs
        connection.readTimeout = timeoutMs
        connection.instanceFollowRedirects = true
        try {
            connection.requestMethod = "GET"
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /** 下载到缓存目录，已存在且大小一致就直接复用。 */
    fun download(context: Context, info: UpdateInfo, onProgress: (Int) -> Unit): File {
        val dir = File(context.cacheDir, "update").apply { mkdirs() }
        val target = File(dir, "yingda-duokai-${info.versionName}.apk")
        if (target.exists() && target.length() == info.sizeBytes && info.sizeBytes > 0) {
            onProgress(100)
            return target
        }
        val connection = URL(info.apkUrl).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        connection.instanceFollowRedirects = true
        try {
            val total = info.sizeBytes.takeIf { it > 0 } ?: connection.contentLengthLong
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var written = 0L
                    var lastPercent = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        written += read
                        if (total > 0) {
                            val percent = (written * 100 / total).toInt().coerceIn(0, 100)
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress(percent)
                            }
                        }
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
        return target
    }

    /** 装包：没给「安装未知应用」权限就先把用户带到那个开关。 */
    fun install(context: Context, apk: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .setData(Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}
