package com.punyo.nitechvacancyviewer.core.domain

interface AuthRepository {
    val isSignedIn: Boolean

    suspend fun signInWithSavedCredentials(): AuthResultStatus

    suspend fun signIn(
        userName: String,
        password: String,
    ): AuthResultStatus

    suspend fun signOutAndClearSavedCredentials()
}
