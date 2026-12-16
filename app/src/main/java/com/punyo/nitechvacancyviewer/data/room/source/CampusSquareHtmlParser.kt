package com.punyo.nitechvacancyviewer.data.room.source

import com.punyo.nitechvacancyviewer.data.room.model.DailyRooms
import com.punyo.nitechvacancyviewer.data.room.model.EventInfo
import com.punyo.nitechvacancyviewer.data.room.model.Room
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampusSquareHtmlParser
@Inject
constructor() {
    fun parse(
        html: String,
        earliestDayOfData: LocalDate,
    ): List<DailyRooms> = (0..6).map { row -> extractDailyRoomsFromHtml(html, row, earliestDayOfData) }

    private fun extractDailyRoomsFromHtml(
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
