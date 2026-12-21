package com.punyo.nitechvacancyviewer.feature.main

import java.time.format.DateTimeFormatter

object CommonDateTimeFormater {
    val formatter: DateTimeFormatter
        get() = DateTimeFormatter.ofPattern("HH:mm")
}
