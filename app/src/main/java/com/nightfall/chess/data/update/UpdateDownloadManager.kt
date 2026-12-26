package com.nightfall.chess.data.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.nightfall.chess.core.update.ApkDownloadStatus
import com.nightfall.chess.core.update.DownloadProgressState
import com.nightfall.chess.core.update.ResolvedUpdateInfo
import com.nightfall.chess.core.update.UpdateSecurity
import com.nightfall.chess.core.update.UpdateSourceConfig
import com.nightfall.chess.core.update.UpdateUrlKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * Handles official GitHub APK downloads via Android DownloadManager, full SHA-256 + signing
 * certificate continuity verification, and standard Android PackageInstaller handoff.
 */
class UpdateDownloadManager(private val context: Context) {
    private val _progress = MutableStateFlow(DownloadProgressState())
    val progress: StateFlow<DownloadProgressState> = _progress.asStateFlow()

    fun syncPersistedFile(path: String, sha256: String, expectedVersionCode: Long, installedVersionCode: Long) {
        if (path.isBlank() || expectedVersionCode <= installedVersionCode) return
        val f = File(path)
        if (!f.exists() || !f.isFile) return
        _progress.value = DownloadProgressState(
            status = ApkDownloadStatus.READY_TO_INSTALL,
            percent = 100,
            bytesDownloaded = f.length(),
            totalBytes = f.length(),
            localApkPath = path,
            verifiedSha256 = sha256,
        )
    }

    suspend fun downloadAndVerify(
        info: ResolvedUpdateInfo,
        installedVersionCode: Long,
        onVerifiedSaved: suspend (path: String, versionCode: Long, sha256: String) -> Unit,
    ): Result<File> {
        val manifest = info.manifest
        if (!UpdateSecurity.isAllowedUrl(manifest.apkUrl, UpdateUrlKind.APK_DOWNLOAD)) {
            val err = "Blocked non-official APK URL"
            _progress.value = DownloadProgressState(status = ApkDownloadStatus.FAILED, errorMessage = err)
            return Result.failure(IllegalArgumentException(err))
        }
        if (!UpdateSecurity.isUpdateNewer(manifest.versionCode, installedVersionCode)) {
            val err = "Update versionCode (${manifest.versionCode}) is not newer than installed ($installedVersionCode)"
            _progress.value = DownloadProgressState(status = ApkDownloadStatus.FAILED, errorMessage = err)
            return Result.failure(IllegalStateException(err))
        }

        val updatesDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates").apply {
            mkdirs()
        }
        val fileName = "nightfall-chess-${manifest.versionCode}.apk"
        val targetFile = File(updatesDir, fileName)
        if (targetFile.exists()) targetFile.delete()

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: return Result.failure(IllegalStateException("Android DownloadManager unavailable"))

