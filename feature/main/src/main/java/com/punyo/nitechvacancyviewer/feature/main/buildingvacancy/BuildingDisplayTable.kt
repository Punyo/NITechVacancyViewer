package com.punyo.nitechvacancyviewer.feature.main.buildingvacancy

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.punyo.nitechvacancyviewer.feature.main.R

internal data class BuildingDisplayResources(
    @StringRes val buildingName: Int,
    @DrawableRes val buildingImage: Int,
)

internal val buildingDisplayTable: Map<String, BuildingDisplayResources> =
    mapOf(
        "BUILDING_1" to
            BuildingDisplayResources(
                R.string.BUILDING_1,
                R.drawable.thumbnail_building1,
            ),
        "BUILDING_2" to
            BuildingDisplayResources(
                R.string.BUILDING_2,
                R.drawable.thumbnail_building2,
            ),
        "BUILDING_12" to
            BuildingDisplayResources(
                R.string.BUILDING_12,
                R.drawable.thumbnail_building12,
            ),
        "BUILDING_23" to
            BuildingDisplayResources(
                R.string.BUILDING_23,
                R.drawable.thumbnail_building23,
            ),
        "BUILDING_51" to
            BuildingDisplayResources(
                R.string.BUILDING_51,
                R.drawable.thumbnail_building51,
            ),
        "BUILDING_52" to
            BuildingDisplayResources(
                R.string.BUILDING_52,
                R.drawable.thumbnail_building52,
            ),
        "BUILDING_NITECHHALL" to
            BuildingDisplayResources(
                R.string.BUILDING_NITECHHALL,
                R.drawable.thumbnail_nitechhall,
            ),
    )
