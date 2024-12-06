package com.zpi.musicassistant.backend.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface
ProfilesAPIService {
    @POST("profiles/")
    suspend fun addProfile(@Header("Authorization") authToken: String, @Body profile: ProfileRequest): Response<Profile>

    @PUT("profiles/{id}")
    suspend fun updateProfile(@Header("Authorization") authToken: String, @Path("id") id: String, @Body profile: ProfileRequest): Response<Profile>

    @GET("profiles/")
    suspend fun getAllProfiles(@Header("Authorization") authToken: String): Response<List<Profile>>

    @GET("profiles/{id}")
    suspend fun getProfile(@Header("Authorization") authToken: String, @Path("id") id: Int): Response<Profile>

    @DELETE("profiles/{id}")
    suspend fun deleteProfile(@Header("Authorization") authToken: String, @Path("id") id: String): Response<Profile>
}