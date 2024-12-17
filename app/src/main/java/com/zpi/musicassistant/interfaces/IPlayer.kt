package com.zpi.musicassistant.interfaces

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

interface IPlayer {
    var onTrackEnd: () -> Unit
    val songStartTime: StateFlow<Long>

    fun connect(appContext: Context)
    fun disconnect()
    fun playSong(songId: String)
    fun playNextSong(songId: String)
    fun playPreviousSong(songId: String)
    fun resume()
    fun pause()
    fun playMiddle(trackId: String)
}