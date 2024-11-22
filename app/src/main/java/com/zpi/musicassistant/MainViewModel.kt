package com.zpi.musicassistant

import android.content.Context
import com.zpi.musicassistant.datastore.DataStoreManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.Profile
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.datastore.PreferencesManager
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.datastore.toDomain
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val spotifyAPI: SpotifyAPI,
    private val accountsAPI: AccountsAPI,
    private val profilesAPI: ProfilesAPI,
    private val profileCacheManager: ProfileCacheManager,
    private val dataStoreManager: DataStoreManager,
    private val preferencesManager: PreferencesManager
): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _profiles = MutableStateFlow<List<ProfileHomeScreen>>(emptyList())
    val profiles: StateFlow<List<ProfileHomeScreen>> = _profiles
    private val _selectedProfile = MutableStateFlow<ProfileHomeScreen?>(null)
    val selectedProfile: StateFlow<ProfileHomeScreen?> = _selectedProfile

    init {
        Log.d("MainViewModel", "MainViewModel initialized.")
        viewModelScope.launch {
            loadCachedData()
        }
    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("MainViewModel", "Attempting to load cached data...")
            profileCacheManager.profileCache.collect { cache ->
                val (cachedProfiles, cachedIndex) = cache.toDomain()
                _profiles.value = ArrayList<ProfileHomeScreen>().apply { addAll(cachedProfiles) }
                if (_profiles.value.isNotEmpty() && cachedIndex in _profiles.value.indices)
                    _selectedProfile.value = _profiles.value[cachedIndex]
                else
                    fetchAllProfiles()
                Log.d(
                    "MainViewModel",
                    "Cached data loaded: ${_profiles.value} with current profile: ${_selectedProfile.value}"
                )
            }
        }
    }

    fun saveCache() {
        viewModelScope.launch {
            Log.d("SongsViewModel", "Attempting to save cached data...")
            profileCacheManager.updateCache(
                _profiles.value,
                _profiles.value.indexOf(_selectedProfile.value)
            )
        }
    }

    fun updateAuthToken(token: String?) {
        _accessToken.value = token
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
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Failed to create account: ${response.errorBody()?.string()}")
                }
                else {
                    val uuid = response.body()?.public_id ?: throw Exception("UUID not received")
                    dataStoreManager.saveUserId(uuid)
                    Log.d("MainViewModel", "Fetched and saved UUID: $uuid")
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

    private fun fetchAllProfiles() {
        viewModelScope.launch {
            try {
                val response = profilesAPI.getAllProfiles()
                if (response.isSuccessful) {
                    response.body()?.let { profilesResponse  ->
                        val newProfiles = profilesResponse .map { profileResponse ->
                            ProfileHomeScreen(
                                id = profileResponse.id,
                                name = profileResponse.name,
                                color = profileResponse.color,
                                icon = profileResponse.icon
                            )
                        }
                        _profiles.value = newProfiles
                        Log.d("MainViewModel", "Profiles fetched successfully: $newProfiles")
                    }
                } else {
                    Log.e("MainViewModel", "Failed to fetch profiles: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching profiles: ${e.message}")
            }
        }
    }

//    fun fetchProfileById(id: Int) {
//        viewModelScope.launch {
//            try {
//                val response = profilesAPI.getProfile(id)
//                if (response.isSuccessful) {
//                    _selectedProfile.value = response.body()
//                    Log.d("MainViewModel", "Profile with ID $id fetched successfully.")
//                } else {
//                    Log.e("MainViewModel", "Failed to fetch profile: ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error fetching profile: ${e.message}")
//            }
//        }
//    }

    fun addProfile(profile: Profile) {
        viewModelScope.launch {
            try {
                val response = profilesAPI.addProfile(profile)
                if (response.isSuccessful) {
                    response.body()?.let { addProfileResponse ->
                        val newProfile = addProfileResponse.profile
                        val newHomeScreenProfile = ProfileHomeScreen(
                            id = newProfile.id!!,
                            name = newProfile.name,
                            color = newProfile.color,
                            icon = newProfile.icon
                        )
                        _profiles.value += newHomeScreenProfile
                        Log.d("MainViewModel", "Profile added successfully: $newProfile")
                    }
//                    fetchAllProfiles() // Refresh profiles list after adding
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
//                    fetchAllProfiles() // Refresh profiles list after updating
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
//                    fetchAllProfiles() // Refresh profiles list after deleting
                } else {
                    Log.e("MainViewModel", "Failed to delete profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting profile: ${e.message}")
            }
        }
    }

    suspend fun processSongsCsv(inputFileName: String, outputFileName: String, context: Context) {
        withContext(Dispatchers.IO) {
            val inputFile: List<String> = if (inputFileName.startsWith("assets://")) {
                // Handle asset files
                val fileName = inputFileName.removePrefix("assets://")
                context.assets.open(fileName).bufferedReader().use { it.readLines() }
            } else {
                // Handle files from storage
                File(inputFileName).readLines()
            }

            val outputFile = File(outputFileName)
            val updatedLines = mutableListOf<String>()

            // Add header row
            updatedLines.add(
                "song_id,danceability,energy,key,loudness,mode,speechiness,acousticness,instrumentalness,liveness,valence,tempo"
            )

            // Process each line of the CSV file (except the header)
            for (line in inputFile.drop(1)) { // Skip the first header line
                val songId = line.trim()
                if (songId.isNotEmpty()) {
                    // Fetch audio features from Spotify API
//                    val audioFeatures = spotifyAPI.getAudioFeatures(songId, _accessToken.value!!)
//                    audioFeatures?.let {
//                        updatedLines.add(
//                            "$songId,${it.danceability},${it.energy},${it.key},${it.loudness},${it.mode}," +
//                                    "${it.speechiness},${it.acousticness},${it.instrumentalness},${it.liveness}," +
//                                    "${it.valence},${it.tempo}"
//                        )
//                    }
                }
            }

            // Write updated CSV data to output file
            outputFile.writeText(updatedLines.joinToString("\n"))
        }
    }

}