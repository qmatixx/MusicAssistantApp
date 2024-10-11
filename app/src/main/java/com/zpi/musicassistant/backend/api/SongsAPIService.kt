package com.zpi.musicassistant.backend.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response

interface SongsAPIService {
    // TODO Change to songs/rate when backend is ready
    @POST("posts")
    suspend fun rateSong(@Body rating: RateRequest): Response<RateRequest>

    @POST("songs/events-history")
    suspend fun sendEventHistory(@Body eventHistory: EventHistory): Response<Unit>

    @GET("songs")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>>
}