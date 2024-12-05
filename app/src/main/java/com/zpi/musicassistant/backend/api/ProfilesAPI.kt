package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Header
import javax.inject.Inject

class ProfilesAPI @Inject constructor(
    private val profilesAPIService: ProfilesAPIService
) {

    suspend fun addProfile(authToken: String, profile: ProfileRequest): Response<Profile> {
        return profilesAPIService.addProfile("Bearer $authToken", profile)
    }

    suspend fun updateProfile(authToken: String, id: String, profile: ProfileRequest): Response<Profile> {
        return profilesAPIService.updateProfile("Bearer $authToken", id, profile)
    }

    suspend fun getAllProfiles(authToken: String): Response<List<Profile>> {
        return profilesAPIService.getAllProfiles("Bearer $authToken")
    }

    suspend fun getProfile(authToken: String, id: Int): Response<Profile> {
        return profilesAPIService.getProfile("Bearer $authToken", id)
    }

    suspend fun deleteProfile(authToken: String, id: String): Response<Profile> {
        return profilesAPIService.deleteProfile("Bearer $authToken", id)
    }
}