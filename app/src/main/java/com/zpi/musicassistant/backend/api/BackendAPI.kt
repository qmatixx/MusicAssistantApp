package com.zpi.musicassistant.backend.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Class to be inherited from for different types of Backend API endpoints
// TODO Change baseUrl for real backend URL
//open class BackendAPI(baseUrl: String = "https://musicassistant.free.beeceptor.com/api/") {
//    protected val retrofit: Retrofit
//
//    init {
//        retrofit = Retrofit.Builder()
//            .baseUrl(baseUrl)
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//    }
//}