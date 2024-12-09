package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Event
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.backend.api.Track
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.TrackCacheManager
import com.zpi.musicassistant.datastore.toDomain
import com.zpi.musicassistant.utils.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
    private val trackCacheManager: TrackCacheManager,
    private val dataStoreManager: DataStoreManager,
    private val player: Player
) : ViewModel() {

    private val _tracks = MutableStateFlow<ArrayList<Track>>(arrayListOf())
    val tracks: StateFlow<List<Track>> = _tracks

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    private val _currentPlaybackPosition = MutableStateFlow(0.0)
    val currentPlaybackPosition: StateFlow<Double> = _currentPlaybackPosition

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private var isFetchingRecommendations = false
    private val _recommendationTaskId = MutableStateFlow<String?>(null)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _currentProfile = MutableStateFlow<ProfileHomeScreen?>(null)
    val currentProfile: StateFlow<ProfileHomeScreen?> = _currentProfile

    private val playbackCheckerJob = MutableStateFlow<Job?>(null)
    private val _songStartTime = MutableStateFlow<Long>(0)

    init {
        // Observe the player's song star timeyy
        viewModelScope.launch {
            player.songStartTime.collect { songStartTime ->
                _songStartTime.value = songStartTime
                Log.d("SongsViewModel", "Song start time updated: ${_songStartTime.value}")
            }
        }
    }

    init {
        player.onTrackEnd = {
            playNextSong()
        }
    }

    fun connect(context: android.content.Context) {
        player.connect(context)
    }

    fun disconnect(){
        player.disconnect()
    }

    fun setProfile(profile: ProfileHomeScreen) {
        _currentProfile.value = profile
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

//    init {
//        viewModelScope.launch {
//            val image = Image(
//                "https://i.scdn.co/image/ab67616d0000b2731288d33d98dc7ee7eff8077d",
//                2,
//                2
//            )
//            val images = listOf(image, image)
//            val artist = Artist(
//                "spotify:artist:0leaVjBZ7xvvdoTDnMC7RQ",
//                "https://open.spotify.com/artist/4PpmBoqphQusNFsxuVKb6j",
//                "Test artist"
//            )
//            val artists = listOf(artist, artist)
//            val album = Album(
//                "spotify:album:0leaVjBZ7xvvdoTDnMC7RQ",
//                "https://open.spotify.com/album/5ErMAHjqmxLoQ5fJTcbVBk/",
//                "Test album",
//                "fdsfs",
//                10,
//                artists,
//                images
//            )
//            val track1 = Track(
//                "spotify:track:0leaVjBZ7xvvdoTDnMC7RQ",
//                "https://open.spotify.com/track/0leaVjBZ7xvvdoTDnMC7RQ",
//                "Test track",
//                543,
//                true,
//                432,
//                "fsdfsd",
//                album,
//                artists
//            )
//            val track2 = Track(
//                "spotify:track:4bczJ3GBiORXUoeJ1rdXV4",
//                "https://open.spotify.com/track/0leaVjBZ7xvvdoTDnMC7RQ",
//                "Test track",
//                543,
//                true,
//                432,
//                "fsdfsd",
//                album,
//                artists
//            )
//            _tracks.value.add(track1)
//            _tracks.value.add(track2)
//        }
//    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to load cached data...")
            trackCacheManager.trackCache.collect { cache ->
                val (cachedTracks, cachedIndex) = cache.toDomain()
                _tracks.value = ArrayList<Track>().apply { addAll(cachedTracks) }
                _currentIndex.value = cachedIndex
                _currentPlaybackPosition.value = cache.playbackPosition
                Log.d(
                    "SongsViewModel",
                    "Cached data loaded: ${_tracks.value} at index: ${_currentIndex.value} and ${_currentPlaybackPosition.value}"
                )
            }
        }
    }

    fun saveCache() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to save cached data...")
            trackCacheManager.updateCache(
                _tracks.value,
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
                    RateRequest(_currentProfile.value!!.id, _tracks.value[_currentIndex.value].id, rating)
                )
                if (response.isSuccessful) {
                    Log.d(
                        "SongsViewModel",
                        "Song for $userId rated successfully with $rating stars."
                    )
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

    private fun sendPlayback(event: Event) {
        viewModelScope.launch {
            try {
//                player.updatePlayerState()
                Log.d("SongsViewModel", "Trying sending playback: ${(System.currentTimeMillis().toDouble() - _songStartTime.value) / _tracks.value[_currentIndex.value].durationMs.toDouble() * 100}")
                val playback = Playback(
                    profile_public_id = _currentProfile.value?.id!!,
                    track_id = _tracks.value[_currentIndex.value].id.removePrefix("spotify:track:"),
                    event = event,
                    timestamp = System.currentTimeMillis(),
                    percent = (System.currentTimeMillis() - _songStartTime.value).toDouble() / _tracks.value[_currentIndex.value].durationMs.toDouble() * 100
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
        if (_currentIndex.value < _tracks.value.size - 1) {
            Log.d("SongsViewModel", "Playing next song at index: ${_currentIndex.value}")
            sendPlayback(Event.NEXT)
            _currentIndex.value += 1
            checkAndFetchRecommendations()
            _isPlaying.value = false
            player.playNextSong(_tracks.value[_currentIndex.value].id)
        } else {
            Log.d("SongsViewModel", "No next song to play.")
            _isLoading.value = true
            pollRecommendationsUntilReady()
        }
    }

    fun playPreviousSong() {
        if (_currentPlaybackPosition.value > 1.0) {
            sendPlayback(Event.REPEAT)
            player.playPreviousSong(_tracks.value[_currentIndex.value].id)
        } else if (_currentIndex.value > 0) {
            sendPlayback(Event.PREVIOUS)
            _currentIndex.value -= 1
            _isPlaying.value = false
            player.playPreviousSong(_tracks.value[_currentIndex.value].id)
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
        if (_tracks.value.size - _currentIndex.value <= 5 && !isFetchingRecommendations) {
            fetchRecommendations()
        }
        viewModelScope.launch {
            if (isFetchingRecommendations) {
                askForRecommendations()
            }
        }
    }

    private fun fetchRecommendations() {
        if (isFetchingRecommendations || _currentProfile.value == null) return
        Log.d("SongsViewModel", "Fetching recommendations for profile: ${_currentProfile.value?.id!!}")
        viewModelScope.launch {
            try {
                isFetchingRecommendations = true
                val taskResponse = _currentProfile.value?.id!!.let { songsAPI.getTaskId(it) }
                if (taskResponse.isSuccessful) {
                    Log.d("SongsViewModel", "Task ID received: ${taskResponse.body()}")
                    val taskId = taskResponse.body()?.get("task_id") ?: return@launch
                    _recommendationTaskId.value = taskId
                } else {
                    Log.e(
                        "SongsViewModel", "Failed to get task ID: ${taskResponse.errorBody()?.string()}"
                    )
                }
            }
            catch (e: Exception){
                isFetchingRecommendations = false
            }
        }
    }

    private suspend fun askForRecommendations() {
        val taskId = _recommendationTaskId.value ?: return
        try {
            val statusResponse = songsAPI.getTaskStatus(taskId)
            if (statusResponse.isSuccessful) {
                val recommendationResponse = statusResponse.body()
                if (recommendationResponse?.task_status == "SUCCESS") {
                    val newTracks = recommendationResponse.task_result?.batch?.tracks ?: emptyList()
                    _tracks.value.addAll(newTracks)
                    Log.d("SongsViewModel", "Recommendations ready. Added ${newTracks.size} new songs.")
                    isFetchingRecommendations = false
                } else {
                    Log.d("SongsViewModel", "Recommendations not ready yet")
                }
            } else {
                Log.e(
                    "SongsViewModel", "Failed to get task status: ${statusResponse.errorBody()?.string()}"
                )
            }
        } catch (e: Exception) {
            Log.e("SongsViewModel", "Error polling task status: ${e.message}")
        }
    }

    private fun pollRecommendationsUntilReady() {
        viewModelScope.launch {
            while (isFetchingRecommendations) {
                delay(2000)
                askForRecommendations()
            }
            if (_tracks.value.size > _currentIndex.value) {
                _isLoading.value = false
                _isPlaying.value = true
                player.playNextSong(_tracks.value[_currentIndex.value].id)
            } else {
                Log.e("SongsViewModel", "Recommendations not available yet.")
            }
        }
    }

    fun playerPause() {
        player.pause()
    }

    fun playMiddlePart(id: String) {
        player.playMiddle(id)
    }
}