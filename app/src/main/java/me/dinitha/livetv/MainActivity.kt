package me.dinitha.livetv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.dinitha.livetv.data.Channel
import me.dinitha.livetv.data.ChannelRepository
import me.dinitha.livetv.data.Prefs
import me.dinitha.livetv.ui.ChannelGrid
import me.dinitha.livetv.ui.PlayerScreen
import me.dinitha.livetv.ui.CountryPicker
import me.dinitha.livetv.update.UpdateManager
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ChannelRepository(this)
        val prefs = Prefs(this)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppContent(repo, prefs)
                }
            }
        }
    }
}

@Composable
fun AppContent(repo: ChannelRepository, prefs: Prefs) {
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var favorites by remember { mutableStateOf<Set<String>>(emptySet()) }
    var updateInfo by remember { mutableStateOf<String?>(null) }
    var installing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showCountryPicker by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    val country by prefs.countryFlow.collectAsState(initial = null)
    favorites = prefs.favoritesFlow.collectAsState(initial = emptySet()).value

    LaunchedEffect(country) {
        val c = country ?: "lk" // default Sri Lanka
        channels = repo.getChannelsByCountry(c)
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Garden LiveTV v" + BuildConfig.VERSION_NAME)
            Text("by " + BuildConfig.APP_AUTHOR)
            // Update banner
            LaunchedEffect(Unit) {
                val um = UpdateManager(LocalContext.current)
                val owner = BuildConfig.GITHUB_OWNER
                val repoName = BuildConfig.GITHUB_REPO
                val rel = um.checkLatest(owner, repoName)
                if (rel != null && rel.tag_name != BuildConfig.VERSION_NAME) {
                    updateInfo = rel.tag_name
                }
            }
            androidx.compose.material3.Button(onClick = { showCountryPicker = true }) { androidx.compose.material3.Text("Change Country") }
        }
        Spacer(Modifier.height(12.dp))
        updateInfo?.let { latest ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Update available: v$latest")
                androidx.compose.material3.Button(onClick = {
                    if (!installing) {
                        installing = true
                        scope.launch {
                            val um = UpdateManager(androidx.compose.ui.platform.LocalContext.current)
                            val owner = BuildConfig.GITHUB_OWNER
                            val repoName = BuildConfig.GITHUB_REPO
                            val rel = um.checkLatest(owner, repoName)
                            val apk = rel?.assets?.firstOrNull { it.name.endsWith(".apk") }?.browser_download_url
                            if (apk != null) {
                                val file = um.downloadApk(apk)
                                if (file != null) um.installApk(file)
                            }
                            installing = false
                        }
                    }
                }) { Text(if (installing) "Downloading…" else "Download & Install") }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (showCountryPicker) {
            CountryPicker(repo = repo, prefs = prefs, onPicked = { code ->
                scope.launch { prefs.setCountry(code) }
                showCountryPicker = false
            }, onCancel = { showCountryPicker = false })
        } else if (selectedChannel == null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(value = query, onValueChange = { query = it }, label = { Text("Search channels") })
            }
            Spacer(Modifier.height(12.dp))
            val filtered = remember(channels, query) {
                if (query.isBlank()) channels else channels.filter { it.name.contains(query, ignoreCase = true) }
            }
            ChannelGrid(channels = filtered, favorites = favorites, onOpen = { selectedChannel = it }, onToggleFavorite = { ch ->
                scope.launch { prefs.toggleFavorite(ch.nanoid) }
            })
        } else {
            PlayerScreen(channel = selectedChannel!!, onExit = { selectedChannel = null })
        }
    }
}
