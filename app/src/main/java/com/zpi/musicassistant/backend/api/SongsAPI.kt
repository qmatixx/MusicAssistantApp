package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import javax.inject.Inject

class SongsAPI @Inject constructor(
    private val songsAPIService: SongsAPIService
) {

//    private val songsAPIService: SongsAPIService

//    init {
//        songsAPIService = retrofit.create(SongsAPIService::class.java)
//    }

    @POST("songs/rate")
    suspend fun rateSong(@Body rateRequest: RateRequest): Response<RateRequest> {
        return songsAPIService.rateSong(rateRequest)
    }

    @POST("songs/playback-history")
    suspend fun sendPlayback(@Body playbackHistory: Playback): Response<Playback> {
        return songsAPIService.sendPlayback(playbackHistory)
    }

    @GET("songs")
    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>> {
        return songsAPIService.getNextSongs(count)
    }
}