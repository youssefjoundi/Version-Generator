package ma.pcard.versiongenerator.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ma.pcard.versiongenerator.model.GitHubAsset
import ma.pcard.versiongenerator.model.GitHubRelease
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

import java.util.Properties

object GitHubService {
    private val properties = Properties().apply {
        // 1. Try to load from external file (highest priority - allows overrides)
        var configFile = File("config.properties")
        if (!configFile.exists()) {
            val parentFile = File("../config.properties")
            if (parentFile.exists()) {
                configFile = parentFile
            }
        }

        if (configFile.exists()) {
            println("[DEBUG_LOG] GitHubService: Loading from file: ${configFile.absolutePath}")
            configFile.inputStream().use { load(it) }
            println("[DEBUG_LOG] GitHubService: Loaded properties from file successfully")
        } else {
            // 2. Try to load from resources (bundled with the app distribution)
            println("[DEBUG_LOG] GitHubService: External file not found, checking resources...")
            val resourceStream = GitHubService::class.java.classLoader.getResourceAsStream("config.properties")
            if (resourceStream != null) {
                resourceStream.use { load(it) }
                println("[DEBUG_LOG] GitHubService: Loaded properties from resources successfully")
            } else {
                println("[DEBUG_LOG] GitHubService: config.properties NOT FOUND in file or resources")
            }
        }
    }

    private val TOKEN = properties.getProperty("github.token", "")
    val OWNER: String = properties.getProperty("github.owner", "youssefjoundi")
    val REPO: String = properties.getProperty("github.repo", "Version-Generator")
    private val API_URL = "https://api.github.com/repos/$OWNER/$REPO"

    suspend fun getReleases(): List<GitHubRelease> = withContext(Dispatchers.IO) {
        val url = URL("$API_URL/releases")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.setRequestProperty("Authorization", "token $TOKEN")
        conn.setRequestProperty("Accept", "application/vnd.github.v3+json")

        if (conn.responseCode !in 200..299) {
            val error = conn.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
            throw Exception("Failed to fetch releases: ${conn.responseCode} - $error")
        }

        val response = conn.inputStream.bufferedReader().readText()
        parseReleases(response)
    }

    suspend fun createRelease(tag: String, title: String, notes: String): Pair<String, String> = withContext(Dispatchers.IO) {
        val url = URL("$API_URL/releases")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Authorization", "token $TOKEN")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/vnd.github.v3+json")
        conn.doOutput = true

        val json = """
            {
              "tag_name": "${escapeJson(tag)}",
              "name": "${escapeJson(title)}",
              "body": "${escapeJson(notes)}",
              "draft": false,
              "prerelease": false
            }
        """.trimIndent()

        conn.outputStream.use { it.write(json.toByteArray()) }

        if (conn.responseCode !in 200..299) {
            val error = conn.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
            throw Exception("Failed to create release: ${conn.responseCode} - $error")
        }

        val response = conn.inputStream.bufferedReader().readText()
        val uploadUrl = response.substringAfter("\"upload_url\":\"").substringBefore("\"").substringBefore("{")
        val id = response.substringAfter("\"id\":").substringBefore(",")
        Pair(uploadUrl, id)
    }

    suspend fun uploadAsset(uploadUrl: String, file: File) = withContext(Dispatchers.IO) {
        val urlWithParams = URL("$uploadUrl?name=${file.name}")
        val conn = urlWithParams.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Authorization", "token $TOKEN")
        conn.setRequestProperty("Content-Type", "application/vnd.android.package-archive")
        conn.setRequestProperty("Accept", "application/vnd.github.v3+json")
        conn.doOutput = true
        conn.setFixedLengthStreamingMode(file.length())

        file.inputStream().use { input ->
            conn.outputStream.use { output ->
                input.copyTo(output)
            }
        }

        if (conn.responseCode !in 200..299) {
            val error = conn.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
            throw Exception("Failed to upload asset: ${conn.responseCode} - $error")
        }
    }

    private fun parseReleases(json: String): List<GitHubRelease> {
        val releases = mutableListOf<GitHubRelease>()
        var remaining = json.trim()
        if (remaining.startsWith("[")) {
            remaining = remaining.substring(1, remaining.length - 1)
        }
        
        // Very basic manual parsing for demonstration, normally would use a JSON library
        val releaseBlocks = splitJsonArray(remaining)
        for (block in releaseBlocks) {
            val id = block.substringAfter("\"id\":").substringBefore(",").toLong()
            val tagName = block.substringAfter("\"tag_name\":\"").substringBefore("\"")
            val name = block.substringAfter("\"name\":\"").substringBefore("\"")
            val body = block.substringAfter("\"body\":\"").substringBefore("\"").replace("\\n", "\n")
            val htmlUrl = block.substringAfter("\"html_url\":\"").substringBefore("\"")
            val createdAt = block.substringAfter("\"created_at\":\"").substringBefore("\"")
            
            val assetsJson = block.substringAfter("\"assets\":[").substringBefore("]")
            val assetBlocks = splitJsonArray(assetsJson)
            val assets = assetBlocks.filter { it.isNotBlank() }.map { assetBlock ->
                GitHubAsset(
                    id = assetBlock.substringAfter("\"id\":").substringBefore(",").toLong(),
                    name = assetBlock.substringAfter("\"name\":\"").substringBefore("\""),
                    browserDownloadUrl = assetBlock.substringAfter("\"browser_download_url\":\"").substringBefore("\""),
                    size = assetBlock.substringAfter("\"size\":").substringBefore(",").toLong()
                )
            }
            
            releases.add(GitHubRelease(id, tagName, name, body, htmlUrl, createdAt, assets))
        }
        return releases
    }

    private fun splitJsonArray(json: String): List<String> {
        val result = mutableListOf<String>()
        var depth = 0
        var start = 0
        var inQuote = false
        for (i in json.indices) {
            val c = json[i]
            if (c == '\"' && (i == 0 || json[i-1] != '\\')) inQuote = !inQuote
            if (!inQuote) {
                if (c == '{' || c == '[') depth++
                if (c == '}' || c == ']') depth--
                if (c == ',' && depth == 0) {
                    result.add(json.substring(start, i).trim())
                    start = i + 1
                }
            }
        }
        if (start < json.length) {
            result.add(json.substring(start).trim())
        }
        return result
    }

    private fun escapeJson(value: String): String {
        return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
