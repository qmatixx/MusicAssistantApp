package com.zpi.musicassistant.viewmodels

import androidx.lifecycle.ViewModel
import com.zpi.musicassistant.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SurveyViewModel @Inject constructor() : ViewModel() {

    private val _profileData = MutableStateFlow(ProfileData())
    val profileData: StateFlow<ProfileData> = _profileData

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
}

data class ProfileData(
    val name: String = "",
    val color: String = "#FFFFFF",
    val icon: Int = R.drawable.ic_music,
    val trigger: Int? = null,
    val isSurveyEnabled: Boolean = true,
    val isTriggerEnabled: Boolean = false
)
