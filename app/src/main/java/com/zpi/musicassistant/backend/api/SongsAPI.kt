package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.Query
import javax.inject.Inject

class SongsAPI @Inject constructor(
    private val songsAPIService: SongsAPIService
) {

    suspend fun rateSong(@Body rateRequest: RateRequest): Response<RateRequest> {
        return songsAPIService.rateSong(rateRequest)
    }

    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Playback> {
        return songsAPIService.sendPlayback(playbackHistory)
    }

    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>> {
        return songsAPIService.getNextSongs(count)
    }

    suspend fun getTaskId(@Path("user_id") userId: String): Response<Map<String, String>> {
        return songsAPIService.getTaskId(userId)
    }

    suspend fun getTaskStatus(@Path("user_id") userId: String, @Path("task_id") taskId: String): Response<RecommendationResponse> {
        return songsAPIService.getTaskStatus(userId, taskId)
    }
}