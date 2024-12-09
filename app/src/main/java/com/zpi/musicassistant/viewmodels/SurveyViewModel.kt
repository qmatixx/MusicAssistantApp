package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.zpi.musicassistant.R
import com.zpi.musicassistant.backend.api.Batch
import com.zpi.musicassistant.backend.api.Characteristic
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.backend.api.ProfileRequest
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.backend.api.SurveyAPI
import com.zpi.musicassistant.backend.api.SurveyImages
import com.zpi.musicassistant.backend.api.SurveyTracks
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.data.TriggerUserData
import com.zpi.musicassistant.data.WearProfile
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.datastore.TriggerCacheManager
import com.zpi.musicassistant.datastore.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurveyViewModel @Inject constructor(
    private val surveyAPI: SurveyAPI,
    private val profilesAPI: ProfilesAPI,
    private val dataStoreManager: DataStoreManager,
    private val profileCacheManager: ProfileCacheManager,
    private val triggerCacheManager: TriggerCacheManager
) : ViewModel() {

    private val _profileData = MutableStateFlow(ProfileData())
    val profileData: StateFlow<ProfileData> = _profileData

    private val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        null
    )

    private val _profiles = MutableStateFlow<List<ProfileHomeScreen>>(emptyList())
    val profiles: StateFlow<List<ProfileHomeScreen>> = _profiles

    private val _isProfileCreated = MutableStateFlow(false)
    val isProfileCreated: StateFlow<Boolean> = _isProfileCreated

    private val _isFromAddProfileScreen = MutableStateFlow(true)
    val isFromAddProfileScreen: StateFlow<Boolean> = _isFromAddProfileScreen

    private var tracksIds = MutableStateFlow<SurveyTracks?>(null)

    private val _triggers = MutableStateFlow<List<TriggerSettings>>(emptyList())

    private val _triggerData = MutableStateFlow(TriggerUserData())
    val triggerData: StateFlow<TriggerUserData> = _triggerData

    private val _isTriggerAdded = MutableStateFlow(false)
    val isTriggerAdded: StateFlow<Boolean> = _isTriggerAdded

    init {
        Log.d("SurveyViewModel", "SurveyViewModel initialized.")
        loadCachedData()
        observeTriggerCacheChanges()
    }

    private fun loadCachedData() {
        viewModelScope.launch {
            Log.d("SurveyViewModel", "Attempting to load cached data...")
            profileCacheManager.profileCache.collect { cache ->
                val (cachedProfiles, _) = cache.toDomain()
                _profiles.value = ArrayList<ProfileHomeScreen>().apply { addAll(cachedProfiles) }
                Log.d(
                    "SurveyViewModel",
                    "Cached data loaded: ${_profiles.value}"
                )
            }
        }
    }

    // Observe changes in the trigger cache and update view model's stateflow accordingly
    private fun observeTriggerCacheChanges() {
        viewModelScope.launch {
            triggerCacheManager.triggerCache.collect { cache ->
                _triggers.value = cache.toDomain()
            }
        }
    }

    fun initializeProfile(profile: ProfileHomeScreen) {
        _profileData.value = ProfileData(
            id = profile.id,
            name = profile.name,
            color = profile.color,
            icon = profile.icon,
            isSurveyEnabled = false,
            isTriggerEnabled = false,
            created_at = profile.created_at
        )
    }

    fun updateFromAddProfileScreen(fromAddProfileScreen: Boolean) {
        Log.d("SurveyViewModel", "Update from add profile screen: $fromAddProfileScreen")
        _isFromAddProfileScreen.value = fromAddProfileScreen
    }

    fun updateName(name: String) {
        _profileData.update { it.copy(name = name) }
    }

    fun updateColor(color: String) {
        _profileData.update { it.copy(color = color) }
    }

    fun updateIcon(icon: Int) {
        _profileData.update { it.copy(icon = icon) }
    }

    fun updateTrigger(trigger: Int) {
        _profileData.update { it.copy(trigger = trigger) }
    }

    fun updateTriggerUserData(triggerUserData: TriggerUserData) {
        _triggerData.value = triggerUserData
    }

    fun updateTriggerAdded(isTriggerAdded: Boolean) {
        _isTriggerAdded.value = isTriggerAdded
    }

    fun updateSurveyEnabled(isEnabled: Boolean) {
        _profileData.update { it.copy(isSurveyEnabled = isEnabled) }
    }

    fun updateTriggerEnabled(isEnabled: Boolean) {
        _profileData.update { it.copy(isTriggerEnabled = isEnabled) }
    }

    fun updateClickedImages(clickedImage: String) {
        _profileData.update { it.copy(clickedImages = it.clickedImages + clickedImage) }
    }

    private fun updateBatch(batch: Batch) {
        _profileData.update { it.copy(batch = batch) }
    }

    private fun updateCharacteristics(characteristics: Characteristic) {
        _profileData.update { it.copy(characteristics = characteristics) }
    }

    fun sendImageIds() {
        viewModelScope.launch {
            try {
                val request = Gson().toJson(SurveyImages(profileData.value.clickedImages))
                Log.d("SurveyViewModel", "Sending image ids: $request")
                val response = surveyAPI.sendImageIds(SurveyImages(profileData.value.clickedImages))
                Log.d("SurveyViewModel", "Response: $response")
                Log.d("SurveyViewModel", "Response body: ${response.body()}")
                if (response.isSuccessful) {
                    updateBatch(response.body()!!)
                    Log.d("SurveyViewModel", "Batch:${_profileData.value.batch}")
                } else {
                    Log.e("SurveyViewModel", "Error sending image ids: ${profileData.value.clickedImages} with ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Error ${e.message}")
            }
        }
    }

    fun sendTrackIds(trackIds: List<String>) {
        tracksIds.value = SurveyTracks(trackIds)
        viewModelScope.launch {
            try {
                val response = surveyAPI.sendTrackIds(tracksIds.value!!)
                Log.d("SurveyViewModel", "Response: $response")
                if(response.isSuccessful){
                    updateCharacteristics(response.body()!!)
                    Log.d("SurveyViewModel", "Track ids sent successfully. Received characteristics: ${_profileData.value.characteristics}")
                }else{
                    Log.e("SurveyViewModel", "Error sending track ids: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Error ${e.message}")
            }
        }
    }

    fun createProfile() {
        viewModelScope.launch {
            try {
                val request = ProfileRequest(
                    name = _profileData.value.name,
                    color = _profileData.value.color,
                    icon = _profileData.value.icon,
                    trigger_id = _profileData.value.trigger,
                    characteristics = _profileData.value.characteristics,
                    created_at = System.currentTimeMillis(),
                    base_tack_ids = tracksIds.value?.track_ids
                )
                Log.d("SurveyViewModel", "Creating profile with request: $request for user: ${userId.value}")
                val response = profilesAPI.addProfile(userId.value!!, request)
                if (response.isSuccessful) {
                    Log.d("SurveyViewModel", "Creating profile successful: ${response.body()}")
                    val responseProfile = ProfileHomeScreen(
                        id = response.body()?.public_id!!,
                        name = response.body()!!.name,
                        color = response.body()!!.color,
                        icon = response.body()!!.icon,
                        created_at = response.body()?.created_at
                    )
                    _profiles.value += responseProfile
                    Log.d("SurveyViewModel", "Attempting to save cached data...")
                    profileCacheManager.updateCacheWithoutCurrent(
                        _profiles.value
                    )

                    // Create a new trigger based on user input
                    // and backend response with profile data
                    if (_isTriggerAdded.value) {
                        val newTrigger = TriggerSettings(
                            id = responseProfile.id, // Use the profile's id as the trigger ID
                            dataType = _triggerData.value.dataType,
                            threshold = _triggerData.value.threshold!!,
                            comparisonType = _triggerData.value.comparisonType,
                            priorityLevel = _triggers.value.size + 1, // Assign lowest priority lvl
                            assignedProfile = WearProfile(
                                id = responseProfile.id,
                                name = responseProfile.name
                            )
                        )
                        triggerCacheManager.addTrigger(newTrigger)
                    }

                    _isProfileCreated.value = true
                }
                else {
                    Log.d("SurveyViewModel", "Creating profile failed: ${response.code()}")
                    _isProfileCreated.value = false
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Error while creating profile: ${e.message}")
                _isProfileCreated.value = false
            } finally {
                // Reset the flag value for the next trigger creation
                _isTriggerAdded.value = false
                // Reset the trigger data (user input) for the next trigger creation
                _triggerData.value = TriggerUserData()
            }
        }
    }

    fun updateProfile() {
        viewModelScope.launch {
            try {
                val request = ProfileRequest(
                    name = _profileData.value.name,
                    color = _profileData.value.color,
                    icon = _profileData.value.icon,
                    trigger_id = _profileData.value.trigger,
                    characteristics = _profileData.value.characteristics,
                    created_at = _profileData.value.created_at,
                    base_tack_ids = tracksIds.value?.track_ids
                )
                Log.d("SurveyViewModel", "Updating profile with request: $request for user: ${userId.value}")
                val response = profilesAPI.updateProfile(userId.value!!, _profileData.value.id!!, request)
                if (response.isSuccessful) {
                    Log.d("SurveyViewModel", "Updating profile successful: ${response.body()}")
                    val profileHomeScreen = response.body()?.let {
                        ProfileHomeScreen(
                            id = it.public_id!!,
                            name = it.name,
                            color = it.color,
                            icon = it.icon,
                            created_at = it.created_at
                        )
                    }
                    _profiles.value = _profiles.value.map {
                        if (it.id == profileHomeScreen?.id) {
                            profileHomeScreen
                        } else {
                            it
                        }
                    }
                    profileCacheManager.updateCacheWithoutCurrent(_profiles.value)
                } else {
                    Log.e("SurveyViewModel", "Failed to update profile: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error updating profile: ${e.message}")
            }

        }
    }
}

data class ProfileData(
    val id: String? = null,
    val name: String = "",
    val color: String = "#FFFFFF",
    val icon: Int = R.drawable.ic_music,
    val trigger: Int? = null,
    val isSurveyEnabled: Boolean = true,
    val isTriggerEnabled: Boolean = false,
    val clickedImages: List<String> = emptyList(),
    val batch: Batch? = null,
    val characteristics: Characteristic? = null,
    val created_at: Long? = null
)
