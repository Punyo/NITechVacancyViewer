package com.punyo.nitechvacancyviewer.data.building

import com.punyo.nitechvacancyviewer.core.model.Building

interface BuildingRepository {
    suspend fun getBuildings(): Array<Building>
}
