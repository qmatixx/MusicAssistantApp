package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path
import javax.inject.Inject

class AccountsAPI @Inject constructor(
    private val accountsAPIService: AccountsAPIService
) {

    suspend fun createAccount(@Body account: Account): Response<Account>{
        return accountsAPIService.createAccount(account)
    }

    suspend fun deleteAccount(@Path("public_id") public_id: String): Response<Account>{
        return accountsAPIService.deleteAccount(public_id)
    }
}