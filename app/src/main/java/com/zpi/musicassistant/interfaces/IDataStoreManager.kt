package com.zpi.musicassistant.interfaces

import kotlinx.coroutines.flow.Flow

interface IDataStoreManager {
    val userId: Flow<String?>
    suspend fun saveUserId(userId: String)
}
