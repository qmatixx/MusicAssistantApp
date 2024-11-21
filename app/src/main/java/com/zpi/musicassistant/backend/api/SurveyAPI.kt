package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.spotify.api.TrackDetails
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import javax.inject.Inject

class SurveyAPI @Inject constructor(
    private val surveyAPIService: SurveyAPIService
){

    suspend fun sendImageIds(@Body imageIds: List<String>): Response<List<TrackDetails>> {
        return surveyAPIService.sendImageIds(imageIds)
    }

    suspend fun sendTrackIds(@Body imageIds: List<String>): Response<List<Characteristic>> {
        return surveyAPIService.sendTrackIds(imageIds)
    }
}