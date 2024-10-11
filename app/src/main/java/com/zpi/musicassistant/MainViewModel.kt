package com.zpi.musicassistant

import android.provider.Telephony.Mms.Rate
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel (
    private val spotifyAPI: SpotifyAPI,
    private val songsAPI: SongsAPI,
    private val accountsAPI: AccountsAPI
): ViewModel() {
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

    fun rateSong(rating: Int) {
        viewModelScope.launch {
            try {
                // Call the API to rate the song, assuming rateSong requires the rating and possibly other parameters
                val response = songsAPI.rateSong(
                    RateRequest(userId.value!!, "songId", rating)
                )

                // Check the response for success
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Song rated successfully with $rating stars.")
                    // Show response body
                    Log.d("MainViewModel", "Response body: ${response.body()}")
                } else {
                    Log.e("MainViewModel", "Failed to rate song: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error rating song: ${e.message}")
            }
        }
    }
}