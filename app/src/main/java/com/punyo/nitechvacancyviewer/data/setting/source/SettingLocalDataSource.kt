package com.punyo.nitechvacancyviewer.data.setting.source

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.punyo.nitechvacancyviewer.data.setting.model.ThemeSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
) {
    private val Context.dataStore by preferencesDataStore(name = "settings")
    private val themeSettingsPreferences = intPreferencesKey("theme")

    suspend fun saveThemeSetting(themeSettings: ThemeSettings) {
        val dataStore = context.dataStore
        dataStore.edit { preferences ->
            preferences[themeSettingsPreferences] = themeSettings.ordinal
        }
    }

    fun loadThemeSetting(): Flow<ThemeSettings> {
        val dataStore = context.dataStore
        return dataStore.data.map { preferences ->
            ThemeSettings.entries[preferences[themeSettingsPreferences] ?: 0]
        }
    }
}
