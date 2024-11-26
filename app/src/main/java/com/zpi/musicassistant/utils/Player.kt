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
import com.zpi.musicassistant.backend.api.Song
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

    private fun play() {
        val currentIndex = songsViewModel.currentIndex.value
        val songs = songsViewModel.songs.value
        if (currentIndex in songs.indices) {
            playSong(songs[currentIndex])
            Log.d("CustomLogs", "Playing song at index: $currentIndex, URI: ${songs[currentIndex].id}")
        } else {
            Log.d("CustomLogs", "No song to play.")
        }
    }

    private fun playSong(song: Song) {
//        viewModel.fetchCurrentTrackDetails(song.id)
        songsViewModel.setPlayingState(false)
        spotifyAppRemote?.let { appRemote ->
            appRemote.playerApi.play(song.id)
            Log.d("CustomLogs", "Playing track URI: ${song.id}")
            subscribeToPlayerState(appRemote)
        }
    }

    fun playNextSong() {
        val currentIndex = songsViewModel.currentIndex.value
        val songs = songsViewModel.songs.value
        if (currentIndex < songs.size - 1) {
            sendEventToBackend(Event.NEXT)
            songsViewModel.playNextSong()
            play()
        } else {
            Log.d("CustomLogs", "No next song to play.")
        }
    }

    fun playPreviousSong() {
        val currentTime = System.currentTimeMillis()
        val currentIndex = songsViewModel.currentIndex.value
        if (currentIndex > 0 || (currentTime - lastPressTime < 1500)) {
            if (currentTime - lastPressTime < 2000) {
                sendEventToBackend(Event.PREVIOUS)
                songsViewModel.playPreviousSong()
                play()
            } else {
                sendEventToBackend(Event.REPEAT)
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
                    songsViewModel.setPlayingState(false)
                    sendEventToBackend(Event.PLAY)
                } else {
                    appRemote.playerApi.pause()
                    Log.d("CustomLogs", "Pausing playback.")
                    songsViewModel.setPlayingState(true)
                    sendEventToBackend(Event.PAUSE)
                }
            }
        }
    }

    private fun subscribeToPlayerState(appRemote: SpotifyAppRemote) {
        appRemote.playerApi.subscribeToPlayerState().setEventCallback { playerState ->
            val track: Track = playerState.track
            Log.d("CustomLogs", "Currently playing: ${track.uri} at position ${playerState.playbackPosition.toDouble()*100 / track.duration.toDouble()}")

            if (track.uri != lastPlayedTrackUri) {
                lastPlayedTrackUri = track.uri
            }

            val playbackTime = playerState.playbackPosition.toDouble()*100 / track.duration.toDouble()
            songsViewModel.currentPlaybackPosition = playbackTime
        }
    }

    private fun sendEventToBackend(event: Event) {
        val profileId = viewModel.selectedProfile.value?.id
        val currentIndex = songsViewModel.currentIndex.value
        val songs = songsViewModel.songs.value
        val currentSong = songs[currentIndex]
        val eventDate = System.currentTimeMillis()
        val playbackTime = songsViewModel.currentPlaybackPosition ?: 0.0

        val playback = Playback(
            profile_public_id = profileId!!,
            track_id = currentSong.id.removePrefix("spotify:track:"),
            event = event,
            timestamp = eventDate,
            percent = playbackTime
        )

        Log.d("Player", "Sending event to backend: $playback")
        songsViewModel.sendPlayback(playback)
    }
}