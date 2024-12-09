package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.backend.api.Profile
import com.zpi.musicassistant.backend.api.ProfileRequest
import com.zpi.musicassistant.backend.api.Profiles
import retrofit2.Response

interface IProfilesAPI {
    suspend fun addProfile(authToken: String, profile: ProfileRequest): Response<Profile>
    suspend fun updateProfile(authToken: String, id: String, profile: ProfileRequest): Response<Profile>
    suspend fun getAllProfiles(authToken: String): Response<Profiles>
    suspend fun getProfile(authToken: String, id: Int): Response<Profile>
    suspend fun deleteProfile(authToken: String, id: String): Response<Unit>
}
