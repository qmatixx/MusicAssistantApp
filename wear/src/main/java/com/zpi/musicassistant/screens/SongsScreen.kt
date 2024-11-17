package com.zpi.musicassistant.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.zpi.musicassistant.R
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel

@Composable
fun SongsScreen(
    connectionViewModel: ConnectionViewModel,
    songsViewModel: SongsViewModel
) {
    Scaffold(
        timeText = { TimeText() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val playerState = songsViewModel.playerState.collectAsState()

            Text(text = "${playerState.value.title}", style = MaterialTheme.typography.title2)
            Text(text = "${playerState.value.artists}", style = MaterialTheme.typography.body2)
            Spacer(modifier = Modifier.height(10.dp))
            Row {
                Button(
                    onClick = {
                        connectionViewModel.checkDeviceConnection()
                        songsViewModel.sendPause()
                    },
                    modifier = Modifier.padding(2.dp),
                    // High emphasis button colors
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.primaryVariant,
                        contentColor = MaterialTheme.colors.onPrimary
                    )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_play),
                        contentDescription = "Play",
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onPrimary)
                    )
                }
                Button(
                    onClick = {
                        connectionViewModel.checkDeviceConnection()
                        songsViewModel.sendPause()
                    },
                    modifier = Modifier.padding(2.dp),
                    // Medium emphasis button colors
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.surface,
                        contentColor = MaterialTheme.colors.onSurface
                    )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pause),
                        contentDescription = "Pause",
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onSurface)
                    )
                }
            }
        }
    }
}