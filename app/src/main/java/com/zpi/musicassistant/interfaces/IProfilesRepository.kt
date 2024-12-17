package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.backend.api.ProfileFromProto
import com.zpi.musicassistant.backend.api.Track
import kotlinx.coroutines.flow.StateFlow

interface IProfilesRepository {

    val profiles: StateFlow<List<ProfileFromProto>>
    val currentProfile: StateFlow<Int>
    val selectedSortingOption: StateFlow<String>
    val tracks: StateFlow<List<Track>>
    val currentTrack: StateFlow<Int>
    val ratings: StateFlow<Map<String, Int>>

    fun updateTracks()
    fun updateRatings()
    fun saveCurrentTrack()
    fun saveCachedData()
    fun setProfiles(profiles: List<ProfileFromProto>)
    fun setCurrentProfile(index: Int)
    fun setSelectedSortingOption(option: String)
    fun setTracks(tracks: List<Track>)
    fun setCurrentTrack(index: Int)
    fun setRatings(ratings: Map<String, Int>)
    fun sortProfiles()
}
