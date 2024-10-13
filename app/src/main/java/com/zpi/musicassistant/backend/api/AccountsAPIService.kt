package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface AccountsAPIService {

    @POST("accounts")
    suspend fun createAccount(@Body userId: String): Response<Unit>

    @DELETE("accounts/{userId}")
    suspend fun deleteAccount(@Path("userId") userId: String): Response<Unit>

}