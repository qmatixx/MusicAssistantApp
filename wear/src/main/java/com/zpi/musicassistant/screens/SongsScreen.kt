package com.zpi.musicassistant.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.health.services.client.data.ComparisonType
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.PermissionState
import com.zpi.musicassistant.R
import com.zpi.musicassistant.TAG_HS
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.TriggersViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SongsScreen(
    connectionViewModel: ConnectionViewModel,
    songsViewModel: SongsViewModel,
    triggersViewModel: TriggersViewModel,
    permissionsState: MultiplePermissionsState
) {
    LaunchedEffect(Unit) {
        if (!permissionsState.allPermissionsGranted) {
//            triggersViewModel.registerForTriggers()
//        } else {
            val revoked = permissionsState.revokedPermissions.forEach {
                Log.e(TAG_HS, "revoked: ${it.permission}")
            }
            Log.e(TAG_HS, "revoked: $revoked")
            triggersViewModel.unregisterFromTriggers()
        }
    }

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
            val detectedTriggerEvents = triggersViewModel.detectedTriggerEvents.collectAsState()

//            // TODO TEMP remove
//            val triggerScreen by remember {mutableStateOf<Boolean>(false)}
//            if (triggerScreen) {
//                if (detectedTriggerEvents.value.isNotEmpty()) {
//                    val tr = detectedTriggerEvents.value[0].trigger
//                    // val time = detectedTriggerEvents.value[0].timestamp
//                    Image(
//                        painter = painterResource(id = R.drawable.ic_sensor_on),
//                        contentDescription = "Sensor On",
//                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onSurface)
//                    )
//                    Text(text = "Trigger detected", style = MaterialTheme.typography.title2)
//                    Text(text = "${tr.dataType}")
//                    // Text(text = time.toString())
//                }
//            } else {
            Text(
                text = playerState.value.title ?: "Unknown",
                style = MaterialTheme.typography.title2
            )
            Text(
                text = playerState.value.artists ?: "Unknown",
                style = MaterialTheme.typography.body2
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row {
                Button(
                    onClick = {
                        connectionViewModel.checkDeviceConnection()
                        songsViewModel.sendPrevious()
                    },
                    modifier = Modifier.padding(2.dp),
                    // Medium emphasis button colors
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.surface,
                        contentColor = MaterialTheme.colors.onSurface
                    )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_previous),
                        contentDescription = "Pause",
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onSurface)
                    )
                }
                Button(
                    onClick = {
                        connectionViewModel.checkDeviceConnection()
                        if (playerState.value.isPlaying)
                            songsViewModel.sendPause()
                        else
                            songsViewModel.sendPlay()
                    },
                    modifier = Modifier.padding(2.dp),
                    // High emphasis button colors
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.primaryVariant,
                        contentColor = MaterialTheme.colors.onPrimary
                    )
                ) {
                    Image(
                        painter = painterResource(
                            id = if (playerState.value.isPlaying)
                                R.drawable.ic_pause
                            else R.drawable.ic_play
                        ),
                        contentDescription = if (playerState.value.isPlaying) "Pause" else "Play",
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onPrimary)
                    )
                }
                Button(
                    onClick = {
                        connectionViewModel.checkDeviceConnection()
                        songsViewModel.sendNext()
                    },
                    modifier = Modifier.padding(2.dp),
                    // Medium emphasis button colors
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.surface,
                        contentColor = MaterialTheme.colors.onSurface
                    )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_next),
                        contentDescription = "Pause",
                        colorFilter = ColorFilter.tint(MaterialTheme.colors.onSurface)
                    )
                }
            }
            if (detectedTriggerEvents.value.isNotEmpty()) {
                val tr = detectedTriggerEvents.value[0].trigger
                val v = detectedTriggerEvents.value[0].eventValue
                val compare = when (tr.comparisonType) {
                    ComparisonType.LESS_THAN -> "<"
                    ComparisonType.LESS_THAN_OR_EQUAL -> "<="
                    ComparisonType.GREATER_THAN -> ">"
                    ComparisonType.GREATER_THAN_OR_EQUAL -> ">="
                    else -> "="
                }
                Text(text = "${tr.dataType.take(5)} of $v $compare ${tr.threshold}")
            }
        }
    }
}