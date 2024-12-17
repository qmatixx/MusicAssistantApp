package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.IAccountsAPI
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path
import javax.inject.Inject

class AccountsAPI @Inject constructor(
    private val accountsAPIService: AccountsAPIService
): IAccountsAPI {

    override suspend fun createAccount(@Body account: Account): Response<Account>{
        return accountsAPIService.createAccount(account)
    }

    override suspend fun deleteAccount(@Path("public_id") public_id: String): Response<Unit>{
        return accountsAPIService.deleteAccount(public_id)
    }
}