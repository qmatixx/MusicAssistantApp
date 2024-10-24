package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.composables.UpperScreenTitleBar

@Composable
fun ProfileDetailsScreen(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: MainViewModel,
    profileId: Int
) {
    // TODO fetch profile details from viewModel using profileId
    Box(modifier = modifier.fillMaxSize()) {
        // TODO change title to profile name
        UpperScreenTitleBar(
            title = "Profile Details",
            navController = navController
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Profile Details",
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
            Text(
                text = "Profile ID: $profileId",
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
        }
    }
}