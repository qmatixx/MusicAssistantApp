package com.zpi.musicassistant.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.composables.ShowProgressIndicator
import com.zpi.musicassistant.utils.EnvConfig
import com.zpi.musicassistant.utils.Player
import com.spotify.sdk.android.auth.AuthorizationClient
import com.spotify.sdk.android.auth.AuthorizationRequest
import com.spotify.sdk.android.auth.AuthorizationResponse
import com.zpi.musicassistant.navigation.AddProfileScreen
import com.zpi.musicassistant.navigation.ProfileDetailsScreen
import com.zpi.musicassistant.navigation.SettingsScreen
import com.zpi.musicassistant.navigation.SongsScreen


//@Composable
//fun SongsList(viewModel: MainViewModel) {
//    val songs by viewModel.nextSongs.collectAsState()
//
//    Column {
//        songs.forEach { song ->
//            Text(text = "Song ID: ${song.id}")
//        }
//    }
//}

@Composable
fun HomeScreen(
    modifier: Modifier,
    navController: NavHostController,
    player: Player,
    viewModel: MainViewModel
){
    val userId = viewModel.userId.collectAsState()
    val accessToken = viewModel.accessToken.collectAsState()
    var authError by remember { mutableStateOf<String?>(null) }
    val localCtxActivity = LocalContext.current as? Activity

    // SongsAPI
//    var showRatingDialog by remember { mutableStateOf(false) }
//    var selectedRating by remember { mutableStateOf(0) }

    val loginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            val response = AuthorizationClient.getResponse(result.resultCode, result.data)

            when (response.type) {
                AuthorizationResponse.Type.TOKEN -> {
                    viewModel.updateAuthToken(response.accessToken)
                }
                AuthorizationResponse.Type.ERROR -> {
                    authError = response.error
                }
                else -> {
                    authError = "Authorization cancelled or failed"
                }
            }
        }
    )

    // Create an AuthorizationRequest and launch the login activity
    fun launchSpotifyLogin() {
        val builder = AuthorizationRequest.Builder(
            EnvConfig.clientId,
            AuthorizationResponse.Type.TOKEN,
            EnvConfig.redirectUri
        )
        builder.setScopes(arrayOf("user-read-private", "app-remote-control", "streaming"))
//        builder.setScopes(arrayOf("user-read-private"))
        val request = builder.build()

        val intent = AuthorizationClient.createLoginActivityIntent(localCtxActivity, request)
        loginLauncher.launch(intent)
    }

    accessToken.value?.let {
        userId.value?.let {
            player.connect(LocalContext.current)
            Box(modifier = modifier) {
                Column {
                    if (userId.value != null) {
                        Text(text = "Hi ${userId.value!!}!")
                    } else {
                        Text(text = "Unauthorized")
                    }
                    Button(onClick = { viewModel.createAccount() }) {
                        Text(text = "Create account")
                    }
//                    Button(onClick = { player.playNextSong() }) {
//                        Text(text = "Play Next" )
//                    }
//                    Button(onClick = { player.playPreviousSong() }) {
//                        Text(text = "Play Previous")
//                    }
//                    Button(onClick = { player.playPause() }) {
//                        Text(text = "Play/Pause")
//                    }
//                    Button(onClick = { showRatingDialog = true }) {
//                        Text(text = "Rate")
//                    }
//                    Button(onClick = { viewModel.getNextSongs(5) }) {
//                        Text("Fetch Next Songs")
//                    }
//                    SongsList(viewModel)
                    Button(onClick = {
                        navController.navigate(ProfileDetailsScreen(123))
                    }) {
                        Text("Go to Details Screen with ID 123")
                    }
                    Button(onClick = { navController.navigate(SettingsScreen) }) {
                        Text("Go to Settings Screen")
                    }
                    Button(onClick = { navController.navigate(AddProfileScreen) }) {
                        Text("Go to Add Profile Screen")
                    }
                    Button(onClick = { navController.navigate(SongsScreen) }) {
                        Text("Go to Songs Screen")
                    }
                }
            }
        } ?: run {
            val scope = rememberCoroutineScope()
            LaunchedEffect(scope) {
                viewModel.fetchUserId()
            }
            ShowProgressIndicator()
        }
    } ?: run {
        LaunchedEffect(key1 = accessToken.value) {
            if (accessToken.value == null) {
                launchSpotifyLogin()
            }
        }
    }

//    if (showRatingDialog) {
//        AlertDialog(
//            onDismissRequest = { showRatingDialog = false },
//            title = { Text(text = "Rate Song") },
//            text = {
//                Column {
//                    (1..5).forEach { star ->
//                        Row {
//                            RadioButton(
//                                selected = selectedRating == star,
//                                onClick = { selectedRating = star },
//                                colors = RadioButtonDefaults.colors(
//                                    selectedColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
//                                )
//                            )
//                            Text(text = "$star Star${if (star > 1) "s" else ""}")
//                        }
//                    }
//                }
//            },
//            confirmButton = {
//                Button(onClick = {
//                    viewModel.rateSong(selectedRating) // Pass the selected rating to the view model
//                    showRatingDialog = false // Close the dialog
//                }) {
//                    Text("Submit")
//                }
//            },
//            dismissButton = {
//                Button(onClick = { showRatingDialog = false }) {
//                    Text("Cancel")
//                }
//            }
//        )
//    }
}
