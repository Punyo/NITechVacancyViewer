package com.punyo.nitechvacancyviewer.core.domain

import com.punyo.nitechvacancyviewer.core.model.Building

interface BuildingRepository {
    suspend fun getBuildings(): Array<Building>
}
