package com.example.util

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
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
    val isDebugBuild: Boolean = BuildConfig.DEBUG,
)

enum class ApkInstallCheck {
    READY,
    SIGNATURE_MISMATCH,
    VERSION_DOWNGRADE,
    INVALID_ARCHIVE,
}

data class SavedApkResult(
    val fileName: String,
    val uri: Uri?,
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
            var fallbackApkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.equals("app-release.apk", ignoreCase = true) && url.isNotBlank()) {
                    downloadUrl = url
                    break
                } else if (fallbackApkUrl == null && name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    fallbackApkUrl = url
                }
            }
            val download = (downloadUrl ?: fallbackApkUrl)?.takeIf { it.isNotBlank() } ?: return@withContext null

            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val currentCode = getVersionCode(packageInfo)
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
                versionCode.toLong() > currentCode -> true
                versionCode.toLong() == currentCode -> compareVersionNames(versionName, currentName) > 0
                else -> false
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
                isDebugBuild = BuildConfig.DEBUG,
            )
        }
    }

    private fun getVersionCode(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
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

    /**
     * Checks whether the downloaded APK shares the same signing certificate and
     * a non-downgrading versionCode as the currently installed app so we can warn
     * before Android raises "App not installed as package conflicts with an existing package".
     */
    fun checkApkCompatibility(context: Context, apk: File): ApkInstallCheck {
        if (!apk.exists() || apk.length() <= 0L) return ApkInstallCheck.INVALID_ARCHIVE
        val pm = context.packageManager
        return runCatching {
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apk.absolutePath, flags)
                ?: return@runCatching ApkInstallCheck.INVALID_ARCHIVE
            val installedInfo = pm.getPackageInfo(context.packageName, flags)

            if (getVersionCode(archiveInfo) < getVersionCode(installedInfo)) {
                return@runCatching ApkInstallCheck.VERSION_DOWNGRADE
            }

            val archiveSigners = extractSignerStrings(archiveInfo)
            val installedSigners = extractSignerStrings(installedInfo)
            if (archiveSigners.isNotEmpty() && installedSigners.isNotEmpty() && archiveSigners != installedSigners) {
                return@runCatching ApkInstallCheck.SIGNATURE_MISMATCH
            }

            ApkInstallCheck.READY
        }.getOrDefault(ApkInstallCheck.READY)
    }

    private fun extractSignerStrings(info: PackageInfo): Set<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            val signers = signingInfo.apkContentsSigners ?: signingInfo.signingCertificateHistory
            signers?.map { it.toCharsString() }?.toSet().orEmpty()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.map { it.toCharsString() }?.toSet().orEmpty()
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

    fun suggestedApkFileName(versionName: String): String {
        val cleanVersion = versionName.trim().trimStart('v')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "latest" }
        return "AVIBREED-v$cleanVersion.apk"
    }

    fun canAutoSaveToDownloads(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    /**
     * Copies the downloaded APK to the public Downloads collection on Android 10+
     * (zero permissions required) so it remains accessible after uninstalling the
     * differently signed app build.
     */
    suspend fun saveApkToDownloads(
        context: Context,
        apk: File,
        versionName: String,
    ): SavedApkResult? = withContext(Dispatchers.IO) {
        if (!apk.exists() || apk.length() <= 0L) return@withContext null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext null

        val fileName = suggestedApkFileName(versionName)
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext null

        val copied = runCatching {
            resolver.openOutputStream(uri)?.use { out ->
                apk.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.flush()
            } ?: error("Cannot open Downloads output stream")
        }.isSuccess

        if (!copied) {
            runCatching { resolver.delete(uri, null, null) }
            return@withContext null
        }

        runCatching {
            val done = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, done, null, null)
        }

        SavedApkResult(fileName = fileName, uri = uri)
    }

    suspend fun writeApkToUri(
        context: Context,
        apk: File,
        targetUri: Uri,
    ): Boolean = withContext(Dispatchers.IO) {
        if (!apk.exists() || apk.length() <= 0L) return@withContext false
        runCatching {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                apk.inputStream().use { input ->
                    input.copyTo(out)
                }
                out.flush()
            } ?: error("Cannot open target URI")
        }.isSuccess
    }

    fun openAppSettings(context: Context) {
        runCatching {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDirectApkDownload(context: Context, downloadUrl: String, fallbackReleaseUrl: String = "") {
        val target = downloadUrl.takeIf { it.isNotBlank() } ?: fallbackReleaseUrl
        if (target.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDownloadsFolder(context: Context) {
        runCatching {
            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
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
