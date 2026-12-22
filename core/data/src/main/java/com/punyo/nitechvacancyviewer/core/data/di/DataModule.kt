package com.punyo.nitechvacancyviewer.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.punyo.nitechvacancyviewer.core.data.auth.NITechAuthService
import com.punyo.nitechvacancyviewer.core.data.auth.UserCredentialsLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Duration
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class CredentialsDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class SettingsDataStore

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {
    @Provides
    @Singleton
    @CredentialsDataStore
    internal fun provideCredentialsDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(UserCredentialsLocalDataSource.DATASTORE_NAME) },
        )

    @Provides
    @Singleton
    @SettingsDataStore
    internal fun provideSettingsDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("settings") },
        )

    @Provides
    @Singleton
    internal fun provideNITechAuthService(): NITechAuthService =
        Retrofit
            .Builder()
            .baseUrl("https://slb4oam.ict.nitech.ac.jp/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient
                    .Builder()
                    .writeTimeout(Duration.ZERO)
                    .readTimeout(Duration.ZERO)
                    .build(),
            ).build()
            .create(NITechAuthService::class.java)
}
