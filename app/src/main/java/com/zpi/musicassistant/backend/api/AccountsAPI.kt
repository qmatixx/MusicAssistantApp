package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import javax.inject.Inject

class AccountsAPI @Inject constructor(
    private val accountsAPIService: AccountsAPIService
) {

//    private val accountsAPIService: AccountsAPIService

//    init {
//        accountsAPIService = retrofit.create(AccountsAPIService::class.java)
//    }

    @POST("api/accounts")
    suspend fun createAccount(@Body userId: String): Response<Unit>{
        return accountsAPIService.createAccount(userId)
    }

    @DELETE("api/accounts/{userId}")
    suspend fun deleteAccount(@Path("userId") userId: String): Response<Unit>{
        return accountsAPIService.deleteAccount(userId)
    }
}