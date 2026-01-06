package me.dinitha.livetv.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

class ChannelRepository(private val context: Context) {
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    private val baseUrl = "https://raw.githubusercontent.com/TVGarden/tv-garden-channel-list/main/channels/raw"

    private fun cacheDir(): File = File(context.filesDir, "channels_cache").apply { mkdirs() }

    suspend fun getCountries(): Map<String, CountryMeta> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/countries_metadata.json"
        val jsonStr = fetchAndCache(url, "countries_metadata.json")
        // The file is a JSON object keyed by country codes
        json.parseToJsonElement(jsonStr).jsonObject.mapValues { (_, v) ->
            json.decodeFromJsonElement(CountryMeta.serializer(), v)
        }
    }

    suspend fun getChannelsByCountry(code: String): List<Channel> = withContext(Dispatchers.IO) {
        val path = "$baseUrl/countries/${code.lowercase()}.json"
        val jsonStr = fetchAndCache(path, "country_${code.lowercase()}.json")
        json.decodeFromString(ListSerializer(Channel.serializer()), jsonStr)
    }

    suspend fun getAllChannels(): List<Channel> = withContext(Dispatchers.IO) {
        val path = "$baseUrl/categories/all-channels.json"
        val jsonStr = fetchAndCache(path, "all_channels.json")
        json.decodeFromString(ListSerializer(Channel.serializer()), jsonStr)
    }

    private suspend fun fetchAndCache(url: String, cacheName: String): String = withContext(Dispatchers.IO) {
        val cacheFile = File(cacheDir(), cacheName)
        try {
            val req = Request.Builder().url(url).build()
            val resp = client.newCall(req).execute()
            val body = resp.body?.string() ?: "[]"
            if (resp.isSuccessful) {
                cacheFile.writeText(body)
                return@withContext body
            }
        } catch (_: Exception) {}
        // Fallback to cache
        if (cacheFile.exists()) cacheFile.readText() else "[]"
    }
}
