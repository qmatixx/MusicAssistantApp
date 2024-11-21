package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface AccountsAPIService {

    @POST("users")
    suspend fun createAccount(@Body account: Account): Response<Account>

    @DELETE("users/{spotify_id}")
    suspend fun deleteAccount(@Path("public_id") public_id: String): Response<Account>
}