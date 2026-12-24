package com.punyo.nitechvacancyviewer.feature.startup.initialize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.punyo.nitechvacancyviewer.core.domain.FetchFailureReason
import com.punyo.nitechvacancyviewer.core.domain.InitializeResult
import com.punyo.nitechvacancyviewer.core.domain.InitializeRoomsDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InitializeScreenViewModel
@Inject
constructor(
    private val initializeRoomsDataUseCase: InitializeRoomsDataUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(InitializeScreenUiState())
    val uiState: StateFlow<InitializeScreenUiState> = state.asStateFlow()

    fun initialize() {
        invoke()
    }

    private fun invoke(trySavedCredentials: Boolean = false) {
        state.value = state.value.copy(fetchFailureReason = null)
        viewModelScope.launch {
            when (val result = initializeRoomsDataUseCase(trySavedCredentials)) {
                InitializeResult.LoadedFromLocal,
                InitializeResult.LoadedFromRemote,
                -> state.value = state.value.copy(loadedRoomsDataFromDB = true)

                InitializeResult.SignInRequired ->
                    state.value = state.value.copy(showAskForSignInDialog = true)

                is InitializeResult.SignInFailed ->
                    state.value =
                        state.value.copy(signedInWithSavedCredentialsOrAlreadySignedIn = false)

                is InitializeResult.FetchFailed ->
                    state.value = state.value.copy(fetchFailureReason = result.reason)
            }
        }
    }

    fun tryToSignInWithSavedCredentials() {
        invoke(trySavedCredentials = true)
    }

    fun changeAskForSignInDialogVisibility(visible: Boolean) {
        state.value = state.value.copy(showAskForSignInDialog = visible)
    }

    fun consumeFetchFailure() {
        state.value = state.value.copy(fetchFailureReason = null)
    }

    fun currentErrorShowed() {
        state.value = state.value.copy(errorMessage = null)
    }

    fun setErrorMessage(
        message: String,
        actionLabel: String,
        onClickAction: () -> Unit,
    ) {
        state.value =
            state.value.copy(errorMessage = ErrorMessage(message, actionLabel, onClickAction))
    }
}

data class ErrorMessage(
    val message: String,
    val actionLabel: String,
    val onClickAction: () -> Unit,
)

data class InitializeScreenUiState(
    val signedInWithSavedCredentialsOrAlreadySignedIn: Boolean? = null,
    val loadedRoomsDataFromDB: Boolean? = null,
    val fetchFailureReason: FetchFailureReason? = null,
    val showAskForSignInDialog: Boolean = false,
    val errorMessage: ErrorMessage? = null,
)
