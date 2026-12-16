package com.punyo.nitechvacancyviewer.data.mapper

import com.punyo.nitechvacancyviewer.core.model.Building
import com.punyo.nitechvacancyviewer.data.dto.BuildingJson

fun BuildingJson.toModel(): Building =
    Building(
        id = buildingNameResourceName,
        roomDisplayNames = buildingRoomDisplayNames,
    )
