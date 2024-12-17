package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.backend.api.Batch
import com.zpi.musicassistant.backend.api.Characteristic
import com.zpi.musicassistant.backend.api.SurveyImages
import com.zpi.musicassistant.backend.api.SurveyTracks
import retrofit2.Response

interface ISurveyAPI {
    suspend fun sendImageIds(image_ids: SurveyImages): Response<Batch>
    suspend fun sendTrackIds(trackIds: SurveyTracks): Response<Characteristic>
}