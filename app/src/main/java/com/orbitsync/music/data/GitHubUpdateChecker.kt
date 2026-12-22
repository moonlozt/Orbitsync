package com.orbitsync.music.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val body: String,
    val formattedDate: String,
    val htmlUrl: String,
    val downloadUrl: String,
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class NoReleasesYet(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object GitHubUpdateChecker {
    const val REPO_OWNER = "moonlozt"
    const val REPO_NAME = "Orbitsync"
    const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    const val RELEASES_URL = "$REPO_URL/releases"
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    fun installedVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty().ifBlank { "1.0.0" }
    }.getOrDefault("1.0.0")

    suspend fun checkLatestRelease(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        val currentVersion = installedVersionName(context)
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Orbitsync-Android/$currentVersion")
            }
            try {
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext UpdateCheckResult.NoReleasesYet(currentVersion)
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error("GitHub returned HTTP $code")
                }
                val payload = conn.inputStream.bufferedReader().use { it.readText() }
                val root = json.parseToJsonElement(payload).jsonObject
                val tagName = root["tag_name"]?.jsonPrimitive?.content?.trim().orEmpty()
                if (tagName.isBlank()) {
                    return@withContext UpdateCheckResult.NoReleasesYet(currentVersion)
                }
                val name = root["name"]?.jsonPrimitive?.content?.trim().orEmpty().ifBlank { tagName }
                val body = root["body"]?.jsonPrimitive?.content?.trim().orEmpty()
                val publishedAt = root["published_at"]?.jsonPrimitive?.content?.trim().orEmpty()
                val htmlUrl = root["html_url"]?.jsonPrimitive?.content?.trim().orEmpty().ifBlank { RELEASES_URL }
                val apkUrl = root["assets"]?.jsonArray
                    ?.firstOrNull { asset ->
                        asset.jsonObject["name"]?.jsonPrimitive?.content?.endsWith(".apk", ignoreCase = true) == true
                    }
                    ?.jsonObject
                    ?.get("browser_download_url")
                    ?.jsonPrimitive
                    ?.content
                    ?.trim()
                    .orEmpty()
                    .ifBlank { htmlUrl }

                val info = GitHubReleaseInfo(
                    tagName = tagName,
                    title = name,
                    body = body,
                    formattedDate = formatPublishedDate(publishedAt),
                    htmlUrl = htmlUrl,
                    downloadUrl = apkUrl,
                )

                if (isNewerVersion(remoteTag = tagName, currentVersion = currentVersion)) {
                    UpdateCheckResult.UpdateAvailable(info)
                } else {
                    UpdateCheckResult.UpToDate(currentVersion)
                }
            } finally {
                conn.disconnect()
            }
        }.getOrElse { err ->
            UpdateCheckResult.Error(err.message ?: "Unable to reach GitHub")
        }
    }

    internal fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remote = parseVersionParts(remoteTag)
        val current = parseVersionParts(currentVersion)
        val maxLen = maxOf(remote.size, current.size)
        for (i in 0 until maxLen) {
            val r = remote.getOrElse(i) { 0 }
            val c = current.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return cleaned.split(".").mapNotNull { it.toIntOrNull() }.ifEmpty { listOf(0) }
    }

    private fun formatPublishedDate(iso: String): String {
        if (iso.isBlank()) return ""
        return runCatching {
            val instant = Instant.parse(iso)
            val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss", Locale.ENGLISH)
                .withZone(ZoneId.systemDefault())
            formatter.format(instant)
        }.getOrDefault(iso)
    }
}
