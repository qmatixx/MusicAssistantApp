package com.zpi.musicassistant.utils

import android.content.Context
import android.util.Log
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.protocol.types.Track
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.backend.api.Event
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.viewmodels.SongsViewModel

class Player (
    private val viewModel: MainViewModel,
    private val songsViewModel: SongsViewModel
) {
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
//                track.
//                Log.d("CustomLogs", "Playing track URI: ${track.uri}")
//                if (track.uri != lastPlayedTrackUri) {
//                    lastPlayedTrackUri = track.uri
//                    viewModel.onSongPlayed(track.uri)
//                }
//            }
//        }
//    }

    fun play() {
        val songs = songsViewModel.nextSongs.value
        if (songs.isNotEmpty() && songsViewModel.currentSongIndex < songs.size) {
            val trackUri = songs[songsViewModel.currentSongIndex].id
            viewModel.fetchCurrentTrackDetails(songs[songsViewModel.currentSongIndex].id)
            viewModel.setPlayingState(false)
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
        val songs = songsViewModel.nextSongs.value
        if (songs.isNotEmpty() && songsViewModel.currentSongIndex < songs.size - 1) {
            songsViewModel.currentSongIndex++
            play()
            sendEventToBackend(Event.NEXT)
        } else {
            Log.d("CustomLogs", "No next song to play or reached the end of the list.")
        }
    }

    fun playPreviousSong() {
        val currentTime = System.currentTimeMillis()
        val songs = songsViewModel.nextSongs.value

        if (songs.isNotEmpty()) {
            if (currentTime - lastPressTime < 1500) {
                if (songsViewModel.currentSongIndex > 0) {
                    songsViewModel.currentSongIndex--
                    play()
                    sendEventToBackend(Event.PREVIOUS)
                } else {
                    Log.d("CustomLogs", "Already at the first song.")
                }
            } else {
                play()
                sendEventToBackend(Event.REPEAT)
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
                    viewModel.setPlayingState(false)
                    sendEventToBackend(Event.PLAY)
                } else {
                    appRemote.playerApi.pause()
                    Log.d("CustomLogs", "Pausing playback.")
                    viewModel.setPlayingState(true)
                    sendEventToBackend(Event.PAUSE)
                }
            }
        }
    }

    private fun subscribeToPlayerState(appRemote: SpotifyAppRemote) {
        appRemote.playerApi.subscribeToPlayerState().setEventCallback { playerState ->
            val track: Track = playerState.track
            Log.d("CustomLogs", "Currently playing: ${track.uri} at position ${playerState.playbackPosition.toDouble() / track.duration.toDouble()}")

            if (track.uri != lastPlayedTrackUri) {
                lastPlayedTrackUri = track.uri
                songsViewModel.onSongPlayed(track.uri)
            }

            val playbackTime = playerState.playbackPosition.toDouble().div(track.duration.toDouble())
            songsViewModel.currentPlaybackPosition = playbackTime
        }
    }

    private fun sendEventToBackend(event: Event) {
        val userId = viewModel.userId.value!!
        val currentSong = songsViewModel.nextSongs.value.getOrNull(songsViewModel.currentSongIndex) ?: return
        val eventDate = System.currentTimeMillis()
        val playbackTime = songsViewModel.currentPlaybackPosition ?: 0.0

        val playback = Playback(
            userID = userId,
            songId = currentSong.id,
            event = event,
            eventDate = eventDate,
            playbackTime = playbackTime
        )

        songsViewModel.sendPlayback(playback)
    }

//    fun pause(){
//        spotifyAppRemote?.playerApi?.pause()
//    }
}