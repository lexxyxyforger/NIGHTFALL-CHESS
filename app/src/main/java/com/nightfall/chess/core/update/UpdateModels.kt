package com.nightfall.chess.core.update

object UpdateSourceConfig {
    const val GITHUB_OWNER = "lexxyxyforger"
    const val GITHUB_REPO = "NIGHTFALL-CHESS"
    const val APPLICATION_ID = "com.nightfall.chess"
    const val SCHEMA_VERSION = 1

    const val REPOSITORY_URL = "https://github.com/lexxyxyforger/NIGHTFALL-CHESS"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/releases/latest"
    const val RELEASES_LIST_API_URL =
        "https://api.github.com/repos/lexxyxyforger/NIGHTFALL-CHESS/releases?per_page=15"
    const val CANONICAL_MANIFEST_URL =
        "https://raw.githubusercontent.com/lexxyxyforger/NIGHTFALL-CHESS/main/update.json"
    const val EXPECTED_APK_NAME = "nightfall-chess.apk"
}

enum class UpdateUrlKind {
    RELEASE_API,
    MANIFEST_RAW,
    RELEASE_HTML,
    APK_DOWNLOAD,
}

enum class UpdateStatus(val label: String) {
    IDLE("Ready"),
    CHECKING("Checking GitHub..."),
    UP_TO_DATE("Up to Date"),
    UPDATE_AVAILABLE("Update Available"),
    MANDATORY_UPDATE("Mandatory Update"),
    OFFLINE("Offline (Cached)"),
    FAILED("Check Failed"),
}

enum class ApkDownloadStatus {
    IDLE,
    DOWNLOADING,
    VERIFYING,
    READY_TO_INSTALL,
    FAILED,
}

data class UpdateManifest(
    val schemaVersion: Int,
    val applicationId: String,
    val versionName: String,
    val versionCode: Long,
    val mandatory: Boolean,
    val minimumSupportedVersion: Long,
    val title: String,
    val releaseNotes: List<String>,
    val apkUrl: String,
    val releaseUrl: String,
    val apkSha256: String,
    val apkSizeBytes: Long? = null,
    val publishedAt: String = "",
    val manifestSignature: String? = null,
)

data class GitHubReleaseInfo(
    val releaseId: Long,
    val tagName: String,
    val name: String,
    val body: String,
    val publishedAt: String,
    val htmlUrl: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val apkDigestSha256: String? = null,
    val prerelease: Boolean = false,
    val draft: Boolean = false,
)

data class ReleaseHistoryEntry(
    val releaseId: Long,
    val tagName: String,
    val title: String,
    val publishedAt: String,
    val notes: List<String>,
    val htmlUrl: String,
    val apkName: String?,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long?,
    val apkDigestSha256: String?,
)

data class ResolvedUpdateInfo(
    val manifest: UpdateManifest,
    val release: GitHubReleaseInfo? = null,
    val crossVerifiedWithRelease: Boolean = false,
    val signatureVerified: Boolean? = null,
    val effectiveApkSizeBytes: Long = release?.apkSizeBytes ?: manifest.apkSizeBytes ?: 0L,
    val effectiveApkName: String = release?.apkAssetName ?: UpdateSourceConfig.EXPECTED_APK_NAME,
    val fetchedAtMs: Long = 0L,
)

data class DownloadProgressState(
    val status: ApkDownloadStatus = ApkDownloadStatus.IDLE,
    val downloadId: Long = -1L,
    val percent: Int = 0,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val localApkPath: String? = null,
    val verifiedSha256: String? = null,
    val errorMessage: String? = null,
)

data class UpdateUiState(
    val status: UpdateStatus = UpdateStatus.IDLE,
    val installedVersionName: String = "",
    val installedVersionCode: Long = 0L,
    val availableUpdate: ResolvedUpdateInfo? = null,
    val hasNewerVersion: Boolean = false,
    val mandatoryWarning: Boolean = false,
    val lastCheckMs: Long = 0L,
    val lastSuccessMs: Long = 0L,
    val lastErrorMessage: String? = null,
    val rateLimitResetEpochSec: Long? = null,
    val releaseHistory: List<ReleaseHistoryEntry> = emptyList(),
    val historyLoading: Boolean = false,
    val historyError: String? = null,
    val downloadState: DownloadProgressState = DownloadProgressState(),
)
