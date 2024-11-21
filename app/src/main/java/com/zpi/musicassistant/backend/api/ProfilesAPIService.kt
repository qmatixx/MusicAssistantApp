package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProfilesAPIService {
    @POST("profiles")
    suspend fun addProfile(@Body profile: Profile): Response<AddProfileResponse>

    @PUT("profiles/{id}")
    suspend fun updateProfile(@Path("id") id: Int, @Body profile: Profile): Response<Profile>

    @GET("profiles")
    suspend fun getAllProfiles(): Response<List<ProfileHomeScreen>>

    @GET("profiles/{id}")
    suspend fun getProfile(@Path("id") id: Int): Response<Profile>

    @DELETE("profiles/{id}")
    suspend fun deleteProfile(@Path("id") id: Int): Response<Profile>
}