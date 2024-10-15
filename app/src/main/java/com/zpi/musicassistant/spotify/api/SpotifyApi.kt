package com.zpi.musicassistant.spotify.api

import javax.inject.Inject

class SpotifyAPI @Inject constructor(
    private val spotifyAPIService: SpotifyAPIService
){

    suspend fun getCurrentUserId(authToken: String): String {
        val authHeader = "Bearer $authToken"

        // Make the API call using the service
        val currentUser = spotifyAPIService.getCurrentUser(authHeader)
        return currentUser.id
    }
}
