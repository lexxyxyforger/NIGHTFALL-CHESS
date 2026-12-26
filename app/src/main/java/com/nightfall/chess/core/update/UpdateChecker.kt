package com.nightfall.chess.core.update

import kotlin.math.min

sealed interface ApiFetchResult {
    data class Success(val body: String) : ApiFetchResult
    data class RateLimited(val resetEpochSec: Long?, val retryAfterSec: Long?) : ApiFetchResult
    data class HttpError(val code: Int, val message: String) : ApiFetchResult
    data class NetworkFailure(val message: String) : ApiFetchResult
}

interface UpdateTransport {
    suspend fun fetchLatestReleaseJson(): ApiFetchResult
    suspend fun fetchManifestJson(): ApiFetchResult
    suspend fun fetchReleasesHistoryJson(): ApiFetchResult
}

data class UpdateEvaluationResult(
    val uiState: UpdateUiState,
    val shouldNotify: Boolean,
    val notifyVersionCode: Long,
    val updatedCacheJson: String?,
    val consecutiveFailures: Int,
    val nextRetryAfterMs: Long,
    val skippedDueToThrottle: Boolean = false,
)

/**
 * Pure update evaluation engine managing throttling, rate-limit backoff, cache fallback,
 * versionCode comparisons, and duplicate notification suppression.
 */
object UpdateChecker {
    private const val ONE_HOUR_MS = 3_600_000L
    private const val BASE_BACKOFF_MS = 15 * 60_000L
    private const val MAX_BACKOFF_MS = 6 * ONE_HOUR_MS

    fun canRunAutoCheck(
        nowMs: Long,
        lastSuccessMs: Long,
        nextRetryAfterMs: Long,
        intervalHours: Int,
        forceManual: Boolean,
    ): Boolean {
        if (forceManual) return true
        if (nextRetryAfterMs > nowMs) return false
        if (lastSuccessMs <= 0L) return true
        val minGapMs = intervalHours.coerceIn(1, 72) * ONE_HOUR_MS
        return (nowMs - lastSuccessMs) >= minGapMs
    }

    fun computeBackoffMs(consecutiveFailures: Int, retryAfterSec: Long? = null): Long {
        if (retryAfterSec != null && retryAfterSec > 0L) {
            return (retryAfterSec * 1000L).coerceAtMost(MAX_BACKOFF_MS)
        }
        val shift = (consecutiveFailures - 1).coerceIn(0, 5)
        return min(BASE_BACKOFF_MS shl shift, MAX_BACKOFF_MS)
    }

    fun shouldPostNotification(
        hasUpdate: Boolean,
        candidateVersionCode: Long,
        lastNotifiedVersionCode: Long,
        notificationsEnabled: Boolean,
        permissionGranted: Boolean,
    ): Boolean =
        hasUpdate &&
            candidateVersionCode > lastNotifiedVersionCode &&
            notificationsEnabled &&
            permissionGranted

    fun shouldShowInAppAlert(
        hasUpdate: Boolean,
        candidateVersionCode: Long,
        dismissedVersionCode: Long,
        isMatchInProgress: Boolean,
    ): Boolean =
        hasUpdate &&
            !isMatchInProgress &&
            candidateVersionCode > dismissedVersionCode

