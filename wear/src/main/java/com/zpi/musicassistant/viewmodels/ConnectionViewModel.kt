package com.zpi.musicassistant.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.data.ConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository
) : ViewModel() {
    private val _isAnyDeviceConnected = MutableStateFlow<Boolean>(false)
    val isAnyDeviceConnected: StateFlow<Boolean> = _isAnyDeviceConnected

    private val _nearbyNodesIds = MutableStateFlow<List<String>>(emptyList())
    val nearbyNodesIds: StateFlow<List<String>> = _nearbyNodesIds

    private val _allNodesIds = MutableStateFlow<List<String>>(emptyList())
    val allNodesIds: StateFlow<List<String>> = _allNodesIds

    fun checkDeviceConnection() {
        viewModelScope.launch {
            val connected = connectionRepository.isAnyDeviceConnected()
            _isAnyDeviceConnected.value = connected
        }
    }

    fun fetchNearbyNodesIds() {
        viewModelScope.launch {
            val ids = connectionRepository.fetchNearbyNodesIds()
            _nearbyNodesIds.value = ids
        }
    }

    fun fetchAllNodesIds() {
        viewModelScope.launch {
            val ids = connectionRepository.fetchAllNodesIds()
            _allNodesIds.value = ids
        }
    }
}