package com.punyo.nitechvacancyviewer.data.room

import com.punyo.nitechvacancyviewer.data.room.model.RoomsDataModel
import java.time.LocalDate

interface RoomRepository {
    fun setDemoMode(isDemoMode: Boolean)

    suspend fun isRoomsDataExist(date: LocalDate): Boolean

    suspend fun saveToDBFromHTML(
        html: String,
        date: LocalDate,
    )

    suspend fun getTodayRoomsData(): RoomsDataModel?

    suspend fun clearDB()
}
