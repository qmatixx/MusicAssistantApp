package com.zpi.musicassistant.interfaces

interface ISpotifyAPI {
    suspend fun getCurrentUserId(authToken: String): String
}
