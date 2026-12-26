package com.nightfall.chess.data.update

import com.nightfall.chess.core.update.ApiFetchResult
import com.nightfall.chess.core.update.UpdateSourceConfig
import com.nightfall.chess.core.update.UpdateTransport
import com.nightfall.chess.core.update.UpdateSecurity
import com.nightfall.chess.core.update.UpdateUrlKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal HTTPS-only GitHub REST + Raw manifest client using HttpURLConnection.
 * Strictly validates destination hosts and enforces short timeouts so offline usage never stalls.
 */
class GitHubReleaseApi : UpdateTransport {
    override suspend fun fetchLatestReleaseJson(): ApiFetchResult =
        getJson(UpdateSourceConfig.LATEST_RELEASE_API_URL, UpdateUrlKind.RELEASE_API)

    override suspend fun fetchManifestJson(): ApiFetchResult =
        getJson(UpdateSourceConfig.CANONICAL_MANIFEST_URL, UpdateUrlKind.MANIFEST_RAW)

    override suspend fun fetchReleasesHistoryJson(): ApiFetchResult =
        getJson(UpdateSourceConfig.RELEASES_LIST_API_URL, UpdateUrlKind.RELEASE_API)

    private suspend fun getJson(urlStr: String, kind: UpdateUrlKind): ApiFetchResult =
        withContext(Dispatchers.IO) {
            if (!UpdateSecurity.isAllowedUrl(urlStr, kind)) {
                return@withContext ApiFetchResult.NetworkFailure("Blocked untrusted URL: $urlStr")
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "NightfallChess-Android-Updater")
                }
                val code = conn.responseCode
                val remaining = conn.getHeaderField("X-RateLimit-Remaining")?.toIntOrNull()
                val resetEpoch = conn.getHeaderField("X-RateLimit-Reset")?.toLongOrNull()
                val retryAfter = conn.getHeaderField("Retry-After")?.toLongOrNull()

                if (code == 429 || (code == 403 && remaining == 0)) {
                    return@withContext ApiFetchResult.RateLimited(resetEpoch, retryAfter)
                }
                if (code !in 200..299) {
                    val err = conn.errorStream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText().take(240) } }
                        .orEmpty()
                    return@withContext ApiFetchResult.HttpError(code, err.ifBlank { conn.responseMessage ?: "HTTP $code" })
                }

                val body = conn.inputStream.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        reader.readText()
                    }
                }
                ApiFetchResult.Success(body)
            } catch (t: Throwable) {
                ApiFetchResult.NetworkFailure(t.message ?: t::class.java.simpleName)
            } finally {
                conn?.disconnect()
            }
        }
}
