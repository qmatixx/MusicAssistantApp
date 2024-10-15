package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Query
import javax.inject.Inject

class SongsAPI @Inject constructor(
    private val songsAPIService: SongsAPIService
) {

    suspend fun rateSong(@Body rateRequest: RateRequest): Response<RateRequest> {
        return songsAPIService.rateSong(rateRequest)
    }

    suspend fun sendEventHistory(@Body eventHistory: EventHistory): Response<Unit> {
        return songsAPIService.sendEventHistory(eventHistory)
    }

    suspend fun getNextSongs(@Query("count") count: Int): Response<List<Song>> {
        return songsAPIService.getNextSongs(count)
    }
}