package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ApkUpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val downloadUrl: String,
    val releaseUrl: String,
    val releaseNotes: String = "",
    val currentVersionName: String = "",
)

object ApkUpdateManager {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/me-zabiullakhan/avibreed/releases/latest"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun checkForUpdate(context: Context): ApkUpdateInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(LATEST_RELEASE_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "AVIBREED-Android")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val json = JSONObject(response.body?.string().orEmpty())
            if (json.optBoolean("draft", false)) return@withContext null
            val assets = json.optJSONArray("assets") ?: return@withContext null
            var downloadUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name == "app-release.apk" || name.endsWith(".apk", ignoreCase = true)) {
                    downloadUrl = asset.optString("browser_download_url")
                    break
                }
            }
            val download = downloadUrl?.takeIf { it.isNotBlank() } ?: return@withContext null

            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val currentCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            val currentName = packageInfo.versionName.orEmpty().trimStart('v').ifBlank { "1.0" }

            val body = json.optString("body")
            val versionName = json.optString("tag_name").trimStart('v').ifBlank { "New Release" }
            val versionCodeRegex = Regex("(?i)versioncode[:=]?\\s*(\\d+)")
            val parsedBodyCode = versionCodeRegex.find(body)?.groupValues?.get(1)?.toIntOrNull()
            val versionCode = parsedBodyCode
                ?: extractFallbackVersionCode(versionName)
                ?: 1

            val isNewer = when {
                parsedBodyCode != null -> versionCode.toLong() > currentCode
                else -> compareVersionNames(versionName, currentName) > 0 || versionCode.toLong() > currentCode
            }

            if (!isNewer) null else ApkUpdateInfo(
                versionName = versionName,
                versionCode = versionCode,
                downloadUrl = download,
                releaseUrl = json.optString("html_url"),
                releaseNotes = body.lines()
                    .filterNot { it.trim().startsWith("versionCode", ignoreCase = true) || it.trim().startsWith("Commit:", ignoreCase = true) }
                    .joinToString("\n")
                    .trim(),
                currentVersionName = currentName,
            )
        }
    }

    private fun extractFallbackVersionCode(versionName: String): Int? {
        val parts = versionName.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        // GitHub Actions workflow uses v1.<run_number>.0
        return if (parts.size >= 2 && parts[0] == 1 && parts[1] > 1) parts[1] else parts.firstOrNull()
    }

    private fun compareVersionNames(remote: String, current: String): Int {
        val rParts = remote.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val count = maxOf(rParts.size, cParts.size)
        for (i in 0 until count) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return 0
    }

    suspend fun downloadUpdate(
        context: Context,
        downloadUrl: String,
        onProgress: (Int?) -> Unit = {},
    ): File? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(downloadUrl)
            .header("Accept", "application/octet-stream")
            .header("User-Agent", "AVIBREED-Android")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val body = response.body ?: return@withContext null
            val totalBytes = body.contentLength()
            val partFile = File(context.cacheDir, "avibreed-update.apk.part")
            val output = File(context.cacheDir, "avibreed-update.apk")
            partFile.delete()

            body.byteStream().use { input ->
                partFile.outputStream().use { destination ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReportedPct = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        destination.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                withContext(Dispatchers.Main) { onProgress(pct) }
                            }
                        } else if (lastReportedPct == -1) {
                            lastReportedPct = 0
                            withContext(Dispatchers.Main) { onProgress(null) }
                        }
                    }
                    destination.flush()
                }
            }
            if (partFile.length() > 0L) {
                output.delete()
                if (partFile.renameTo(output)) output else partFile
            } else {
                partFile.delete()
                null
            }
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    /**
     * Launches the Android APK installer when permitted, or opens the system
     * "Install unknown apps" settings screen and returns false.
     */
    fun installUpdate(context: Context, apk: File): Boolean {
        if (!canInstallPackages(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return false
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        return true
    }

    fun openReleasePage(context: Context, releaseUrl: String) {
        if (releaseUrl.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
