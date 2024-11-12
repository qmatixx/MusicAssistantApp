package com.zpi.musicassistant.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.zpi.musicassistant.R
import com.zpi.musicassistant.viewmodels.TestViewModel

@Composable
fun TempCommunicator(
    testViewModel: TestViewModel
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isAnyDeviceConnected = testViewModel.isAnyDeviceConnected.collectAsState()
//        val nearbyNodesIds = connectionViewModel.nearbyNodesIds.collectAsState()
//        val allNodesIds = connectionViewModel.allNodesIds.collectAsState()
        val receivedMessagePath = testViewModel.receivedMessagePath.collectAsState()

        Button(onClick = {
            // TODO call viewModel function to send request to phone app
            testViewModel.checkDeviceConnection() // for display purposes
            testViewModel.sendPlay()
        }) {
            Text(text = "Play")
        }
        Button(onClick = {
            // TODO call viewModel function to send request to phone app
            testViewModel.checkDeviceConnection() // for display purposes
            testViewModel.sendPause()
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