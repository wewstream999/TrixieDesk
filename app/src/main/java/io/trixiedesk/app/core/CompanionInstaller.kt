package io.trixiedesk.app.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

enum class CompanionApp(
    val id: String,
    val packageName: String,
    val titleEn: String,
    val titleAr: String,
    val version: String,
    val downloadUrl: String,
    val fileName: String
) {
    TERMUX(
        id = "termux",
        packageName = "com.termux",
        titleEn = "Termux (ARM64)",
        titleAr = "تيرمكس (Termux ARM64)",
        version = "v0.118.3",
        downloadUrl = "https://github.com/termux/termux-app/releases/download/v0.118.3/termux-app_v0.118.3%2Bgithub-debug_arm64-v8a.apk",
        fileName = "termux-v0.118.3-arm64.apk"
    ),
    TERMUX_X11(
        id = "termux_x11",
        packageName = "com.termux.x11",
        titleEn = "Termux:X11 Server",
        titleAr = "خادم الشاشة (Termux:X11)",
        version = "v1.03.02",
        downloadUrl = "https://github.com/termux/termux-x11/releases/download/v1.03.02/termux-x11-default-release.apk",
        fileName = "termux-x11-v1.03.02.apk"
    )
}

object CompanionInstaller {

    fun canRequestPackageInstalls(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    suspend fun downloadAndInstall(
        context: Context,
        app: CompanionApp,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val downloadsDir = File(context.cacheDir, "downloads").apply { mkdirs() }
            val outFile = File(downloadsDir, app.fileName)
            val tmpFile = File(downloadsDir, "${app.fileName}.part")

            if (tmpFile.exists()) tmpFile.delete()

            val conn = openFollowingRedirects(app.downloadUrl)
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: -1L
            var downloaded = 0L

            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0L) {
                            onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            conn.disconnect()

            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }
            onProgress(1f)

            withContext(Dispatchers.Main) {
                promptInstallApk(context, outFile)
            }
            outFile
        }
    }

    fun promptInstallApk(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun openFollowingRedirects(rawUrl: String): HttpURLConnection {
        var currentUrl = rawUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "TrixieDesk/1.1.0 Android")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                require(!location.isNullOrBlank()) { "Empty redirect from GitHub" }
                currentUrl = location
            } else {
                require(code in 200..299) { "HTTP $code while downloading companion APK" }
                return conn
            }
        }
        error("Too many redirects while downloading companion APK")
    }
}
