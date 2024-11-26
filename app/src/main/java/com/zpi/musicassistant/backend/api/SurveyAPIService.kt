package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.spotify.api.TrackDetails
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SurveyAPIService {
    @POST("survey/batches")
    suspend fun sendImageIds(@Body imageIds: List<Int>): Response<Batch>

    @POST("survey/characteristics")
    suspend fun sendTrackIds(@Body trackIds: List<String>): Response<Characteristic>

}