//package com.zpi.musicassistant.screens
//
//import android.app.Activity
//import android.content.pm.PackageManager
//import android.os.Build
//import android.util.Log
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.core.content.ContextCompat
//import androidx.wear.compose.material.CircularProgressIndicator
//import com.zpi.musicassistant.PERMISSION_ACT_REC
//import com.zpi.musicassistant.PERMISSION_BS
////import com.zpi.musicassistant.PERMISSION_BS_BACK
//import com.zpi.musicassistant.TAG_HS
//
//@Composable
//fun PermissionHandler(
//    onPermissionsGranted: () -> Unit,
//    content: @Composable () -> Unit
//) {
//    val context = LocalContext.current
//    val requiredPermissions = remember {
//        mutableListOf(
//            PERMISSION_BS,
//            PERMISSION_ACT_REC
//        ).apply {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                add(PERMISSION_BS_BACK)
//            }
//        }
//    }
//
//    // Check which permissions are missing
//    val missingPermissions = requiredPermissions.filter { permission ->
//        ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
//    }
//
//    if (missingPermissions.isEmpty()) {
//        // All permissions are granted, show the main content
//        onPermissionsGranted()
//        content()
//    } else {
//        // Request missing permissions
//        PermissionRequester(
//            permissions = missingPermissions.toTypedArray(),
//            onPermissionsResult = { results ->
//                if (results.all { it.value }) {
//                    // All permissions granted
//                    onPermissionsGranted()
//                } else {
//                    // Handle the case where not all permissions were granted
//                    Log.e(TAG_HS, "Not all permissions granted")
//                }
//            }
//        )
//    }
//}
//
//@Composable
//fun PermissionRequester(
//    permissions: Array<String>,
//    onPermissionsResult: (Map<String, Boolean>) -> Unit
//) {
////    val activity = LocalContext.current as Activity
//
//    // Launch permission requests
//    val launcher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestMultiplePermissions(),
//        onResult = { permissionsResult ->
//            onPermissionsResult(permissionsResult)
//        }
//    )
//    launcher.launch(permissions)
////    LaunchedEffect(permissions) {
////        launcher.launch(permissions)
////    }
//
////    // Show a placeholder UI while waiting for the result
////    Box(
////        modifier = Modifier.fillMaxSize(),
////        contentAlignment = Alignment.Center
////    ) {
////        CircularProgressIndicator()
////    }
//}
//
