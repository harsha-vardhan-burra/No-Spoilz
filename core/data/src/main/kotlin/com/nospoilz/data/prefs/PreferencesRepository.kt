package com.nospoilz.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "nospoilz_prefs")

class PreferencesRepository constructor(
    private val context: Context
) {
    private val dataStore = context.dataStore

    // Keys
    private val SENSITIVITY_KEY = stringPreferencesKey("sensitivity")
    private val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
    private val BYOK_API_KEY_KEY = stringPreferencesKey("byok_api_key")
    private val OVERLAY_OPACITY_KEY = floatPreferencesKey("overlay_opacity")
    private val AUTO_MARK_SEEN_KEY = booleanPreferencesKey("auto_mark_seen")
    private val LEXICON_VERSION_KEY = intPreferencesKey("lexicon_version")
    private val SHOW_QUICK_TILE_KEY = booleanPreferencesKey("show_quick_tile")
    private val DEBUG_MODE_KEY = booleanPreferencesKey("debug_mode")

    // Sensitivity
    suspend fun getSensitivity(): String {
        return dataStore.data.first()[SENSITIVITY_KEY] ?: "Balanced"
    }

    suspend fun setSensitivity(value: String) {
        dataStore.edit { it[SENSITIVITY_KEY] = value }
    }

    val sensitivityFlow: Flow<String> = dataStore.data
        .map { it[SENSITIVITY_KEY] ?: "Balanced" }

    // Notifications
    suspend fun getNotificationsEnabled(): Boolean {
        return dataStore.data.first()[NOTIFICATIONS_ENABLED_KEY] ?: true
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTIFICATIONS_ENABLED_KEY] = enabled }
    }

    val notificationsEnabledFlow: Flow<Boolean> = dataStore.data
        .map { it[NOTIFICATIONS_ENABLED_KEY] ?: true }

    // BYOK API Key
    suspend fun getByokApiKey(): String? {
        return dataStore.data.first()[BYOK_API_KEY_KEY]
    }

    suspend fun setByokApiKey(key: String?) {
        dataStore.edit { prefs ->
            if (key.isNullOrBlank()) {
                prefs.remove(BYOK_API_KEY_KEY)
            } else {
                prefs[BYOK_API_KEY_KEY] = key
            }
        }
    }

    val byokApiKeyFlow: Flow<String?> = dataStore.data
        .map { it[BYOK_API_KEY_KEY] }

    // Overlay opacity
    suspend fun getOverlayOpacity(): Float {
        return dataStore.data.first()[OVERLAY_OPACITY_KEY] ?: 0.96f
    }

    suspend fun setOverlayOpacity(opacity: Float) {
        dataStore.edit { it[OVERLAY_OPACITY_KEY] = opacity }
    }

    val overlayOpacityFlow: Flow<Float> = dataStore.data
        .map { it[OVERLAY_OPACITY_KEY] ?: 0.96f }

    // Auto mark seen
    suspend fun getAutoMarkSeen(): Boolean {
        return dataStore.data.first()[AUTO_MARK_SEEN_KEY] ?: false
    }

    suspend fun setAutoMarkSeen(enabled: Boolean) {
        dataStore.edit { it[AUTO_MARK_SEEN_KEY] = enabled }
    }

    val autoMarkSeenFlow: Flow<Boolean> = dataStore.data
        .map { it[AUTO_MARK_SEEN_KEY] ?: false }

    // Lexicon version
    suspend fun getLexiconVersion(): Int {
        return dataStore.data.first()[LEXICON_VERSION_KEY] ?: 0
    }

    suspend fun setLexiconVersion(version: Int) {
        dataStore.edit { it[LEXICON_VERSION_KEY] = version }
    }

    val lexiconVersionFlow: Flow<Int> = dataStore.data
        .map { it[LEXICON_VERSION_KEY] ?: 0 }

    // Quick tile
    suspend fun getShowQuickTile(): Boolean {
        return dataStore.data.first()[SHOW_QUICK_TILE_KEY] ?: true
    }

    suspend fun setShowQuickTile(show: Boolean) {
        dataStore.edit { it[SHOW_QUICK_TILE_KEY] = show }
    }

    val showQuickTileFlow: Flow<Boolean> = dataStore.data
        .map { it[SHOW_QUICK_TILE_KEY] ?: true }

    // Debug mode
    suspend fun getDebugMode(): Boolean {
        return dataStore.data.first()[DEBUG_MODE_KEY] ?: false
    }

    suspend fun setDebugMode(enabled: Boolean) {
        dataStore.edit { it[DEBUG_MODE_KEY] = enabled }
    }

    val debugModeFlow: Flow<Boolean> = dataStore.data
        .map { it[DEBUG_MODE_KEY] ?: false }
}