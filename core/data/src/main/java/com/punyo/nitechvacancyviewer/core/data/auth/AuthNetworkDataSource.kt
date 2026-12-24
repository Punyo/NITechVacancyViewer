package com.punyo.nitechvacancyviewer.core.data.auth

import java.io.IOException
import java.security.AccessControlException
import javax.inject.Inject
import kotlin.jvm.Throws

internal class AuthNetworkDataSource
@Inject
constructor(
    private val authService: NITechAuthService,
) {
    @Throws(AccessControlException::class, IOException::class)
    suspend fun getToken(
        userName: String,
        password: String,
    ): String? {
        val call = authService.getToken(userName, password)
        if (call.isSuccessful && call.body() != null) {
            return call.body()!!.tokenId
        }
        if (call.code() == 401) {
            throw AccessControlException("Access Denied")
        }
        return null
    }
}
