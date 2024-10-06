package com.example.musicassistant.utils

import android.content.Context
import android.util.Log
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.protocol.types.Track

class Player (private val envConfig: EnvConfig){
    private var spotifyAppRemote: SpotifyAppRemote? = null

    fun connect(appContext: Context){
        if (spotifyAppRemote == null) {

            val connectionParams = ConnectionParams.Builder(envConfig.clientId)
                .setRedirectUri(envConfig.redirectUri)
                .showAuthView(true)
                .build()

            SpotifyAppRemote.connect(appContext, connectionParams, object : Connector.ConnectionListener {
                override fun onConnected(appRemote: SpotifyAppRemote) {
                    spotifyAppRemote = appRemote
                }

                override fun onFailure(throwable: Throwable) {
                    Log.e("CustomLogs", throwable.message, throwable)
                    // Something went wrong when attempting to connect! Handle errors here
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

    fun play(){
//        Log.d("CustomLogs", "play")
        spotifyAppRemote?.let {
            // Play a playlist
            val playlistURI = "spotify:playlist:202y1Ox8zhKCMFyY87biFC"
            it.playerApi.play(playlistURI)
            // Subscribe to PlayerState
            it.playerApi.subscribeToPlayerState().setEventCallback {
                val track: Track = it.track
                Log.d("CustomLogs", track.name + " by " + track.artist.name + " time: " + it.playbackPosition)
            }
        }
    }

    fun pause(){
        spotifyAppRemote?.playerApi?.pause()
    }

}