package com.punyo.nitechvacancyviewer.ui.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.punyo.nitechvacancyviewer.core.model.LectureRoom
import com.punyo.nitechvacancyviewer.core.model.ThemeSettings
import com.punyo.nitechvacancyviewer.core.designsystem.theme.AppTheme
import com.punyo.nitechvacancyviewer.feature.main.roomreservation.ReservationTableScreen
import com.punyo.nitechvacancyviewer.feature.startup.initialize.InitializeScreen
import com.punyo.nitechvacancyviewer.feature.main.MainScreen
import com.punyo.nitechvacancyviewer.feature.main.roomvacancy.RoomVacancyScreen
import com.punyo.nitechvacancyviewer.feature.setting.SettingScreen
import com.punyo.nitechvacancyviewer.feature.startup.signin.SignInScreen

const val ROOM_VACANCY_SCREEN_ROUTE = "RoomVacancyScreen/{buildingName}/{roomsData}"
const val ROOM_VACANCY_SCREEN_ARG_BUILDING_NAME = "buildingName"
const val ROOM_VACANCY_SCREEN_ARG_ROOMS_DATA = "roomsData"
const val RESERVATION_TABLE_SCREEN_ROUTE = "ReservationTableScreen/{roomData}"
const val RESERVATION_TABLE_SCREEN_ARG_ROOM_DATA = "roomData"

fun roomVacancyScreenRoute(
    buildingName: String,
    roomsData: String,
): String =
    ROOM_VACANCY_SCREEN_ROUTE
        .replace("{$ROOM_VACANCY_SCREEN_ARG_BUILDING_NAME}", buildingName)
        .replace("{$ROOM_VACANCY_SCREEN_ARG_ROOMS_DATA}", roomsData)

fun reservationTableScreenRoute(roomData: String): String =
    RESERVATION_TABLE_SCREEN_ROUTE.replace("{$RESERVATION_TABLE_SCREEN_ARG_ROOM_DATA}", roomData)

@Composable
fun MainNavigation(
    navController: NavHostController = rememberNavController(),
    navigationViewModel: MainNavigationViewModel = hiltViewModel(),
) {
    val themeSettings by navigationViewModel.currentTheme.collectAsStateWithLifecycle()
    val isDarkTheme =
        when (themeSettings) {
            ThemeSettings.LIGHT -> false
            ThemeSettings.DARK -> true
            else -> isSystemInDarkTheme()
        }

    AppTheme(isDarkTheme) {
        NavHost(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            startDestination = ScreenDestinations.Initialize.name,
        ) {
            composable(ScreenDestinations.Initialize.name) {
                InitializeScreen(
                    onLoadedRoomsData = {
                        navigateOneSide(
                            navController,
                            ScreenDestinations.Initialize,
                            ScreenDestinations.Main,
                        )
                    },
                    onFailedSignInWithSavedCredentials = {
                        navigateOneSide(
                            navController,
                            ScreenDestinations.Initialize,
                            ScreenDestinations.SignIn,
                        )
                    },
                )
            }
            composable(ScreenDestinations.SignIn.name) {
                SignInScreen(onSignInSuccess = {
                    navigateOneSide(
                        navController,
                        ScreenDestinations.SignIn,
                        ScreenDestinations.Initialize,
                    )
                })
            }
            composable(ScreenDestinations.Main.name) {
                MainScreen(
                    onRequireInitialization = {
                        navController.navigate(ScreenDestinations.Initialize.name)
                    },
                    onNavigateToRoomVacancy = { buildingName, rooms ->
                        navController.navigate(
                            roomVacancyScreenRoute(buildingName, NavGson.gson.toJson(rooms)),
                        )
                    },
                    onNavigateToReservationTable = { room ->
                        navController.navigate(
                            reservationTableScreenRoute(NavGson.gson.toJson(room)),
                        )
                    },
                    settingContent = { modifier ->
                        SettingScreen(
                            modifier,
                            onSignedOut = {
                                navController.navigate(ScreenDestinations.SignIn.name)
                            },
                        )
                    },
                )
            }
            composable(
                route = ROOM_VACANCY_SCREEN_ROUTE,
                arguments =
                listOf(
                    navArgument(ROOM_VACANCY_SCREEN_ARG_BUILDING_NAME) {
                        type = NavType.StringType
                    },
                    navArgument(ROOM_VACANCY_SCREEN_ARG_ROOMS_DATA) {
                        type = NavType.StringType
                    },
                ),
            ) { backStackEntry ->
                val buildingName =
                    backStackEntry.arguments?.getString(ROOM_VACANCY_SCREEN_ARG_BUILDING_NAME)
                        ?: ""
                val roomVacancy =
                    backStackEntry.arguments?.getString(ROOM_VACANCY_SCREEN_ARG_ROOMS_DATA)
                        ?: ""

                RoomVacancyScreen(
                    buildingName = buildingName,
                    onBackPressed = { navController.popBackStack() },
                    rooms = NavGson.gson.fromJson(roomVacancy, Array<LectureRoom>::class.java),
                )
            }
            composable(
                route = RESERVATION_TABLE_SCREEN_ROUTE,
                arguments =
                listOf(
                    navArgument(RESERVATION_TABLE_SCREEN_ARG_ROOM_DATA) {
                        type = NavType.StringType
                    },
                ),
            ) { backStackEntry ->
                val roomData =
                    backStackEntry.arguments?.getString(RESERVATION_TABLE_SCREEN_ARG_ROOM_DATA)

                ReservationTableScreen(
                    roomData = NavGson.gson.fromJson(roomData, LectureRoom::class.java),
                    onBackPressed = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun navigateOneSide(
    navController: NavHostController,
    from: ScreenDestinations,
    to: ScreenDestinations,
) {
    navController.navigate(to.name) {
        popUpTo(from.name) { inclusive = true }
    }
}

enum class ScreenDestinations {
    Initialize,
    SignIn,
    Main,
}
