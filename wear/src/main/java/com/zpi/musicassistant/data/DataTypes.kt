package com.zpi.musicassistant.data

data class PlayerState (
    val isPlaying: Boolean,
    val title: String? = null,
    val artists: String? = null
)