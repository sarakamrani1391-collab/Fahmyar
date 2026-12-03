package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppColorTheme
import com.example.domain.model.AppearanceSettings
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "karagah_math9_prefs")

class UserPreferencesDataStore(private val context: Context) {

  private val escapeJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  private object Keys {
    val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    val COLOR_THEME = stringPreferencesKey("color_theme")
    val FONT_SCALE_LEVEL = stringPreferencesKey("font_scale_level")
    val DEV_SHOW_DRAFT_MISCONCEPTIONS = booleanPreferencesKey("dev_show_draft_misconceptions")
    val LAST_ACTIVE_CASE_ID = stringPreferencesKey("last_active_case_id")
    val ESCAPE_ROOM_PROGRESS_MAP = stringPreferencesKey("escape_room_progress_map")
  }

  val themePreference: Flow<ThemePreference> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.SYSTEM.name
      runCatching { ThemePreference.valueOf(raw) }.getOrDefault(ThemePreference.SYSTEM)
    }

  val colorTheme: Flow<AppColorTheme> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.COLOR_THEME] ?: AppColorTheme.FOREST_GREEN.name
      runCatching { AppColorTheme.valueOf(raw) }.getOrDefault(AppColorTheme.FOREST_GREEN)
    }

  val fontScaleLevel: Flow<FontScaleLevel> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.FONT_SCALE_LEVEL] ?: FontScaleLevel.NORMAL.name
      runCatching { FontScaleLevel.valueOf(raw) }.getOrDefault(FontScaleLevel.NORMAL)
    }

  val appearanceSettings: Flow<AppearanceSettings> =
    context.dataStore.data.map { prefs ->
      val themePref =
        runCatching {
          ThemePreference.valueOf(prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.SYSTEM.name)
        }.getOrDefault(ThemePreference.SYSTEM)
      val colorTheme =
        runCatching {
          AppColorTheme.valueOf(prefs[Keys.COLOR_THEME] ?: AppColorTheme.FOREST_GREEN.name)
        }.getOrDefault(AppColorTheme.FOREST_GREEN)
      val fontScale =
        runCatching {
          FontScaleLevel.valueOf(prefs[Keys.FONT_SCALE_LEVEL] ?: FontScaleLevel.NORMAL.name)
        }.getOrDefault(FontScaleLevel.NORMAL)
      AppearanceSettings(
        themePreference = themePref,
        colorTheme = colorTheme,
        fontScaleLevel = fontScale,
      )
    }

  val devShowDraftMisconceptions: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.DEV_SHOW_DRAFT_MISCONCEPTIONS] ?: false }

  val lastActiveCaseId: Flow<String?> =
    context.dataStore.data.map { prefs -> prefs[Keys.LAST_ACTIVE_CASE_ID] }

  val escapeRoomProgressById: Flow<Map<String, EscapeRoomProgress>> =
    context.dataStore.data.map { prefs ->
      decodeEscapeProgressMap(prefs[Keys.ESCAPE_ROOM_PROGRESS_MAP])
    }

  private fun decodeEscapeProgressMap(raw: String?): Map<String, EscapeRoomProgress> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      escapeJson.decodeFromString<Map<String, EscapeRoomProgress>>(raw)
    }.getOrDefault(emptyMap())
  }

  suspend fun updateEscapeRoomProgress(
    roomId: String,
    transform: (EscapeRoomProgress?) -> EscapeRoomProgress,
  ): EscapeRoomProgress {
    var updatedResult: EscapeRoomProgress? = null
    context.dataStore.edit { prefs ->
      val currentMap = decodeEscapeProgressMap(prefs[Keys.ESCAPE_ROOM_PROGRESS_MAP]).toMutableMap()
      val updated = transform(currentMap[roomId])
      currentMap[roomId] = updated
      updatedResult = updated
      prefs[Keys.ESCAPE_ROOM_PROGRESS_MAP] = escapeJson.encodeToString(currentMap)
    }
    return updatedResult ?: EscapeRoomProgress(roomId = roomId)
  }

  suspend fun clearEscapeRoomProgress(roomId: String) {
    context.dataStore.edit { prefs ->
      val currentMap = decodeEscapeProgressMap(prefs[Keys.ESCAPE_ROOM_PROGRESS_MAP]).toMutableMap()
      currentMap.remove(roomId)
      if (currentMap.isEmpty()) {
        prefs.remove(Keys.ESCAPE_ROOM_PROGRESS_MAP)
      } else {
        prefs[Keys.ESCAPE_ROOM_PROGRESS_MAP] = escapeJson.encodeToString(currentMap)
      }
    }
  }

  suspend fun setThemePreference(pref: ThemePreference) {
    context.dataStore.edit { it[Keys.THEME_PREFERENCE] = pref.name }
  }

  suspend fun setColorTheme(theme: AppColorTheme) {
    context.dataStore.edit { it[Keys.COLOR_THEME] = theme.name }
  }

  suspend fun setFontScaleLevel(level: FontScaleLevel) {
    context.dataStore.edit { it[Keys.FONT_SCALE_LEVEL] = level.name }
  }

  suspend fun resetAppearanceDefaults() {
    context.dataStore.edit { prefs ->
      prefs[Keys.THEME_PREFERENCE] = ThemePreference.SYSTEM.name
      prefs[Keys.COLOR_THEME] = AppColorTheme.FOREST_GREEN.name
      prefs[Keys.FONT_SCALE_LEVEL] = FontScaleLevel.NORMAL.name
    }
  }

  suspend fun setDevShowDraftMisconceptions(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DEV_SHOW_DRAFT_MISCONCEPTIONS] = enabled }
  }

  suspend fun setLastActiveCaseId(caseId: String?) {
    context.dataStore.edit { prefs ->
      if (caseId == null) prefs.remove(Keys.LAST_ACTIVE_CASE_ID)
      else prefs[Keys.LAST_ACTIVE_CASE_ID] = caseId
    }
  }
}
