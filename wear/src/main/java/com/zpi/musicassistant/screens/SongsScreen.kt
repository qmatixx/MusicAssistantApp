package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel

@Composable
fun SongsScreen(
    connectionViewModel: ConnectionViewModel,
    songsViewModel: SongsViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isAnyDeviceConnected = connectionViewModel.isAnyDeviceConnected.collectAsState()
//        val nearbyNodesIds = connectionViewModel.nearbyNodesIds.collectAsState()
//        val allNodesIds = connectionViewModel.allNodesIds.collectAsState()
        val receivedMessagePath = songsViewModel.receivedMessagePath.collectAsState()

        Button(onClick = {
            // TODO call viewModel function to send request to phone app
            connectionViewModel.checkDeviceConnection() // for display purposes
            songsViewModel.sendPlay()
        }) {
            Text(text = "Play")
        }
        Button(onClick = {
            // TODO call viewModel function to send request to phone app
            connectionViewModel.checkDeviceConnection() // for display purposes
            songsViewModel.sendPause()
//            connectionViewModel.fetchAllNodesIds()
//            connectionViewModel.fetchNearbyNodesIds()
        }) {
            Text(text = "Pause")
        }
        Text(text = "Connection: ${isAnyDeviceConnected.value}")
//        Text(text = "Nearby nodes IDs: ${nearbyNodesIds.value}")
//        Text(text = "All nodes IDs: ${allNodesIds.value}")
        Text(text = "Received: ${receivedMessagePath.value}")

    }
}