package com.zpi.musicassistant.spotify.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header

interface SpotifyAPIService {

    // Define the /me endpoint to get user information
    @GET("me")
    suspend fun getCurrentUser(
        @Header("Authorization") authHeader: String
    ): SpotifyUser
}