package com.zpi.musicassistant.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.MaterialTheme
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel
import kotlinx.coroutines.delay

@Composable
fun MainScreen(
    connectionViewModel: ConnectionViewModel,
    songsViewModel: SongsViewModel
) {
    val isAnyDeviceConnected = connectionViewModel.isAnyDeviceConnected.collectAsState()

    // Loading screen while waiting for initial connection check
    val loadingDelay = 3000L
    val loadingCompleted = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(loadingDelay)
        loadingCompleted.value = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        when {
            !loadingCompleted.value -> {
                LoadingScreen()
            }
            !isAnyDeviceConnected.value -> {
                connectionViewModel.checkAndMonitorDeviceConnection()
                NoConnectionScreen()
            }
            else -> {
                SongsScreen(connectionViewModel, songsViewModel)
            }
        }
    }
}