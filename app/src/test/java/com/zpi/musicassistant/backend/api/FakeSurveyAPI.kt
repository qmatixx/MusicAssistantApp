package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.ISurveyAPI
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeSurveyAPI : ISurveyAPI {
    override suspend fun sendImageIds(image_ids: SurveyImages): Response<Batch> {
        return Response.success(Batch(listOf()))
    }
    override suspend fun sendTrackIds(trackIds: SurveyTracks): Response<Characteristic> {
        return Response.error(4000, "Error".toResponseBody(null))
    }
}