package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Event
import com.zpi.musicassistant.backend.api.Playback
import com.zpi.musicassistant.backend.api.RateRequest
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.data.ProfilesRepository
import com.zpi.musicassistant.datastore.DataStoreManager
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
    private val profilesRepository: ProfilesRepository,
    private val dataStoreManager: DataStoreManager,
    private val player: Player
) : ViewModel() {
    val profiles = profilesRepository.profiles
    val currentProfile = profilesRepository.currentProfile
    val tracks = profilesRepository.tracks
    val currentTrack = profilesRepository.currentTrack
    val ratings = profilesRepository.ratings
    val isPlaying: StateFlow<Boolean> = profilesRepository.isPlaying

    private var isFetchingRecommendations = false
    private var isFetchingRecommendationsForProfile = false
    private val _recommendationTaskId = MutableStateFlow<String?>(null)

    val userId: StateFlow<String?> = dataStoreManager.userId
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _songStartTime = MutableStateFlow<Long>(0)

    private var isNextSongActionAllowed = true

    private val fetchedProfiles = mutableSetOf<String>()

    init {
        // Observe the player's song start time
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

    init {
        Log.d("SongsViewModel", "SongsViewModel initialized.")
        viewModelScope.launch {
            userId.collect { loadedUserId ->
                if (!loadedUserId.isNullOrEmpty()) {
                    Log.d("SongsViewModel", "User ID loaded: $loadedUserId")
                    checkAndFetchRecommendations()
                } else {
                    Log.e("SongsViewModel", "User ID is empty or null")
                }
            }
        }

        viewModelScope.launch {
            profiles.collect { updatedProfiles ->
                updatedProfiles.forEach { profile ->
                    if (!profileAlreadyHandled(profile.id)) {
                        fetchRecommendationsForNewProfile(profile.id)
                    }
                }
            }
        }
        observeProfileSwitchWearableRequestsMVW()
        observeReceivedSongPlayerWearableMessage()
    }

    private fun profileAlreadyHandled(profileId: String): Boolean {
        return fetchedProfiles.contains(profileId)
    }


    private fun markProfileAsHandled(profileId: String) {
        fetchedProfiles.add(profileId)
    }

    fun connect(context: android.content.Context) {
        player.connect(context)
    }

    private fun observeProfileSwitchWearableRequestsMVW() {
        viewModelScope.launch {
            profilesRepository.profileIdSwitchWearRequestMVW.collect { profileId ->
                if (profileId.isNotEmpty() &&
                    profiles.value.firstOrNull { it.id == profileId } != null
                ) {
                    setCurrentProfile(profileId)
                }
            }
        }
    }

    private fun observeReceivedSongPlayerWearableMessage() {
        viewModelScope.launch {
            profilesRepository.receivedSongPlayerWearableMessage.collect { message ->
                when (message) {
                    "play", "pause" -> { playPause() }
                    "previous" -> { playPreviousSong() }
                    "next" -> { playNextSong() }
                }
            }
        }
    }

    fun setCurrentProfile(id: String){
        for (profile in profiles.value)
            Log.d("MainViewModel", "Cached data before svm: Profile ${profile.id} with current track ${profile.current_track}")
        profilesRepository.updateTracks()
        if (tracks.value.isNotEmpty()) {
            player.playSong(tracks.value[currentTrack.value].id)
            profilesRepository.setIsPlaying(true)
//            _isPlaying.value = true
        }
        checkAndFetchRecommendations()
        for (profile in profiles.value)
            Log.d("MainViewModel", "Cached data after svm: Profile ${profile.id} with current track ${profile.current_track}")
    }

    fun getNextSongs(){
        checkAndFetchRecommendations()
    }

    fun rateSong(userId: String, rating: Int) {
        viewModelScope.launch {
            try {
                val currentProfileId = profiles.value[currentProfile.value].id
                val currentTrackId = tracks.value[currentTrack.value].id
                val response = songsAPI.rateSong(
                    RateRequest(currentProfileId, currentTrackId, rating)
                )
                if (response.isSuccessful) {
                    val updatedRatings = ratings.value.toMutableMap()
                    updatedRatings[currentTrackId] = rating
                    profilesRepository.setRatings(updatedRatings)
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

    fun getSongRating(trackId: String): Int {
        return ratings.value[trackId] ?: 0
    }

    private fun sendPlayback(event: Event) {
        viewModelScope.launch {
            try {
                Log.d("SongsViewModel", "Trying sending playback: ${(System.currentTimeMillis().toDouble() - _songStartTime.value) / tracks.value[currentTrack.value].durationMs.toDouble() * 100}")
                val currentProfileId = profiles.value[currentProfile.value].id
                val currentTrackId = tracks.value[currentTrack.value].id
                val playback = Playback(
                    profile_public_id = currentProfileId,
                    track_id = currentTrackId.removePrefix("spotify:track:"),
                    event = event,
                    timestamp = System.currentTimeMillis(),
                    percent = (System.currentTimeMillis() - _songStartTime.value).toDouble() / tracks.value[currentTrack.value].durationMs.toDouble() * 100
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
        if (!isNextSongActionAllowed) {
            Log.d("SongsViewModel", "playNextSong action ignored to prevent spamming.")
            return
        }
        isNextSongActionAllowed = false
        viewModelScope.launch {
            delay(1000)
            isNextSongActionAllowed = true
        }
        if (currentTrack.value < tracks.value.size - 1) {
            Log.d("SongsViewModel", "Playing next song at index: ${currentTrack.value}")
            sendPlayback(Event.NEXT)
            profilesRepository.setCurrentTrack(currentTrack.value + 1)
            profilesRepository.saveCurrentTrack()
            checkAndFetchRecommendations()
//            _isPlaying.value = true
            profilesRepository.setIsPlaying(true)
            player.playNextSong(tracks.value[currentTrack.value].id)
        } else {
            Log.d("SongsViewModel", "No next song to play.")
            pollRecommendationsUntilReady()
        }
    }

    fun playPreviousSong() {
        Log.d("SongsViewModel", "Trying to play previous song with difference: ${System.currentTimeMillis() - _songStartTime.value}")
        if (System.currentTimeMillis() - _songStartTime.value > 2000) {
            sendPlayback(Event.REPEAT)
//            _isPlaying.value = true
            profilesRepository.setIsPlaying(true)
            player.playPreviousSong(tracks.value[currentTrack.value].id)
        } else if (currentTrack.value > 0) {
            sendPlayback(Event.PREVIOUS)
            profilesRepository.setCurrentTrack(currentTrack.value - 1)
            profilesRepository.saveCurrentTrack()
//            _isPlaying.value = true
            profilesRepository.setIsPlaying(true)
            player.playPreviousSong(tracks.value[currentTrack.value].id)
        } else {
            Log.d("SongsViewModel", "No previous song to play.")
        }
    }

    fun playPause() {
        if (isPlaying.value) {
            player.pause()
//            _isPlaying.value = false
            profilesRepository.setIsPlaying(false)
        } else {
            player.resume()
//            _isPlaying.value = true
            profilesRepository.setIsPlaying(true)
        }
    }

    fun disconnect() {
        Log.d("SongsViewModel", "Calling disconnect")
        player.disconnect()
    }

    private fun checkAndFetchRecommendations() {
        if (tracks.value.size - currentTrack.value <= 5 && !isFetchingRecommendations) {
            fetchRecommendations()
        }
        viewModelScope.launch {
            if (isFetchingRecommendations) {
                askForRecommendations()
            }
        }
    }

    private fun fetchRecommendations() {
        if (isFetchingRecommendations || profiles.value.isEmpty() || currentProfile.value !in profiles.value.indices) return
        val currentProfileId = profiles.value[currentProfile.value].id
        Log.d("SongsViewModel", "Fetching recommendations for profile: $currentProfileId")
        viewModelScope.launch {
            try {
                isFetchingRecommendations = true
                val taskResponse = currentProfileId.let { songsAPI.getTaskId(it) }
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
                    val newRatings = recommendationResponse.task_result?.ratings ?: emptyMap()
                    val allTracks = tracks.value + newTracks
                    val allRatings = ratings.value + newRatings
                    profilesRepository.setTracks(allTracks)
                    val adjustedRatings = allRatings.mapValues { (_, value) -> value ?: 0 }
                    profilesRepository.setRatings(adjustedRatings)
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
            if (tracks.value.size > currentTrack.value) {
//                _isPlaying.value = true
                profilesRepository.setIsPlaying(true)
                player.playNextSong(tracks.value[currentTrack.value].id)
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

    private fun fetchRecommendationsForNewProfile(profileId: String) {
        Log.d("SongsViewModel", "Fetching recommendations for new profile: $profileId")
        viewModelScope.launch {
            try {
                isFetchingRecommendationsForProfile = true
                val taskResponse = songsAPI.getTaskId(profileId)
                if (taskResponse.isSuccessful) {
                    Log.d("SongsViewModel", "Task ID for new profile received: ${taskResponse.body()}")
                    val taskId = taskResponse.body()?.get("task_id") ?: return@launch
                    _recommendationTaskId.value = taskId
                    pollRecommendationsForNewProfile(taskId, profileId)
                } else {
                    Log.e(
                        "SongsViewModel", "Failed to get task ID for new profile: ${taskResponse.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error fetching recommendations for new profile: ${e.message}")
                isFetchingRecommendationsForProfile = false
            }
        }
    }

    private suspend fun pollRecommendationsForNewProfile(taskId: String, profileId: String) {
        while (isFetchingRecommendationsForProfile) {
            delay(1000)
            try {
                val statusResponse = songsAPI.getTaskStatus(taskId)
                if (statusResponse.isSuccessful) {
                    val recommendationResponse = statusResponse.body()
                    if (recommendationResponse?.task_status == "SUCCESS") {
                        val newTracks = recommendationResponse.task_result?.batch?.tracks ?: emptyList()
                        val newRatings = recommendationResponse.task_result?.ratings ?: emptyMap()
                        val updatedTracks = tracks.value + newTracks
                        val updatedRatings = ratings.value + newRatings.mapValues { (_, value) -> value ?: 0 }

                        profilesRepository.setTracks(updatedTracks)
                        profilesRepository.setRatings(updatedRatings)

                        Log.d(
                            "SongsViewModel",
                            "Recommendations for new profile ready. Added ${newTracks.size} new songs."
                        )

                        markProfileAsHandled(profileId)

                        if (profiles.value.size == 1 && currentTrack.value == 0) {
                            profilesRepository.setCurrentTrack(0)
                            player.playSong(newTracks.firstOrNull()?.id ?: return)
                            Log.d("SongsViewModel", "Playing first song from new profile: ${newTracks.firstOrNull()?.id}")
                        }

                        isFetchingRecommendationsForProfile = false
                    } else {
                        Log.d("SongsViewModel", "Recommendations for new profile not ready yet.")
                    }
                } else {
                    Log.e(
                        "SongsViewModel",
                        "Failed to get task status for new profile: ${statusResponse.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error polling task status for new profile: ${e.message}")
            }
        }
    }
}

