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

data class ApkUpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val downloadUrl: String,
    val releaseUrl: String
)

object ApkUpdateManager {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/me-zabiullakhan/avibreed/releases/latest"

    suspend fun checkForUpdate(context: Context): ApkUpdateInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(LATEST_RELEASE_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "AVIBREED-Android")
            .build()

        OkHttpClient().newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val json = JSONObject(response.body?.string().orEmpty())
            val assets = json.optJSONArray("assets") ?: return@withContext null
            var downloadUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name == "app-release.apk" || name.endsWith(".apk")) {
                    downloadUrl = asset.optString("browser_download_url")
                    break
                }
            }
            val download = downloadUrl ?: return@withContext null

            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val currentCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            val body = json.optString("body")
            val versionCodeRegex = Regex("(?i)versioncode[:=]?\\s*(\\d+)")
            val versionCode = versionCodeRegex.find(body)?.groupValues?.get(1)?.toIntOrNull()
                ?: json.optString("tag_name").trimStart('v').split('.')
                    .firstOrNull()?.toIntOrNull() ?: 1

            val versionName = json.optString("tag_name").trimStart('v').ifBlank { "Unknown" }
            if (versionCode <= currentCode) null else ApkUpdateInfo(
                versionName = versionName,
                versionCode = versionCode,
                downloadUrl = download,
                releaseUrl = json.optString("html_url")
            )
        }
    }

    suspend fun downloadUpdate(context: Context, downloadUrl: String): File? =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(downloadUrl)
                .header("Accept", "application/octet-stream")
                .header("User-Agent", "AVIBREED-Android")
                .build()

            OkHttpClient().newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val output = File(context.cacheDir, "avibreed-update.apk")
                output.outputStream().use { destination ->
                    response.body?.byteStream()?.use { it.copyTo(destination) }
                }
                if (output.length() > 0) output else null
            }
        }

    fun installUpdate(context: Context, apk: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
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
    }
}
