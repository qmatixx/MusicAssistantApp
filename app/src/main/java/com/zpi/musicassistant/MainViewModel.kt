package com.zpi.musicassistant

import com.zpi.musicassistant.datastore.DataStoreManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.Profile
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.backend.api.SongDetails
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val spotifyAPI: SpotifyAPI,
    private val accountsAPI: AccountsAPI,
    private val profilesAPI: ProfilesAPI
): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // For ProfilesAPI
    private val _profiles = MutableStateFlow<List<Profile>>(emptyList())
    val profiles: StateFlow<List<Profile>> = _profiles
    private val _selectedProfile = MutableStateFlow<Profile?>(null)
    val selectedProfile: StateFlow<Profile?> = _selectedProfile

    // For SongsScreen to fetch image, artist and title of a song
    private val _currentSongDetails = MutableStateFlow<SongDetails?>(null)
    val currentSongDetails: StateFlow<SongDetails?> = _currentSongDetails

    // For remembering the play button state
    private val _isPlaying = MutableStateFlow<Boolean>(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    fun fetchCurrentTrackDetails(trackId: String) {
        viewModelScope.launch {
            try {
                _currentSongDetails.value = getTrackDetails(trackId.removePrefix("spotify:track:"))
                Log.d("MainViewModel", "Fetched track details: ${currentSongDetails.value?.title}")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching track details: ${e.message}")
            }
        }
    }

    fun updateAuthToken(token: String?) {
        _accessToken.value = token
    }

    fun fetchAndSaveUserIdIfNeeded() {
        viewModelScope.launch {
            if (userId.value == null) {
                val fetchedUserId = fetchUserId()
                fetchedUserId.let {
                    dataStoreManager.saveUserId(it)
                }
                Log.d("MainViewModel", "Fetching user ID ${userId.value} with access token: ${_accessToken.value}")
                createAccount()
            }
            else {
                Log.d("MainViewModel", "User ID is not null in cached datastore: ${userId.value}")
            }
        }
    }

    suspend fun fetchUserId(): String {
        return spotifyAPI.getCurrentUserId(_accessToken.value!!)
    }

    suspend fun getTrackDetails(trackId: String): SongDetails {
        Log.d("MainViewModel", "Fetching track details for track ID: $trackId and access token: ${_accessToken.value}")
        val response = spotifyAPI.getTrackDetails(trackId, _accessToken.value!!)
        if (response != null) {
            return SongDetails(
                id = trackId,
                title = response.name,
                artists = response.artists.joinToString { it.name },
                imageUrl = response.album.images.first().url,
                previewUrl = response.previewUrl ?: ""
            )

        }
        else{
            throw Exception("Failed to fetch track details")
        }
    }

    fun createAccount() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Token: ${accessToken.value}")
                Log.d("MainViewModel", "UserID: ${Account(userId.value!!)}")
                val response = accountsAPI.createAccount(Account(userId.value!!))
                Log.d("MainViewModel", "Response: $response")
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Failed to create account: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error creating account: ${e.message}")
            }
        }
    }

    fun fetchAllProfiles() {
        viewModelScope.launch {
            try {
                val response = profilesAPI.getAllProfiles()
                if (response.isSuccessful) {
                    response.body()?.let {
                        _profiles.value = it
                        Log.d("MainViewModel", "Profiles fetched successfully: $it")
                    }
                } else {
                    Log.e("MainViewModel", "Failed to fetch profiles: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching profiles: ${e.message}")
            }
        }
    }

    fun setPlayingState(isPlaying: Boolean) {
        _isPlaying.value = isPlaying
    }

    fun fetchProfileById(id: Int) {
        viewModelScope.launch {
            try {
                val response = profilesAPI.getProfile(id)
                if (response.isSuccessful) {
                    _selectedProfile.value = response.body()
                    Log.d("MainViewModel", "Profile with ID $id fetched successfully.")
                } else {
                    Log.e("MainViewModel", "Failed to fetch profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching profile: ${e.message}")
            }
        }
    }

    fun addProfile(profile: Profile) {
        viewModelScope.launch {
            try {
                val response = profilesAPI.addProfile(profile)
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Profile added successfully: ${response.body()}")
                    fetchAllProfiles() // Refresh profiles list after adding
                } else {
                    Log.e("MainViewModel", "Failed to add profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error adding profile: ${e.message}")
            }
        }
    }

    fun updateProfile(id: Int, profile: Profile) {
        viewModelScope.launch {
            try {
                val response = profilesAPI.updateProfile(id, profile)
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Profile updated successfully: ${response.body()}")
                    fetchAllProfiles() // Refresh profiles list after updating
                } else {
                    Log.e("MainViewModel", "Failed to update profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error updating profile: ${e.message}")
            }
        }
    }

    fun deleteProfile(id: Int) {
        viewModelScope.launch {
            try {
                val response = profilesAPI.deleteProfile(id)
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Profile deleted successfully")
                    fetchAllProfiles() // Refresh profiles list after deleting
                } else {
                    Log.e("MainViewModel", "Failed to delete profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting profile: ${e.message}")
            }
        }
    }
}