package com.zpi.musicassistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.PreferencesManager
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.datastore.toDomain
import com.zpi.musicassistant.interfaces.IDataStoreManager
import com.zpi.musicassistant.interfaces.IPreferencesManager
import com.zpi.musicassistant.interfaces.IProfileCacheManager
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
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
    private val profileCacheManager: ProfileCacheManager,
    private val dataStoreManager: DataStoreManager,
    private val preferencesManager: PreferencesManager
): ViewModel() {
    private val _accessToken = MutableStateFlow<String?>(null)
    val accessToken: StateFlow<String?> = _accessToken
    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _profiles = MutableStateFlow<List<ProfileHomeScreen>>(emptyList())
    val profiles: StateFlow<List<ProfileHomeScreen>> = _profiles

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    private val _selectedSortingOption = MutableStateFlow("ABC")
    val selectedSortingOption: StateFlow<String> = _selectedSortingOption

    fun setSelectedSortingOption(option: String) {
        _selectedSortingOption.value = option
        sortProfiles(option)
    }

    init {
        Log.d("MainViewModel", "MainViewModel initialized.")
        loadCachedData()
        if(_profiles.value == emptyList<ProfileHomeScreen>())
            fetchAllProfiles()
    }

    private fun mockProfiles(): List<ProfileHomeScreen> {
        return listOf(
            ProfileHomeScreen(
                id = "profile_1",
                name = "Chill Vibes",
                color = "#FFD700",
                icon = R.drawable.ic_run,
                created_at = System.currentTimeMillis()
            ),
            ProfileHomeScreen(
                id = "profile_2",
                name = "Workout Mode",
                color = "#FF4500",
                icon = R.drawable.ic_bike,
                created_at = 1732834800000
            ),
            ProfileHomeScreen(
                id = "profile_3",
                name = "Focus Beats",
                color = "#1E90FF",
                icon = R.drawable.ic_bar,
                created_at = 1732748400000
            ),
            ProfileHomeScreen(
                id = "profile_4",
                name = "Party Time",
                color = "#32CD32",
                icon = R.drawable.ic_flag,
                created_at = 1732662000000
            )
        )
    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("MainViewModel", "Attempting to load cached data...")
            profileCacheManager.profileCache.collect { cache ->
                val (cachedProfiles, cachedIndex) = cache.toDomain()
                _profiles.value = ArrayList<ProfileHomeScreen>().apply { addAll(cachedProfiles) }
                sortProfiles(cache.sort)
                if (_profiles.value.isNotEmpty()) {
                    if (cachedIndex in _profiles.value.indices) {
                        _currentIndex.value = cachedIndex
                    } else {
                        _currentIndex.value = 0 // Default to the first profile
                    }
                    _selectedSortingOption.value = cache.sort
                    Log.d(
                        "MainViewModel",
                        "Cached data loaded: ${_profiles.value} sorted by: ${_selectedSortingOption.value} with current profile: ${_profiles.value[_currentIndex.value]}"
                    )
                } else {
                    fetchAllProfiles()
                }
            }
        }
    }


    private fun sortProfiles(sortOption: String) {
        Log.d("MainViewModel", "Sorting for: $sortOption")
        _profiles.value = when (sortOption) {
            "ABC" -> _profiles.value.sortedBy { it.name }
            "ZYX" -> _profiles.value.sortedByDescending { it.name }
            "Oldest" -> _profiles.value.sortedBy { it.created_at }
            "Recents" -> _profiles.value.sortedByDescending { it.created_at }
            else -> _profiles.value
        }
    }

    fun setCurrentIndex(id: String){
        _currentIndex.value = _profiles.value.indexOfFirst { it.id == id }
    }

    fun saveCache() {
        viewModelScope.launch {
            Log.d("MainViewModel", "Attempting to save cached data...")
            profileCacheManager.updateCache(
                _profiles.value,
                _currentIndex.value,
                _selectedSortingOption.value
            )
            Log.d("MainViewModel", "Saved data: ${_profiles.value} sorted by: ${_selectedSortingOption.value} with current profile: ${_profiles.value[_currentIndex.value]}")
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
                        val newProfiles = profilesResponse.profiles.map { profileResponse ->
                            ProfileHomeScreen(
                                id = profileResponse.public_id!!,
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

//    fun updateProfile(id: String, profile: Profile) {
//        viewModelScope.launch {
//            try {
//                val response = profilesAPI.updateProfile(userId.value!!, id, profile)
//                if (response.isSuccessful) {
//                    Log.d("MainViewModel", "Profile updated successfully: ${response.body()}")
//                    val profileHomeScreen = response.body()?.let {
//                        ProfileHomeScreen(
//                            id = id,
//                            name = it.name,
//                            color = it.color,
//                            icon = it.icon,
//                            created_at = it.created_at
//                        )
//                    }
//                    // Update the updated profile in _profiles
//                    _profiles.value = _profiles.value.map {
//                        if (it.id == id) {
//                            profileHomeScreen!!
//                        } else {
//                            it
//                        }
//                    }
////                    fetchAllProfiles() // Refresh profiles list after updating
//                } else {
//                    Log.e("MainViewModel", "Failed to update profile: ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error updating profile: ${e.message}")
//            }
//        }
//    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Deleting profile with ID: $id")
                val response = profilesAPI.deleteProfile(userId.value!!, id)
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Profile deleted successfully")
                    _profiles.value = _profiles.value.filter { it.id != id }
                    profileCacheManager.updateCacheWithoutCurrent(_profiles.value)
                } else {
                    Log.e("MainViewModel", "Failed to delete profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting profile: ${e.message}")
            }
        }
    }

//    suspend fun processSongsCsv(inputFileName: String, outputFileName: String, context: Context) {
//        withContext(Dispatchers.IO) {
//            val inputFile: List<String> = if (inputFileName.startsWith("assets://")) {
//                // Handle asset files
//                val fileName = inputFileName.removePrefix("assets://")
//                context.assets.open(fileName).bufferedReader().use { it.readLines() }
//            } else {
//                // Handle files from storage
//                File(inputFileName).readLines()
//            }
//
//            val outputFile = File(outputFileName)
//            val updatedLines = mutableListOf<String>()
//
//            // Add header row
//            updatedLines.add("song,artists,genres")
//
//            // Process each line of the CSV file (except the header)
//            for (line in inputFile.drop(1)) { // Skip the first header line
//                val parts = line.split(",")
//                if (parts.size == 2) {
//                    val song = parts[0].trim()
//                    val artistIds = parts[1].trim().split(";") // Handle multiple artist IDs
//
//                    val genresSet = mutableSetOf<String>()
//                    for (artistId in artistIds) {
//                        if (artistId.isNotEmpty()) {
//                            val artistDetails = spotifyAPI.getArtistDetails(artistId, _accessToken.value!!)
//                            artistDetails?.genres?.let { genres ->
//                                genresSet.addAll(genres)
//                            }
//                        }
//                    }
//
//                    // Combine genres into a single string
//                    val genresString = genresSet.joinToString(";")
//                    updatedLines.add("$song,$parts[1],$genresString")
//                }
//            }
//
//            // Write updated CSV data to output file
//            outputFile.writeText(updatedLines.joinToString("\n"))
//        }
//    }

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

//    fun addProfile(profile: ProfileRequest) {
//        viewModelScope.launch {
//            try {
//                val response = profilesAPI.addProfile(userId.value!!, profile)
//                if (response.isSuccessful) {
//                    response.body()?.let { profile ->
//                        val newProfile = profile
//                        val newHomeScreenProfile = ProfileHomeScreen(
//                            id = newProfile.public_id!!,
//                            name = newProfile.name,
//                            color = newProfile.color,
//                            icon = newProfile.icon
//                        )
//                        _profiles.value += newHomeScreenProfile
//                        Log.d("MainViewModel", "Profile added successfully: $newProfile")
//                    }
////                    fetchAllProfiles() // Refresh profiles list after adding
//                } else {
//                    Log.e("MainViewModel", "Failed to add profile: ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                Log.e("MainViewModel", "Error adding profile: ${e.message}")
//            }
//        }
//    }


}