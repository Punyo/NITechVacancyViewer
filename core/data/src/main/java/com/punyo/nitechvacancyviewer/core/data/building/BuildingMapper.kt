package com.punyo.nitechvacancyviewer.core.data.building

import com.punyo.nitechvacancyviewer.core.data.building.model.BuildingJson
import com.punyo.nitechvacancyviewer.core.model.Building

internal fun BuildingJson.toModel(): Building =
    Building(
        id = buildingNameResourceName,
        roomDisplayNames = buildingRoomDisplayNames,
    )
