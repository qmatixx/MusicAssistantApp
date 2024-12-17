package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.ISurveyAPI
import retrofit2.Response
import retrofit2.http.Body
import javax.inject.Inject

class SurveyAPI @Inject constructor(
    private val surveyAPIService: SurveyAPIService
): ISurveyAPI{

    override suspend fun sendImageIds(@Body image_ids: SurveyImages): Response<Batch> {
        return surveyAPIService.sendImageIds(image_ids)
    }

    override suspend fun sendTrackIds(@Body trackIds: SurveyTracks): Response<Characteristic> {
        return surveyAPIService.sendTrackIds(trackIds)
    }
}