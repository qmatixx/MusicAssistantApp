package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface AccountsAPIService {

    @POST("accounts/")
    suspend fun createAccount(@Body account: Account): Response<Account>

    @DELETE("accounts/{userID}")
    suspend fun deleteAccount(@Path("userID") userID: String): Response<Account>

}