        val req =
            DownloadManager.Request(Uri.parse(manifest.apkUrl))
                .setTitle("NIGHTFALL CHESS ${manifest.versionName}")
                .setDescription("Downloading verified official release (${info.effectiveApkName})")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setMimeType("application/vnd.android.package-archive")
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "updates/$fileName")

        val downloadId = dm.enqueue(req)
        _progress.value = DownloadProgressState(
            status = ApkDownloadStatus.DOWNLOADING,
            downloadId = downloadId,
            totalBytes = info.effectiveApkSizeBytes,
        )

        val terminalResult = pollDownloadCompletion(dm, downloadId, info.effectiveApkSizeBytes)
        if (terminalResult.isFailure) {
            val msg = terminalResult.exceptionOrNull()?.message ?: "APK download failed"
            targetFile.delete()
            _progress.value = DownloadProgressState(status = ApkDownloadStatus.FAILED, downloadId = downloadId, errorMessage = msg)
            return Result.failure(terminalResult.exceptionOrNull()!!)
        }

        _progress.value = _progress.value.copy(status = ApkDownloadStatus.VERIFYING, percent = 100)
        val verification = withContext(Dispatchers.IO) {
            verifyDownloadedApkFile(targetFile, manifest.apkSha256, installedVersionCode)
        }
        if (verification.isFailure) {
            targetFile.delete()
            val msg = verification.exceptionOrNull()?.message ?: "APK integrity verification failed"
            _progress.value = DownloadProgressState(status = ApkDownloadStatus.FAILED, errorMessage = msg)
            return Result.failure(verification.exceptionOrNull()!!)
        }

        val verifiedSha = verification.getOrThrow()
        onVerifiedSaved(targetFile.absolutePath, manifest.versionCode, verifiedSha)
        _progress.value = DownloadProgressState(
            status = ApkDownloadStatus.READY_TO_INSTALL,
            downloadId = downloadId,
            percent = 100,
            bytesDownloaded = targetFile.length(),
            totalBytes = targetFile.length(),
            localApkPath = targetFile.absolutePath,
            verifiedSha256 = verifiedSha,
        )
        return Result.success(targetFile)
    }

    private suspend fun pollDownloadCompletion(
        dm: DownloadManager,
        downloadId: Long,
        fallbackTotalBytes: Long,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            val query = DownloadManager.Query().setFilterById(downloadId)
            val deadline = System.currentTimeMillis() + 15 * 60_000L
            while (System.currentTimeMillis() < deadline) {
                dm.query(query)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                        val soFar = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                        val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                            .let { if (it > 0L) it else fallbackTotalBytes }
                        val pct = if (total > 0L) ((soFar * 100) / total).toInt().coerceIn(0, 99) else 0
                        when (status) {
                            DownloadManager.STATUS_SUCCESSFUL -> return@withContext Result.success(Unit)
                            DownloadManager.STATUS_FAILED -> {
                                val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                                return@withContext Result.failure(IllegalStateException("DownloadManager failed (code $reason)"))
                            }
                            else -> {
                                _progress.value = _progress.value.copy(
                                    status = ApkDownloadStatus.DOWNLOADING,
                                    bytesDownloaded = soFar,
                                    totalBytes = total,
                                    percent = pct,
                                )
                            }
                        }
                    }
                }
                delay(450L)
            }
            dm.remove(downloadId)
            Result.failure(IllegalStateException("Download timed out"))
        }

    fun verifyDownloadedApkFile(
        apkFile: File,
        expectedSha256: String,
        installedVersionCode: Long,
    ): Result<String> =
        runCatching {
            require(apkFile.exists() && apkFile.length() > 0L) { "Downloaded APK file missing or empty" }
            val actualSha = computeSha256Hex(apkFile)
            require(actualSha.equals(expectedSha256, ignoreCase = true)) {
                "APK SHA-256 mismatch (expected ${expectedSha256.take(12)}…, got ${actualSha.take(12)}…)"
            }

            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val archiveInfo =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageArchiveInfo(
                        apkFile.absolutePath,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
                    )
                } else {
                    val flags =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
                        else PackageManager.GET_SIGNATURES
                    pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
                } ?: error("Downloaded file is not a valid Android APK archive")

            val candidateCode =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) archiveInfo.longVersionCode
                else @Suppress("DEPRECATION") archiveInfo.versionCode.toLong()

            val candidateCerts = extractSignerSha256s(archiveInfo)
            val installedCerts = getInstalledAppSignerSha256s()

            UpdateSecurity.verifyApkPackageCompatibility(
                candidatePackageName = archiveInfo.packageName,
                candidateVersionCode = candidateCode,
                installedVersionCode = installedVersionCode,
                candidateCertSha256s = candidateCerts,
                installedCertSha256s = installedCerts,
                expectedPackageName = UpdateSourceConfig.APPLICATION_ID,
            ).getOrThrow()

            actualSha
        }

    fun canRequestPackageInstalls(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallUnknownAppsSettings(): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun launchSystemApkInstaller(apkFile: File): Result<Unit> =
        runCatching {
            require(apkFile.exists()) { "Verified APK no longer present on storage" }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
            val intent =
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            context.startActivity(intent)
        }

    fun resetProgress() {
        _progress.value = DownloadProgressState()
    }

    private fun getInstalledAppSignerSha256s(): Set<String> {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val info =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
                )
            } else {
                val flags =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
                    else PackageManager.GET_SIGNATURES
                pm.getPackageInfo(context.packageName, flags)
            }
        return extractSignerSha256s(info)
    }

    @Suppress("DEPRECATION")
    private fun extractSignerSha256s(packageInfo: android.content.pm.PackageInfo): Set<String> {
        val sigs =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.let { si ->
                    if (si.hasMultipleSigners()) si.apkContentsSigners else si.signingCertificateHistory
                }
            } else {
                packageInfo.signatures
            } ?: return emptySet()

        val digest = MessageDigest.getInstance("SHA-256")
        return sigs.map { sig ->
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    private fun computeSha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
