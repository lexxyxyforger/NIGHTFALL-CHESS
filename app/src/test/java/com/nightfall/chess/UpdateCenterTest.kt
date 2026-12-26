package com.nightfall.chess

import com.nightfall.chess.core.update.ApiFetchResult
import com.nightfall.chess.core.update.UpdateChecker
import com.nightfall.chess.core.update.UpdateSecurity
import com.nightfall.chess.core.update.UpdateSourceConfig
import com.nightfall.chess.core.update.UpdateStatus
import com.nightfall.chess.core.update.UpdateTransport
import com.nightfall.chess.core.update.UpdateUrlKind
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class UpdateCenterTest {
    private val validSha = "a".repeat(64)
    private val validApkUrl =
        "https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/download/v4.1.0/nightfall-chess.apk"
    private val validReleaseUrl =
        "https://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/tag/v4.1.0"

    private fun manifestJson(
        schemaVersion: Int = 1,
        appId: String = UpdateSourceConfig.APPLICATION_ID,
        versionName: String = "4.1.0",
        versionCode: Long = 7L,
        mandatory: Boolean = false,
        minSupported: Long = 4L,
        apkUrl: String = validApkUrl,
        releaseUrl: String = validReleaseUrl,
        sha: String = validSha,
        sig: String? = null,
    ): String {
        val sigLine = if (sig != null) ""","signatureBase64":"$sig"""" else ""
        return """
            {
              "schemaVersion": $schemaVersion,
              "applicationId": "$appId",
              "versionName": "$versionName",
              "versionCode": $versionCode,
              "mandatory": $mandatory,
              "minimumSupportedVersion": $minSupported,
              "title": "NIGHTFALL CHESS $versionName",
              "releaseNotes": ["Stockfish improvements", "UI polish"],
              "apkUrl": "$apkUrl",
              "releaseUrl": "$releaseUrl",
              "apkSha256": "$sha",
              "publishedAt": "2026-12-26T12:00:00Z"
              $sigLine
            }
        """.trimIndent()
    }

    private fun releaseJson(
        tag: String = "v4.1.0",
        apkUrl: String = validApkUrl,
        htmlUrl: String = validReleaseUrl,
        size: Long = 71_000_000L,
        digest: String? = "sha256:$validSha",
        draft: Boolean = false,
        prerelease: Boolean = false,
    ): String {
        val digestField = if (digest != null) ""","digest":"$digest"""" else ""
        return """
            {
              "id": 9001,
              "tag_name": "$tag",
              "name": "NIGHTFALL CHESS $tag",
              "body": "- Bug fixes",
              "draft": $draft,
              "prerelease": $prerelease,
              "published_at": "2026-12-26T12:00:00Z",
              "html_url": "$htmlUrl",
              "assets": [
                {
                  "name": "nightfall-chess.apk",
                  "size": $size,
                  "browser_download_url": "$apkUrl"
                  $digestField
                }
              ]
            }
        """.trimIndent()
    }

    private class FakeTransport(
        var releaseResult: ApiFetchResult,
        var manifestResult: ApiFetchResult,
        var historyResult: ApiFetchResult = ApiFetchResult.Success("[]"),
    ) : UpdateTransport {
        override suspend fun fetchLatestReleaseJson(): ApiFetchResult = releaseResult
        override suspend fun fetchManifestJson(): ApiFetchResult = manifestResult
        override suspend fun fetchReleasesHistoryJson(): ApiFetchResult = historyResult
    }

    @Test
    fun versionComparisonUsesNumericVersionCodeAndNotAlphabeticalVersionName() {
        assertTrue(UpdateSecurity.isUpdateNewer(10L, 6L))
        assertFalse(UpdateSecurity.isUpdateNewer(6L, 6L))
        assertFalse(UpdateSecurity.isUpdateNewer(5L, 6L))
        assertFalse(UpdateSecurity.isUpdateNewer(0L, 0L))
    }

    @Test
    fun evaluatesUpdateAvailableMandatoryAndUpToDateStatesAccurately() = runBlocking {
        val transport = FakeTransport(
            ApiFetchResult.Success(releaseJson()),
            ApiFetchResult.Success(manifestJson(versionCode = 7L)),
        )
        val available = UpdateChecker.evaluate(
            transport = transport,
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 10_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 6L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(UpdateStatus.UPDATE_AVAILABLE, available.uiState.status)
        assertTrue(available.uiState.hasNewerVersion)
        assertTrue(available.shouldNotify)
        assertEquals(7L, available.notifyVersionCode)
        assertNotNull(available.updatedCacheJson)

        // Same version installed -> UP_TO_DATE and no notification
        val upToDate = UpdateChecker.evaluate(
            transport = transport,
            installedVersionName = "4.1.0",
            installedVersionCode = 7L,
            isOnline = true,
            nowMs = 10_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 7L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(UpdateStatus.UP_TO_DATE, upToDate.uiState.status)
        assertFalse(upToDate.uiState.hasNewerVersion)
        assertFalse(upToDate.shouldNotify)

        // Mandatory flag triggers MANDATORY_UPDATE
        val mandatoryTransport = FakeTransport(
            ApiFetchResult.Success(releaseJson()),
            ApiFetchResult.Success(manifestJson(versionCode = 7L, mandatory = true)),
        )
        val mandatory = UpdateChecker.evaluate(
            transport = mandatoryTransport,
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 10_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 6L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(UpdateStatus.MANDATORY_UPDATE, mandatory.uiState.status)
        assertTrue(mandatory.uiState.mandatoryWarning)
    }

    @Test
    fun offlinePreservesCachedMetadataAndReconnectResumesDetection() = runBlocking {
        val onlineTransport = FakeTransport(
            ApiFetchResult.Success(releaseJson()),
            ApiFetchResult.Success(manifestJson(versionCode = 7L)),
        )
        val firstOnline = UpdateChecker.evaluate(
            transport = onlineTransport,
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 10_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 0L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        val cache = firstOnline.updatedCacheJson!!

        // Now offline -> preserves cached metadata cleanly
        val offlineRes = UpdateChecker.evaluate(
            transport = FakeTransport(ApiFetchResult.NetworkFailure("offline"), ApiFetchResult.NetworkFailure("offline")),
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = false,
            nowMs = 10_100_000L,
            intervalHours = 12,
            forceManual = false,
            lastSuccessMs = 10_000_000L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = cache,
            lastNotifiedVersionCode = 7L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(UpdateStatus.OFFLINE, offlineRes.uiState.status)
        assertEquals("4.1.0", offlineRes.uiState.availableUpdate?.manifest?.versionName)
        assertFalse(offlineRes.shouldNotify)

        // Connectivity restored beyond interval -> re-evaluates cleanly
        val reconRes = UpdateChecker.evaluate(
            transport = onlineTransport,
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 10_000_000L + 13 * 3_600_000L,
            intervalHours = 12,
            forceManual = false,
            lastSuccessMs = 10_000_000L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = cache,
            lastNotifiedVersionCode = 7L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertFalse(reconRes.skippedDueToThrottle)
        assertEquals(UpdateStatus.UPDATE_AVAILABLE, reconRes.uiState.status)
    }

    @Test
    fun securityRejectsMalformedManifestWrongAppIdBadUrlsAndBadSha256() {
        assertTrue(UpdateSecurity.parseAndValidateManifest("{invalid").isFailure)
        assertTrue(UpdateSecurity.parseAndValidateManifest(manifestJson(schemaVersion = 99)).isFailure)
        assertTrue(UpdateSecurity.parseAndValidateManifest(manifestJson(appId = "com.fake.chess")).isFailure)
        assertTrue(UpdateSecurity.parseAndValidateManifest(manifestJson(apkUrl = "https://evil.example.com/app.apk")).isFailure)
        assertTrue(UpdateSecurity.parseAndValidateManifest(manifestJson(apkUrl = "http://github.com/lexxyxyforger/NIGHTFALL-CHESS/releases/download/v4.1.0/a.apk")).isFailure)
        assertTrue(UpdateSecurity.parseAndValidateManifest(manifestJson(sha = "REPLACE_WITH_REAL_SHA256")).isFailure)
        assertFalse(UpdateSecurity.isAllowedUrl("https://github.com/otheruser/NIGHTFALL-CHESS/releases/download/v1/a.apk", UpdateUrlKind.APK_DOWNLOAD))

        val rel = UpdateSecurity.parseGitHubRelease(releaseJson(digest = "sha256:${"b".repeat(64)}")).getOrThrow()
        val man = UpdateSecurity.parseAndValidateManifest(manifestJson(sha = validSha)).getOrThrow()
        assertTrue(UpdateSecurity.crossValidateManifestAgainstRelease(man, rel, 1L).isFailure)
    }

    @Test
    fun apiErrorsAndRateLimitsTriggerExponentialBackoffAndProtectCache() = runBlocking {
        val rateLimited = UpdateChecker.evaluate(
            transport = FakeTransport(
                ApiFetchResult.RateLimited(resetEpochSec = 1_800_000_000L, retryAfterSec = 120L),
                ApiFetchResult.Success(manifestJson()),
            ),
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 5_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 0,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 0L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(UpdateStatus.FAILED, rateLimited.uiState.status)
        assertEquals(1, rateLimited.consecutiveFailures)
        assertEquals(1_800_000_000L, rateLimited.uiState.rateLimitResetEpochSec)
        assertEquals(5_000_000L + 120_000L, rateLimited.nextRetryAfterMs)

        val httpErr = UpdateChecker.evaluate(
            transport = FakeTransport(
                ApiFetchResult.HttpError(500, "Internal Server Error"),
                ApiFetchResult.Success(manifestJson()),
            ),
            installedVersionName = "4.0.0",
            installedVersionCode = 6L,
            isOnline = true,
            nowMs = 5_000_000L,
            intervalHours = 12,
            forceManual = true,
            lastSuccessMs = 0L,
            nextRetryAfterMs = 0L,
            consecutiveFailures = 1,
            cachedManifestJson = "",
            lastNotifiedVersionCode = 0L,
            notificationsEnabled = true,
            permissionGranted = true,
        )
        assertEquals(2, httpErr.consecutiveFailures)
        assertTrue(httpErr.nextRetryAfterMs >= 5_000_000L + 30 * 60_000L)
    }

    @Test
    fun duplicateNotificationsDeniedPermissionsAndForegroundThrottleAreRespected() {
        assertFalse(UpdateChecker.shouldPostNotification(true, 7L, lastNotifiedVersionCode = 7L, notificationsEnabled = true, permissionGranted = true))
        assertFalse(UpdateChecker.shouldPostNotification(true, 8L, lastNotifiedVersionCode = 7L, notificationsEnabled = true, permissionGranted = false))
        assertFalse(UpdateChecker.shouldPostNotification(true, 8L, lastNotifiedVersionCode = 7L, notificationsEnabled = false, permissionGranted = true))
        assertTrue(UpdateChecker.shouldPostNotification(true, 8L, lastNotifiedVersionCode = 7L, notificationsEnabled = true, permissionGranted = true))

        assertFalse(UpdateChecker.shouldShowInAppAlert(true, 8L, dismissedVersionCode = 8L, isMatchInProgress = false))
        assertFalse(UpdateChecker.shouldShowInAppAlert(true, 8L, dismissedVersionCode = 7L, isMatchInProgress = true))
        assertTrue(UpdateChecker.shouldShowInAppAlert(true, 8L, dismissedVersionCode = 7L, isMatchInProgress = false))

        assertFalse(UpdateChecker.canRunAutoCheck(nowMs = 20_000_000L, lastSuccessMs = 19_000_000L, nextRetryAfterMs = 0L, intervalHours = 12, forceManual = false))
        assertTrue(UpdateChecker.canRunAutoCheck(nowMs = 20_000_000L, lastSuccessMs = 19_000_000L, nextRetryAfterMs = 0L, intervalHours = 12, forceManual = true))
    }

    @Test
    fun apkVerificationEnforcesPackageSignerContinuityAndOptionalEcdsaSignature() {
        val certA = setOf("11".repeat(32))
        val certB = setOf("22".repeat(32))

        assertTrue(UpdateSecurity.verifyApkPackageCompatibility("com.nightfall.chess", 7L, 6L, certA, certA).isSuccess)
        assertTrue(UpdateSecurity.verifyApkPackageCompatibility("com.other.chess", 7L, 6L, certA, certA).isFailure)
        assertTrue(UpdateSecurity.verifyApkPackageCompatibility("com.nightfall.chess", 6L, 6L, certA, certA).isFailure)
        assertTrue(UpdateSecurity.verifyApkPackageCompatibility("com.nightfall.chess", 5L, 6L, certA, certA).isFailure)
        assertTrue(UpdateSecurity.verifyApkPackageCompatibility("com.nightfall.chess", 7L, 6L, certB, certA).isFailure)

        // Optional ECDSA P-256 signature verification
        val kpg = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }
        val kp = kpg.generateKeyPair()
        val pubB64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val unsignedManifest = UpdateSecurity.parseAndValidateManifest(manifestJson()).getOrThrow()
        assertNull(UpdateSecurity.verifyManifestSignature(unsignedManifest, null))

        val signer = Signature.getInstance("SHA256withECDSA").apply {
            initSign(kp.private)
            update(UpdateSecurity.canonicalSigningPayload(unsignedManifest).toByteArray(Charsets.UTF_8))
        }
        val sigB64 = Base64.getEncoder().encodeToString(signer.sign())
        val signedManifest = unsignedManifest.copy(manifestSignature = sigB64)
        assertEquals(true, UpdateSecurity.verifyManifestSignature(signedManifest, pubB64))
        assertEquals(false, UpdateSecurity.verifyManifestSignature(signedManifest.copy(apkSha256 = "b".repeat(64)), pubB64))
    }
}
