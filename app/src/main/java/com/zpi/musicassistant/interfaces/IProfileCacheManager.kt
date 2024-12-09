package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.ProfileCache
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import kotlinx.coroutines.flow.Flow

interface IProfileCacheManager {
    val profileCache: Flow<ProfileCache>
    suspend fun updateCache(profiles: List<ProfileHomeScreen>, currentProfile: Int, sort: String)
    suspend fun updateCacheWithoutCurrent(profiles: List<ProfileHomeScreen>)
}
