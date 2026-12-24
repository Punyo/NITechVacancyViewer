package com.punyo.nitechvacancyviewer.core.data.auth

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.punyo.nitechvacancyviewer.core.data.auth.model.UserCredentials
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.security.KeyStore

@RunWith(AndroidJUnit4::class)
class UserCredentialsLocalDataSourceTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val dataStore = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile("credentials_test") },
    )
    private val dataSource = UserCredentialsLocalDataSource(context, dataStore)

    @Before
    fun setUp() {
        clearKeyset()
    }

    @After
    fun tearDown() {
        clearKeyset()
    }

    @Test
    fun loadCredentials_returnsNullAndRecovers_whenMasterKeyIsLost() = runBlocking {
        val credentials = UserCredentials("user", "password")
        dataSource.saveCredentials(credentials)
        assertEquals(credentials, dataSource.loadCredentials())

        // 機種変更などで Android Keystore の master key だけを失った状態を再現する
        deleteMasterKey()
        clearAeadCache()

        assertNull(dataSource.loadCredentials())
        assertTrue(keysetPreferences().all.isEmpty())

        // keyset が破棄されているため、保存し直すと新しい master key で復号できる
        dataSource.saveCredentials(credentials)
        assertEquals(credentials, dataSource.loadCredentials())
    }

    private fun clearKeyset() {
        keysetPreferences().edit().clear().commit()
        deleteMasterKey()
        runBlocking { dataSource.clearCredentials() }
    }

    private fun keysetPreferences() =
        context.getSharedPreferences(UserCredentialsLocalDataSource.PREF_FILE_NAME, Context.MODE_PRIVATE)

    private fun deleteMasterKey() {
        KeyStore
            .getInstance("AndroidKeyStore")
            .apply { load(null) }
            .deleteEntry(UserCredentialsLocalDataSource.KEYSTORE_ALIAS)
    }

    private fun clearAeadCache() {
        UserCredentialsLocalDataSource::class.java
            .getDeclaredField("aead")
            .apply { isAccessible = true }
            .set(dataSource, null)
    }
}
