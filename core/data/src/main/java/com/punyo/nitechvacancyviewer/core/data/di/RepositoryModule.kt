package com.punyo.nitechvacancyviewer.core.data.di

import com.punyo.nitechvacancyviewer.core.data.auth.AuthRepositoryImpl
import com.punyo.nitechvacancyviewer.core.data.building.BuildingRepositoryImpl
import com.punyo.nitechvacancyviewer.core.data.room.RoomRepositoryImpl
import com.punyo.nitechvacancyviewer.core.data.setting.SettingRepositoryImpl
import com.punyo.nitechvacancyviewer.core.domain.AuthRepository
import com.punyo.nitechvacancyviewer.core.domain.BuildingRepository
import com.punyo.nitechvacancyviewer.core.domain.RoomRepository
import com.punyo.nitechvacancyviewer.core.domain.SettingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    internal abstract fun bindBuildingRepository(buildingRepositoryImpl: BuildingRepositoryImpl): BuildingRepository

    @Binds
    @Singleton
    internal abstract fun bindAuthRepository(authRepositoryImpl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    internal abstract fun bindRoomRepository(roomRepositoryImpl: RoomRepositoryImpl): RoomRepository

    @Binds
    @Singleton
    internal abstract fun bindSettingRepository(settingRepositoryImpl: SettingRepositoryImpl): SettingRepository
}
