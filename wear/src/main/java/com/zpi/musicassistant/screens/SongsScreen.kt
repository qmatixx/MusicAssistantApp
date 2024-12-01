package com.zpi.musicassistant.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.ui.platform.LocalContext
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
import com.google.accompanist.permissions.isGranted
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
    basicPermissionsState: MultiplePermissionsState,
    permissionBackState: PermissionState?
) {
    // TODO implement launched effect to display dialog with trigger
    val triggerEventToDisplay by triggersViewModel.triggerEventToDisplay.collectAsState()

    // Log revoked permissions
    LaunchedEffect(Unit) {
        if (!basicPermissionsState.allPermissionsGranted) {
            basicPermissionsState.revokedPermissions.forEach {
                Log.i(TAG_HS, "revoked: ${it.permission}")
            }
        }
        if (permissionBackState != null && !permissionBackState.status.isGranted) {
            Log.i(TAG_HS, "revoked: ${permissionBackState.permission}")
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
//            val context = LocalContext.current
            val playerState = songsViewModel.playerState.collectAsState()
//            val detectedTriggerEvents = triggersViewModel.detectedTriggerEvents.collectAsState()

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
            // TODO uncomment when layout is sorted
//            Spacer(modifier = Modifier.weight(1f))
//            // Icon button indicating that sensors (triggers) are not in use
//            // Opens the settings for app permissions tab when clicked
//            Button(
//                onClick = {
//                    // Launch intent for app permission settings
//                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
//                        data = Uri.fromParts("package", context.packageName, null)
//                    }
//                    context.startActivity(intent)
//                },
//                modifier = Modifier.padding(bottom = 2.dp),
//                // Low emphasis button colors
//                colors = ButtonDefaults.buttonColors(
//                    backgroundColor = MaterialTheme.colors.background,
//                    contentColor = MaterialTheme.colors.onSurface
//                )
//            ) {
//                Image(
//                    painter = painterResource(id = R.drawable.ic_sensor_off),
//                    contentDescription = "Sensors off",
//                    colorFilter = ColorFilter.tint(MaterialTheme.colors.onSurface)
//                )
//            }

            // TODO temp change to trigger detected dialog
            triggerEventToDisplay?.let {
                val tr = triggerEventToDisplay!!.trigger
                val v = triggerEventToDisplay!!.eventValue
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