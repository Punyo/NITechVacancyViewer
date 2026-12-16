package com.punyo.nitechvacancyviewer.data.auth

import android.util.Log
import com.punyo.nitechvacancyviewer.core.data.auth.AuthNetworkDataSource
import com.punyo.nitechvacancyviewer.core.data.auth.AuthSession
import com.punyo.nitechvacancyviewer.core.data.auth.UserCredentialsLocalDataSource
import com.punyo.nitechvacancyviewer.core.data.auth.model.UserCredentials
import com.punyo.nitechvacancyviewer.core.domain.AuthRepository
import com.punyo.nitechvacancyviewer.core.domain.AuthResultStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import java.io.IOException
import java.security.AccessControlException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl
@Inject
constructor(
    private val authNetworkDataSource: AuthNetworkDataSource,
    private val userCredentialsLocalDataSource: UserCredentialsLocalDataSource,
    private val authSession: AuthSession,
) : AuthRepository {
    override val isSignedIn: Boolean
        get() = authSession.token != null

    override suspend fun signInWithSavedCredentials(): AuthResultStatus {
        userCredentialsLocalDataSource.loadCredentials()?.let {
            return acquireToken(it.userName, it.password)
        } ?: return AuthResultStatus.CREDENTIALS_NOT_FOUND
    }

    override suspend fun signIn(
        userName: String,
        password: String,
    ): AuthResultStatus {
        val result = acquireToken(userName, password)
        if (result == AuthResultStatus.SUCCESS) {
            userCredentialsLocalDataSource.saveCredentials(
                UserCredentials(userName, password),
            )
        }
        return result
    }

    override suspend fun signOutAndClearSavedCredentials() {
        userCredentialsLocalDataSource.clearCredentials()
        authSession.clear()
    }

    private suspend fun acquireToken(
        userName: String,
        password: String,
    ): AuthResultStatus {
        try {
            val token =
                CoroutineScope(Dispatchers.IO).async {
                    authNetworkDataSource.getToken(
                        userName,
                        password,
                    )
                }
            val result = token.await()
            if (result != null) {
                authSession.token = result
                authSession.password = password
                authSession.userName = userName
                Log.d("AuthRepository", "Token acquired successfully")
                return AuthResultStatus.SUCCESS
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", e.stackTraceToString())
            when (e) {
                is AccessControlException -> return AuthResultStatus.INVALID_CREDENTIALS
                is IOException -> return AuthResultStatus.NETWORK_ERROR
                else -> {
                    Log.e("AuthRepository", e.stackTraceToString())
                    return AuthResultStatus.UNKNOWN_ERROR
                }
            }
        }
        return AuthResultStatus.UNKNOWN_ERROR
    }
}
