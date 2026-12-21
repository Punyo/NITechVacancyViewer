package com.punyo.nitechvacancyviewer.data.dto

import com.google.gson.annotations.SerializedName

data class BuildingsJson(
    @SerializedName("buildingsData")
    val buildingsData: Array<BuildingJson>,
)
