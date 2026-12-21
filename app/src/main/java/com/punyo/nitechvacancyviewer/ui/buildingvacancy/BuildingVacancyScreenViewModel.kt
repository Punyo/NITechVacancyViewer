package com.punyo.nitechvacancyviewer.ui.buildingvacancy

import androidx.lifecycle.ViewModel
import com.punyo.nitechvacancyviewer.data.building.BuildingRepository
import com.punyo.nitechvacancyviewer.data.building.model.Building
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class VacancyComponentViewModel
@Inject
constructor(
    private val buildingRepository: BuildingRepository,
) : ViewModel() {
    private val state = MutableStateFlow(VacancyComponentUiState())
    val uiState: StateFlow<VacancyComponentUiState> = state.asStateFlow()

    suspend fun loadBuildings() {
        val buildings = buildingRepository.getBuildings()
        state.value = state.value.copy(buildings = buildings)
    }
}

data class VacancyComponentUiState(
    val buildings: Array<Building>? = null,
)
