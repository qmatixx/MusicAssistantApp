package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SurveyAPIService {
    @POST("survey/batches/")
    suspend fun sendImageIds(@Body image_ids: SurveyImages): Response<Batch>

    @POST("survey/characteristics/")
    suspend fun sendTrackIds(@Body trackIds: SurveyTracks): Response<Characteristic>

}