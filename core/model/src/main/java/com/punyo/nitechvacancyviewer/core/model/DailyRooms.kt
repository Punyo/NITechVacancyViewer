package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDate

data class DailyRooms(
    val rooms: Array<LectureRoom>,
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
