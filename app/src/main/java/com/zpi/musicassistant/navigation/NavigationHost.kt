package com.zpi.musicassistant.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.screens.AddProfileScreen
import com.zpi.musicassistant.screens.HomeScreen
import com.zpi.musicassistant.screens.SettingsScreen
import com.zpi.musicassistant.screens.ProfileDetailsScreen
import com.zpi.musicassistant.screens.SongsScreen
import com.zpi.musicassistant.screens.SurveyScreen
import com.zpi.musicassistant.screens.TrackDetailsScreen
import com.zpi.musicassistant.settings.SettingsViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.MessageViewModel
import com.zpi.musicassistant.viewmodels.SurveyViewModel
import com.zpi.musicassistant.viewmodels.TriggersViewModel

// NavHost definition for navigation between screens
@Composable
fun NavigationHost(
    modifier: Modifier,
    navController: NavHostController,
    mainViewModel: MainViewModel,
    songsViewModel: SongsViewModel,
    settingsViewModel: SettingsViewModel,
    messageViewModel: MessageViewModel,
    triggersViewModel: TriggersViewModel
) {
    NavHost(
        navController = navController,
        startDestination = HomeScreen
    ) {
        composable<HomeScreen> {
            HomeScreen(
                modifier = modifier,
                navController = navController,
                songsViewModel = songsViewModel,
                mainViewModel = mainViewModel
            )
        }
        composable<SongsScreen> {
            SongsScreen(
                modifier = modifier,
                navController = navController,
                messageViewModel = messageViewModel,
                songsViewModel = songsViewModel
            )
        }
        navigation(
            startDestination = AddProfileScreen.toString(),
            route = "profileFlow"
        ) {
            composable<AddProfileScreen> { _ ->
                val parentEntry = remember {
                    try {
                        navController.getBackStackEntry("profileFlow")
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                }
                val surveyViewModel: SurveyViewModel = if (parentEntry != null) {
                    hiltViewModel(parentEntry)
                } else {
                    hiltViewModel()
                }
                AddProfileScreen(
                    modifier = modifier,
                    navController = navController,
                    surveyViewModel = surveyViewModel,
                    songsViewModel = songsViewModel
                )
            }
            composable<SurveyScreen> { _ ->
                val parentEntry = remember {
                    try {
                        navController.getBackStackEntry("profileFlow")
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                }
                val surveyViewModel: SurveyViewModel = if (parentEntry != null) {
                    hiltViewModel(parentEntry)
                } else {
                    hiltViewModel()
                }
                SurveyScreen(
                    modifier = modifier,
                    navController = navController,
                    surveyViewModel = surveyViewModel,
                    songsViewModel = songsViewModel
                )
            }
        }
        navigation(
            startDestination = ProfileDetailsScreen.toString(),
            route = "profileDetailsFlow"
        ) {
            composable<ProfileDetailsScreen> {
                val args = it.toRoute<ProfileDetailsScreen>()
                val parentEntry = remember {
                    try {
                        navController.getBackStackEntry("profileDetailsFlow")
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                }
                val surveyViewModel: SurveyViewModel = if (parentEntry != null) {
                    hiltViewModel(parentEntry)
                } else {
                    hiltViewModel()
                }
                ProfileDetailsScreen(
                    modifier = modifier,
                    navController = navController,
                    viewModel = mainViewModel,
                    profileId = args.profileId,
                    surveyViewModel = surveyViewModel,
                    triggersViewModel = triggersViewModel
                )
            }
            composable<SurveyScreen> { _ ->
                val parentEntry = remember {
                    try {
                        navController.getBackStackEntry("profileDetailsFlow")
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                }
                val surveyViewModel: SurveyViewModel = if (parentEntry != null) {
                    hiltViewModel(parentEntry)
                } else {
                    hiltViewModel()
                }
                SurveyScreen(
                    modifier = modifier,
                    navController = navController,
                    surveyViewModel = surveyViewModel,
                    songsViewModel = songsViewModel
                )
            }
        }
        composable<SettingsScreen> {
            SettingsScreen(
                modifier = modifier,
                navController = navController,
                settingsViewModel = settingsViewModel,
                triggersViewModel = triggersViewModel,
                userId = mainViewModel.userId.value!!
            )
        }
        composable<TrackDetailsScreen> {
            TrackDetailsScreen(
                navController = navController,
                songsViewModel = songsViewModel
            )
        }
    }
}