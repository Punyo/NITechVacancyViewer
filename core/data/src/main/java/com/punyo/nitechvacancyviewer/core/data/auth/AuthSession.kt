package com.punyo.nitechvacancyviewer.core.data.auth

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AuthSession
@Inject
constructor() {
    var token: String? = null
    var userName: String? = null
    var password: String? = null

    fun clear() {
        token = null
        userName = null
        password = null
    }
}
