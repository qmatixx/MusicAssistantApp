package com.zpi.musicassistant.spotify.api

import com.zpi.musicassistant.interfaces.ISpotifyAPI

class FakeSpotifyAPI: ISpotifyAPI {
    override suspend fun getCurrentUserId(authToken: String): String {
        return "testUserId"
    }
}