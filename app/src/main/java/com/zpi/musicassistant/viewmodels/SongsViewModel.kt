package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Event
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.SongCacheManager
import com.zpi.musicassistant.datastore.toDomain
import com.zpi.musicassistant.utils.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val songsAPI: SongsAPI,
    private val songCacheManager: SongCacheManager,
    private val dataStoreManager: DataStoreManager,
    private val player: Player
) : ViewModel() {

    private val _songs = MutableStateFlow<ArrayList<Song>>(arrayListOf())
    val songs: StateFlow<List<Song>> = _songs

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    private val _currentPlaybackPosition = MutableStateFlow(0.0)
    val currentPlaybackPosition: StateFlow<Double> = _currentPlaybackPosition

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private var isFetchingRecommendations = false

    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _profileId = MutableStateFlow<String?>(null)
    val profileId: StateFlow<String?> = _profileId

    var songStartTime: Long = 0

//    init {
//        // Observe the player's playingPercentage and update currentPlaybackPosition
//        viewModelScope.launch {
//            player.playingPercentage.collect { percentage ->
//                _currentPlaybackPosition.value = percentage
//                Log.d("SongsViewModel", "Player position updated: ${_currentPlaybackPosition.value}")
//            }
//        }
//    }

    fun connect(context: android.content.Context) {
        player.connect(context)
    }

    fun setProfileId(profileId: String) {
        _profileId.value = profileId
    }

    init {
        Log.d("SongsViewModel", "SongsViewModel initialized.")
        viewModelScope.launch {
            loadCachedData()
            userId.collect { loadedUserId ->
                if (!loadedUserId.isNullOrEmpty()) {
                    Log.d("SongsViewModel", "User ID loaded: $loadedUserId")
                    checkAndFetchRecommendations()
                } else {
                    Log.e("SongsViewModel", "User ID is empty or null")
                }
            }
        }
    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to load cached data...")
            songCacheManager.songCache.collect { cache ->
                val (cachedSongs, cachedIndex) = cache.toDomain()
                _songs.value = ArrayList<Song>().apply { addAll(cachedSongs) }
                _currentIndex.value = cachedIndex
                _currentPlaybackPosition.value = cache.playbackPosition
                Log.d(
                    "SongsViewModel",
                    "Cached data loaded: ${_songs.value} at index: ${_currentIndex.value} and ${_currentPlaybackPosition.value}"
                )
            }
        }
    }

    fun saveCache() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to save cached data...")
            songCacheManager.updateCache(
                _songs.value,
                _currentIndex.value,
                _currentPlaybackPosition.value
            )
        }
    }

    fun getNextSongs(){
        checkAndFetchRecommendations()
    }

