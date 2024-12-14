package com.zpi.musicassistant.data

import android.util.Log
import com.zpi.musicassistant.backend.api.ProfileFromProto
import com.zpi.musicassistant.backend.api.Track
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.datastore.toDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfilesRepository @Inject constructor(
    private val profileCacheManager: ProfileCacheManager,
    private val appScope: CoroutineScope
) {
//    private val repositoryJob = Job()
//    private val repositoryScope = CoroutineScope(Dispatchers.IO + repositoryJob)

    private val _profiles = MutableStateFlow<List<ProfileFromProto>>(emptyList())
    val profiles: StateFlow<List<ProfileFromProto>> = _profiles

    private val _currentProfile = MutableStateFlow(0)
    val currentProfile: StateFlow<Int> = _currentProfile

    private val _selectedSortingOption = MutableStateFlow("ABC")
    val selectedSortingOption: StateFlow<String> = _selectedSortingOption

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks

    private val _currentTrack = MutableStateFlow(0)
    val currentTrack: StateFlow<Int> = _currentTrack

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _ratings = MutableStateFlow<Map<String, Int>>(emptyMap())
    val ratings: StateFlow<Map<String, Int>> = _ratings

    // State flow to get profile switch requests coming from wearable
    private val _profileIdSwitchWearRequest = MutableStateFlow("")
    val profileIdSwitchWearRequest: StateFlow<String> = _profileIdSwitchWearRequest

    // State flow for songsViewModel to get info about profile switch being made in mainViewModel
    private val _profileIdSwitchWearRequestMVW = MutableStateFlow("")
    val profileIdSwitchWearRequestMVW: StateFlow<String> = _profileIdSwitchWearRequestMVW

    // State flow to get song player messages (play, pause, etc.) coming from wearable
    private val _receivedSongPlayerWearableMessage = MutableStateFlow<String?>(null)
    val receivedSongPlayerWearableMessage: StateFlow<String?> = _receivedSongPlayerWearableMessage

    init {
        if (_profiles.value.isEmpty())
            loadCachedData()
    }

    private fun loadCachedData() {
        appScope.launch {
            profileCacheManager.profileCache.collect { cache ->
                val (cachedProfiles, currentProfileIndex, currentSort) = cache.toDomain()
                for (profile in cachedProfiles)
                    Log.d("ProfileCacheManager", "Cached data before loading cache: Profile ${profile.id} with current track ${profile.current_track}")
                _profiles.value = cachedProfiles
                if (_profiles.value.isNotEmpty()) {
                    _currentProfile.value = currentProfileIndex
                    updateTracks()
                    updateRatings()
                } else {
                    _currentProfile.value = 0
                    _tracks.value = emptyList()
                    Log.d("ProfilesRepository", "Cached data empty")
                }
                _selectedSortingOption.value = currentSort
                for (profile in _profiles.value)
                    Log.d("ProfileCacheManager", "Cached data after loadingCache: Profile ${profile.id} with current track ${profile.current_track}")
            }
        }
    }

    fun updateTracks() {
        Log.d("ProfilesRepository", "Updating tracks with current profile index: ${_currentProfile.value} and current track index: ${_profiles.value[_currentProfile.value].current_track}")
        if (_profiles.value.isNotEmpty() && currentProfile.value in _profiles.value.indices) {
            _tracks.value = _profiles.value[_currentProfile.value].tracks
            _currentTrack.value = _profiles.value[_currentProfile.value].current_track
            Log.d("ProfilesRepository", "Tracks updated with current track index: ${_currentTrack.value}")
        } else {
            _tracks.value = emptyList()
        }
        for (profile in _profiles.value)
            Log.d("ProfileCacheManager", "Cached data after updateTracks: Profile ${profile.id} with current track ${profile.current_track}")
    }

    fun updateRatings() {
        Log.d("ProfilesRepository", "Updating ratings with current profile index: ${_currentProfile.value}")
        if (_profiles.value.isNotEmpty() && currentProfile.value in _profiles.value.indices) {
            _ratings.value = _profiles.value[_currentProfile.value].ratings.associate { it.id to it.rating }
        } else {
            _ratings.value = emptyMap()
        }
    }

    fun saveCurrentTrack() {
        Log.d("ProfilesRepository", "Saving current track with index: ${_currentTrack.value}")
        _profiles.value[_currentProfile.value].current_track = _currentTrack.value
    }

    fun saveCachedData() {
        appScope.launch {
            profileCacheManager.updateCache(
                _profiles.value,
                _currentProfile.value,
                _selectedSortingOption.value
            )
            Log.d("ProfilesRepository", "Cached data saved with current track index: ${_profiles.value[_currentProfile.value].current_track}")
        }
    }

    fun setProfiles(profiles: List<ProfileFromProto>) {
        _profiles.value = profiles
    }

    fun setCurrentProfile(index: Int) {
        Log.d("ProfilesRepository", "Setting current profile to index: $index")
        Log.d("ProfilesRepository", "Current track for this profile: ${_profiles.value[index].current_track}")
        _currentProfile.value = index
    }

    fun setSelectedSortingOption(option: String) {
        _selectedSortingOption.value = option
    }

    fun setTracks(tracks: List<Track>) {
        _profiles.value[_currentProfile.value].tracks = tracks
        _tracks.value = tracks
    }

    fun setCurrentTrack(index: Int) {
        Log.d("ProfilesRepository", "Setting current track to index: $index")
        _profiles.value[_currentProfile.value].current_track = index
        _currentTrack.value = index
    }

    fun setIsPlaying(value: Boolean) {
        _isPlaying.value = value
    }

    fun setRatings(ratings: Map<String, Int>) {
        _profiles.value[_currentProfile.value].ratings = ratings.map { (id, rating) ->
            com.zpi.musicassistant.backend.api.Rating(id, rating)
        }
        _ratings.value = ratings
    }

    fun sortProfiles() {
        if (_profiles.value.isNotEmpty()) {
            val currentProfileId = _profiles.value[_currentProfile.value].id

            Log.d("ProfilesRepository", "Sorting profiles by: ${_selectedSortingOption.value}")
            _profiles.value = when (_selectedSortingOption.value) {
                "ABC" -> _profiles.value.sortedBy { it.name }
                "ZYX" -> _profiles.value.sortedByDescending { it.name }
                "Oldest" -> _profiles.value.sortedBy { it.created_at }
                "Recents" -> _profiles.value.sortedByDescending { it.created_at }
                else -> _profiles.value
            }

            val newCurrentProfileIndex = _profiles.value.indexOfFirst { it.id == currentProfileId }
            _currentProfile.value = newCurrentProfileIndex
        }
    }

    fun updateProfileIdSwitchWearRequest(profileId: String) {
        _profileIdSwitchWearRequest.value = profileId
    }

    fun updateProfileIdSwitchWearRequestMVW(profileId: String) {
        _profileIdSwitchWearRequestMVW.value = profileId
    }

    fun updateReceivedSongPlayerWearableMessage(message: String?) {
        _receivedSongPlayerWearableMessage.value = message
    }
}