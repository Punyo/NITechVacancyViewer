package com.punyo.nitechvacancyviewer.data.room

import android.util.Log
import com.punyo.nitechvacancyviewer.application.enums.FetchFailureReason
import com.punyo.nitechvacancyviewer.application.enums.FetchRoomsResult
import com.punyo.nitechvacancyviewer.data.room.model.DailyRooms
import com.punyo.nitechvacancyviewer.data.room.source.CampusSquareHtmlParser
import com.punyo.nitechvacancyviewer.data.room.source.CampusSquareWebFetchException
import com.punyo.nitechvacancyviewer.data.room.source.CampusSquareWebFetchFailure
import com.punyo.nitechvacancyviewer.data.room.source.CampusSquareWebFetcher
import com.punyo.nitechvacancyviewer.data.room.source.RoomLocalDataSource
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRepositoryImpl
@Inject
constructor(
    private val roomLocalDatasource: RoomLocalDataSource,
    private val campusSquareHtmlParser: CampusSquareHtmlParser,
    private val campusSquareWebFetcher: CampusSquareWebFetcher,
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

    override suspend fun fetchAndSaveRoomsData(date: LocalDate): FetchRoomsResult {
        if (isDemoMode) {
            return FetchRoomsResult.Success
        }
        return try {
            val html = campusSquareWebFetcher.fetchRoomsHtml()
            saveToDBFromHTML(html, date)
            FetchRoomsResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: CampusSquareWebFetchException) {
            FetchRoomsResult.Failure(e.failure.toFetchFailureReason())
        } catch (e: Exception) {
            Log.e("RoomLocalDatasource", e.stackTraceToString())
            FetchRoomsResult.Failure(FetchFailureReason.LayoutChanged)
        }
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

private fun CampusSquareWebFetchFailure.toFetchFailureReason(): FetchFailureReason =
    when (this) {
        CampusSquareWebFetchFailure.NetworkUnavailable -> FetchFailureReason.NetworkUnavailable
        is CampusSquareWebFetchFailure.HttpError -> FetchFailureReason.HttpError(statusCode)
    }
