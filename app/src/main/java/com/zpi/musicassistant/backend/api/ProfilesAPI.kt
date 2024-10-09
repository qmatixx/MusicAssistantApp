package com.zpi.musicassistant.backend.api

class ProfilesAPI: BackendAPI() {
    private val profilesAPIService: ProfilesAPIService

    init {
        profilesAPIService = retrofit.create(ProfilesAPIService::class.java)
    }

    //TODO implement interface endpoint methods
}