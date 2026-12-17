package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class AppUpdateInfo(
    val source: String,
    val githubRepo: String,
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val releaseNotes: String,
    val isNewer: Boolean
)

data class AppUpdateUiState(
    val installedVersionCode: Int = BuildConfig.VERSION_CODE,
    val installedVersionName: String = BuildConfig.VERSION_NAME,
    val configuredGithubRepo: String = BuildConfig.DEFAULT_GITHUB_REPO,
    val isChecking: Boolean = false,
    val availableUpdate: AppUpdateInfo? = null,
    val latestKnownVersionName: String = "",
    val latestKnownUrl: String = "",
    val statusMessage: String = "",
    val lastCheckedLabel: String = ""
)

object AppUpdateChecker {

    private val githubRepoRegex = Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$")
    private val buildCodeRegex = Regex("compilaci[oó]n\\s+(\\d+)", RegexOption.IGNORE_CASE)

    fun normalizeGithubRepo(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val withoutHost = trimmed
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
            .removeSuffix(".git")
        val parts = withoutHost.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return ""
        val candidate = "${parts[0]}/${parts[1]}"
        return if (isValidGithubRepo(candidate)) candidate else ""
    }

    fun isValidGithubRepo(repo: String): Boolean {
        return repo.length in 3..120 && githubRepoRegex.matches(repo)
    }

    fun isSafeHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.length in 12..500 &&
            trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.any { it.isWhitespace() }
    }

    fun parseVersionSegments(version: String): List<Int> {
        val clean = version.trim().removePrefix("v").removePrefix("V")
        if (clean.isEmpty()) return emptyList()
        val numericPart = clean.substringBefore('-').substringBefore('+')
        return numericPart.split('.')
            .mapNotNull { seg ->
                val digits = seg.takeWhile { it.isDigit() }
                digits.toIntOrNull()
            }
    }

    fun isRemoteVersionNewer(
        currentCode: Int,
        currentName: String,
        remoteCode: Int,
        remoteName: String
    ): Boolean {
        val currentSegs = parseVersionSegments(currentName)
        val remoteSegs = parseVersionSegments(remoteName)
        if (currentSegs.isNotEmpty() && remoteSegs.isNotEmpty()) {
            val maxLen = maxOf(currentSegs.size, remoteSegs.size)
            for (i in 0 until maxLen) {
                val c = currentSegs.getOrElse(i) { 0 }
                val r = remoteSegs.getOrElse(i) { 0 }
                if (r > c) return true
                if (r < c) return false
            }
        }
        return remoteCode > 0 && remoteCode > currentCode
    }

    fun parseGithubReleaseJson(
        jsonText: String,
        currentCode: Int,
        currentName: String,
        repo: String
    ): AppUpdateInfo? {
        return runCatching {
            val obj = JSONObject(jsonText)
            val tagName = obj.optString("tag_name", "").trim()
            val releaseName = obj.optString("name", "").trim()
            val rawVersion = tagName.ifBlank { releaseName }.removePrefix("v").removePrefix("V").trim()
            if (rawVersion.isBlank()) return@runCatching null

            val body = obj.optString("body", "").trim().take(800)
            val parsedCode = buildCodeRegex.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            val htmlUrl = obj.optString("html_url", "").trim().takeIf { isSafeHttpsUrl(it) } ?: ""

            var apkDownloadUrl = ""
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) && isSafeHttpsUrl(url)) {
                        apkDownloadUrl = url
                        break
                    }
                }
            }

            val resolvedDownloadUrl = apkDownloadUrl.ifBlank { htmlUrl }
            if (!isSafeHttpsUrl(resolvedDownloadUrl)) return@runCatching null

            AppUpdateInfo(
                source = "GitHub",
                githubRepo = repo,
                versionCode = parsedCode,
                versionName = rawVersion,
                downloadUrl = resolvedDownloadUrl,
                releasePageUrl = htmlUrl.ifBlank { resolvedDownloadUrl },
                releaseNotes = body.ifBlank { "Nueva versión lista para descargar e instalar." },
                isNewer = isRemoteVersionNewer(currentCode, currentName, parsedCode, rawVersion)
            )
        }.getOrNull()
    }

    suspend fun fetchLatestFromGithub(
        rawRepo: String,
        currentCode: Int = BuildConfig.VERSION_CODE,
        currentName: String = BuildConfig.VERSION_NAME
    ): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        val normRepo = normalizeGithubRepo(rawRepo)
        if (normRepo.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Repositorio de GitHub inválido (usa formato usuario/repositorio)."))
        }
        var connection: HttpsURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$normRepo/releases/latest")
            connection = (url.openConnection() as HttpsURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MundoCurioso-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = connection.responseCode
            if (code == 404) {
                return@withContext Result.failure(IllegalStateException("Aún no hay una versión publicada en Releases para $normRepo."))
            }
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("GitHub respondió con código $code."))
            }
            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val info = parseGithubReleaseJson(responseText, currentCode, currentName, normRepo)
                ?: return@withContext Result.failure(IllegalStateException("No se encontró un APK ni enlace válido en el último Release de GitHub."))
            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
