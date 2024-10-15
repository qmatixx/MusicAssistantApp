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
import com.zpi.musicassistant.utils.Player
import kotlinx.serialization.Serializable

// NavHost definition for navigation between screens
@Composable
fun NavigationHost(
    modifier: Modifier,
    navController: NavHostController,
    player: Player,
    mainViewModel: MainViewModel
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
        composable<AddProfileScreen> {
            AddProfileScreen()
        }
        composable<ProfileDetailsScreen> {
            val args = it.toRoute<ProfileDetailsScreen>()
            ProfileDetailsScreen(profileId = args.profileId)
        }
        composable<SettingsScreen> {
            SettingsScreen()
        }
    }
}

// Serializable objects for navigation
@Serializable
object HomeScreen

@Serializable
object AddProfileScreen

@Serializable
data class ProfileDetailsScreen(
    val profileId: Int
)

@Serializable
object SettingsScreen