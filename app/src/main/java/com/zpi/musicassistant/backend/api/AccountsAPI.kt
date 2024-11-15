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

    suspend fun deleteAccount(@Path("spotify_id") spotify_id: String): Response<Account>{
        return accountsAPIService.deleteAccount(spotify_id)
    }
}