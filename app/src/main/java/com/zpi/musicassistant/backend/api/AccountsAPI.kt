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

    @POST("accounts/")
    suspend fun createAccount(@Body account: Account): Response<Account>{
        return accountsAPIService.createAccount(account)
    }

    @DELETE("accounts/{userID}")
    suspend fun deleteAccount(@Path("userID") userID: String): Response<Account>{
        return accountsAPIService.deleteAccount(userID)
    }
}