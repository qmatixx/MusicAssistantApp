package com.zpi.musicassistant.utils

import android.content.Context
import android.util.Log
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.protocol.types.Track
import com.zpi.musicassistant.MainViewModel

class Player (private val viewModel: MainViewModel) {
    private val clientId = EnvConfig.clientId
    private val redirectUri = EnvConfig.redirectUri
    private var spotifyAppRemote: SpotifyAppRemote? = null
    private var lastPlayedTrackUri: String? = null
    private var lastPressTime = 0L

    fun connect(appContext: Context){
        if (spotifyAppRemote == null) {
            val connectionParams = ConnectionParams.Builder(clientId)
                .setRedirectUri(redirectUri)
                .showAuthView(false)
                .build()

            SpotifyAppRemote.connect(appContext, connectionParams, object : Connector.ConnectionListener {
                override fun onConnected(appRemote: SpotifyAppRemote) {
                    spotifyAppRemote = appRemote
                }

                override fun onFailure(throwable: Throwable) {
                    Log.e("CustomLogs", throwable.message, throwable)
                }
            })
        }
    }

    fun disconnect(){
        spotifyAppRemote?.let {
//            it.playerApi.pause()
            SpotifyAppRemote.disconnect(it)
        }
    }

//    fun play(){
//        var playedSong = ""
//        spotifyAppRemote?.let { appRemote ->
//            // Play a playlist
//            val playlistURI = "spotify:playlist:37i9dQZF1DX2sUQwD7tbmL"
//            appRemote.playerApi.play(playlistURI)
//            // Subscribe to PlayerState
//            appRemote.playerApi.subscribeToPlayerState().setEventCallback {
//                val track: Track = it.track
//                Log.d("CustomLogs", "Playing track URI: ${track.uri}")
//                if (track.uri != lastPlayedTrackUri) {
//                    lastPlayedTrackUri = track.uri
//                    viewModel.onSongPlayed(track.uri)
//                }
//            }
//        }
//    }

    fun play() {
        val songs = viewModel.nextSongs.value
        if (songs.isNotEmpty() && viewModel.currentSongIndex < songs.size) {
            val trackUri = songs[viewModel.currentSongIndex].id
            spotifyAppRemote?.let { appRemote ->
                appRemote.playerApi.play(trackUri)
                Log.d("CustomLogs", "Playing track URI: $trackUri")
                subscribeToPlayerState(appRemote)
            }
        } else {
            Log.d("CustomLogs", "No songs to play or reached the end of the list.")
        }
    }

    fun playNextSong() {
        val songs = viewModel.nextSongs.value
        if (songs.isNotEmpty() && viewModel.currentSongIndex < songs.size - 1) {
            viewModel.currentSongIndex++
            play()
        } else {
            Log.d("CustomLogs", "No next song to play or reached the end of the list.")
        }
    }

    fun playPreviousSong() {
        val currentTime = System.currentTimeMillis()
        val songs = viewModel.nextSongs.value

        if (songs.isNotEmpty()) {
            if (currentTime - lastPressTime < 1500) {
                if (viewModel.currentSongIndex > 0) {
                    viewModel.currentSongIndex--
                    play()
                } else {
                    Log.d("CustomLogs", "Already at the first song.")
                }
            } else {
                play()
            }
        } else {
            Log.d("CustomLogs", "No songs to play.")
        }

        lastPressTime = currentTime
    }

    fun playPause() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.playerState.setResultCallback { playerState ->
                if (playerState.isPaused) {
                    appRemote.playerApi.resume()
                    Log.d("CustomLogs", "Resuming playback.")
                } else {
                    appRemote.playerApi.pause()
                    Log.d("CustomLogs", "Pausing playback.")
                }
            }
        }
    }

    private fun subscribeToPlayerState(appRemote: SpotifyAppRemote) {
        appRemote.playerApi.subscribeToPlayerState().setEventCallback { playerState ->
            val track: Track = playerState.track
            Log.d("CustomLogs", "Currently playing: ${track.uri}")

            if (track.uri != lastPlayedTrackUri) {
                lastPlayedTrackUri = track.uri
                viewModel.onSongPlayed(track.uri)
            }
        }
    }

//    fun pause(){
//        spotifyAppRemote?.playerApi?.pause()
//    }
}