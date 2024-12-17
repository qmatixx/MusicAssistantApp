package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.backend.api.Account
import retrofit2.Response

interface IAccountsAPI {
    suspend fun createAccount(account: Account): Response<Account>
    suspend fun deleteAccount(public_id: String): Response<Unit>
}