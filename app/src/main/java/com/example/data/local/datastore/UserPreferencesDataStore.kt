package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "karagah_prefs")

class UserPreferencesDataStore(private val context: Context) {

  private object Keys {
    val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    val SHOW_STEP_HINTS = booleanPreferencesKey("show_step_hints")
    val AUTO_WIFI_UPDATE = booleanPreferencesKey("auto_wifi_update")
    val CONTENT_UPDATE_URL = stringPreferencesKey("content_update_url")
  }

  companion object {
    const val DEFAULT_CONTENT_UPDATE_URL =
      "https://chap.sch.ir/karagah-yadgiri/packs/grade9-manifest.json"
  }

  val themePreference: Flow<ThemePreference> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.SYSTEM.name
      runCatching { ThemePreference.valueOf(raw) }.getOrDefault(ThemePreference.SYSTEM)
    }

  val showStepHints: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.SHOW_STEP_HINTS] ?: true }

  val autoWifiUpdate: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.AUTO_WIFI_UPDATE] ?: false }

  val contentUpdateUrl: Flow<String> =
    context.dataStore.data.map { prefs ->
      prefs[Keys.CONTENT_UPDATE_URL] ?: DEFAULT_CONTENT_UPDATE_URL
    }

  suspend fun setThemePreference(pref: ThemePreference) {
    context.dataStore.edit { it[Keys.THEME_PREFERENCE] = pref.name }
  }

  suspend fun setShowStepHints(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_STEP_HINTS] = enabled }
  }

  suspend fun setAutoWifiUpdate(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_WIFI_UPDATE] = enabled }
  }

  suspend fun setContentUpdateUrl(url: String) {
    val trimmed = url.trim()
    if (trimmed.startsWith("https://")) {
      context.dataStore.edit { it[Keys.CONTENT_UPDATE_URL] = trimmed }
    }
  }
}
