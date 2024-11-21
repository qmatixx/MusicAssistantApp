package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.spotify.api.TrackDetails
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SurveyAPIService {
    @POST("survey/batches")
    suspend fun sendImageIds(@Body imageIds: List<String>): Response<List<TrackDetails>>

    @POST("survey/characteristics")
    suspend fun sendTrackIds(@Body imageIds: List<String>): Response<List<Characteristic>>

}