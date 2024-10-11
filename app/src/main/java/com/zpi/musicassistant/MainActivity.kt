package com.zpi.musicassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.screens.HomeScreen
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import com.zpi.musicassistant.ui.theme.SpotifySDKTestTheme
import com.zpi.musicassistant.utils.Player

class MainActivity : ComponentActivity() {
    private val spotifyApi = SpotifyAPI()
    private val songsApi = SongsAPI()
    private val accountsApi = AccountsAPI()
    private val mainViewModelFactory = MainViewModelFactory(spotifyApi, songsApi, accountsApi)
    private lateinit var mainViewModel: MainViewModel
    private lateinit var player: Player

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainViewModel = ViewModelProvider(this, mainViewModelFactory)[MainViewModel::class.java]
        player = Player(mainViewModel)

        enableEdgeToEdge()
        setContent {
            SpotifySDKTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        player = player,
                        viewModel = mainViewModel
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
//        player.connect(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        player.disconnect()
    }
}