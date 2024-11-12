package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TestViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {
    private val _isAnyDeviceConnected = MutableStateFlow<Boolean>(false)
    val isAnyDeviceConnected: StateFlow<Boolean> = _isAnyDeviceConnected

    private val _nearbyNodesIds = MutableStateFlow<List<String>>(emptyList())
    val nearbyNodesIds: StateFlow<List<String>> = _nearbyNodesIds

    private val _allNodesIds = MutableStateFlow<List<String>>(emptyList())
    val allNodesIds: StateFlow<List<String>> = _allNodesIds

    private val _receivedMessagePath = MutableStateFlow<String?>(null)
    val receivedMessagePath: StateFlow<String?> = _receivedMessagePath
    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        _receivedMessagePath.value = messageEvent.path
    }

    // init block for immediate execution when viewModel is created
    init {
        messageRepository.addMessageReceivedListener(messageListener)
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
    }

    fun sendPlay() {
        viewModelScope.launch {
            val nearbyNodeId = connectionRepository.fetchNearbyNodesIds().firstOrNull()
            if (nearbyNodeId != null) {
                try {
                    messageRepository.sendMessage(nearbyNodeId, "/song/play", null)
                } catch (e: Exception) {
                    Log.e("SongsViewModel", "Error sending play", e)
                }
            } else {
                Log.d("SongsViewModel", "No nearby nodes found")
            }
        }
    }

    fun sendPause() {
        viewModelScope.launch {
            val nearbyNodeId = connectionRepository.fetchNearbyNodesIds().firstOrNull()
            if (nearbyNodeId != null) {
                try {
                    messageRepository.sendMessage(nearbyNodeId, "/song/pause", null)
                } catch (e: Exception) {
                    Log.e("SongsViewModel", "Error sending pause", e)
                }
            } else {
                Log.d("SongsViewModel", "No nearby nodes found")
            }
        }
    }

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