package com.zpi.musicassistant.backend.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response
import retrofit2.http.Path

interface SongsAPIService {
    @POST("songs/rate")
    suspend fun rateSong(@Body rating: RateRequest): Response<RateRequest>

    @POST("songs/playback-history")
    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Playback>

    @GET("songs")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>>

    @GET("recommendations/{user_id}")
    suspend fun getTaskId(@Path("user_id") userId: String): Response<Map<String, String>>

    @GET("recommendations/{user_id}/task/{task_id}")
    suspend fun getTaskStatus(@Path("user_id") userId: String, @Path("task_id") taskId: String): Response<RecommendationResponse>
}