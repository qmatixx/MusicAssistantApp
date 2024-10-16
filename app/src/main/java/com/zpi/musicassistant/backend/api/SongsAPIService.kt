package com.zpi.musicassistant.backend.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response

interface SongsAPIService {
    @POST("songs/rate")
    suspend fun rateSong(@Body rating: RateRequest): Response<RateRequest>

    @POST("songs/playback-history")
    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Playback>

    @GET("songs")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>>
}