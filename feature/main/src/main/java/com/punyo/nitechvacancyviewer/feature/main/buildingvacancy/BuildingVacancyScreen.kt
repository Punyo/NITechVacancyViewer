package com.punyo.nitechvacancyviewer.feature.main.buildingvacancy

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.punyo.nitechvacancyviewer.feature.main.R
import com.punyo.nitechvacancyviewer.core.model.LectureRoom
import com.punyo.nitechvacancyviewer.core.model.vacantCountAt
import com.punyo.nitechvacancyviewer.core.designsystem.component.LastUpdateTimeTextComponent
import com.punyo.nitechvacancyviewer.core.designsystem.component.LoadingProgressIndicatorComponent
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildingVacancyScreen(
    modifier: Modifier = Modifier,
    onNavigateToRoomVacancy: (buildingName: String, rooms: Array<LectureRoom>) -> Unit,
    onRefreshVacancy: () -> Unit,
    isRefreshVacancy: Boolean,
    lastVacancyRefreshTimeString: String,
    roomsData: Array<LectureRoom>,
    viewModel: VacancyComponentViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val currentState by viewModel.uiState.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    LaunchedEffect(key1 = Unit) {
        viewModel.loadBuildings()
    }
    if (currentState.buildings != null) {
        val displayedBuildings =
            currentState.buildings!!
                .mapNotNull { building ->
                    buildingDisplayTable[building.id]?.let { displayResources ->
                        building to displayResources
                    }
                }
        PullToRefreshBox(
            modifier = modifier.padding(start = 8.dp, end = 8.dp),
            state = pullToRefreshState,
            isRefreshing = isRefreshVacancy,
            onRefresh = onRefreshVacancy,
        ) {
            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize(),
                columns = GridCells.Fixed(2),
            ) {
                item(span = { GridItemSpan(maxCurrentLineSpan) }) {
                    LastUpdateTimeTextComponent(lastUpdateTimeString = lastVacancyRefreshTimeString)
                }
                items(displayedBuildings.size) { index ->
                    val (buildingData, displayResources) = displayedBuildings[index]
                    val registeredRoomsData =
                        roomsData
                            .filter { room ->
                                buildingData.roomDisplayNames.contains(room.roomDisplayName)
                            }.toTypedArray()
                    val numberOfVacantRooms =
                        registeredRoomsData.vacantCountAt(LocalDateTime.now())
                    BuildingsCard(
                        modifier = Modifier.padding(8.dp),
                        buildingName = displayResources.buildingName,
                        buildingImage = displayResources.buildingImage,
                        numberOfVacantRooms = numberOfVacantRooms,
                        numberOfRooms = buildingData.roomDisplayNames.size.toUInt(),
                        onClick = {
                            onNavigateToRoomVacancy(
                                context.getString(displayResources.buildingName),
                                registeredRoomsData,
                            )
                        },
                    )
                }
            }
        }
    } else {
        LoadingProgressIndicatorComponent()
    }
}

@Composable
fun BuildingsCard(
    modifier: Modifier = Modifier,
    @StringRes buildingName: Int,
    @DrawableRes buildingImage: Int,
    numberOfVacantRooms: UInt,
    numberOfRooms: UInt,
    onClick: () -> Unit,
) {
    ElevatedCard(
        modifier = modifier.clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Image(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(MaterialTheme.shapes.medium),
            painter = painterResource(id = buildingImage),
            contentScale = ContentScale.Crop,
            contentDescription = stringResource(id = buildingName),
        )
        Text(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            text = stringResource(id = buildingName),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            text =
            stringResource(id = R.string.UI_CARD_TEXT_VACANTANDMAXROOMS).format(
                numberOfVacantRooms.toInt(),
                numberOfRooms.toInt(),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
