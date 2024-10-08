package com.zpi.musicassistant.spotify.api

import android.util.Log
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SpotifyAPI {

    private val spotifyAPIService: SpotifyAPIService

    init {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.spotify.com/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // Initialize the SpotifyAPIService interface
        spotifyAPIService = retrofit.create(SpotifyAPIService::class.java)
    }

    suspend fun getCurrentUserId(authToken: String): String {
        val authHeader = "Bearer $authToken"


        // Make the API call using the service
        val currentUser = spotifyAPIService.getCurrentUser(authHeader)
        return currentUser.id
    }
}
