package com.zpi.musicassistant.datastore

import com.zpi.musicassistant.interfaces.IDataStoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeDataStoreManager : IDataStoreManager {

    private val _userIdFlow = MutableStateFlow<String?>(null)
    override val userId: Flow<String?> = _userIdFlow.asStateFlow()

    override suspend fun saveUserId(userId: String) {
        _userIdFlow.value = userId
    }
}