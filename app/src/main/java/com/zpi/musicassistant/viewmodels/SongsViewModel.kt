package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.datastore.SongCacheManager
import com.zpi.musicassistant.datastore.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val songsAPI: SongsAPI,
    private val songCacheManager: SongCacheManager
) : ViewModel() {
    private val _songs = MutableStateFlow<ArrayList<Song>>(arrayListOf())
    val songs: StateFlow<List<Song>> = _songs

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    var currentPlaybackPosition: Double? = null

    init {
        Log.d("SongsViewModel", "SongsViewModel initialized.")
        loadCachedData()
    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to load cached data...")
            songCacheManager.songCache.collect { cache ->
                val (cachedSongs, cachedIndex) = cache.toDomain()
                _songs.value = ArrayList<Song>().apply { addAll(cachedSongs) }
                _currentIndex.value = cachedIndex
                currentPlaybackPosition = cache.playbackPosition
                Log.d("SongsViewModel", "Cached data loaded: ${_songs.value} at index: ${_currentIndex.value} and $currentPlaybackPosition")
            }
        }
    }

    fun saveCache() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to save cached data...")
            songCacheManager.updateCache(
                _songs.value,
                _currentIndex.value,
                currentPlaybackPosition
            )
        }
    }

    fun getNextSongs(count: Int) {
        viewModelScope.launch {
            try {
                val response = songsAPI.getNextSongs(count)
                if (response.isSuccessful) {
                    val newSongs = response.body()?.map { song ->
                        song.copy(id = "spotify:track:${song.id}")
                    } ?: emptyList()
                    _songs.value.addAll(newSongs)
                    Log.d(
                        "SongsViewModel",
                        "Fetched ${_songs.value.size} songs successfully: ${_songs.value}."
                    )
                } else {
                    Log.e(
                        "SongsViewModel",
                        "Failed to fetch songs: ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error fetching songs: ${e.message}")
            }
        }
    }

    fun rateSong(userId: String, rating: Int) {
        viewModelScope.launch {
            try {
                val response = songsAPI.rateSong(
                    RateRequest(userId, _songs.value[_currentIndex.value].id, rating)
                )
                if (response.isSuccessful) {
                    Log.d("SongsViewModel", "Song for $userId rated successfully with $rating stars.")
                    Log.d("SongsViewModel", "Response body: ${response.body()}")
                } else {
                    Log.e(
                        "SongsViewModel",
                        "Failed to rate song: ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error rating song: ${e.message}")
            }
        }
    }

    fun sendPlayback(playback: Playback) {
        viewModelScope.launch {
            try {
                val response = songsAPI.sendPlayback(playback)
                if (response.isSuccessful) {
                    Log.d("SongsViewModel", "Playback history sent successfully: ${response.body()}")
                } else {
                    Log.e("SongsViewModel", "Failed to send event history: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error sending event history: ${e.message}")
            }
        }
    }

    fun playNextSong() {
        if (_currentIndex.value < _songs.value.size - 1) {
            _currentIndex.value += 1
        } else {
            Log.d("SongsViewModel", "No next song to play.")
        }
    }

    fun playPreviousSong() {
        if (_currentIndex.value > 0) {
            _currentIndex.value -= 1
        } else {
            Log.d("SongsViewModel", "No previous song to play.")
        }
    }

//    override fun onCleared() {
//        Log.d("SongsViewModel", "onCleared called")
//        super.onCleared()
//        saveCache()
//    }
}
