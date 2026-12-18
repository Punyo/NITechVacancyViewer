package com.punyo.nitechvacancyviewer.core.data.room

import android.content.Context
import com.punyo.nitechvacancyviewer.core.data.DataGson
import com.punyo.nitechvacancyviewer.core.data.room.model.EventInfoJson
import com.punyo.nitechvacancyviewer.core.data.room.model.LectureRoomDao
import com.punyo.nitechvacancyviewer.core.data.room.model.LectureRoomDatabase
import com.punyo.nitechvacancyviewer.core.data.room.model.LectureRoomEntity
import com.punyo.nitechvacancyviewer.core.model.LectureRoom
import com.punyo.nitechvacancyviewer.core.model.DailySchedule
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RoomLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
) {
    private lateinit var db: LectureRoomDatabase
    private lateinit var roomDao: LectureRoomDao
    var loadedRoomsData: DailySchedule? = null
        private set

    suspend fun getDemoRoomsData(): DailySchedule {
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
        val rooms: MutableList<LectureRoom> = mutableListOf()
        for (data in acquiredData) {
            val roomDisplayName = data.roomDisplayName
            val eventsInfo =
                DataGson.gson
                    .fromJson(
                        data.eventsInfoJSON.replace(data.monthDay, LocalDate.now().toString()),
                        Array<EventInfoJson>::class.java,
                    ).map { it.toModel() }
                    .toTypedArray()
            rooms.add(LectureRoom(roomDisplayName, eventsInfo))
        }
        return DailySchedule(rooms.toTypedArray(), LocalDate.now())
    }

    suspend fun saveOneWeekRoomsDataToDB(dailyRooms: List<DailySchedule>) {
        initializeDB()
        val lectureRooms = mutableListOf<LectureRoomEntity>()
        for (roomsData in dailyRooms) {
            roomsData.rooms.forEach { room: LectureRoom ->
                lectureRooms.add(
                    LectureRoomEntity(
                        monthDay = roomsData.date.toString(),
                        roomDisplayName = room.roomDisplayName,
                        eventsInfoJSON = DataGson.gson.toJson(room.eventsInfo.map { it.toJson() }.toTypedArray()),
                    ),
                )
            }
        }
        roomDao.replaceAll(lectureRooms)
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
            val rooms: MutableList<LectureRoom> = mutableListOf()
            acquiredData.forEach { entity ->
                rooms.add(
                    LectureRoom(
                        roomDisplayName = entity.roomDisplayName,
                        eventsInfo =
                        DataGson.gson
                            .fromJson(
                                entity.eventsInfoJSON,
                                Array<EventInfoJson>::class.java,
                            ).map { it.toModel() }
                            .toTypedArray(),
                    ),
                )
            }
            loadedRoomsData = DailySchedule(rooms.toTypedArray(), date)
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
