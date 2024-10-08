package com.zpi.musicassistant

import android.util.Log
import androidx.lifecycle.ViewModel
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel (private val spotifyAPI: SpotifyAPI): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> = _userId

    fun updateAuthToken(token: String?) {
        _accessToken.value = token
    }

    suspend fun fetchUserId() {
        _userId.value = spotifyAPI.getCurrentUserId(_accessToken.value!!)
    }
}