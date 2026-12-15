package com.punyo.nitechvacancyviewer.data.room.model

import com.punyo.nitechvacancyviewer.application.CommonDateTimeFormater
import com.punyo.nitechvacancyviewer.application.enums.RoomVacancyStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class DailyRooms(
    val rooms: Array<Room>,
    val date: LocalDate,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DailyRooms

        return rooms.contentEquals(other.rooms)
    }

    override fun hashCode(): Int = rooms.contentHashCode()
}

data class Room(
    val roomDisplayName: String,
    val eventsInfo: Array<EventInfo>,
)

data class EventInfo(
    val start: LocalDateTime?,
    val end: LocalDateTime?,
    val eventDescription: String = "",
) {
    fun getStartAndEndString(): String {
        val formatter = CommonDateTimeFormater.formatter
        val startStr = start?.format(formatter) ?: "不明"
        val endStr = end?.format(formatter) ?: "不明"
        return "$startStr ～ $endStr"
    }
}

sealed class NextEventResult {
    data class Known(val minutes: Int) : NextEventResult()
    object Unknown : NextEventResult()
    object None : NextEventResult()
}

fun EventInfo.occupiesAt(time: LocalDateTime): Boolean =
    start == null || end == null || (time.isAfter(start) && time.isBefore(end))

fun Room.vacancyAt(time: LocalDateTime): RoomVacancyStatus =
    if (eventsInfo.any { it.occupiesAt(time) }) RoomVacancyStatus.OCCUPY else RoomVacancyStatus.VACANT

fun Room.currentEventAt(time: LocalDateTime): EventInfo? =
    eventsInfo.find {
        it.start != null && it.end != null &&
            time.isAfter(it.start) && time.isBefore(it.end)
    } ?: eventsInfo.find { it.start == null || it.end == null }

fun Room.nextEventAfter(now: LocalDateTime): NextEventResult {
    val nextEvent =
        eventsInfo
            .filter { event ->
                event.start != null && now.isBefore(event.start)
            }.minByOrNull { it.start!! }
    return when {
        nextEvent != null -> {
            val diff =
                nextEvent.start!!.toLocalTime().toSecondOfDay() - now.toLocalTime().toSecondOfDay()
            NextEventResult.Known(diff / 60)
        }

        eventsInfo.any { it.start == null } -> NextEventResult.Unknown
        else -> NextEventResult.None
    }
}

fun Array<Room>.vacantCountAt(time: LocalDateTime): UInt =
    filter { room ->
        room.vacancyAt(time) == RoomVacancyStatus.VACANT
    }.size
        .toUInt()
