package com.zpi.musicassistant.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.zpi.musicassistant.PERMISSION_ACT_REC
import com.zpi.musicassistant.PERMISSION_BS
//import com.zpi.musicassistant.PERMISSION_BS_BACK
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
//    val actRecPermissionState = rememberPermissionState(permission = PERMISSION_ACT_REC)
//    val hsPermissionState = rememberPermissionState(
//        permission = PERMISSION_BS,
////        onPermissionResult = { granted ->
////            if (granted) {
////                triggersViewModel.registerForTriggers()
////            } else {
////                triggersViewModel.unregisterFromTriggers()
////            }
////        }
//    )
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            PERMISSION_ACT_REC,
            PERMISSION_BS,
//            PERMISSION_BS_BACK
        ),
        onPermissionsResult = { permissions ->
            if (permissions.all { it.value }) {
                triggersViewModel.registerForTriggers()
            } else {
                triggersViewModel.unregisterFromTriggers()
            }
        }
    )
    LaunchedEffect(Unit) {
        if (!permissionsState.allPermissionsGranted) {
            permissionsState.launchMultiplePermissionRequest()
        } else {
            triggersViewModel.registerForTriggers()
        }
    }

//    // Check if all permissions are granted
//    if (!permissionsState.allPermissionsGranted) {
//        // If not granted, show a UI to ask for permissions
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(MaterialTheme.colors.background),
//            contentAlignment = Alignment.Center
//        ) {
//            Button(
//                onClick = {
//                    // Launch permission request when the user clicks the button
//                    permissionsState.launchMultiplePermissionRequest()
//                }
//            ) {
//                Text(text = "OK") // Text displayed on the button
//            }
//        }
//    } else {
//        // If all permissions are granted, register for triggers
//        triggersViewModel.registerForTriggers()
//    }
//    val lifecycleOwner = LocalLifecycleOwner.current
//    DisposableEffect(lifecycleOwner) {
//        val observer = LifecycleEventObserver { source, event ->
//            when(event) {
//                Lifecycle.Event.ON_START -> {
//                    permissionsState.launchMultiplePermissionRequest()
//                }
//                else -> {
//
//                }
//            }
//        }
//        lifecycleOwner.lifecycle.addObserver(observer)
//        onDispose {
//            lifecycleOwner.lifecycle.removeObserver(observer)
//        }
//    }
//    if(!permissionsState.allPermissionsGranted) {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(MaterialTheme.colors.background),
//            contentAlignment = Alignment.Center
//        ) {
//            Button(
//                onClick = {
//                    permissionsState.launchMultiplePermissionRequest()
//                }
//            ) {
//                Text(text = "OK")
//            }
//        }
//    } else {
//        triggersViewModel.registerForTriggers()
//    }

    // Loading screen while waiting for initial connection check
    val loadingDelay = 3000L
    val loadingCompleted = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(loadingDelay)
        loadingCompleted.value = true
    }

//    LaunchedEffect(actRecPermissionState.status, hsPermissionState.status) {
//        if (actRecPermissionState.status.isGranted && hsPermissionState.status.isGranted) {
//            triggersViewModel.registerForTriggers()
//        } else {
//            triggersViewModel.unregisterFromTriggers()
//        }
//    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        when {
//            !permissionsState.allPermissionsGranted -> {
//                Log.e(TAG_HS, "Not all permissions granted")
//            }
            !loadingCompleted.value -> {
                LoadingScreen()
            }
            !isAnyDeviceConnected.value -> {
                connectionViewModel.checkAndMonitorDeviceConnection()
                NoConnectionScreen()
            }
//            !actRecPermissionState.status.isGranted -> {
//                actRecPermissionState.launchPermissionRequest()
//            }
//            !hsPermissionState.status.isGranted -> {
//                hsPermissionState.launchPermissionRequest()
//            }
            else -> {
                SongsScreen(
                    connectionViewModel = connectionViewModel,
                    songsViewModel = songsViewModel,
                    triggersViewModel = triggersViewModel,
                    permissionsState = permissionsState
                )
            }


//            else -> {
//                if(permissionState2.status.isGranted) {
//                    // Request permission when the device is connected and not yet granted
//                    if (permissionState.status.isGranted) {
//                        // triggersViewModel.registerForTriggers()
//                        SongsScreen(
//                            connectionViewModel = connectionViewModel,
//                            songsViewModel = songsViewModel,
//                            triggersViewModel = triggersViewModel,
//                            permissionState = permissionState
//                        )
//                    } else {
//                        permissionState.launchPermissionRequest()
//                    }
//                } else {
//                    permissionState2.launchPermissionRequest()
//                }
//            }
        }
    }
}