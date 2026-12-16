package com.punyo.nitechvacancyviewer.data.building

import com.punyo.nitechvacancyviewer.core.data.building.toModel
import com.punyo.nitechvacancyviewer.core.domain.BuildingRepository
import com.punyo.nitechvacancyviewer.core.model.Building
import com.punyo.nitechvacancyviewer.data.building.source.BuildingLocalDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildingRepositoryImpl
@Inject
constructor(
    private val buildingLocalDatasource: BuildingLocalDataSource,
) : BuildingRepository {
    override suspend fun getBuildings(): Array<Building> {
        val buildingsJson = buildingLocalDatasource.getBuildingsDataFromJson()
        return buildingsJson.buildingsData.map { it.toModel() }.toTypedArray()
    }
}
