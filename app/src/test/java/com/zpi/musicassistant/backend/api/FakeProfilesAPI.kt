package com.zpi.musicassistant.backend.api

import com.zpi.musicassistant.interfaces.IProfilesAPI
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeProfilesAPI : IProfilesAPI {

    private val profiles = mutableListOf<Profile>()

    override suspend fun addProfile(authToken: String, profile: ProfileRequest): Response<Profile> {
        val newProfile = Profile(
            public_id = "testId",
            user_public_id = "testUserId",
            trigger_id = profile.trigger_id,
            name = profile.name,
            color = profile.color,
            icon = profile.icon,
            characteristics = profile.characteristics,
            created_at = profile.created_at
        )
        profiles.add(newProfile)
        return Response.success(newProfile)
    }

    override suspend fun updateProfile(authToken: String, id: String, profile: ProfileRequest): Response<Profile> {
        val index = profiles.indexOfFirst { it.public_id == id }
        if (index == -1) {
            return Response.error(404, "Profile not found".toResponseBody(null))
        }
        else {
            val updatedProfile = profiles[index].copy(
                trigger_id = profile.trigger_id,
                name = profile.name,
                color = profile.color,
                icon = profile.icon,
                characteristics = profile.characteristics
            )
            profiles[index] = updatedProfile
            return Response.success(updatedProfile)
        }
    }

    override suspend fun getAllProfiles(authToken: String): Response<Profiles> {
        return Response.success(Profiles(profiles))
    }

    override suspend fun getProfile(authToken: String, id: Int): Response<Profile> {
        val profile = profiles.find { it.public_id == id.toString() }
        return if (profile != null) {
            Response.success(profile)
        } else {
            Response.error(404, "Profile not found".toResponseBody(null))
        }
    }

    override suspend fun deleteProfile(authToken: String, id: String): Response<Unit> {
        val removed = profiles.removeIf { it.public_id == id }
        return if (removed) {
            Response.success(Unit)
        } else {
            Response.error(404, "Profile not found".toResponseBody(null))
        }
    }
}
