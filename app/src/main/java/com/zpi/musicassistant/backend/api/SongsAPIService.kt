package com.zpi.musicassistant.backend.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response
import retrofit2.http.Path

interface SongsAPIService {
    @POST("ratings/")
    suspend fun rateSong(@Body rating: RateRequest): Response<RateResponse>

    @POST("events/")
    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Map<String, String>>

    @GET("songs/")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>>

    @POST("recommendations/{public_profile_id}")
    suspend fun getTaskId(@Path("public_profile_id") public_profile_id: String): Response<Map<String, String>>

    @GET("tasks/{task_id}")
    suspend fun getTaskStatus(@Path("task_id") task_id: String): Response<RecommendationResponse>
}