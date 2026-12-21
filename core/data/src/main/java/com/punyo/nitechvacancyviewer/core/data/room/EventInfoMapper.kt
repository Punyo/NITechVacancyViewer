package com.punyo.nitechvacancyviewer.core.data.room

import com.punyo.nitechvacancyviewer.core.data.room.model.EventInfoJson
import com.punyo.nitechvacancyviewer.core.model.EventInfo

internal fun EventInfoJson.toModel(): EventInfo = EventInfo(start, end, eventDescription)

internal fun EventInfo.toJson(): EventInfoJson = EventInfoJson(start, end, eventDescription)
