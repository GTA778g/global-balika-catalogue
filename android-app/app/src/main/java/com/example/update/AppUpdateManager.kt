package com.example.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.data.CatalogRepository
import com.example.model.AppVersionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

object Sha256Verifier {
  private val HEX_64_REGEX = Regex("^[0-9a-f]{64}$")

  fun isValidExpectedHash(expectedSha256: String): Boolean {
    val clean = expectedSha256.trim().lowercase(Locale.ROOT)
    return clean.isEmpty() || HEX_64_REGEX.matches(clean)
  }

  fun computeSha256Hex(input: InputStream): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(8192)
    while (true) {
      val read = input.read(buffer)
      if (read <= 0) break
      digest.update(buffer, 0, read)
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }

  fun verifyFile(file: File, expectedSha256: String): Boolean {
    val cleanExpected = expectedSha256.trim().lowercase(Locale.ROOT)
    if (cleanExpected.isEmpty()) return true
    if (!HEX_64_REGEX.matches(cleanExpected)) return false
    if (!file.exists() || !file.isFile) return false
    return try {
      file.inputStream().use { stream ->
        computeSha256Hex(stream) == cleanExpected
      }
    } catch (_: Exception) {
      false
    }
  }
}

sealed interface ApkDownloadProgress {
  data class Downloading(val percent: Int) : ApkDownloadProgress
  data class ReadyToInstall(val apkFile: File) : ApkDownloadProgress
  data class Failed(val reason: String) : ApkDownloadProgress
}

class AppUpdateManager(private val context: Context) {

  companion object {
    const val APP_VERSION_URL =
      "https://gta778g.github.io/global-balika-catalogue/app-version.json"
  }

  private val moshi = CatalogRepository.buildSafeMoshi()
  private val versionAdapter = moshi.adapter(AppVersionInfo::class.java)

  private val httpClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()

  suspend fun fetchLatestVersion(): AppVersionInfo? =
    withContext(Dispatchers.IO) {
      try {
        val bustUrl = "$APP_VERSION_URL?v=${System.currentTimeMillis()}"
        val request =
          Request.Builder()
            .url(bustUrl)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .header("Cache-Control", "no-cache, no-store")
            .header("Pragma", "no-cache")
            .build()

        httpClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) return@withContext null
          val body = response.body?.string() ?: return@withContext null
          versionAdapter.fromJson(body)
        }
      } catch (_: Exception) {
        null
      }
    }

  fun canRequestPackageInstalls(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      context.packageManager.canRequestPackageInstalls()
    } else {
      true
    }
  }

  fun openUnknownAppSourcesSettings(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val intent =
      Intent(
        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.parse("package:${context.packageName}"),
      ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun downloadApk(info: AppVersionInfo): Flow<ApkDownloadProgress> =
    flow {
      if (!info.isSafeApkUrl()) {
        emit(ApkDownloadProgress.Failed("Invalid update URL."))
        return@flow
      }
      if (!Sha256Verifier.isValidExpectedHash(info.sha256)) {
        emit(ApkDownloadProgress.Failed("Invalid update checksum metadata."))
        return@flow
      }

      val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
      if (downloadManager == null) {
        emit(ApkDownloadProgress.Failed("Download service unavailable on this device."))
        return@flow
      }

      val fileName = "global-balika-v${info.versionCode}.apk"
      val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
      if (targetDir == null) {
        emit(ApkDownloadProgress.Failed("Download storage unavailable."))
        return@flow
      }
      val targetFile = File(targetDir, fileName)
      if (targetFile.exists()) {
        targetFile.delete()
      }

      val request =
        DownloadManager.Request(Uri.parse(info.apkUrl.trim()))
          .setTitle("Global Balika v${info.versionName.ifBlank { info.versionCode.toString() }}")
          .setDescription("Downloading app update…")
          .setMimeType("application/vnd.android.package-archive")
          .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
          .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)

      val downloadId =
        try {
          downloadManager.enqueue(request)
        } catch (e: Exception) {
          emit(ApkDownloadProgress.Failed(e.message ?: "Failed to start download."))
          return@flow
        }

      emit(ApkDownloadProgress.Downloading(0))

      while (true) {
        val query = DownloadManager.Query().setFilterById(downloadId)
        val cursor = downloadManager.query(query)
        var done = false
        cursor?.use { c ->
          if (c.moveToFirst()) {
            val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val downloadedIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_FAILED
            val soFar = if (downloadedIdx >= 0) c.getLong(downloadedIdx) else 0L
            val total = if (totalIdx >= 0) c.getLong(totalIdx) else -1L

            when (status) {
              DownloadManager.STATUS_SUCCESSFUL -> {
                done = true
                if (!targetFile.exists()) {
                  emit(ApkDownloadProgress.Failed("Downloaded APK file missing."))
                } else if (!Sha256Verifier.verifyFile(targetFile, info.sha256)) {
                  targetFile.delete()
                  emit(ApkDownloadProgress.Failed("Security verification (SHA-256) failed. Update discarded."))
                } else {
                  emit(ApkDownloadProgress.ReadyToInstall(targetFile))
                }
              }
              DownloadManager.STATUS_FAILED -> {
                done = true
                emit(ApkDownloadProgress.Failed("Download failed. Please try again."))
              }
              else -> {
                val pct =
                  if (total > 0L) ((soFar * 100L) / total).toInt().coerceIn(0, 99)
                  else 0
                emit(ApkDownloadProgress.Downloading(pct))
              }
            }
          } else {
            done = true
            emit(ApkDownloadProgress.Failed("Download cancelled."))
          }
        } ?: run {
          done = true
          emit(ApkDownloadProgress.Failed("Unable to track download."))
        }

        if (done) break
        delay(400L)
      }
    }.flowOn(Dispatchers.IO)

  fun launchApkInstaller(apkFile: File): Boolean {
    if (!apkFile.exists()) return false
    return try {
      val contentUri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          apkFile,
        )
      val installIntent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(contentUri, "application/vnd.android.package-archive")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(installIntent)
      true
    } catch (_: Exception) {
      false
    }
  }
}
