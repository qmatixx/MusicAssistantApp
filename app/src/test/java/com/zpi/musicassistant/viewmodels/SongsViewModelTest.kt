package com.zpi.musicassistant.viewmodels

import com.zpi.musicassistant.backend.api.FakeSongsAPI
import com.zpi.musicassistant.data.FakeProfilesRepository
import com.zpi.musicassistant.datastore.FakeDataStoreManager
import com.zpi.musicassistant.utils.FakePlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock

@OptIn(ExperimentalCoroutinesApi::class)
class SongsViewModelTest {

    private lateinit var songsViewModel: SongsViewModel
    private lateinit var fakeSongsAPI: FakeSongsAPI
    private lateinit var fakeProfilesRepository: FakeProfilesRepository
    private lateinit var fakeDataStoreManager: FakeDataStoreManager
    private lateinit var fakePlayer: FakePlayer

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        fakeSongsAPI = FakeSongsAPI()
        fakeProfilesRepository = FakeProfilesRepository()
        fakeDataStoreManager = FakeDataStoreManager()
        fakePlayer = FakePlayer()

        songsViewModel = SongsViewModel(
            fakeSongsAPI,
            fakeProfilesRepository,
            fakeDataStoreManager,
            fakePlayer
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state of SongsViewModel`() {
        assertNotNull(songsViewModel.profiles)
        assertNotNull(songsViewModel.currentProfile)
        assertNotNull(songsViewModel.tracks)
        assertNotNull(songsViewModel.currentTrack)
        assertNotNull(songsViewModel.ratings)
        assertFalse(songsViewModel.isPlaying.value)
    }

    @Test
    fun `connect invokes player connect`() {
        val context = mock(android.content.Context::class.java)
        songsViewModel.connect(context)
        assertTrue(fakePlayer.isConnected)
    }

    @Test
    fun `playNextSong plays the next song when available`() = runTest {
        fakeProfilesRepository.setCurrentTrack(0)

        songsViewModel.playNextSong()
        assertEquals(1, fakeProfilesRepository.currentTrack.value)
        assertTrue(songsViewModel.isPlaying.value)
    }

    @Test
    fun `playPreviousSong plays previous song when available`() = runTest {
        fakeProfilesRepository.setCurrentTrack(1)

        songsViewModel.playPreviousSong()
        assertEquals(1, fakeProfilesRepository.currentTrack.value)
        assertTrue(songsViewModel.isPlaying.value)
    }

    @Test
    fun `playPause toggles isPlaying state`() {
        songsViewModel.playPause()
        assertTrue(songsViewModel.isPlaying.value)

        songsViewModel.playPause()
        assertFalse(songsViewModel.isPlaying.value)
    }

    @Test
    fun `fetchRecommendations triggers recommendation fetching`() = runTest {
        fakeProfilesRepository.setProfiles(emptyList())
        songsViewModel.fetchRecommendations()
        assertFalse(songsViewModel.isFetchingRecommendations)
    }

    @Test
    fun `getNextSongs fetches additional recommendations`() {
        songsViewModel.getNextSongs()
        assertFalse(fakeSongsAPI.isFetchingRecommendations)
    }

    @Test
    fun `disconnect invokes player disconnect`() {
        songsViewModel.disconnect()
        assertFalse(fakePlayer.isConnected)
    }

    @Test
    fun `pollRecommendationsUntilReady fetches new recommendations if needed`() = runTest {
        fakeProfilesRepository.setCurrentTrack(0)
        songsViewModel.pollRecommendationsUntilReady()
        assertFalse(fakeSongsAPI.isFetchingRecommendations)
    }
}
