package com.zpi.musicassistant.screens

import android.os.Build
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.MaterialTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.zpi.musicassistant.PERMISSION_ACT_REC
import com.zpi.musicassistant.PERMISSION_BS
import com.zpi.musicassistant.PERMISSION_BS_BACK
import com.zpi.musicassistant.TAG_HS
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.TriggersViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(
    connectionViewModel: ConnectionViewModel,
    songsViewModel: SongsViewModel,
    triggersViewModel: TriggersViewModel
) {
    val isAnyDeviceConnected = connectionViewModel.isAnyDeviceConnected.collectAsState()

    val triggerEventToDisplay by triggersViewModel.triggerEventToDisplay.collectAsState()
    var displayTriggerDialog by remember { mutableStateOf(false) }

    // State for basic permissions required for HS
    val basicPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            PERMISSION_ACT_REC,
            PERMISSION_BS,
//            PERMISSION_BS_BACK
        ),
        onPermissionsResult = { permissions ->
            if (!permissions.all { it.value }) {
                triggersViewModel.unregisterFromTriggers()
            }
        }
    )
    // State for additional permission required for HS with Wear OS 4 or higher
    val permissionBackState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(permission = PERMISSION_BS_BACK)
    } else null

    // Request permissions and register for triggers when all granted
    // Launch this effect when any of the permissions state changes
    LaunchedEffect(
        basicPermissionsState.allPermissionsGranted,
        permissionBackState?.status?.isGranted
    ) {
        if (!basicPermissionsState.allPermissionsGranted) {
            basicPermissionsState.launchMultiplePermissionRequest()
        } else if (permissionBackState != null && !permissionBackState.status.isGranted) {
            permissionBackState.launchPermissionRequest()
        } else {
            triggersViewModel.sendTriggersUpdateRequestToPhone()
//            triggersViewModel.registerForTriggers()
        }
    }

    // Loading screen while waiting for initial connection check
    val loadingDelay = 3000L
    val loadingCompleted = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(loadingDelay)
        loadingCompleted.value = true
    }

    // When triggerEventToDisplay changes and is not null, display the Trigger Dialog
    LaunchedEffect(triggerEventToDisplay) {
        displayTriggerDialog = (triggerEventToDisplay != null)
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
            displayTriggerDialog -> {
                triggerEventToDisplay?.let {
                    TriggerDialog(
                        triggerEvent = it,
                        onConfirm = {
                            triggersViewModel.sendProfileSwitchRequest(it.trigger.assignedProfile.id)
//                            Log.i(TAG_HS, "Profile switch confirmed")
                            displayTriggerDialog = false
                        },
                        onDismiss = {
                            displayTriggerDialog = false
                        }
                    )
                }
            }
            else -> {
                SongsScreen(
                    connectionViewModel = connectionViewModel,
                    songsViewModel = songsViewModel,
                    basicPermissionsState = basicPermissionsState,
                    permissionBackState = permissionBackState
                )
            }
        }
    }
}