package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.ISongsAPI
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeSongsAPI : ISongsAPI {
    var isFetchingRecommendations = false

    override suspend fun rateSong(rateRequest: RateRequest): Response<RateResponse> {
        return Response.error(4000, "Error".toResponseBody(null))
    }
    override suspend fun sendPlayback(playbackHistory: Playback): Response<Map<String, String>> {
        return Response.error(4000, "Error".toResponseBody(null))
    }
    override suspend fun getNextSongs(count: Int): Response<List<Song>> {
        return Response.error(4000, "Error".toResponseBody(null))
    }
    override suspend fun getTaskId(public_profile_id: String): Response<Map<String, String>> {
        isFetchingRecommendations = true
        return Response.error(4000, "Error".toResponseBody(null))
    }
    override suspend fun getTaskStatus(task_id: String): Response<RecommendationResponse> {
        return Response.error(4000, "Error".toResponseBody(null))
    }
}