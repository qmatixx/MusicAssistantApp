package com.zpi.musicassistant.spotify.api

import android.util.Log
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

    suspend fun getTrackDetails(trackId: String, authToken: String): TrackDetails? {
        val authHeader = "Bearer $authToken"

        // Make the API call using the service
        val response = spotifyAPIService.getTrackDetails(trackId, authHeader)
        return if (response.isSuccessful) {
            response.body()
        } else {
            Log.d("CustomLogs", "Error for getTrackDetails: ${response.errorBody()?.string()}")
            null
        }
    }
}
