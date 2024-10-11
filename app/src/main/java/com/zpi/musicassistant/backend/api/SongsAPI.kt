package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

class SongsAPI: BackendAPI() {

    private val songsAPIService: SongsAPIService

    init {
        songsAPIService = retrofit.create(SongsAPIService::class.java)
    }

    // TODO Change to songs/rate when backend is ready
    @POST("posts")
    suspend fun rateSong(@Body rateRequest: RateRequest): Response<RateRequest> {
        return songsAPIService.rateSong(rateRequest)
    }

    @POST("songs/events-history")
    suspend fun sendEventHistory(@Body eventHistory: EventHistory): Response<Unit> {
        return songsAPIService.sendEventHistory(eventHistory)
    }

    @GET("songs")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>> {
        return songsAPIService.getNextSongs(count)
    }
}