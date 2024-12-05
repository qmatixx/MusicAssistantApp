package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import javax.inject.Inject

class SurveyAPI @Inject constructor(
    private val surveyAPIService: SurveyAPIService
){

    suspend fun sendImageIds(@Body image_ids: SurveyImages): Response<Batch> {
        return surveyAPIService.sendImageIds(image_ids)
    }

    suspend fun sendTrackIds(@Body imageIds: List<String>): Response<Characteristic> {
        return surveyAPIService.sendTrackIds(imageIds)
    }
}