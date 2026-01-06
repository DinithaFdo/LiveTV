package me.dinitha.livetv.ui

import me.dinitha.livetv.data.Channel
import java.net.URI

object LogoResolver {
    // Try derived logo URLs in order
    fun candidates(channel: Channel): List<String> {
        val list = mutableListOf<String>()
        val slug = slugify(channel.name)
        // 1) Local asset pack path served via GitHub Pages of iptv-org logos (best-effort)
        list += "https://iptv-org.github.io/api/logos/$slug.png"
        list += "https://iptv-org.github.io/api/logos/$slug.webp"
        // 2) Domain favicon/logo from iptv url
        channel.iptvUrls.firstOrNull()?.let {
            try {
                val host = URI(it).host ?: return@let
                list += "https://logo.clearbit.com/$host"
            } catch (_: Exception) {}
        }
        return list
    }

    private fun slugify(name: String): String = name
        .lowercase()
        .replace("+", "plus")
        .replace("&", "and")
        .replace(" ", "-")
        .replace(Regex("[^a-z0-9-]"), "")
}
