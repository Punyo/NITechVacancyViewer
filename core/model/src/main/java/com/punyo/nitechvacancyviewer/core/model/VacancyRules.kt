package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDateTime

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
