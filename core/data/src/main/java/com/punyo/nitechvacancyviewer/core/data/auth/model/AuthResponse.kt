package com.punyo.nitechvacancyviewer.core.data.auth.model

import com.google.gson.annotations.SerializedName

internal data class AuthResponse(
    @SerializedName("tokenId")
    val tokenId: String,
    @SerializedName("successUrl")
    val successUrl: String,
)
