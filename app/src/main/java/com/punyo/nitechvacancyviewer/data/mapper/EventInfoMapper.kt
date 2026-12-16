package com.punyo.nitechvacancyviewer.data.mapper

import com.punyo.nitechvacancyviewer.data.dto.EventInfoJson
import com.punyo.nitechvacancyviewer.data.room.model.EventInfo

fun EventInfoJson.toModel(): EventInfo = EventInfo(start, end, eventDescription)

fun EventInfo.toJson(): EventInfoJson = EventInfoJson(start, end, eventDescription)
