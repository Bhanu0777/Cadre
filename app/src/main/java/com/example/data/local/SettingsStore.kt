package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AspectRatioPreset
import com.example.data.model.GridMode
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cadrePrefs: DataStore<Preferences> by preferencesDataStore(name = "cadre_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val DEFAULT_GRID = stringPreferencesKey("default_grid")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect")
        val AUTO_OPEN_EDITOR = booleanPreferencesKey("auto_open_editor")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_HISTOGRAM_HINT = booleanPreferencesKey("show_histogram_hint")
    }

    val settings: Flow<UserSettings> = context.cadrePrefs.data.map { prefs ->
        UserSettings(
            defaultGrid = prefs[Keys.DEFAULT_GRID]?.let { name ->
                GridMode.entries.firstOrNull { it.name == name }
            } ?: GridMode.THIRDS,
            defaultAspectRatio = prefs[Keys.DEFAULT_ASPECT]?.let { name ->
                AspectRatioPreset.entries.firstOrNull { it.name == name }
            } ?: AspectRatioPreset.RATIO_3_4,
            autoOpenEditor = prefs[Keys.AUTO_OPEN_EDITOR] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            showHistogramHint = prefs[Keys.SHOW_HISTOGRAM_HINT] ?: true
        )
    }

    suspend fun setDefaultGrid(gridMode: GridMode) {
        context.cadrePrefs.edit { it[Keys.DEFAULT_GRID] = gridMode.name }
    }

    suspend fun setDefaultAspect(aspect: AspectRatioPreset) {
        context.cadrePrefs.edit { it[Keys.DEFAULT_ASPECT] = aspect.name }
    }

    suspend fun setAutoOpenEditor(enabled: Boolean) {
        context.cadrePrefs.edit { it[Keys.AUTO_OPEN_EDITOR] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.cadrePrefs.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setShowHistogramHint(enabled: Boolean) {
        context.cadrePrefs.edit { it[Keys.SHOW_HISTOGRAM_HINT] = enabled }
    }
}
