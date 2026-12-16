package com.punyo.nitechvacancyviewer.data.room.source

import android.content.Context
import com.punyo.nitechvacancyviewer.application.GsonInstance
import com.punyo.nitechvacancyviewer.data.dto.EventInfoJson
import com.punyo.nitechvacancyviewer.data.mapper.toJson
import com.punyo.nitechvacancyviewer.data.mapper.toModel
import com.punyo.nitechvacancyviewer.data.room.model.EventInfo
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomDao
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomDatabase
import com.punyo.nitechvacancyviewer.data.room.model.LectureRoomEntity
import com.punyo.nitechvacancyviewer.data.room.model.Room
import com.punyo.nitechvacancyviewer.data.room.model.DailyRooms
import dagger.hilt.android.qualifiers.ApplicationContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomLocalDataSource
@Inject
constructor(
    @ApplicationContext private val context: Context,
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
        for (i in 0..6) {
            val roomsData = extractRoomsDataModelFromHTML(html, i, date)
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

    private fun extractRoomsDataModelFromHTML(
        html: String,
        row: Int,
        earliestDayOfData: LocalDate,
    ): DailyRooms {
        val rooms: MutableList<Room> = mutableListOf()
        val table: Element =
            Jsoup.parse(html).getElementsByClass("kyuko-shisetsu-nofixed")[row]
        val tableBody: Element = table.getElementsByTag("tbody").first()!!
        val column = tableBody.getElementsByTag("tr")
        column.forEach {
            val roomDisplayName = it.getElementsByClass("kyuko-shi-shisetsunm").text()
            val eventsData =
                it
                    .getElementsByAttributeValue("valign", "top")
                    .first()!!
                    .getElementsByClass("kyuko-shi-jugyo")
            val events: MutableList<EventInfo> = mutableListOf()
            eventsData.forEach { event ->
                val eventStrings = event.text().split("　")
                val eventTimes = eventStrings[0].split("-")
                events.add(
                    EventInfo(
                        start = parseTime(eventTimes[0])?.plusDays(row.toLong()),
                        end = parseTime(eventTimes[1])?.plusDays(row.toLong()),
                        eventDescription = eventStrings[1],
                    ),
                )
            }
            rooms.add(Room(roomDisplayName, events.toTypedArray()))
        }
        return DailyRooms(rooms.toTypedArray(), earliestDayOfData.plusDays(row.toLong()))
    }

    private fun parseTime(time: String): LocalDateTime? =
        try {
            when (time) {
                "<<" -> LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
                ">>" -> LocalDateTime.now().withHour(23).withMinute(59).withSecond(0)
                else -> {
                    val timeArray = time.split(":")
                    LocalDateTime
                        .now()
                        .withHour(timeArray[0].toInt())
                        .withMinute(timeArray[1].toInt())
                        .withSecond(0)
                }
            }
        } catch (_: NumberFormatException) {
            null
        } catch (_: DateTimeException) {
            null
        }
}
