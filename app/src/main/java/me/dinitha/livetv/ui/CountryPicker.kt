package me.dinitha.livetv.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.dinitha.livetv.data.ChannelRepository
import me.dinitha.livetv.data.CountryMeta
import me.dinitha.livetv.data.Prefs

@Composable
fun CountryPicker(repo: ChannelRepository, prefs: Prefs, onPicked: (String) -> Unit, onCancel: () -> Unit) {
    var countries by remember { mutableStateOf<Map<String, CountryMeta>>(emptyMap()) }
    LaunchedEffect(Unit) { countries = repo.getCountries() }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Choose Country")
            Button(onClick = onCancel) { Text("Close") }
        }
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(GridCells.Fixed(4), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(countries.keys.toList()) { code ->
                androidx.tv.material3.Card(onClick = {
                    onPicked(code)
                }) {
                    Box(Modifier.size(240.dp, 120.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(code)
                            Text(countries[code]?.country ?: "")
                        }
                    }
                }
            }
        }
    }
}