    suspend fun evaluate(
        transport: UpdateTransport,
        installedVersionName: String,
        installedVersionCode: Long,
        isOnline: Boolean,
        nowMs: Long,
        intervalHours: Int,
        forceManual: Boolean,
        lastSuccessMs: Long,
        nextRetryAfterMs: Long,
        consecutiveFailures: Int,
        cachedManifestJson: String,
        lastNotifiedVersionCode: Long,
        notificationsEnabled: Boolean,
        permissionGranted: Boolean,
    ): UpdateEvaluationResult {
        val cachedInfo = cachedManifestJson.takeIf { it.isNotBlank() }
            ?.let { UpdateSecurity.decodeCachedResolvedUpdate(it).getOrNull() }
        val cachedHasUpdate = cachedInfo?.let {
            UpdateSecurity.isUpdateNewer(it.manifest.versionCode, installedVersionCode)
        } ?: false
        val cachedMandatory = cachedInfo?.let {
            cachedHasUpdate && (it.manifest.mandatory || installedVersionCode < it.manifest.minimumSupportedVersion)
        } ?: false

        if (!isOnline) {
            return UpdateEvaluationResult(
                uiState = UpdateUiState(
                    status = UpdateStatus.OFFLINE,
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    availableUpdate = cachedInfo,
                    hasNewerVersion = cachedHasUpdate,
                    mandatoryWarning = cachedMandatory,
                    lastCheckMs = nowMs,
                    lastSuccessMs = lastSuccessMs,
                    lastErrorMessage = "Device offline. All chess features continue working locally.",
                ),
                shouldNotify = false,
                notifyVersionCode = lastNotifiedVersionCode,
                updatedCacheJson = null,
                consecutiveFailures = consecutiveFailures,
                nextRetryAfterMs = nextRetryAfterMs,
            )
        }

        if (!canRunAutoCheck(nowMs, lastSuccessMs, nextRetryAfterMs, intervalHours, forceManual)) {
            return UpdateEvaluationResult(
                uiState = UpdateUiState(
                    status = when {
                        cachedMandatory -> UpdateStatus.MANDATORY_UPDATE
                        cachedHasUpdate -> UpdateStatus.UPDATE_AVAILABLE
                        lastSuccessMs > 0L -> UpdateStatus.UP_TO_DATE
                        else -> UpdateStatus.IDLE
                    },
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    availableUpdate = cachedInfo,
                    hasNewerVersion = cachedHasUpdate,
                    mandatoryWarning = cachedMandatory,
                    lastCheckMs = lastSuccessMs,
                    lastSuccessMs = lastSuccessMs,
                ),
                shouldNotify = false,
                notifyVersionCode = lastNotifiedVersionCode,
                updatedCacheJson = null,
                consecutiveFailures = consecutiveFailures,
                nextRetryAfterMs = nextRetryAfterMs,
                skippedDueToThrottle = true,
            )
        }

        val releaseFetch = transport.fetchLatestReleaseJson()
        val manifestFetch = transport.fetchManifestJson()

        fun failResult(msg: String, rateReset: Long? = null, retrySec: Long? = null): UpdateEvaluationResult {
            val nextFails = consecutiveFailures + 1
            val backoffMs = computeBackoffMs(nextFails, retrySec)
            return UpdateEvaluationResult(
                uiState = UpdateUiState(
                    status = UpdateStatus.FAILED,
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    availableUpdate = cachedInfo,
                    hasNewerVersion = cachedHasUpdate,
                    mandatoryWarning = cachedMandatory,
                    lastCheckMs = nowMs,
                    lastSuccessMs = lastSuccessMs,
                    lastErrorMessage = msg,
                    rateLimitResetEpochSec = rateReset,
                ),
                shouldNotify = false,
                notifyVersionCode = lastNotifiedVersionCode,
                updatedCacheJson = null,
                consecutiveFailures = nextFails,
                nextRetryAfterMs = nowMs + backoffMs,
            )
        }

        when {
            releaseFetch is ApiFetchResult.RateLimited ->
                return failResult("GitHub API rate limit reached; retrying later.", releaseFetch.resetEpochSec, releaseFetch.retryAfterSec)
            manifestFetch is ApiFetchResult.RateLimited ->
                return failResult("GitHub rate limit reached; retrying later.", manifestFetch.resetEpochSec, manifestFetch.retryAfterSec)
            releaseFetch is ApiFetchResult.NetworkFailure ->
                return failResult("Network error checking GitHub Release: ${releaseFetch.message}")
            manifestFetch is ApiFetchResult.NetworkFailure ->
                return failResult("Network error checking update.json: ${manifestFetch.message}")
            releaseFetch is ApiFetchResult.HttpError ->
                return failResult("GitHub Release HTTP ${releaseFetch.code}: ${releaseFetch.message}")
            manifestFetch is ApiFetchResult.HttpError ->
                return failResult("Update manifest HTTP ${manifestFetch.code}: ${manifestFetch.message}")
        }

        val releaseBody = (releaseFetch as ApiFetchResult.Success).body
        val manifestBody = (manifestFetch as ApiFetchResult.Success).body

        val parsedRelease = UpdateSecurity.parseGitHubRelease(releaseBody).getOrElse { err ->
            return failResult("Invalid GitHub Release response: ${err.message}")
        }
        val parsedManifest = UpdateSecurity.parseAndValidateManifest(manifestBody).getOrElse { err ->
            return failResult("Invalid update manifest: ${err.message}")
        }
        val resolved = UpdateSecurity.crossValidateManifestAgainstRelease(parsedManifest, parsedRelease, nowMs).getOrElse { err ->
            return failResult("Update cross-validation failed: ${err.message}")
        }

        val hasNewer = UpdateSecurity.isUpdateNewer(resolved.manifest.versionCode, installedVersionCode)
        val mandatory = hasNewer &&
            (resolved.manifest.mandatory || installedVersionCode < resolved.manifest.minimumSupportedVersion)
        val nextStatus =
            when {
                mandatory -> UpdateStatus.MANDATORY_UPDATE
                hasNewer -> UpdateStatus.UPDATE_AVAILABLE
                else -> UpdateStatus.UP_TO_DATE
            }
        val encoded = UpdateSecurity.encodeResolvedUpdate(resolved)
        val notify = shouldPostNotification(
            hasUpdate = hasNewer,
            candidateVersionCode = resolved.manifest.versionCode,
            lastNotifiedVersionCode = lastNotifiedVersionCode,
            notificationsEnabled = notificationsEnabled,
            permissionGranted = permissionGranted,
        )

        return UpdateEvaluationResult(
            uiState = UpdateUiState(
                status = nextStatus,
                installedVersionName = installedVersionName,
                installedVersionCode = installedVersionCode,
                availableUpdate = resolved,
                hasNewerVersion = hasNewer,
                mandatoryWarning = mandatory,
                lastCheckMs = nowMs,
                lastSuccessMs = nowMs,
                lastErrorMessage = null,
            ),
            shouldNotify = notify,
            notifyVersionCode = if (notify) resolved.manifest.versionCode else lastNotifiedVersionCode,
            updatedCacheJson = encoded,
            consecutiveFailures = 0,
            nextRetryAfterMs = 0L,
        )
    }
}
