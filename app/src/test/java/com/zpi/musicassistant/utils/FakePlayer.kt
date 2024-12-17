package com.zpi.musicassistant.utils

import android.content.Context
import com.zpi.musicassistant.interfaces.IPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakePlayer : IPlayer {
    override var onTrackEnd: () -> Unit = {}
    override val songStartTime: StateFlow<Long> = MutableStateFlow(0L)
    var isConnected = false

    override fun connect(appContext: Context) {
        isConnected = true
    }
    override fun disconnect() {

    }
    override fun playSong(songId: String) {

    }
    override fun playNextSong(songId: String) {

    }
    override fun playPreviousSong(songId: String) {

    }
    override fun resume() {

    }
    override fun pause() {

    }
    override fun playMiddle(trackId: String) {

    }
}