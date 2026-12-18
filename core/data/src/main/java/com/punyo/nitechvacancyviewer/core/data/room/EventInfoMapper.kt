package com.punyo.nitechvacancyviewer.core.data.room

import com.punyo.nitechvacancyviewer.core.data.room.model.EventInfoJson
import com.punyo.nitechvacancyviewer.core.model.RoomEvent

internal fun EventInfoJson.toModel(): RoomEvent = RoomEvent(start, end, eventDescription)

internal fun RoomEvent.toJson(): EventInfoJson = EventInfoJson(start, end, eventDescription)
