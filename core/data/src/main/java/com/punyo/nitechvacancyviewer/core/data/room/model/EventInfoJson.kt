package com.punyo.nitechvacancyviewer.core.data.room.model

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

internal data class EventInfoJson(
    @SerializedName("start")
    val start: LocalDateTime?,
    @SerializedName("end")
    val end: LocalDateTime?,
    @SerializedName("eventDescription")
    val eventDescription: String = "",
)
