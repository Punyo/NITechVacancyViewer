package com.punyo.nitechvacancyviewer.core.model

import java.time.LocalDate

data class DailySchedule(
    val rooms: Array<LectureRoom>,
    val date: LocalDate,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DailySchedule

        return rooms.contentEquals(other.rooms)
    }

    override fun hashCode(): Int = rooms.contentHashCode()
}
