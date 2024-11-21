package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.R
import com.zpi.musicassistant.backend.api.Batch
import com.zpi.musicassistant.backend.api.Characteristic
import com.zpi.musicassistant.backend.api.Profile
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.backend.api.SurveyAPI
import com.zpi.musicassistant.datastore.DataStoreManager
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
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    private val _profileData = MutableStateFlow(ProfileData())
    val profileData: StateFlow<ProfileData> = _profileData

    val userId: StateFlow<String?> = dataStoreManager.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)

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

    fun updateSurveyEnabled(isEnabled: Boolean) {
        _profileData.update { it.copy(isSurveyEnabled = isEnabled) }
    }

    fun updateTriggerEnabled(isEnabled: Boolean) {
        _profileData.update { it.copy(isTriggerEnabled = isEnabled) }
    }

    fun updateClickedImages(clickedImage: Int) {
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
                val response = surveyAPI.sendImageIds(profileData.value.clickedImages)
                Log.d("SurveyViewModel", "Response: $response")
                if (response.isSuccessful) {
                    updateBatch(response.body()!!)
                    Log.d("SurveyViewModel", "Batch:${_profileData.value.batch}")
                } else {
                    Log.e("SurveyViewModel", "Error sending image ids:${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Error ${e.message}")
            }
        }
    }

    fun sendTrackIds(trackids: List<String>) {
        viewModelScope.launch {
            try {
                val response = surveyAPI.sendTrackIds(trackids)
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

    fun createProfile()
    {
        viewModelScope.launch {
            try {
                val response = profilesAPI.addProfile(
                    Profile(
                        user_id = userId.value,
                        name = _profileData.value.name,
                        color = _profileData.value.color,
                        icon = _profileData.value.icon,
                        trigger_id = _profileData.value.trigger,
                        characteristics = _profileData.value.characteristics
                    )
                )
                if (response.isSuccessful) {
                    Log.d("SurveyViewModel", "Creating profile successful: ${response.body()}")
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Error while creating profile: ${e.message}")
            }
        }
    }

}

data class ProfileData(
    val name: String = "",
    val color: String = "#FFFFFF",
    val icon: Int = R.drawable.ic_music,
    val trigger: Int? = null,
    val isSurveyEnabled: Boolean = true,
    val isTriggerEnabled: Boolean = false,
    val clickedImages: List<Int> = emptyList(),
    val batch: Batch? = null,
    val characteristics: Characteristic? = null
)
