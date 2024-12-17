package com.zpi.musicassistant.utils

import android.content.Context
import android.util.Log
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.zpi.musicassistant.interfaces.IPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class Player: IPlayer {
    private val clientId = EnvConfig.clientId
    private val redirectUri = EnvConfig.redirectUri
    private var spotifyAppRemote: SpotifyAppRemote? = null

    private val _songStartTime = MutableStateFlow<Long>(0)
    override val songStartTime: StateFlow<Long> = _songStartTime

    override var onTrackEnd: () -> Unit = {}
    private val _playbackCheckerJob = MutableStateFlow<Job?>(null)

    override fun connect(appContext: Context){
        if (spotifyAppRemote == null) {
            val connectionParams = ConnectionParams.Builder(clientId)
                .setRedirectUri(redirectUri)
                .showAuthView(false)
                .build()

            SpotifyAppRemote.connect(appContext, connectionParams, object : Connector.ConnectionListener {
                override fun onConnected(appRemote: SpotifyAppRemote) {
                    spotifyAppRemote = appRemote
                    startPlaybackChecker()
                }

                override fun onFailure(throwable: Throwable) {
                    Log.e("CustomLogs", throwable.message, throwable)
                }
            })
        }
    }

    override fun disconnect(){
        Log.d("Player", "Disconnecting from Spotify")
        _playbackCheckerJob.value?.cancel()
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.pause()
            SpotifyAppRemote.disconnect(appRemote)
            Log.d("Player", "Spotify disconnected")
        }
    }

    override fun playSong(songId: String) {
        Log.d("Player", "Trying to play track URI: $songId")
        spotifyAppRemote?.let { appRemote ->
            _songStartTime.value = System.currentTimeMillis()
            appRemote.playerApi.play("spotify:track:$songId")
            Log.d("Player", "Playing track URI: $songId")
        }
    }

    override fun playNextSong(songId: String) {
        playSong(songId)
    }

    override fun playPreviousSong(songId: String) {
        playSong(songId)
    }

    override fun resume() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.resume()
            Log.d("Player", "Resuming playback.")
        } ?: Log.d("Player", "SpotifyAppRemote is not connected.")
    }

    override fun pause() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.pause()
            Log.d("Player", "Pausing playback.")
        } ?: Log.d("Player", "SpotifyAppRemote is not connected.")
    }

    override fun playMiddle(trackId: String) {
        Log.d("Player", "Trying to play middle of track URI: $trackId")
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.play("spotify:track:$trackId")
            appRemote.playerApi.seekTo(60_000)
        }
    }

    private fun startPlaybackChecker() {
        _playbackCheckerJob.value?.cancel()
        _playbackCheckerJob.value = CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(1000)
                fetchPlayerState()
            }
        }
    }

    private fun fetchPlayerState() {
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.playerState.setResultCallback { playerState ->
                val playbackPosition = playerState.playbackPosition
                val track = playerState.track
//                Log.d("Player", "Left ${track.duration - playbackPosition} on track ${track?.name}")
                if (track != null && track.duration - playbackPosition <= 2000) {
                    onTrackEnd()
                }
            }.setErrorCallback { error ->
                Log.e("Player", "Failed to fetch player state: ${error.message}", error)
            }
        }
    }
}