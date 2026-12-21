package com.punyo.nitechvacancyviewer.core.data.building

import android.content.Context
import com.punyo.nitechvacancyviewer.core.data.DataGson
import com.punyo.nitechvacancyviewer.core.data.R
import com.punyo.nitechvacancyviewer.core.data.building.model.BuildingsJson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class BuildingLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getBuildingsDataFromJson(): BuildingsJson =
        withContext(Dispatchers.IO) {
            val bufferedReader = BufferedReader(context.resources.openRawResource(R.raw.buildings).reader())
            val jsonString = bufferedReader.use { it.readText() }
            DataGson.gson.fromJson(jsonString, BuildingsJson::class.java)
        }
}
