package com.zpi.musicassistant.data

import android.util.Log
import com.zpi.musicassistant.backend.api.Album
import com.zpi.musicassistant.backend.api.Artist
import com.zpi.musicassistant.backend.api.Image
import com.zpi.musicassistant.backend.api.ProfileFromProto
import com.zpi.musicassistant.backend.api.Rating
import com.zpi.musicassistant.backend.api.Track
import com.zpi.musicassistant.interfaces.IProfilesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeProfilesRepository : IProfilesRepository {
    // Mock data for testing
    private val image1 = Image(
        "https://i.scdn.co/image/ab67616d0000b2731288d33d98dc7ee7eff8077d/",
        2,
        2
    )
    private val image2 = Image(
        "https://i.scdn.co/image/ab67616d0000b2737359994525d219f64872d3b1/",
        2,
        2
    )
    private val images1 = listOf(image1, image1)
    private val images2 = listOf(image2, image2)
    private val artist1 = Artist(
        "0leaVjBZ7xvvdoTDnMC7RQ",
        "https://open.spotify.com/artist/4PpmBoqphQusNFsxuVKb6j/",
        "Test artist 1"
    )
    private val artist2 = Artist(
        "6sFIWsNpZYqfjUpaCgueju",
        "https://open.spotify.com/artist/6sFIWsNpZYqfjUpaCgueju/",
        "Test artist 2"
    )
    private val artists1 = listOf(artist1, artist1)
    private val artists2 = listOf(artist2, artist2)
    private val album1 = Album(
        "0leaVjBZ7xvvdoTDnMC7RQ",
        "https://open.spotify.com/album/5ErMAHjqmxLoQ5fJTcbVBk/",
        "Test album 1",
        "fdsfs",
        3,
        artists1,
        images1
    )
    private val album2 = Album(
        "0tGPJ0bkWOUmH7MEOR77qc",
        "https://open.spotify.com/album/0tGPJ0bkWOUmH7MEOR77qc/",
        "Test album 2",
        "fdsgf",
        10,
        artists2,
        images2
    )
    private val track1 = Track(
        "0leaVjBZ7xvvdoTDnMC7RQ",
        "https://open.spotify.com/track/0leaVjBZ7xvvdoTDnMC7RQ/",
        "Test track",
        543,
        true,
        432,
        "fsdfsd",
        album1,
        artists1
    )
    private val track2 = Track(
        "4bczJ3GBiORXUoeJ1rdXV4",
        "https://open.spotify.com/track/11dFghVXANMlKmJXsNCbNl",
        "Test track",
        543,
        true,
        432,
        "fsdfsd",
        album2,
        artists2
    )
    private val tracks1 = listOf(track1, track1)
    private val tracks2 = listOf(track2, track2)
    private val rating1 = Rating("0leaVjBZ7xvvdoTDnMC7RQ", 5)
    private val rating2 = Rating("4bczJ3GBiORXUoeJ1rdXV4", 4)
    private val ratings1 = listOf(rating1)
    private val ratings2 = listOf(rating2)
    private val profile1 = ProfileFromProto("first", "Running", "#FFFFFF", 1, 1733997193, 0, tracks1, ratings1)
    private val profile2 = ProfileFromProto("second", "Chill", "#FFFF0F", 2, 1733997133, 1, tracks2, ratings2)

    private val _profiles = MutableStateFlow(listOf(profile1, profile2))
    override val profiles: StateFlow<List<ProfileFromProto>> = _profiles

    private val _currentProfile = MutableStateFlow(0)
    override val currentProfile: StateFlow<Int> = _currentProfile

    private val _selectedSortingOption = MutableStateFlow("ABC")
    override val selectedSortingOption: StateFlow<String> = _selectedSortingOption

    private val _tracks = MutableStateFlow(tracks1)
    override val tracks: StateFlow<List<Track>> = _tracks

    private val _currentTrack = MutableStateFlow(0)
    override val currentTrack: StateFlow<Int> = _currentTrack

    private val _ratings = MutableStateFlow(mapOf("1" to 5, "2" to 3))
    override val ratings: StateFlow<Map<String, Int>> = _ratings

    override fun updateTracks() {
        if (_profiles.value.isNotEmpty() && currentProfile.value in _profiles.value.indices) {
            _tracks.value = _profiles.value[_currentProfile.value].tracks
            _currentTrack.value = _profiles.value[_currentProfile.value].current_track
        } else {
            _tracks.value = emptyList()
        }
    }

    override fun updateRatings() {
        if (_profiles.value.isNotEmpty() && currentProfile.value in _profiles.value.indices) {
            _ratings.value = _profiles.value[_currentProfile.value].ratings.associate { it.id to it.rating }
        } else {
            _ratings.value = emptyMap()
        }
    }

    override fun saveCurrentTrack() {
        _profiles.value[_currentProfile.value].current_track = _currentTrack.value
    }

    override fun saveCachedData() {
    }

    override fun setProfiles(profiles: List<ProfileFromProto>) {
        _profiles.value = profiles
    }

    override fun setCurrentProfile(index: Int) {
        _currentProfile.value = index
    }

    override fun setSelectedSortingOption(option: String) {
        _selectedSortingOption.value = option
    }

    override fun setTracks(tracks: List<Track>) {
        _profiles.value[_currentProfile.value].tracks = tracks
        _tracks.value = tracks
    }

    override fun setCurrentTrack(index: Int) {
        _profiles.value[_currentProfile.value].current_track = index
        _currentTrack.value = index
    }

    override fun setRatings(ratings: Map<String, Int>) {
        _profiles.value[_currentProfile.value].ratings = ratings.map { (id, rating) ->
            Rating(id, rating)
        }
        _ratings.value = ratings
    }

    override fun sortProfiles() {
        if (_profiles.value.isNotEmpty()) {
            val currentProfileId = _profiles.value[_currentProfile.value].id

            _profiles.value = when (_selectedSortingOption.value) {
                "ABC" -> _profiles.value.sortedBy { it.name }
                "ZYX" -> _profiles.value.sortedByDescending { it.name }
                "Oldest" -> _profiles.value.sortedBy { it.created_at }
                "Recents" -> _profiles.value.sortedByDescending { it.created_at }
                else -> _profiles.value
            }

            val newCurrentProfileIndex = _profiles.value.indexOfFirst { it.id == currentProfileId }
            _currentProfile.value = newCurrentProfileIndex
        }
    }
}
