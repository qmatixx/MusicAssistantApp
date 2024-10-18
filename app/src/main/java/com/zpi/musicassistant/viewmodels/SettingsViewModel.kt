package com.zpi.musicassistant.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val accountsAPI: AccountsAPI
) : ViewModel() {

    fun deleteAccount(userId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = accountsAPI.deleteAccount(userId)
                Log.d("SettingsViewModel", "Response: $response")
                if (response.isSuccessful) {
                    Log.d("SettingsViewModel", "Account deleted successfully.")
                    onSuccess()
                } else {
                    Log.e("SettingsViewModel", "Failed to delete account: ${response.errorBody()?.string()}")
                    onError(response.errorBody()?.string() ?: "Unknown error")
                }
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Error deleting account: ${e.message}")
                onError(e.message ?: "Error occurred")
            }
        }
    }
}
