package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.IProfilesAPI
import retrofit2.Response
import javax.inject.Inject

class ProfilesAPI @Inject constructor(
    private val profilesAPIService: ProfilesAPIService
): IProfilesAPI {

    override suspend fun addProfile(authToken: String, profile: ProfileRequest): Response<Profile> {
        return profilesAPIService.addProfile("Bearer $authToken", profile)
    }

    override suspend fun updateProfile(authToken: String, id: String, profile: ProfileRequest): Response<Profile> {
        return profilesAPIService.updateProfile("Bearer $authToken", id, profile)
    }

    override suspend fun getAllProfiles(authToken: String): Response<Profiles> {
        return profilesAPIService.getAllProfiles("Bearer $authToken")
    }

    override suspend fun getProfile(authToken: String, id: Int): Response<Profile> {
        return profilesAPIService.getProfile("Bearer $authToken", id)
    }

    override suspend fun deleteProfile(authToken: String, id: String): Response<Unit> {
        return profilesAPIService.deleteProfile("Bearer $authToken", id)
    }
}