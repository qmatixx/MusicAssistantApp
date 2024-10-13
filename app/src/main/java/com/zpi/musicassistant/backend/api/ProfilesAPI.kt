package com.zpi.musicassistant.backend.api

import retrofit2.Response
import javax.inject.Inject

class ProfilesAPI @Inject constructor(
    private val profilesAPIService: ProfilesAPIService
) {
//    private val profilesAPIService: ProfilesAPIService

//    init {
//        profilesAPIService = retrofit.create(ProfilesAPIService::class.java)
//    }

    suspend fun addProfile(profile: Profile): Response<Profile> {
        return profilesAPIService.addProfile(profile)
    }

    suspend fun updateProfile(id: Int, profile: Profile): Response<Profile> {
        return profilesAPIService.updateProfile(id, profile)
    }

    suspend fun getAllProfiles(): Response<List<Profile>> {
        return profilesAPIService.getAllProfiles()
    }

    suspend fun getProfile(id: Int): Response<Profile> {
        return profilesAPIService.getProfile(id)
    }

    suspend fun deleteProfile(id: Int): Response<Unit> {
        return profilesAPIService.deleteProfile(id)
    }
}