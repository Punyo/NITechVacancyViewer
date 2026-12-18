package com.punyo.nitechvacancyviewer.core.data.room

import com.punyo.nitechvacancyviewer.core.model.DailySchedule
import com.punyo.nitechvacancyviewer.core.model.RoomEvent
import com.punyo.nitechvacancyviewer.core.model.LectureRoom
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CampusSquareHtmlParser
@Inject
constructor() {
    fun parse(
        html: String,
        earliestDayOfData: LocalDate,
    ): List<DailySchedule> = (0..6).map { row -> extractDailyScheduleFromHtml(html, row, earliestDayOfData) }

    private fun extractDailyScheduleFromHtml(
        html: String,
        row: Int,
        earliestDayOfData: LocalDate,
    ): DailySchedule {
        val rooms: MutableList<LectureRoom> = mutableListOf()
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
            val events: MutableList<RoomEvent> = mutableListOf()
            eventsData.forEach { event ->
                val eventStrings = event.text().split("　")
                val eventTimes = eventStrings[0].split("-")
                events.add(
                    RoomEvent(
                        start = parseTime(eventTimes[0])?.plusDays(row.toLong()),
                        end = parseTime(eventTimes[1])?.plusDays(row.toLong()),
                        eventDescription = eventStrings[1],
                    ),
                )
            }
            rooms.add(LectureRoom(roomDisplayName, events.toTypedArray()))
        }
        return DailySchedule(rooms.toTypedArray(), earliestDayOfData.plusDays(row.toLong()))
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
