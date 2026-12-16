package com.punyo.nitechvacancyviewer.domain

import com.punyo.nitechvacancyviewer.core.domain.AuthRepository
import com.punyo.nitechvacancyviewer.core.domain.AuthResultStatus
import com.punyo.nitechvacancyviewer.core.domain.FetchFailureReason
import com.punyo.nitechvacancyviewer.core.domain.FetchRoomsResult
import com.punyo.nitechvacancyviewer.core.domain.RoomRepository
import java.time.LocalDate
import javax.inject.Inject

class InitializeRoomsDataUseCase
@Inject
constructor(
    private val authRepository: AuthRepository,
    private val roomRepository: RoomRepository,
) {
    suspend operator fun invoke(trySavedCredentials: Boolean = false): InitializeResult {
        val date = LocalDate.now()
        if (roomRepository.isRoomsDataExist(date)) {
            return InitializeResult.LoadedFromLocal
        }
        if (!authRepository.isSignedIn) {
            if (!trySavedCredentials) {
                return InitializeResult.SignInRequired
            }
            val status = authRepository.signInWithSavedCredentials()
            if (status != AuthResultStatus.SUCCESS) {
                return InitializeResult.SignInFailed(status)
            }
        }
        return when (val result = roomRepository.fetchAndSaveRoomsData(date)) {
            is FetchRoomsResult.Success -> InitializeResult.LoadedFromRemote
            is FetchRoomsResult.Failure -> InitializeResult.FetchFailed(result.reason)
        }
    }
}

sealed interface InitializeResult {
    data object LoadedFromLocal : InitializeResult

    data object LoadedFromRemote : InitializeResult

    data object SignInRequired : InitializeResult

    data class SignInFailed(
        val status: AuthResultStatus,
    ) : InitializeResult

    data class FetchFailed(
        val reason: FetchFailureReason,
    ) : InitializeResult
}