//    fun getNextSongs(count: Int) {
//        viewModelScope.launch {
//            try {
//                val response = songsAPI.getNextSongs(count)
//                if (response.isSuccessful) {
//                    val newSongs = response.body()?.map { song ->
//                        song.copy(id = "spotify:track:${song.id}")
//                    } ?: emptyList()
//                    _songs.value.addAll(newSongs)
//                    Log.d(
//                        "SongsViewModel",
//                        "Fetched ${_songs.value.size} songs successfully: ${_songs.value}."
//                    )
//                } else {
//                    Log.e(
//                        "SongsViewModel",
//                        "Failed to fetch songs: ${response.errorBody()?.string()}"
//                    )
//                }
//            } catch (e: Exception) {
//                Log.e("SongsViewModel", "Error fetching songs: ${e.message}")
//            }
//        }
//    }

    fun rateSong(userId: String, rating: Int) {
        viewModelScope.launch {
            try {
                val response = songsAPI.rateSong(
                    RateRequest(userId, _songs.value[_currentIndex.value].id, rating)
                )
                if (response.isSuccessful) {
                    Log.d(
                        "SongsViewModel",
                        "Song for $userId rated successfully with $rating stars."
                    )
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

    fun sendPlayback(event: Event) {
        viewModelScope.launch {
            try {
//                player.updatePlayerState()
                Log.d("SongsViewModel", "Trying sending playback: ${(System.currentTimeMillis().toDouble() - songStartTime) / songs.value[_currentIndex.value].durationMs.toDouble() * 100}")
                val playback = Playback(
                    profile_public_id = profileId.value!!,
                    track_id = songs.value[_currentIndex.value].id.removePrefix("spotify:track:"),
                    event = event,
                    timestamp = System.currentTimeMillis(),
                    percent = (System.currentTimeMillis() - songStartTime).toDouble() / songs.value[_currentIndex.value].durationMs.toDouble() * 100
                )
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
            sendPlayback(Event.NEXT)
            _currentIndex.value += 1
            checkAndFetchRecommendations()
            _isPlaying.value = false
            player.playNextSong(songs.value[_currentIndex.value])
        } else {
            Log.d("SongsViewModel", "No next song to play.")
        }
    }

    fun playPreviousSong() {
        if (_currentPlaybackPosition.value > 1.0) {
            sendPlayback(Event.PREVIOUS)
            player.playPreviousSong(songs.value[_currentIndex.value])
        } else if (_currentIndex.value > 0) {
            sendPlayback(Event.PREVIOUS)
            _currentIndex.value -= 1
            _isPlaying.value = false
            player.playPreviousSong(songs.value[_currentIndex.value])
        } else {
            Log.d("SongsViewModel", "No previous song to play.")
        }
    }

    fun playPause() {
        if (!_isPlaying.value) {
            player.pause()
            _isPlaying.value = true
        } else {
            player.resume()
            _isPlaying.value = false
        }
    }

    private fun checkAndFetchRecommendations() {
        if (_songs.value.size - _currentIndex.value <= 2) {
            fetchRecommendations()
        }
    }

    private fun fetchRecommendations() {
        if (isFetchingRecommendations) return
        Log.d("SongsViewModel", "Fetching recommendations for user: ${userId.value}")
        viewModelScope.launch {
            try {
                isFetchingRecommendations = true
                val taskResponse = profileId.value?.let { songsAPI.getTaskId(it) }
                if (taskResponse != null) {
                    if (taskResponse.isSuccessful) {
                        Log.d("SongsViewModel", "Task ID received: ${taskResponse.body()}")
                        val taskId = taskResponse.body()?.get("task_id") ?: return@launch
                        askForRecommendations(taskId)
                    } else {
                        Log.e(
                            "SongsViewModel",
                            "Failed to get task ID: ${taskResponse.errorBody()?.string()}"
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error requesting recommendations: ${e.message}")
            } finally {
                isFetchingRecommendations = false
            }
        }
    }

    private suspend fun askForRecommendations(taskId: String) {
        while (true) {
            try {
                val statusResponse = songsAPI.getTaskStatus(taskId)
                if (statusResponse.isSuccessful) {
                    val recommendationResponse = statusResponse.body()
                    if (recommendationResponse?.task_status == "SUCCESS") {
                        val newSongs = recommendationResponse.task_result?.tracks?.map { track ->
                            Song(
                                id = "spotify:track:${track.id}",
                                album_cover = track.album.images[0].url,
                                title = track.name,
                                artists = track.artists.joinToString(", ") { it.name },
                                durationMs = track.durationMs
                            )
                        } ?: emptyList()
                        _songs.value.addAll(newSongs)
                        Log.d(
                            "SongsViewModel",
                            "Recommendations ready. Added ${newSongs.size} new songs."
                        )
                        break
                    } else {
                        Log.d("SongsViewModel", "Recommendations not ready. Retrying...")
                    }
                } else {
                    Log.e(
                        "SongsViewModel",
                        "Failed to get task status: ${statusResponse.errorBody()?.string()}"
                    )
                    break
                }
                delay(2000)
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error polling task status: ${e.message}")
                break
            }
        }
    }
}