package com.zpi.musicassistant.spotify.api

import com.zpi.musicassistant.backend.api.Profile
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface SpotifyAPIService {

    // Define the /me endpoint to get user information
    @GET("me")
    suspend fun getCurrentUser(
        @Header("Authorization") authHeader: String
    ): SpotifyUser

    @GET("tracks/{id}")
    suspend fun getTrackDetails(
        @Path("id") id: String,
        @Header("Authorization") authHeader: String
    ): Response<TrackDetails>


//    @GET("artists/{id}")
//    suspend fun getArtistDetails(
//        @Path("id") id: String,
//        @Header("Authorization") authHeader: String
//    ): Response<ArtistGenre>

//    @GET("audio-features/{id}")
//    suspend fun getAudioFeatures(
//        @Path("id") id: String,
//        @Header("Authorization") authHeader: String
//    )
}