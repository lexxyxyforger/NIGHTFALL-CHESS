package com.nightfall.chess.core.update

import com.nightfall.chess.core.settings.SettingsCodec
import java.net.URI
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/**
 * Security, validation, and cryptographic helpers for the GitHub Update Center.
 *
 * Important architectural note:
 * SHA-256 verification against metadata fetched over the same HTTPS channel detects
 * accidental transfer corruption, while true publisher authenticity for metadata rests
 * on repository ownership controls and optional asymmetric manifest signing plus Android's
 * package signing certificate continuity check at install time.
 */
object UpdateSecurity {
    private val sha256Regex = Regex("^[a-fA-F0-9]{64}$")

    /**
     * Optional SPKI DER Base64 ECDSA P-256 public key for offline signature checks of update.json.
     * Keep the corresponding private signing key outside the source repository.
     */
    @Volatile
    var pinnedManifestPublicKeyBase64: String? = null

    fun isAllowedUrl(rawUrl: String, kind: UpdateUrlKind): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (!uri.userInfo.isNullOrEmpty()) return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path ?: return false
        if (path.contains("..")) return false

        return when (kind) {
            UpdateUrlKind.RELEASE_API ->
                host == "api.github.com" &&
                    path.startsWith("/repos/${UpdateSourceConfig.GITHUB_OWNER}/${UpdateSourceConfig.GITHUB_REPO}/")
            UpdateUrlKind.MANIFEST_RAW ->
                host == "raw.githubusercontent.com" &&
                    path.startsWith("/${UpdateSourceConfig.GITHUB_OWNER}/${UpdateSourceConfig.GITHUB_REPO}/")
            UpdateUrlKind.RELEASE_HTML ->
                host == "github.com" &&
                    path.startsWith("/${UpdateSourceConfig.GITHUB_OWNER}/${UpdateSourceConfig.GITHUB_REPO}/releases")
            UpdateUrlKind.APK_DOWNLOAD ->
                host == "github.com" &&
                    path.startsWith("/${UpdateSourceConfig.GITHUB_OWNER}/${UpdateSourceConfig.GITHUB_REPO}/releases/download/") &&
                    path.endsWith(".apk", ignoreCase = true)
        }
    }

    fun isValidSha256Hex(raw: String?): Boolean =
        raw != null && sha256Regex.matches(raw.trim())

    fun normalizeVersionLabel(tag: String): String =
        tag.trim().removePrefix("v").removePrefix("V")

    fun isUpdateNewer(candidateVersionCode: Long, installedVersionCode: Long): Boolean =
        candidateVersionCode > 0L && candidateVersionCode > installedVersionCode

    fun parseAndValidateManifest(
        rawJson: String,
        expectedAppId: String = UpdateSourceConfig.APPLICATION_ID,
    ): Result<UpdateManifest> =
        runCatching {
            val root = SettingsCodec.parseJson(rawJson) as? Map<*, *>
                ?: error("Update manifest must be a JSON object")

            val schema = (root["schemaVersion"] as? Number)?.toInt()
                ?: error("Missing schemaVersion")
            require(schema == UpdateSourceConfig.SCHEMA_VERSION) {
                "Unsupported manifest schemaVersion=$schema"
            }

            val appId = (root["applicationId"] as? String)?.trim().orEmpty()
            require(appId == expectedAppId) {
                "Manifest applicationId '$appId' does not match '$expectedAppId'"
            }

            val versionName = (root["versionName"] as? String)?.trim().orEmpty()
            require(versionName.isNotEmpty()) { "Manifest versionName is blank" }

            val versionCode = (root["versionCode"] as? Number)?.toLong() ?: -1L
            require(versionCode > 0L) { "Manifest versionCode must be positive" }

            val mandatory = root["mandatory"] as? Boolean ?: false
            val minSupported = (root["minimumSupportedVersion"] as? Number)?.toLong() ?: 1L
            require(minSupported > 0L) { "minimumSupportedVersion must be positive" }

            val title = (root["title"] as? String)?.trim().orEmpty()
            require(title.isNotEmpty()) { "Manifest title is blank" }

            val notesRaw = root["releaseNotes"] as? List<*> ?: emptyList<Any?>()
            val notes = notesRaw.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }

            val apkUrl = (root["apkUrl"] as? String)?.trim().orEmpty()
            require(isAllowedUrl(apkUrl, UpdateUrlKind.APK_DOWNLOAD)) {
                "Rejected untrusted or non-GitHub apkUrl"
            }

            val releaseUrl = (root["releaseUrl"] as? String)?.trim().orEmpty()
            require(isAllowedUrl(releaseUrl, UpdateUrlKind.RELEASE_HTML)) {
                "Rejected untrusted releaseUrl"
            }

            val apkSha256 = (root["apkSha256"] as? String)?.trim()?.lowercase().orEmpty()
            require(isValidSha256Hex(apkSha256)) {
                "Invalid or placeholder apkSha256 checksum"
            }

            val sizeBytes = (root["apkSizeBytes"] as? Number)?.toLong()?.takeIf { it > 0L }
            val publishedAt = (root["publishedAt"] as? String)?.trim().orEmpty()
            val signature = (root["signatureBase64"] as? String)?.trim()?.takeIf { it.isNotEmpty() }

            UpdateManifest(
                schemaVersion = schema,
                applicationId = appId,
                versionName = versionName,
                versionCode = versionCode,
                mandatory = mandatory,
                minimumSupportedVersion = minSupported,
                title = title,
                releaseNotes = notes,
                apkUrl = apkUrl,
                releaseUrl = releaseUrl,
                apkSha256 = apkSha256,
                apkSizeBytes = sizeBytes,
                publishedAt = publishedAt,
                manifestSignature = signature,
            )
        }

    fun parseGitHubRelease(rawJson: String): Result<GitHubReleaseInfo> =
        runCatching {
            val root = SettingsCodec.parseJson(rawJson) as? Map<*, *>
                ?: error("GitHub release payload must be a JSON object")
            parseReleaseMap(root, requireStable = true)
        }

    fun parseReleaseHistory(rawJson: String): Result<List<ReleaseHistoryEntry>> =
        runCatching {
            val arr = SettingsCodec.parseJson(rawJson) as? List<*>
                ?: error("GitHub releases payload must be a JSON array")
            arr.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                runCatching { parseReleaseMap(map, requireStable = false) }.getOrNull()?.let { rel ->
                    if (rel.draft) return@mapNotNull null
                    ReleaseHistoryEntry(
                        releaseId = rel.releaseId,
                        tagName = rel.tagName,
                        title = rel.name.ifBlank { rel.tagName },
                        publishedAt = rel.publishedAt,
                        notes = splitNotes(rel.body),
                        htmlUrl = rel.htmlUrl,
                        apkName = rel.apkAssetName.takeIf { it.isNotBlank() },
                        apkDownloadUrl = rel.apkDownloadUrl.takeIf { it.isNotBlank() },
                        apkSizeBytes = rel.apkSizeBytes.takeIf { it > 0L },
                        apkDigestSha256 = rel.apkDigestSha256,
                    )
                }
            }
        }

    private fun parseReleaseMap(root: Map<*, *>, requireStable: Boolean): GitHubReleaseInfo {
        val draft = root["draft"] as? Boolean ?: false
        val prerelease = root["prerelease"] as? Boolean ?: false
        if (requireStable) {
            require(!draft) { "Draft GitHub releases are ignored" }
            require(!prerelease) { "Prerelease versions are ignored on stable track" }
        }

        val id = (root["id"] as? Number)?.toLong() ?: 0L
        val tagName = (root["tag_name"] as? String)?.trim().orEmpty()
        require(tagName.isNotEmpty()) { "GitHub release missing tag_name" }
        val name = (root["name"] as? String)?.trim().orEmpty().ifEmpty { "NIGHTFALL CHESS $tagName" }
        val body = (root["body"] as? String)?.trim().orEmpty()
        val publishedAt = (root["published_at"] as? String)?.trim().orEmpty()
        val htmlUrl = (root["html_url"] as? String)?.trim().orEmpty()
        require(isAllowedUrl(htmlUrl, UpdateUrlKind.RELEASE_HTML)) {
            "GitHub release html_url is outside allowed repository"
        }

        val assets = root["assets"] as? List<*> ?: emptyList<Any?>()
        val apkAssets = assets.mapNotNull { it as? Map<*, *> }.filter { asset ->
            val assetName = (asset["name"] as? String)?.trim().orEmpty()
            val url = (asset["browser_download_url"] as? String)?.trim().orEmpty()
            assetName.endsWith(".apk", ignoreCase = true) && isAllowedUrl(url, UpdateUrlKind.APK_DOWNLOAD)
        }

        val preferredApk =
            apkAssets.firstOrNull { (it["name"] as? String).equals(UpdateSourceConfig.EXPECTED_APK_NAME, ignoreCase = true) }
                ?: apkAssets.firstOrNull()

        if (requireStable) {
            requireNotNull(preferredApk) { "Latest GitHub release contains no valid APK asset" }
        }

        val apkName = (preferredApk?.get("name") as? String)?.trim().orEmpty()
        val apkUrl = (preferredApk?.get("browser_download_url") as? String)?.trim().orEmpty()
        val apkSize = (preferredApk?.get("size") as? Number)?.toLong() ?: 0L
        if (requireStable) {
            require(apkSize > 0L) { "APK asset reported invalid size" }
        }
        val rawDigest = (preferredApk?.get("digest") as? String)?.trim().orEmpty()
        val parsedDigest =
            rawDigest.removePrefix("sha256:").lowercase().takeIf { isValidSha256Hex(it) }

        return GitHubReleaseInfo(
            releaseId = id,
            tagName = tagName,
            name = name,
            body = body,
            publishedAt = publishedAt,
            htmlUrl = htmlUrl,
            apkAssetName = apkName,
            apkDownloadUrl = apkUrl,
            apkSizeBytes = apkSize,
            apkDigestSha256 = parsedDigest,
            prerelease = prerelease,
            draft = draft,
        )
    }

    fun crossValidateManifestAgainstRelease(
        manifest: UpdateManifest,
        release: GitHubReleaseInfo,
        fetchedAtMs: Long,
    ): Result<ResolvedUpdateInfo> =
        runCatching {
            require(manifest.apkUrl == release.apkDownloadUrl) {
                "Manifest apkUrl does not match GitHub release asset URL"
            }
            require(manifest.releaseUrl == release.htmlUrl) {
                "Manifest releaseUrl does not match GitHub release URL"
            }

            val normTag = normalizeVersionLabel(release.tagName)
            val normManifestVer = normalizeVersionLabel(manifest.versionName)
            require(normTag == normManifestVer) {
                "Manifest versionName '$normManifestVer' disagrees with release tag '$normTag'"
            }

            if (release.apkDigestSha256 != null) {
                require(manifest.apkSha256.equals(release.apkDigestSha256, ignoreCase = true)) {
                    "Manifest apkSha256 disagrees with GitHub Release asset SHA-256"
                }
            }

            val sigResult = verifyManifestSignature(manifest)
            if (sigResult == false) {
                error("Manifest cryptographic signature verification failed")
            }

            ResolvedUpdateInfo(
                manifest = manifest,
                release = release,
                crossVerifiedWithRelease = true,
                signatureVerified = sigResult,
                effectiveApkSizeBytes = release.apkSizeBytes,
                effectiveApkName = release.apkAssetName,
                fetchedAtMs = fetchedAtMs,
            )
        }

    /**
     * Verifies optional ECDSA P-256 signature of canonical manifest fields.
     * Returns null when no public key is pinned, true on valid signature, false on invalid signature.
     */
    fun verifyManifestSignature(
        manifest: UpdateManifest,
        publicKeyBase64: String? = pinnedManifestPublicKeyBase64,
    ): Boolean? {
        val keyB64 = publicKeyBase64?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val sigB64 = manifest.manifestSignature?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        return runCatching {
            val decoder = Base64.getDecoder()
            val keyBytes = decoder.decode(keyB64)
            val sigBytes = decoder.decode(sigB64)
            val pubKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(keyBytes))
            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(pubKey)
            verifier.update(canonicalSigningPayload(manifest).toByteArray(Charsets.UTF_8))
            verifier.verify(sigBytes)
        }.getOrDefault(false)
    }

    fun canonicalSigningPayload(manifest: UpdateManifest): String =
        "${manifest.applicationId}|${manifest.versionCode}|${manifest.versionName}|${manifest.apkSha256.lowercase()}|${manifest.apkUrl}|${manifest.mandatory}"

    fun verifyApkPackageCompatibility(
        candidatePackageName: String?,
        candidateVersionCode: Long,
        installedVersionCode: Long,
        candidateCertSha256s: Set<String>,
        installedCertSha256s: Set<String>,
        expectedPackageName: String = UpdateSourceConfig.APPLICATION_ID,
    ): Result<Unit> =
        runCatching {
            require(candidatePackageName == expectedPackageName) {
                "APK package '$candidatePackageName' does not match '$expectedPackageName'"
            }
            require(isUpdateNewer(candidateVersionCode, installedVersionCode)) {
                "APK versionCode ($candidateVersionCode) is not newer than installed ($installedVersionCode); downgrade blocked"
            }
            require(installedCertSha256s.isNotEmpty()) {
                "Unable to inspect installed app signing certificate"
            }
            require(candidateCertSha256s.isNotEmpty()) {
                "Downloaded APK contains no readable signing certificate"
            }
            val matches = candidateCertSha256s.any { cert -> installedCertSha256s.any { it.equals(cert, ignoreCase = true) } }
            require(matches) {
                "APK signing certificate mismatch — aborting installation to protect user data"
            }
        }

    fun encodeResolvedUpdate(info: ResolvedUpdateInfo): String {
        val m = info.manifest
        val notesJson = m.releaseNotes.joinToString(prefix = "[", postfix = "]", separator = ",") {
            "\"${SettingsCodec.escapeJson(it)}\""
        }
        val rel = info.release
        return buildString {
            append('{')
            append("\"schemaVersion\":").append(m.schemaVersion).append(',')
            append("\"applicationId\":\"").append(SettingsCodec.escapeJson(m.applicationId)).append("\",")
            append("\"versionName\":\"").append(SettingsCodec.escapeJson(m.versionName)).append("\",")
            append("\"versionCode\":").append(m.versionCode).append(',')
            append("\"mandatory\":").append(m.mandatory).append(',')
            append("\"minimumSupportedVersion\":").append(m.minimumSupportedVersion).append(',')
            append("\"title\":\"").append(SettingsCodec.escapeJson(m.title)).append("\",")
            append("\"releaseNotes\":").append(notesJson).append(',')
            append("\"apkUrl\":\"").append(SettingsCodec.escapeJson(m.apkUrl)).append("\",")
            append("\"releaseUrl\":\"").append(SettingsCodec.escapeJson(m.releaseUrl)).append("\",")
            append("\"apkSha256\":\"").append(SettingsCodec.escapeJson(m.apkSha256)).append("\",")
            append("\"apkSizeBytes\":").append(info.effectiveApkSizeBytes).append(',')
            append("\"publishedAt\":\"").append(SettingsCodec.escapeJson(m.publishedAt)).append("\",")
            append("\"crossVerified\":").append(info.crossVerifiedWithRelease).append(',')
            append("\"fetchedAtMs\":").append(info.fetchedAtMs).append(',')
            append("\"apkAssetName\":\"").append(SettingsCodec.escapeJson(info.effectiveApkName)).append("\",")
            append("\"releaseTag\":\"").append(SettingsCodec.escapeJson(rel?.tagName.orEmpty())).append("\"")
            append('}')
        }
    }

    fun decodeCachedResolvedUpdate(rawJson: String): Result<ResolvedUpdateInfo> =
        runCatching {
            val manifest = parseAndValidateManifest(rawJson).getOrThrow()
            val root = SettingsCodec.parseJson(rawJson) as? Map<*, *> ?: error("Invalid cache object")
            val size = (root["apkSizeBytes"] as? Number)?.toLong() ?: manifest.apkSizeBytes ?: 0L
            val crossVerified = root["crossVerified"] as? Boolean ?: false
            val fetchedAtMs = (root["fetchedAtMs"] as? Number)?.toLong() ?: 0L
            val assetName = (root["apkAssetName"] as? String)?.takeIf { it.isNotBlank() } ?: UpdateSourceConfig.EXPECTED_APK_NAME
            ResolvedUpdateInfo(
                manifest = manifest,
                release = null,
                crossVerifiedWithRelease = crossVerified,
                signatureVerified = verifyManifestSignature(manifest),
                effectiveApkSizeBytes = size,
                effectiveApkName = assetName,
                fetchedAtMs = fetchedAtMs,
            )
        }

    fun splitNotes(markdownBody: String): List<String> =
        markdownBody
            .lines()
            .map { it.trim().removePrefix("- ").removePrefix("* ").removePrefix("• ").trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .take(12)
}
