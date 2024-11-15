package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface AccountsAPIService {

    @POST("accounts")
    suspend fun createAccount(@Body account: Account): Response<Account>

    @DELETE("accounts/{spotify_id}")
    suspend fun deleteAccount(@Path("spotify_id") spotify_id: String): Response<Account>
}