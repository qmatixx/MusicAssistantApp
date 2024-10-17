package com.zpi.musicassistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val spotifyAPI: SpotifyAPI,
    private val accountsAPI: AccountsAPI,
    private val profilesAPI: ProfilesAPI
): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> = _userId

//     For songsAPI
//    private val _nextSongs = MutableStateFlow<List<Song>>(emptyList())
//    val nextSongs: StateFlow<List<Song>> = _nextSongs
//    private val _playedSongs = MutableStateFlow<List<Song>>(emptyList())
//    val playedSongs: StateFlow<List<Song>> = _playedSongs
//    var currentSongIndex = 0
//    var currentPlaybackPosition: Long? = null

    fun updateAuthToken(token: String?) {
        _accessToken.value = token
    }

    suspend fun fetchUserId() {
        _userId.value = spotifyAPI.getCurrentUserId(_accessToken.value!!)
    }

    fun createAccount() {
        viewModelScope.launch {
            try {
                val response = accountsAPI.createAccount(Account(userId.value!!))
                Log.d("MainViewModel", "Response: $response")
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Account created successfully for userID: ${response.body()}")
                } else {
                    Log.e("MainViewModel", "Failed to create account: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error creating account: ${e.message}")
            }
        }
    }

//    fun rateSong(rating: Int) {
//        viewModelScope.launch {
//            try {
//                val response = songsAPI.rateSong(
//                    RateRequest(userId.value!!, nextSongs.value[currentSongIndex].id, rating)
//                )
//                if (response.isSuccessful) {
//                    Log.d("MainViewModel", "Song for ${userId.value!!} rated successfully with $rating stars.")
//                    Log.d("MainViewModel", "Response body: ${response.body()}")
//                } else {
//                    Log.e(
//                        "MainViewModel",
//                        "Failed to rate song: ${response.errorBody()?.string()}"
//                    )
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error rating song: ${e.message}")
//            }
//        }
//    }

//    fun getNextSongs(count: Int) {
//        viewModelScope.launch {
//            try {
//                val response = songsAPI.getNextSongs(count)
//
//                if (response.isSuccessful) {
//                    val newSongs = response.body()?.map { song ->
//                        song.copy(id = "spotify:track:${song.id}")
//                    } ?: emptyList()
//                    _nextSongs.value += newSongs
//                    Log.d(
//                        "MainViewModel",
//                        "Fetched ${_nextSongs.value.size} songs successfully: " +
//                                "${_nextSongs.value}."
//                    )
//                    Log.d("MainViewModel", "Response body: ${response.body()}")
//                } else {
//                    Log.e(
//                        "MainViewModel",
//                        "Failed to fetch songs: ${response.errorBody()?.string()}"
//                    )
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error fetching songs: ${e.message}")
//            }
//        }
//    }

//    fun onSongPlayed(songId: String, maxHistorySize: Int = 10) {
//        viewModelScope.launch {
//            val updatedList = _playedSongs.value.toMutableList().apply {
//                add(Song(songId))
//                if (size > maxHistorySize) removeAt(0)
//            }
//            _playedSongs.value = updatedList
//        }
//    }

//    fun sendPlayback(playback: Playback) {
//        viewModelScope.launch {
//            try {
//                val response = songsAPI.sendPlayback(playback)
//                if (response.isSuccessful) {
//                    Log.d("MainViewModel", "Playback history sent successfully: ${response.body()}")
//                } else {
//                    Log.e("MainViewModel", "Failed to send event history: ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error sending event history: ${e.message}")
//            }
//        }
//    }

//    fun sendEventHistory() {
//        viewModelScope.launch {
//            try {
//                val eventHistory = EventHistory(
//                    userId = userId.value!!,
//                    events = playedSongs.value.map { Song ->
//                        Event(Song.id, "PLAY", System.currentTimeMillis().toString())
//                    }
//                )
//
//                val response = songsAPI.sendEventHistory(eventHistory)
//
//                if (response.isSuccessful) {
//                    Log.d(
//                        "MainViewModel",
//                        "Event history sent successfully for user " +
//                                "${eventHistory.userId}: ${eventHistory.events}."
//                    )
//                    Log.d("MainViewModel", "Response body: ${response.body()}")
//                } else {
//                    Log.e(
//                        "MainViewModel",
//                        "Failed to send event history: ${response.errorBody()?.string()}"
//                    )
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error sending event history: ${e.message}")
//            }
//        }
//    }
}