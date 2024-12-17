package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.RateResponse
import com.zpi.musicassistant.backend.api.RecommendationResponse
import com.zpi.musicassistant.backend.api.Song
import retrofit2.Response

interface ISongsAPI {
    suspend fun rateSong(rateRequest: RateRequest): Response<RateResponse>
    suspend fun sendPlayback(playbackHistory: Playback): Response<Map<String, String>>
    suspend fun getNextSongs(count: Int): Response<List<Song>>
    suspend fun getTaskId(public_profile_id: String): Response<Map<String, String>>
    suspend fun getTaskStatus(task_id: String): Response<RecommendationResponse>
}
