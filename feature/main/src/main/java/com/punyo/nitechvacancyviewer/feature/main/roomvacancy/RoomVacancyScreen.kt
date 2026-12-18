package com.punyo.nitechvacancyviewer.feature.main.roomvacancy

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.punyo.nitechvacancyviewer.feature.main.R
import com.punyo.nitechvacancyviewer.core.model.RoomVacancyStatus
import com.punyo.nitechvacancyviewer.core.model.RoomEvent
import com.punyo.nitechvacancyviewer.core.model.LectureRoom
import com.punyo.nitechvacancyviewer.core.model.currentEventAt
import com.punyo.nitechvacancyviewer.core.model.vacancyAt
import com.punyo.nitechvacancyviewer.core.designsystem.theme.AppTheme
import com.punyo.nitechvacancyviewer.core.designsystem.component.TopAppBarWithBackArrowComponent
import java.time.LocalDateTime

@Composable
fun RoomVacancyScreen(
    buildingName: String,
    onBackPressed: () -> Unit = {},
    rooms: Array<LectureRoom>,
) {
    val currentTime = LocalDateTime.now()

    RoomVacancyScreenInternal(
        buildingName = buildingName,
        rooms = rooms,
        currentTime = currentTime,
        onBackPressed = onBackPressed,
    )
}

@Composable
private fun RoomVacancyScreenInternal(
    buildingName: String,
    rooms: Array<LectureRoom>,
    currentTime: LocalDateTime,
    onBackPressed: () -> Unit = {},
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBarWithBackArrowComponent(
                headerText = buildingName,
                onBackPressed = onBackPressed,
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
            Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            rooms.forEachIndexed { index, room ->
                val roomVacancyStatus = room.vacancyAt(currentTime)
                ListItem(
                    headlineContent = {
                        Text(
                            text = room.roomDisplayName,
                        )
                    },
                    leadingContent = {
                        when (roomVacancyStatus) {
                            RoomVacancyStatus.VACANT -> {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = stringResource(id = R.string.UI_LISTITEM_TEXT_VACANT),
                                    tint = MaterialTheme.colorScheme.primaryContainer,
                                )
                            }

                            RoomVacancyStatus.OCCUPY -> {
                                Icon(
                                    painter = painterResource(id = R.drawable.outline_cancel_24),
                                    contentDescription = stringResource(id = R.string.UI_LISTITEM_TEXT_OCCUPY),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    },
                    supportingContent = {
                        Text(
                            text =
                            when (roomVacancyStatus) {
                                RoomVacancyStatus.VACANT -> stringResource(id = R.string.UI_LISTITEM_TEXT_VACANT)
                                RoomVacancyStatus.OCCUPY ->
                                    stringResource(id = R.string.UI_LISTITEM_TEXT_OCCUPY).format(
                                        room.currentEventAt(currentTime)?.eventDescription ?: "",
                                    )
                            },
                        )
                    },
                )
                if (index != rooms.size - 1) HorizontalDivider()
            }
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun RoomVacancyScreen() {
    val currentTime = LocalDateTime.now()
    val rooms =
        arrayOf(
            LectureRoom(
                "部屋1",
                arrayOf(
                    RoomEvent(
                        currentTime.minusHours(1),
                        currentTime.plusHours(1),
                        "数理情報概論",
                    ),
                ),
            ),
            LectureRoom(
                "部屋2",
                arrayOf(
                    RoomEvent(
                        currentTime.plusHours(1),
                        currentTime.plusHours(2),
                        "イベント2",
                    ),
                ),
            ),
        )
    AppTheme {
        RoomVacancyScreenInternal(
            buildingName = "建物の名称",
            rooms = rooms,
            currentTime = currentTime,
        )
    }
}
