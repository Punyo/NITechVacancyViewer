package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDateTime

fun RoomEvent.occupiesAt(time: LocalDateTime): Boolean =
    start == null || end == null || (time.isAfter(start) && time.isBefore(end))

fun LectureRoom.vacancyAt(time: LocalDateTime): RoomVacancyStatus =
    if (eventsInfo.any { it.occupiesAt(time) }) RoomVacancyStatus.OCCUPY else RoomVacancyStatus.VACANT

fun LectureRoom.currentEventAt(time: LocalDateTime): RoomEvent? =
    eventsInfo.find {
        it.start != null && it.end != null &&
            time.isAfter(it.start) && time.isBefore(it.end)
    } ?: eventsInfo.find { it.start == null || it.end == null }

fun LectureRoom.nextEventAfter(now: LocalDateTime): NextEventResult {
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

fun Array<LectureRoom>.vacantCountAt(time: LocalDateTime): UInt =
    filter { room ->
        room.vacancyAt(time) == RoomVacancyStatus.VACANT
    }.size
        .toUInt()
