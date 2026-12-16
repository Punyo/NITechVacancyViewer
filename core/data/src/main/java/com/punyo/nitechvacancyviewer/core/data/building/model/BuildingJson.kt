package com.punyo.nitechvacancyviewer.core.data.building.model

import com.google.gson.annotations.SerializedName

internal data class BuildingJson(
    @SerializedName("buildingNameResourceName")
    val buildingNameResourceName: String,
    @SerializedName("buildingImageResourceName")
    val buildingImageResourceName: String,
    @SerializedName("buildingRoomDisplayNames")
    val buildingRoomDisplayNames: Array<String>,
)
