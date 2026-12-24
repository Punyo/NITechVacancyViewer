package com.punyo.nitechvacancyviewer.feature.main.roomreservation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.punyo.nitechvacancyviewer.feature.main.R
import com.punyo.nitechvacancyviewer.core.model.LectureRoom

@Composable
fun RoomReservationScreen(
    modifier: Modifier = Modifier,
    roomsData: Array<LectureRoom>,
    onNavigateToReservationTable: (room: LectureRoom) -> Unit,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(roomsData.size) { index ->
            val room = roomsData[index]
            val events = room.events
            ListItem(
                modifier =
                Modifier.clickable {
                    onNavigateToReservationTable(room)
                },
                headlineContent = { Text(text = room.displayName) },
                supportingContent = {
                    if (events.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.UI_LISTITEM_TEXT_RESERVATION_NUM).format(events.size),
                        )
                    } else {
                        Text(text = stringResource(R.string.UI_LISTITEM_TEXT_NO_RESERVATION))
                    }
                },
            )
            if (index != roomsData.size - 1) HorizontalDivider()
        }
        item { HorizontalDivider() }
    }
}
