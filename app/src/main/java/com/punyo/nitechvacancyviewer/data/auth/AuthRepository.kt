package com.punyo.nitechvacancyviewer.data.auth

import android.content.Context
import com.punyo.nitechvacancyviewer.application.enums.AuthResultStatus

interface AuthRepository {
    /**
     * 現在のトークン。WebView の Cookie に必要なので、暫定的にここへ公開する。
     * PR 3 で `isSignedIn` に置き換える。
     */
    val currentToken: String?

    suspend fun signInWithSavedCredentials(context: Context): AuthResultStatus

    suspend fun signIn(
        context: Context,
        userName: String,
        password: String,
    ): AuthResultStatus

    suspend fun signOutAndClearSavedCredentials(context: Context)
}
