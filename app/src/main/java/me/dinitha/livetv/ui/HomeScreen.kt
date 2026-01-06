package me.dinitha.livetv.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.IconButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.tv.material3.MaterialTheme as TvTheme
import coil.compose.AsyncImage
import me.dinitha.livetv.data.Channel

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ChannelCard(
    channel: Channel,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.size(width = 300.dp, height = 180.dp),
        colors = CardDefaults.colors()) {
        Box(Modifier.fillMaxSize()) {
            val logos = remember(channel.nanoid) { LogoResolver.candidates(channel) }
            AsyncImage(
                model = logos.firstOrNull(),
                contentDescription = channel.name,
                modifier = Modifier.fillMaxSize()
            )
            Row(Modifier.align(Alignment.BottomStart).padding(8.dp)) {
                Text(channel.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(
                modifier = Modifier.align(Alignment.TopEnd),
                colors = IconButtonDefaults.colors(),
                onClick = onToggleFavorite
            ) {
                Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Favorite")
            }
        }
    }
}

@Composable
fun ChannelGrid(
    channels: List<Channel>,
    favorites: Set<String>,
    onOpen: (Channel) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
) {
    LazyVerticalGrid(GridCells.Fixed(4), contentPadding = PaddingValues(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        items(channels, key = { it.nanoid }) { ch ->
            ChannelCard(channel = ch, isFavorite = favorites.contains(ch.nanoid), onClick = { onOpen(ch) }, onToggleFavorite = { onToggleFavorite(ch) })
        }
    }
}
