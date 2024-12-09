package com.zpi.musicassistant.utils

import android.content.Context
import android.util.Log
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class Player {
    private val clientId = EnvConfig.clientId
    private val redirectUri = EnvConfig.redirectUri
    private var spotifyAppRemote: SpotifyAppRemote? = null

//    private var songStartTime: Long = 0
//    private var songDuration: Long = 0

    private val _songStartTime = MutableStateFlow<Long>(0)
    val songStartTime: StateFlow<Long> = _songStartTime

//    private val _playingPercentage = MutableStateFlow(0.0)
//    val playingPercentage: StateFlow<Double> = _playingPercentage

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
            it.playerApi.pause()
            SpotifyAppRemote.disconnect(it)
        }
    }

    private fun playSong(songId: String) {
        Log.d("Player", "Trying to play track URI: $songId")
        spotifyAppRemote?.let { appRemote ->
            _songStartTime.value = System.currentTimeMillis()
            appRemote.playerApi.play("spotify:track:$songId")
            Log.d("Player", "Playing track URI: $songId")
//            subscribeToPlayerState(appRemote)
        }
    }

    fun playNextSong(songId: String) {
        playSong(songId)
    }

    fun playPreviousSong(songId: String) {
        playSong(songId)
    }

    fun resume() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.resume()
            Log.d("Player", "Resuming playback.")
        } ?: Log.d("Player", "SpotifyAppRemote is not connected.")
    }

    fun pause() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.pause()
            Log.d("Player", "Pausing playback.")
        } ?: Log.d("Player", "SpotifyAppRemote is not connected.")
    }

//    suspend fun updatePlayerState() {
//        spotifyAppRemote?.let { appRemote ->
//            val playbackPosition = appRemote.playerApi.playerState.await().data.playbackPosition
//            Log.d("Player", "UpdatedPlayerState: $playbackPosition}")
//        }
//    }

//    private fun subscribeToPlayerState(appRemote: SpotifyAppRemote) {
//        appRemote.playerApi.subscribeToPlayerState().setEventCallback { playerState ->
//            val track: Track = playerState.track
//            Log.d("CustomLogs", "Currently playing: ${track.uri} at position ${playerState.playbackPosition.toDouble()*100 / track.duration.toDouble()}")
//            songDuration = track.duration.toLong()
//            val playbackTime = playerState.playbackPosition.toDouble()*100 / track.duration.toDouble()
//            _playingPercentage.value = track.duration - ()
//        }
//    }
}