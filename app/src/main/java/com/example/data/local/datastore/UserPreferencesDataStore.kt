package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "karagah_math9_prefs")

class UserPreferencesDataStore(private val context: Context) {

  private object Keys {
    val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    val DEV_SHOW_DRAFT_MISCONCEPTIONS = booleanPreferencesKey("dev_show_draft_misconceptions")
    val LAST_ACTIVE_CASE_ID = stringPreferencesKey("last_active_case_id")
  }

  val themePreference: Flow<ThemePreference> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.SYSTEM.name
      runCatching { ThemePreference.valueOf(raw) }.getOrDefault(ThemePreference.SYSTEM)
    }

  val devShowDraftMisconceptions: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.DEV_SHOW_DRAFT_MISCONCEPTIONS] ?: false }

  val lastActiveCaseId: Flow<String?> =
    context.dataStore.data.map { prefs -> prefs[Keys.LAST_ACTIVE_CASE_ID] }

  suspend fun setThemePreference(pref: ThemePreference) {
    context.dataStore.edit { it[Keys.THEME_PREFERENCE] = pref.name }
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
