package com.zpi.musicassistant.spotify.api

import android.util.Log
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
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
            Log.d("SpotifyAPI", "Success for getTrackDetails: ${response.body()}")
            response.body()
        } else {
            Log.d("SpotifyAPI", "Error for getTrackDetails: ${response.errorBody()?.string()}")
            null
        }
    }

//    suspend fun getArtistDetails(artistId: String, authToken: String): ArtistGenre? {
//        val authHeader = "Bearer $authToken"
//
//        // Make the API call using the service
//        val response = spotifyAPIService.getArtistDetails(artistId, authHeader)
//        return if (response.isSuccessful) {
//            Log.d("SpotifyAPI", "Success for getArtistDetails: ${response.body()}")
//            response.body()
//        } else {
//            Log.d("SpotifyAPI", "Error for getArtistDetails: ${response.errorBody()?.string()}")
//            null
//        }
//    }

//
//    suspend fun getAudioFeatures(trackId: String, authToken: String): AudioFeatures? {
//        val authHeader = "Bearer $authToken"
//
//        // Make the API call using the service
//        val response = spotifyAPIService.getAudioFeatures(trackId, authHeader)
//        return if (response.isSuccessful) {
//            Log.d("SpotifyAPI", "Success for getAudioFeatures: ${response.body()}")
//            response.body()
//        } else {
//            Log.d("SpotifyAPI", "Error for getAudioFeatures: ${response.errorBody()?.string()}")
//            null
//        }
//    }
}
