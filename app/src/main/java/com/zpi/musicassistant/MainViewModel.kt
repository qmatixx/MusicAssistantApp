package com.zpi.musicassistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.ProfileFromProto
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.data.ProfilesRepository
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.PreferencesManager
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val spotifyAPI: SpotifyAPI,
    private val accountsAPI: AccountsAPI,
    private val profilesAPI: ProfilesAPI,
    private val profilesRepository: ProfilesRepository,
    private val dataStoreManager: DataStoreManager,
    private val preferencesManager: PreferencesManager
): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val profiles = profilesRepository.profiles
    val currentProfile = profilesRepository.currentProfile
    val selectedSortingOption = profilesRepository.selectedSortingOption

    init {
        Log.d("MainViewModel", "MainViewModel initialized.")
        if(profiles.value.isEmpty())
            fetchAllProfiles()
        observeProfileSwitchWearableRequests()
    }

    fun updateAuthToken(token: String?) {
        _accessToken.value = token
    }

    fun setSelectedSortingOption(option: String) {
        profilesRepository.setSelectedSortingOption(option)
        profilesRepository.sortProfiles()
    }

    private fun observeProfileSwitchWearableRequests() {
        viewModelScope.launch {
            profilesRepository.profileIdSwitchWearRequest.collect { profileId ->
                if (profileId.isNotEmpty() &&
                    profiles.value.firstOrNull { it.id == profileId } != null
                ) {
                    setCurrentProfile(profileId)
                    // UPDATE NEW VARIABLE IN REPO FOR SONGS VIEW MODEL
                    profilesRepository.updateProfileIdSwitchWearRequestMVW(profileId)
                }
            }
        }
    }

    fun setCurrentProfile(id: String){
        for (profile in profiles.value)
            Log.d("MainViewModel", "Cached data before mvm: Profile ${profile.id} with current track ${profile.current_track}")
        profilesRepository.saveCurrentTrack()
        val index = profiles.value.indexOfFirst { it.id == id }
        profilesRepository.setCurrentProfile(index)
        for (profile in profiles.value)
            Log.d("MainViewModel", "Cached data after mvm: Profile ${profile.id} with current track ${profile.current_track}")
    }

    fun fetchAndSaveUserIdIfNeeded() {
        viewModelScope.launch {
            if (userId.value == null) {
                val fetchedUserId = fetchUserId()
                val salt = preferencesManager.getOrCreateSalt()
                val hashedId = hashSpotifyId(fetchedUserId, salt)
                Log.d("MainViewModel", "Fetching user ID $hashedId with access token: ${_accessToken.value}")
                createAndSaveAccount(hashedId)
                Log.d("MainViewModel", "UserID: ${userId.value}")
            }
            else {
                Log.d("MainViewModel", "User ID is not null in cached datastore: ${userId.value}")
            }
        }
    }

    private suspend fun fetchUserId(): String {
        return spotifyAPI.getCurrentUserId(_accessToken.value!!)
    }

    private fun createAndSaveAccount(hashedId: String) {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Token: ${accessToken.value}")
                val response = accountsAPI.createAccount(Account(hashedId))
                Log.d("MainViewModel", "Response: ${response.body()}")
                dataStoreManager.saveUserId(hashedId)
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Failed to create account: ${response.errorBody()?.string()}")
                }
                else {
                    Log.d("MainViewModel", "Cached user ID: $hashedId")
                }

            } catch (e: Exception) {
                Log.e("MainViewModel", "Error creating account: ${e.message}")
            }
        }
    }

    private fun hashSpotifyId(spotifyId: String, salt: String): String {
        val message = spotifyId + salt
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(message.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun fetchAllProfiles() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Fetching profiles for user with ID: ${userId.value}")
                val response = profilesAPI.getAllProfiles(userId.value!!)
                if (response.isSuccessful) {
                    response.body()?.let { profilesResponse  ->
                        val fetchedProfiles = profilesResponse.profiles.map { profileResponse ->
                            ProfileFromProto(
                                id = profileResponse.public_id!!,
                                name = profileResponse.name,
                                color = profileResponse.color,
                                icon = profileResponse.icon,
                                created_at = profileResponse.created_at,
                                current_track = profiles.value.find { it.id == profileResponse.public_id }?.current_track ?: 0,
                                tracks = profiles.value.find { it.id == profileResponse.public_id }?.tracks ?: emptyList()
                            )
                        }
                        profilesRepository.setProfiles(fetchedProfiles)
                        Log.d("MainViewModel", "Profiles fetched successfully: $fetchedProfiles")
                    }
                } else {
                    Log.e("MainViewModel", "Failed to fetch profiles: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching profiles: ${e.message}")
            }
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Deleting profile with ID: $id")
                val response = profilesAPI.deleteProfile(userId.value!!, id)
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Profile deleted successfully")
                    profilesRepository.setProfiles(profiles.value.filter { it.id != id })
                } else {
                    Log.e("MainViewModel", "Failed to delete profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting profile: ${e.message}")
            }
        }
    }
}