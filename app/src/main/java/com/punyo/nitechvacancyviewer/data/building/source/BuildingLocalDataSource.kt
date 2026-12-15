package com.punyo.nitechvacancyviewer.data.building.source

import android.content.Context
import com.punyo.nitechvacancyviewer.R
import com.punyo.nitechvacancyviewer.application.GsonInstance
import com.punyo.nitechvacancyviewer.data.building.model.BuildingsDataModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildingLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getBuildingsDataFromJson(): BuildingsDataModel =
        withContext(Dispatchers.IO) {
            val bufferedReader = BufferedReader(context.resources.openRawResource(R.raw.buildings).reader())
            val jsonString = bufferedReader.use { it.readText() }
            GsonInstance.gson.fromJson(jsonString, BuildingsDataModel::class.java)
        }
}
