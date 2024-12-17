package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.IAccountsAPI
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeAccountsAPI: IAccountsAPI {
    private val accounts = mutableListOf<Account>()

    override suspend fun createAccount(account: Account): Response<Account> {
        return if (accounts.map { acc -> acc.public_id }.contains(account.public_id)) {
            Response.error(409, "Account already exists".toResponseBody(null))
        } else {
            accounts.add(account)
            Response.success(account)
        }
    }
    override suspend fun deleteAccount(public_id: String): Response<Unit> {
        return if (accounts.map { acc -> acc.public_id }.contains(public_id)) {
            accounts.removeIf { acc -> acc.public_id == public_id }
            Response.success(Unit)
        } else {
            Response.error(404, "Account not found".toResponseBody(null))
        }
    }

}