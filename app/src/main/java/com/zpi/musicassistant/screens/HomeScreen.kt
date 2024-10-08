package com.zpi.musicassistant.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.composables.ShowProgressIndicator
import com.zpi.musicassistant.utils.EnvConfig
import com.zpi.musicassistant.utils.Player
import com.spotify.sdk.android.auth.AuthorizationClient
import com.spotify.sdk.android.auth.AuthorizationRequest
import com.spotify.sdk.android.auth.AuthorizationResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(modifier: Modifier, player: Player, viewModel: MainViewModel){
    val userId = viewModel.userId.collectAsState()
    val accessToken = viewModel.accessToken.collectAsState()
    var authError by remember { mutableStateOf<String?>(null) }
    val localCtxActivity = LocalContext.current as? Activity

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
        builder.setScopes(arrayOf("user-read-private", "app-remote-control"))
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
                    Button(onClick = { player.play() }) {
                        Text(text = "Play")
                    }
                    Button(onClick = { player.pause() }) {
                        Text(text = "Pause")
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
}
