package com.punyo.nitechvacancyviewer.core.data.setting

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.punyo.nitechvacancyviewer.core.data.di.SettingsDataStore
import com.punyo.nitechvacancyviewer.core.model.ThemeSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SettingLocalDataSource
@Inject
constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
) {
    private val themeSettingsPreferences = intPreferencesKey("theme")

    suspend fun saveThemeSetting(themeSettings: ThemeSettings) {
        dataStore.edit { preferences ->
            preferences[themeSettingsPreferences] = themeSettings.ordinal
        }
    }

    fun loadThemeSetting(): Flow<ThemeSettings> =
        dataStore.data.map { preferences ->
            ThemeSettings.entries[preferences[themeSettingsPreferences] ?: 0]
        }
}
