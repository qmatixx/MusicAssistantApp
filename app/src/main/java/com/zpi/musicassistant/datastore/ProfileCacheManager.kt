package com.zpi.musicassistant.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.ProfileCache
import com.zpi.musicassistant.interfaces.IProfileCacheManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

object ProfileCacheSerializer : Serializer<ProfileCache> {
    override val defaultValue: ProfileCache = ProfileCache.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): ProfileCache {
        try {
            return ProfileCache.parseFrom(input)
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: ProfileCache, output: OutputStream) {
        t.writeTo(output)
    }
}

class ProfileCacheManager @Inject constructor(private val context: Context) : IProfileCacheManager {

    private val Context.profileCacheDataStore by dataStore(
        fileName = "profile_cache.pb",
        serializer = ProfileCacheSerializer
    )

    override val profileCache: Flow<ProfileCache> = context.profileCacheDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(ProfileCache.getDefaultInstance())
            } else {
                throw exception
            }
        }

    override suspend fun updateCache(profiles: List<ProfileHomeScreen>, currentProfile: Int, sort: String) {
        context.profileCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .setCurrentProfile(currentProfile)
                .setSort(sort)
                .build()
        }
        Log.d("ProfileCacheManager", "Cached data saved: ${context.profileCacheDataStore.data}")
    }

    override suspend fun updateCacheWithoutCurrent(profiles: List<ProfileHomeScreen>) {
        context.profileCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .build()
        }
        Log.d("ProfileCacheManager", "Cached data saved: ${context.profileCacheDataStore.data}")
    }

    private fun ProfileHomeScreen.toProto(): com.zpi.musicassistant.Profile {
        return com.zpi.musicassistant.Profile.newBuilder()
            .setId(id)
            .setIcon(icon)
            .setName(name)
            .setColor(color)
            .setCreatedAt(created_at?: 0L)
            .build()
    }
}

fun ProfileCache.toDomain(): Pair<List<ProfileHomeScreen>, Int> {
    return profilesList.map { profile ->
        ProfileHomeScreen(
            id = profile.id,
            icon = profile.icon,
            name = profile.name,
            color = profile.color,
            created_at = profile.createdAt
        )
    } to currentProfile
}

