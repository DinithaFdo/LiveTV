package me.dinitha.livetv.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "garden_prefs")

object PrefKeys {
    val COUNTRY = stringPreferencesKey("country")
    val FAVS = stringSetPreferencesKey("favorites")
    val AUTOPLAY = intPreferencesKey("autoplay") // 0 off, 1 on
}

class Prefs(private val context: Context) {
    val countryFlow: Flow<String?> = context.dataStore.data.map { it[PrefKeys.COUNTRY] }
    val favoritesFlow: Flow<Set<String>> = context.dataStore.data.map { it[PrefKeys.FAVS] ?: emptySet() }
    val autoplayFlow: Flow<Boolean> = context.dataStore.data.map { (it[PrefKeys.AUTOPLAY] ?: 1) == 1 }

    suspend fun setCountry(code: String?) {
        context.dataStore.edit { prefs ->
            if (code == null) prefs.remove(PrefKeys.COUNTRY) else prefs[PrefKeys.COUNTRY] = code
        }
    }
    suspend fun toggleFavorite(id: String) {
        context.dataStore.edit { prefs ->
            val set = prefs[PrefKeys.FAVS]?.toMutableSet() ?: mutableSetOf()
            if (set.contains(id)) set.remove(id) else set.add(id)
            prefs[PrefKeys.FAVS] = set
        }
    }
    suspend fun setAutoplay(on: Boolean) {
        context.dataStore.edit { it[PrefKeys.AUTOPLAY] = if (on) 1 else 0 }
    }
}
