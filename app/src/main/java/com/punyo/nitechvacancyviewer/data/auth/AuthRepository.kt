package com.punyo.nitechvacancyviewer.data.auth

import com.punyo.nitechvacancyviewer.application.enums.AuthResultStatus

interface AuthRepository {
    /**
     * 現在のトークン。WebView の Cookie に必要なので、暫定的にここへ公開する。
     * PR 3 で `isSignedIn` に置き換える。
     */
    val currentToken: String?

    val isSignedIn: Boolean

    suspend fun signInWithSavedCredentials(): AuthResultStatus

    suspend fun signIn(
        userName: String,
        password: String,
    ): AuthResultStatus

    suspend fun signOutAndClearSavedCredentials()
}
