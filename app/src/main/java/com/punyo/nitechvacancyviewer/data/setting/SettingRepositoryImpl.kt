package com.punyo.nitechvacancyviewer.data.setting

import com.punyo.nitechvacancyviewer.core.domain.SettingRepository
import com.punyo.nitechvacancyviewer.core.model.ThemeSettings
import com.punyo.nitechvacancyviewer.data.setting.source.SettingLocalDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingRepositoryImpl
@Inject
constructor(
    private val settingLocalDataSource: SettingLocalDataSource,
) : SettingRepository {
    override val themeSettings: Flow<ThemeSettings> by lazy {
        settingLocalDataSource.loadThemeSetting()
    }

    override suspend fun saveThemeSetting(themeSettings: ThemeSettings) {
        settingLocalDataSource.saveThemeSetting(themeSettings)
    }
}
