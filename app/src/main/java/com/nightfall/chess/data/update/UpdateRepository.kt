package com.nightfall.chess.data.update

import android.content.Context
import com.nightfall.chess.BuildConfig
import com.nightfall.chess.core.update.ApiFetchResult
import com.nightfall.chess.core.update.UpdateChecker
import com.nightfall.chess.core.update.UpdateEvaluationResult
import com.nightfall.chess.core.update.UpdateSecurity
import com.nightfall.chess.core.update.UpdateStatus
import com.nightfall.chess.core.update.UpdateTransport
import com.nightfall.chess.core.update.UpdateUiState
import com.nightfall.chess.data.local.prefs.SettingsDataStore
import com.nightfall.chess.data.local.prefs.UserSettings
import com.nightfall.chess.ui.notifications.LocalNotificationHelper
import com.nightfall.chess.ui.notifications.UpdateNotificationManager
import com.nightfall.chess.work.UpdateWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * Coordinates GitHub Release + canonical manifest checks, offline caching, notifications,
 * APK download/signature validation, and lazy release history loading.
 */
class UpdateRepository(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val transport: UpdateTransport = GitHubReleaseApi(),
    val downloadManager: UpdateDownloadManager = UpdateDownloadManager(context),
    val connectivityMonitor: UpdateConnectivityMonitor = UpdateConnectivityMonitor(context),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val checkMutex = Mutex()

    private val installedName = BuildConfig.VERSION_NAME
    private val installedCode = BuildConfig.VERSION_CODE.toLong()

    private val _state =
        MutableStateFlow(
            UpdateUiState(
                installedVersionName = installedName,
                installedVersionCode = installedCode,
            ),
        )
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    @Volatile
    private var monitoringStarted = false

    fun initialize() {
        scope.launch {
            hydrateFromCache()
            val prefs = currentSettingsSnapshot()
            UpdateWorker.schedule(context, prefs.backgroundUpdateChecksEnabled, prefs.updateCheckIntervalHours)
            if (!monitoringStarted) {
                monitoringStarted = true
                connectivityMonitor.startMonitoring {
                    scope.launch {
                        val s = currentSettingsSnapshot()
                        if (s.autoUpdateCheckEnabled) checkForUpdates(forceManual = false)
                    }
                }
            }
            launch {
                downloadManager.progress.collect { dl ->
                    _state.value = _state.value.copy(downloadState = dl)
                }
            }
        }
    }

    suspend fun currentSettingsSnapshot(): UserSettings = settingsDataStore.settings.first()

    suspend fun hydrateFromCache() {
        val prefs = currentSettingsSnapshot()
        downloadManager.syncPersistedFile(
            path = prefs.downloadedApkPath,
            sha256 = prefs.downloadedApkSha256,
            expectedVersionCode = prefs.downloadedApkVersionCode,
            installedVersionCode = installedCode,
        )
        val cached = prefs.cachedUpdateJson.takeIf { it.isNotBlank() }
            ?.let { UpdateSecurity.decodeCachedResolvedUpdate(it).getOrNull() }
        val hasNewer = cached?.let { UpdateSecurity.isUpdateNewer(it.manifest.versionCode, installedCode) } ?: false
        val mandatory = cached?.let {
            hasNewer && (it.manifest.mandatory || installedCode < it.manifest.minimumSupportedVersion)
        } ?: false
        val online = connectivityMonitor.checkCurrentOnline()

        _state.value = _state.value.copy(
            status = when {
                mandatory -> UpdateStatus.MANDATORY_UPDATE
                hasNewer -> UpdateStatus.UPDATE_AVAILABLE
                !online -> UpdateStatus.OFFLINE
                prefs.lastSuccessfulUpdateCheckMs > 0L -> UpdateStatus.UP_TO_DATE
                else -> UpdateStatus.IDLE
            },
            availableUpdate = cached,
            hasNewerVersion = hasNewer,
            mandatoryWarning = mandatory,
            lastCheckMs = prefs.lastUpdateCheckMs,
            lastSuccessMs = prefs.lastSuccessfulUpdateCheckMs,
            downloadState = downloadManager.progress.value,
        )
    }

    suspend fun checkForUpdates(forceManual: Boolean): UpdateEvaluationResult =
        checkMutex.withLock {
            val prefs = currentSettingsSnapshot()
            val online = connectivityMonitor.checkCurrentOnline()
            if (forceManual || online) {
                _state.value = _state.value.copy(status = UpdateStatus.CHECKING, lastErrorMessage = null)
            }

            val eval = UpdateChecker.evaluate(
                transport = transport,
                installedVersionName = installedName,
                installedVersionCode = installedCode,
                isOnline = online,
                nowMs = System.currentTimeMillis(),
                intervalHours = prefs.updateCheckIntervalHours,
                forceManual = forceManual,
                lastSuccessMs = prefs.lastSuccessfulUpdateCheckMs,
                nextRetryAfterMs = prefs.updateNextRetryAfterMs,
                consecutiveFailures = prefs.updateConsecutiveFailures,
                cachedManifestJson = prefs.cachedUpdateJson,
                lastNotifiedVersionCode = prefs.lastNotifiedVersionCode,
                notificationsEnabled = prefs.updateNotificationsEnabled,
                permissionGranted = LocalNotificationHelper.hasSystemPermission(context),
            )

            if (!eval.skippedDueToThrottle) {
                settingsDataStore.update { cur ->
                    cur.copy(
                        lastUpdateCheckMs = eval.uiState.lastCheckMs,
                        lastSuccessfulUpdateCheckMs = maxOf(cur.lastSuccessfulUpdateCheckMs, eval.uiState.lastSuccessMs),
                        cachedUpdateJson = eval.updatedCacheJson ?: cur.cachedUpdateJson,
                        updateConsecutiveFailures = eval.consecutiveFailures,
                        updateNextRetryAfterMs = eval.nextRetryAfterMs,
                        lastNotifiedVersionCode = maxOf(cur.lastNotifiedVersionCode, eval.notifyVersionCode),
                    )
                }
            }

            if (eval.shouldNotify) {
                val manifest = eval.uiState.availableUpdate?.manifest
                if (manifest != null) {
                    UpdateNotificationManager.showUpdateAvailableNotification(
                        context = context,
                        manifest = manifest,
                        silent = !prefs.notificationSounds || !prefs.playSounds,
                    )
                }
            }

            _state.value = eval.uiState.copy(
                releaseHistory = _state.value.releaseHistory,
                historyLoading = _state.value.historyLoading,
                historyError = _state.value.historyError,
                downloadState = downloadManager.progress.value,
            )
            eval
        }

    suspend fun loadReleaseHistory() {
        if (!connectivityMonitor.checkCurrentOnline()) {
            _state.value = _state.value.copy(
                historyLoading = false,
                historyError = "Offline: connect to internet to browse published GitHub release history.",
            )
            return
        }
        _state.value = _state.value.copy(historyLoading = true, historyError = null)
        when (val res = transport.fetchReleasesHistoryJson()) {
            is ApiFetchResult.Success -> {
                val parsed = UpdateSecurity.parseReleaseHistory(res.body)
                _state.value = _state.value.copy(
                    historyLoading = false,
                    releaseHistory = parsed.getOrDefault(emptyList()),
                    historyError = parsed.exceptionOrNull()?.message,
                )
            }
            is ApiFetchResult.RateLimited ->
                _state.value = _state.value.copy(
                    historyLoading = false,
                    historyError = "GitHub rate limit reached; try again later.",
                )
            is ApiFetchResult.HttpError ->
                _state.value = _state.value.copy(
                    historyLoading = false,
                    historyError = "GitHub HTTP ${res.code}: ${res.message}",
                )
            is ApiFetchResult.NetworkFailure ->
                _state.value = _state.value.copy(
                    historyLoading = false,
                    historyError = "Network error: ${res.message}",
                )
        }
    }

    suspend fun downloadAvailableApk(): Result<File> {
        val available = _state.value.availableUpdate
            ?: return Result.failure(IllegalStateException("No verified update metadata available"))
        return downloadManager.downloadAndVerify(available, installedCode) { path, code, sha ->
            settingsDataStore.update { cur ->
                cur.copy(
                    downloadedApkPath = path,
                    downloadedApkVersionCode = code,
                    downloadedApkSha256 = sha,
                )
            }
        }
    }

    fun installVerifiedApk(): Result<Unit> {
        val path = _state.value.downloadState.localApkPath
            ?: return Result.failure(IllegalStateException("No verified APK downloaded"))
        return downloadManager.launchSystemApkInstaller(File(path))
    }

    suspend fun remindLater(versionCode: Long) {
        UpdateNotificationManager.dismiss(context)
        settingsDataStore.update { cur ->
            cur.copy(
                dismissedUpdateVersionCode = maxOf(cur.dismissedUpdateVersionCode, versionCode),
                lastNotifiedVersionCode = maxOf(cur.lastNotifiedVersionCode, versionCode),
            )
        }
    }

    fun rescheduleBackgroundWorker(enabled: Boolean, intervalHours: Int) {
        UpdateWorker.schedule(context, enabled, intervalHours)
    }
}
