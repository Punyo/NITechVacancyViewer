package com.punyo.nitechvacancyviewer.core.domain

import com.punyo.nitechvacancyviewer.core.model.DailySchedule
import java.time.LocalDate

interface RoomRepository {
    fun setDemoMode(isDemoMode: Boolean)

    suspend fun isRoomsDataExist(date: LocalDate): Boolean

    suspend fun fetchAndSaveRoomsData(date: LocalDate): FetchRoomsResult

    suspend fun getTodayRoomsData(): DailySchedule?

    suspend fun clearDB()
}
