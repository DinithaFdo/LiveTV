package me.dinitha.livetv.ui

import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.ui.TrackSelectionDialogBuilder
import com.pierfrancesco.soffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancesco.soffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancesco.soffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import me.dinitha.livetv.data.Channel

@Composable
fun PlayerScreen(channel: Channel, onExit: () -> Unit) {
    var useYoutube by remember { mutableStateOf(channel.youtubeUrls.isNotEmpty()) }
    val tracksSignal = remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        if (useYoutube) YoutubePlayer(channel = channel) else HlsPlayer(channel = channel, openTracksSignal = tracksSignal)
        BackHandler(onBack = onExit)
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onExit) { Text("Back") }
            if (channel.youtubeUrls.isNotEmpty() && channel.iptvUrls.isNotEmpty()) {
                Button(onClick = { useYoutube = !useYoutube }) {
                    Text(if (useYoutube) "Use HLS" else "Use YouTube")
                }
            }
            if (!useYoutube) {
                Button(onClick = { tracksSignal.value = true }) { Text("Quality") }
            }
        }
    }
}

@Composable
private fun HlsPlayer(channel: Channel, openTracksSignal: MutableState<Boolean>? = null) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(channel.nanoid) {
        ExoPlayer.Builder(context).build().apply { repeatMode = Player.REPEAT_MODE_OFF }
    }
    var openTracks by remember { mutableStateOf(false) }
    // Link external request signal if provided
    openTracksSignal?.let { sig ->
        LaunchedEffect(sig.value) {
            if (sig.value) { openTracks = true; sig.value = false }
        }
    }
    DisposableEffect(channel.nanoid) {
        val item = MediaItem.fromUri(channel.iptvUrls.first())
        player.setMediaItem(item)
        player.prepare()
        player.playWhenReady = true
        onDispose { player.release() }
    }
    AndroidView(factory = { ctx ->
        PlayerView(ctx).apply {
            useController = true
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            this.player = player
        }
    }, modifier = Modifier.fillMaxSize())

    if (openTracks) {
        // Show Media3 track selection dialog (audio/video/subtitle)
        LaunchedEffect(Unit) {
            TrackSelectionDialogBuilder(
                context,
                "Select Tracks",
                player
            ).build().apply { setOnDismissListener { openTracks = false } }.show()
        }
    }
}

@Composable
private fun YoutubePlayer(channel: Channel) {
    val videoId = remember(channel.nanoid) { extractVideoId(channel.youtubeUrls.first()) }
    AndroidView(factory = { ctx ->
        val options = com.pierfrancesco.soffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions.Builder()
            .controls(1) // show web UI with gear (quality) and timeline
            .rel(0)
            .ivLoadPolicy(3)
            .modestBranding(1)
            .playsInline(1)
            .build()
        YouTubePlayerView(ctx).apply {
            enableAutomaticInitialization = false
            initialize(object : AbstractYouTubePlayerListener() {
                override fun onReady(player: YouTubePlayer) {
                    videoId?.let { player.loadVideo(it, 0f) }
                }
            }, options)
        }
    }, modifier = Modifier.fillMaxSize())
}

private fun extractVideoId(url: String): String? {
    // Support common forms: https://www.youtube-nocookie.com/embed/{id}
    val regexes = listOf(
        "embed/([a-zA-Z0-9_-]{6,})",
        "v=([a-zA-Z0-9_-]{6,})",
        "youtu.be/([a-zA-Z0-9_-]{6,})"
    )
    regexes.forEach { r ->
        val m = Regex(r).find(url)
        if (m != null) return m.groupValues[1]
    }
    return null
}
