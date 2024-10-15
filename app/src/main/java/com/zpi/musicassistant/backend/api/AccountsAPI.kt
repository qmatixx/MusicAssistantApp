package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path
import javax.inject.Inject

class AccountsAPI @Inject constructor(
    private val accountsAPIService: AccountsAPIService
) {

    suspend fun createAccount(@Body userId: String): Response<Unit>{
        return accountsAPIService.createAccount(userId)
    }

    suspend fun deleteAccount(@Path("userId") userId: String): Response<Unit>{
        return accountsAPIService.deleteAccount(userId)
    }
}