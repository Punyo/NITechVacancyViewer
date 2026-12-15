package com.punyo.nitechvacancyviewer.data.building

import com.punyo.nitechvacancyviewer.data.building.model.Building

interface BuildingRepository {
    suspend fun getBuildings(): Array<Building>
}
