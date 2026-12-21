package com.punyo.nitechvacancyviewer.core.data.building.model

import com.google.gson.annotations.SerializedName

internal data class BuildingsJson(
    @SerializedName("buildingsData")
    val buildingsData: Array<BuildingJson>,
)
