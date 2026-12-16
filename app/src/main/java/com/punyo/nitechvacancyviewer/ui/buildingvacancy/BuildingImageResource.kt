package com.punyo.nitechvacancyviewer.ui.buildingvacancy

import androidx.annotation.DrawableRes
import com.punyo.nitechvacancyviewer.R

@DrawableRes
internal fun buildingImageResourceOf(buildingId: String): Int =
    when (buildingId) {
        "BUILDING_1" -> R.drawable.thumbnail_building1
        "BUILDING_2" -> R.drawable.thumbnail_building2
        "BUILDING_12" -> R.drawable.thumbnail_building12
        "BUILDING_23" -> R.drawable.thumbnail_building23
        "BUILDING_51" -> R.drawable.thumbnail_building51
        "BUILDING_52" -> R.drawable.thumbnail_building52
        "BUILDING_NITECHHALL" -> R.drawable.thumbnail_nitechhall
        else -> 0
    }
