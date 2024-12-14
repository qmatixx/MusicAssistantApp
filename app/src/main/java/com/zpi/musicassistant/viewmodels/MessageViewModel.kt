package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.backend.api.ProfileFromProto
import com.zpi.musicassistant.backend.api.Track
import com.zpi.musicassistant.backend.domain.TriggersRepository
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
import com.zpi.musicassistant.data.ProfilesRepository
import com.zpi.musicassistant.data.TriggerSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository,
    private val triggersRepository: TriggersRepository,
    private val profilesRepository: ProfilesRepository
) : ViewModel() {
    // Trigger message handling defined properly through repository
    private val triggers = triggersRepository.triggers

    private val currentProfile: StateFlow<ProfileFromProto?> = profilesRepository.profiles
        .combine(profilesRepository.currentProfile) { profiles, currentIndex ->
            profiles.getOrNull(currentIndex) // Safely get the profile at the current index
        }
        .stateIn(
            scope = viewModelScope, // Use ViewModel scope for lifecycle management
            started = SharingStarted.Lazily,
            initialValue = null // Initial value when there is no profile
        )

    // Combined player state consisted of current track and isPlaying
    private val playerState = combine(
        profilesRepository.currentTrack,
        profilesRepository.tracks,
        profilesRepository.isPlaying
    ) { currentTrackIndex, trackList, isPlayingState ->
        val currentTrack = trackList.getOrNull(currentTrackIndex)
        currentTrack to isPlayingState
    }.distinctUntilChanged() // Prevent redundant emissions


    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        when(messageEvent.path) {
            "/song/play", "/song/pause", "/song/previous", "/song/next" -> {
                viewModelScope.launch {
                    val message = messageEvent.path.substringAfterLast("/")
                    profilesRepository.updateReceivedSongPlayerWearableMessage(message)
                }
            }
            "/triggers/request" -> {
                // When request from wearable is received, simply send current triggers list
                sendTriggersUpdate(triggers.value)
            }
            "/triggers/switch_profile" -> {
                messageEvent.data.let {
                    val profileId = String(it)
                    profilesRepository.updateProfileIdSwitchWearRequest(profileId)
                }
            }
            else -> {
                Log.d("MessageViewModel", "Unknown message path: ${messageEvent.path}")
            }
        }
    }

    // Observe triggers list changes emitted by TriggersViewModel via TriggersRepository
    // And send updates to the wearable
    private fun onDetectedTriggersChange() {
        viewModelScope.launch {
            triggers.collect { newTriggers ->
                sendTriggersUpdate(newTriggers)
            }
        }
    }

    // Observe currently playing profile changes and send updates to wearable
    private fun onCurrentProfileChange() {
        viewModelScope.launch {
            currentProfile.collect { profile ->
                profile?.let {
                    Log.d("MessageViewModel", "Received profile change: $profile")
                    val path = "/profile/update"
                    val payload = prepareProfileUpdatePayload(profile)
                    sendMessage(path, payload)
                }
            }
        }
    }

    private fun onPlayerStateChange() {
        viewModelScope.launch {
            playerState.collect { (track, isPlaying) ->
                Log.i("MessageViewModel", "Player state changed: ${track?.name}, $isPlaying")
                sendPlayPause(track, isPlaying)
            }
        }
    }

    // init block for immediate execution when viewModel is created
    init {
        messageRepository.addMessageReceivedListener(messageListener)
        onDetectedTriggersChange()
        onCurrentProfileChange()
        onPlayerStateChange()
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
    }

    private fun sendPlayPause(track: Track?, isPlaying: Boolean) {
        val path = if (isPlaying) "/song/play" else "/song/pause"
        val payload = track?.let { prepareSongPayload(track) }
        sendMessage(path, payload)
    }

    private fun sendTriggersUpdate(triggers: List<TriggerSettings>) {
        val path = "/triggers/update"
        val payload = prepareTriggersListPayload(triggers)
        Log.d("MessageViewModel", "Sending message to wearable with triggers update")
        sendMessage(path, payload)
    }

    private fun sendMessage(path: String, payload: ByteArray?) {
        viewModelScope.launch {
            val nearbyNodeId = connectionRepository.fetchNearbyNodesIds().firstOrNull()
            if (nearbyNodeId != null) {
                try {
                    messageRepository.sendMessage(
                        nodeId = nearbyNodeId,
                        path = path,
                        payload = payload
                    )
                } catch (e: Exception) {
                    Log.e("MessageViewModel", "Error sending message by $path", e)
                }
            } else {
                Log.d("MessageViewModel", "No nearby nodes found")
            }
        }
    }

    private fun prepareSongPayload(track: Track): ByteArray {
        // TODO add current profile info to payload (id and name)
        val songDetails = """
            {
                "title": "${track.name}",
                "artists": "${track.artists.joinToString(", ") { it.name }}"
            }
        """.trimIndent()
        return songDetails.toByteArray(Charsets.UTF_8)
    }

    private fun prepareTriggersListPayload(triggers: List<TriggerSettings>): ByteArray {
        val serializer = ListSerializer(TriggerSettings.serializer())
        val json = Json.encodeToString(serializer, triggers)
        return json.toByteArray(Charsets.UTF_8)
    }

    private fun prepareProfileUpdatePayload(profile: ProfileFromProto): ByteArray {
        val profileDetails = """
            {
                "profile_id": "${profile.id}",
                "profile_name": "${profile.name}"
            }
        """.trimIndent()
        return profileDetails.toByteArray(Charsets.UTF_8)
    }
}