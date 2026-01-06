package me.dinitha.livetv.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

@Serializable
data class GitHubRelease(
    val tag_name: String,
    val assets: List<Asset> = emptyList()
) {
    @Serializable
    data class Asset(
        val name: String,
        val browser_download_url: String,
        val content_type: String? = null
    )
}

class UpdateManager(private val context: Context) {
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkLatest(owner: String, repo: String): GitHubRelease? {
        val url = "https://api.github.com/repos/$owner/$repo/releases/latest"
        return try {
            val req = Request.Builder().url(url).build()
            val resp = client.newCall(req).execute()
            val body = resp.body?.string()
            if (resp.isSuccessful && body != null) json.decodeFromString(GitHubRelease.serializer(), body) else null
        } catch (_: Exception) { null }
    }

    suspend fun downloadApk(url: String): File? {
        return try {
            val req = Request.Builder().url(url).build()
            val resp = client.newCall(req).execute()
            val bytes = resp.body?.bytes() ?: return null
            val dir = File(context.filesDir, "downloads").apply { mkdirs() }
            val file = File(dir, "update.apk")
            file.writeBytes(bytes)
            file
        } catch (_: Exception) { null }
    }

    fun installApk(file: File) {
        val uri: Uri = FileProvider.getUriForFile(context, "me.dinitha.livetv.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
