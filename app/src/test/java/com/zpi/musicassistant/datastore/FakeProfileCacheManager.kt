package com.zpi.musicassistant.datastore

import com.zpi.musicassistant.ProfileCache
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.interfaces.IProfileCacheManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeProfileCacheManager : IProfileCacheManager {

    private val _profileCacheFlow = MutableStateFlow(ProfileCache.getDefaultInstance())
    override val profileCache: Flow<ProfileCache> = _profileCacheFlow.asStateFlow()

    override suspend fun updateCache(profiles: List<ProfileHomeScreen>, currentProfile: Int, sort: String) {
        _profileCacheFlow.emit(
            ProfileCache.newBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .setCurrentProfile(currentProfile)
                .setSort(sort)
                .build()
        )
    }

    override suspend fun updateCacheWithoutCurrent(profiles: List<ProfileHomeScreen>) {
        _profileCacheFlow.emit(
            ProfileCache.newBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .build()
        )
    }

    private fun ProfileHomeScreen.toProto(): com.zpi.musicassistant.Profile {
        return com.zpi.musicassistant.Profile.newBuilder()
            .setId(id)
            .setIcon(icon)
            .setName(name)
            .setColor(color)
            .setCreatedAt(created_at ?: 0L)
            .build()
    }
}
