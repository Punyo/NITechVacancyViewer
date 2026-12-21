package com.punyo.nitechvacancyviewer.data.auth

import com.punyo.nitechvacancyviewer.application.enums.AuthResultStatus

interface AuthRepository {
    val isSignedIn: Boolean

    suspend fun signInWithSavedCredentials(): AuthResultStatus

    suspend fun signIn(
        userName: String,
        password: String,
    ): AuthResultStatus

    suspend fun signOutAndClearSavedCredentials()
}
