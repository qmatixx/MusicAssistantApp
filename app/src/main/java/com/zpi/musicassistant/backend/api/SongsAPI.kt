package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.Query
import javax.inject.Inject

class SongsAPI @Inject constructor(
    private val songsAPIService: SongsAPIService
) {

    suspend fun rateSong(@Body rateRequest: RateRequest): Response<RateResponse> {
        return songsAPIService.rateSong(rateRequest)
    }

    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Map<String, String>> {
        return songsAPIService.sendPlayback(playbackHistory)
    }

    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>> {
        return songsAPIService.getNextSongs(count)
    }

    suspend fun getTaskId(@Path("public_profile_id") public_profile_id: String): Response<Map<String, String>> {
        return songsAPIService.getTaskId(public_profile_id)
    }

    suspend fun getTaskStatus(@Path("task_id") task_id: String): Response<RecommendationResponse> {
        return songsAPIService.getTaskStatus(task_id)
    }
}