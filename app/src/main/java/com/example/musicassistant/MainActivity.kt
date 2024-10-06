package com.example.musicassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.musicassistant.screens.HomeScreen
import com.example.musicassistant.ui.theme.MusicAssistantTheme
import com.example.musicassistant.utils.EnvConfig
import com.example.musicassistant.utils.Player

class MainActivity : ComponentActivity() {

    private lateinit var player: Player
//    private var spotifyAppRemote: SpotifyAppRemote? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EnvConfig.init(this)
        player = Player(EnvConfig)
        enableEdgeToEdge()
        setContent {
            MusicAssistantTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding), player=player)
                }
            }
        }
    }
    private fun connected() {
        // Then we will write some more code here.
    }

    override fun onStop() {
        super.onStop()
        // Aaand we will finish off here.
    }

    override fun onStart() {
        super.onStart()
        player.connect(this)
//        val connectionParams = ConnectionParams.Builder(clientId)
//            .setRedirectUri(redirectUri)
//            .showAuthView(true)
//            .build()
//
//        player.disconnect()
//
//        SpotifyAppRemote.connect(this, connectionParams, object : Connector.ConnectionListener {
//            override fun onConnected(appRemote: SpotifyAppRemote) {
//                player.connectToSpotify(appRemote)
////                spotifyAppRemote = appRemote
////                Log.d("CustomLog", "Connected! Yay!")
//                // Now you can start interacting with App Remote
////                connected()
//            }
//
//            override fun onFailure(throwable: Throwable) {
//                Log.e("CustomLogs", throwable.message, throwable)
//                // Something went wrong when attempting to connect! Handle errors here
//            }
//        })
    }



//    override fun onStop() {
//        super.onStop()
//        player.disconnect()
////        spotifyAppRemote?.let {
////            SpotifyAppRemote.disconnect(it)
////        }
//    }

    override fun onDestroy() {
        super.onDestroy()
        player.disconnect()
//        spotifyAppRemote?.let {
//            SpotifyAppRemote.disconnect(it)
//        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MusicAssistantTheme {
        Greeting("Android")
    }
}