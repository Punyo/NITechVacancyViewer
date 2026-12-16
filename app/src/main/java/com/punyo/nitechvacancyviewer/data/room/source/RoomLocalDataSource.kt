package com.punyo.nitechvacancyviewer.data.room.source

import android.content.Context
import com.punyo.nitechvacancyviewer.application.GsonInstance
import com.punyo.nitechvacancyviewer.data.dto.EventInfoJson
import com.punyo.nitechvacancyviewer.data.mapper.toJson
import com.punyo.nitechvacancyviewer.data.mapper.toModel
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomDao
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomDatabase
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomEntity
import com.punyo.nitechvacancyviewer.data.room.model.Room
import com.punyo.nitechvacancyviewer.data.room.model.DailyRooms
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val campusSquareHtmlParser: CampusSquareHtmlParser,
) {
    private lateinit var db: LectureRoomDatabase
    private lateinit var roomDao: LectureRoomDao
    var loadedRoomsData: DailyRooms? = null
        private set

    suspend fun getDemoRoomsData(): DailyRooms {
        roomDao =
            androidx.room.Room
                .databaseBuilder(
                    context,
                    LectureRoomDatabase::class.java,
                    "lecture_room.db",
                ).createFromAsset("lecture_room.db")
                .build()
                .lectureRoomDao()
        val acquiredData = roomDao.getAll()
        val rooms: MutableList<Room> = mutableListOf()
        for (data in acquiredData) {
            val roomDisplayName = data.roomDisplayName
            val eventsInfo =
                GsonInstance.gson
                    .fromJson(
                        data.eventsInfoJSON.replace(data.monthDay, LocalDate.now().toString()),
                        Array<EventInfoJson>::class.java,
                    ).map { it.toModel() }
                    .toTypedArray()
            rooms.add(Room(roomDisplayName, eventsInfo))
        }
        return DailyRooms(rooms.toTypedArray(), LocalDate.now())
    }

    suspend fun saveOneWeekRoomsDataToDBFromHTML(
        html: String,
        date: LocalDate,
        overwriteOldRoomsData: Boolean = true,
    ) {
        initializeDB()
        val lectureRooms = mutableListOf<LectureRoomEntity>()
        for (roomsData in campusSquareHtmlParser.parse(html, date)) {
            roomsData.rooms.forEach { room: Room ->
                lectureRooms.add(
                    LectureRoomEntity(
                        monthDay = roomsData.date.toString(),
                        roomDisplayName = room.roomDisplayName,
                        eventsInfoJSON = GsonInstance.gson.toJson(room.eventsInfo.map { it.toJson() }.toTypedArray()),
                    ),
                )
            }
        }
        if (overwriteOldRoomsData) {
            roomDao.replaceAll(lectureRooms)
        } else {
            roomDao.insertAll(lectureRooms)
        }
    }

    suspend fun clearDB() {
        initializeDB()
        roomDao.deleteAll()
    }

    suspend fun isRoomsDataExist(date: LocalDate): Boolean {
        initializeDB()
        return roomDao.isDataExistByDate(date.toString()) > 0
    }

    suspend fun loadFromDB(date: LocalDate) {
        initializeDB()
        val acquiredData = roomDao.getByDate(date.toString())
        if (acquiredData.isNotEmpty()) {
            val rooms: MutableList<Room> = mutableListOf()
            acquiredData.forEach { entity ->
                rooms.add(
                    Room(
                        roomDisplayName = entity.roomDisplayName,
                        eventsInfo =
                        GsonInstance.gson
                            .fromJson(
                                entity.eventsInfoJSON,
                                Array<EventInfoJson>::class.java,
                            ).map { it.toModel() }
                            .toTypedArray(),
                    ),
                )
            }
            loadedRoomsData = DailyRooms(rooms.toTypedArray(), date)
        } else {
            throw NullPointerException("No data found for the given date")
        }
    }

    private fun initializeDB() {
        if (this::db.isInitialized.not() || this::roomDao.isInitialized.not()) {
            db =
                androidx.room.Room
                    .databaseBuilder(
                        context,
                        LectureRoomDatabase::class.java,
                        "lecture_room",
                    ).build()
            roomDao = db.lectureRoomDao()
        }
    }
}
