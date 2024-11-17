package com.zpi.musicassistant.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.compose.ui.Modifier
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
import com.zpi.musicassistant.utils.Player
import com.zpi.musicassistant.viewmodels.MessageViewModel

// NavHost definition for navigation between screens
@Composable
fun NavigationHost(
    modifier: Modifier,
    navController: NavHostController,
    player: Player,
    mainViewModel: MainViewModel,
    songsViewModel: SongsViewModel,
    settingsViewModel: SettingsViewModel,
    messageViewModel: MessageViewModel
) {
    NavHost(
        navController = navController,
        startDestination = HomeScreen
    ) {
        composable<HomeScreen> {
            HomeScreen(
                modifier = modifier,
                navController = navController,
                player = player,
                viewModel = mainViewModel
            )
        }
        composable<SongsScreen> {
            SongsScreen(
                modifier = modifier,
                navController = navController,
                player = player,
                songsViewModel = songsViewModel,
                mainViewModel = mainViewModel,
                messageViewModel = messageViewModel
            )
        }
        composable<AddProfileScreen> {
            AddProfileScreen(
                modifier = modifier,
                navController = navController,
                viewModel = mainViewModel
            )
        }
        composable<ProfileDetailsScreen> {
            val args = it.toRoute<ProfileDetailsScreen>()
            ProfileDetailsScreen(
                modifier = modifier,
                navController = navController,
                viewModel = mainViewModel,
                profileId = args.profileId
            )
        }
        composable<SettingsScreen> {
            SettingsScreen(
                modifier = modifier,
                navController = navController,
                viewModel = settingsViewModel,
                userId = mainViewModel.userId.value!!
            )
        }
        composable<SurveyScreen> {
            SurveyScreen(
                navController = navController,
                viewModel = mainViewModel
            )
        }
        composable<TrackDetailsScreen> {
            TrackDetailsScreen(
                navController = navController
            )
        }
    }
}