package com.punyo.nitechvacancyviewer.data.room

import com.punyo.nitechvacancyviewer.data.room.model.DailyRooms
import com.punyo.nitechvacancyviewer.data.room.source.CampusSquareHtmlParser
import com.punyo.nitechvacancyviewer.data.room.source.RoomLocalDataSource
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRepositoryImpl
@Inject
constructor(
    private val roomLocalDatasource: RoomLocalDataSource,
    private val campusSquareHtmlParser: CampusSquareHtmlParser,
) : RoomRepository {
    @Volatile
    private var isDemoMode: Boolean = false

    override fun setDemoMode(isDemoMode: Boolean) {
        this.isDemoMode = isDemoMode
    }

    override suspend fun isRoomsDataExist(date: LocalDate): Boolean =
        if (!isDemoMode) {
            roomLocalDatasource.isRoomsDataExist(date)
        } else {
            true
        }

    override suspend fun saveToDBFromHTML(
        html: String,
        date: LocalDate,
    ) {
        if (!isDemoMode) {
            roomLocalDatasource.saveOneWeekRoomsDataToDB(
                campusSquareHtmlParser.parse(html, date),
            )
        }
    }

    override suspend fun getTodayRoomsData(): DailyRooms? {
        if (!isDemoMode) {
            val currentDate = LocalDate.now()
            if (currentDate != roomLocalDatasource.loadedRoomsData?.date) {
                if (isRoomsDataExist(currentDate)) {
                    roomLocalDatasource.loadFromDB(currentDate)
                } else {
                    return null
                }
            }
            return roomLocalDatasource.loadedRoomsData
        } else {
            return roomLocalDatasource.getDemoRoomsData()
        }
    }

    override suspend fun clearDB() {
        roomLocalDatasource.clearDB()
    }
}
