package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.backend.api.SongsAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val songsAPI: SongsAPI
) : ViewModel() {
    private val _nextSongs = MutableStateFlow<List<Song>>(listOf(
        Song("spotify:track:5xyaPwLmgoyGlDDu2H0Uix"),
        Song("spotify:track:3tpI98Yae25hSvhh6mitA9"),
        Song("spotify:track:4fVXcxsXPW5lhy5ut9biHB"),
        Song("spotify:track:3renF2gJdJPDKIWwPPZQu6"),
        Song("spotify:track:38EhHqsV5NX9JrC2D2qXNI")
    ))
    val nextSongs: StateFlow<List<Song>> = _nextSongs

    private val _playedSongs = MutableStateFlow<List<Song>>(listOf(
        Song("spotify:track:5xyaPwLmgoyGlDDu2H0Uix"),
        Song("spotify:track:3tpI98Yae25hSvhh6mitA9"),
        Song("spotify:track:4fVXcxsXPW5lhy5ut9biHB"),
        Song("spotify:track:3renF2gJdJPDKIWwPPZQu6"),
        Song("spotify:track:38EhHqsV5NX9JrC2D2qXNI")
    ))
    val playedSongs: StateFlow<List<Song>> = _playedSongs

    var currentSongIndex = 0
    var currentPlaybackPosition: Double? = null

    fun getNextSongs(count: Int) {
        viewModelScope.launch {
            try {
                val response = songsAPI.getNextSongs(count)
                if (response.isSuccessful) {
                    val newSongs = response.body()?.map { song ->
                        song.copy(id = "spotify:track:${song.id}")
                    } ?: emptyList()
                    _nextSongs.value += newSongs
                    Log.d(
                        "SongsViewModel",
                        "Fetched ${_nextSongs.value.size} songs successfully: ${_nextSongs.value}."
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

    fun playNextSong() {
        if (currentSongIndex < _nextSongs.value.size - 1) {
            currentSongIndex++
        }
    }

    fun playPreviousSong() {
        if (currentSongIndex > 0) {
            currentSongIndex--
        }
    }

    fun rateSong(userId: String, rating: Int) {
        viewModelScope.launch {
            try {
                val response = songsAPI.rateSong(
                    RateRequest(userId, nextSongs.value[currentSongIndex].id, rating)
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

    fun onSongPlayed(songId: String, maxHistorySize: Int = 10) {
        viewModelScope.launch {
            val updatedList = _playedSongs.value.toMutableList().apply {
                add(Song(songId))
                if (size > maxHistorySize) removeAt(0)
            }
            _playedSongs.value = updatedList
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
}
