package me.dinitha.livetv.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Channel(
    val nanoid: String,
    val name: String,
    @SerialName("iptv_urls") val iptvUrls: List<String> = emptyList(),
    @SerialName("youtube_urls") val youtubeUrls: List<String> = emptyList(),
    val language: String? = null,
    val country: String? = null,
    @SerialName("isGeoBlocked") val isGeoBlocked: Boolean = false
)

@Serializable
data class CountryMeta(
    val country: String,
    val capital: String,
    val timeZone: String,
    val hasChannels: Boolean
)
