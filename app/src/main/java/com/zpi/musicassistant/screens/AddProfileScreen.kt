package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.navigation.HomeScreen


@Composable
fun AddProfileScreen(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: MainViewModel
) {
    Scaffold(
        topBar = {
            TopScreenBar(
                title = stringResource(R.string.add_profile_screen_title),
                navController = navController
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // temp text
                Text(
                    text = "Add Profile Screen content",
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                )
                // test navigation
                Button(onClick = { navController.navigate(HomeScreen) }) {
                    Text(text = "Go to Home Screen Bad")
                }
                Button(onClick = {
                    navController.navigate(HomeScreen) {
                        popUpTo(HomeScreen) { inclusive = true }
                        launchSingleTop = true
                    }
                }) {
                    Text(text = "Go to Home Screen Good")
                }
            }
        }
    )
}