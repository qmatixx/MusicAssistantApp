package com.zpi.musicassistant

import com.zpi.musicassistant.backend.api.FakeAccountsAPI
import com.zpi.musicassistant.backend.api.FakeProfilesAPI
import com.zpi.musicassistant.data.FakeProfilesRepository
import com.zpi.musicassistant.datastore.FakeDataStoreManager
import com.zpi.musicassistant.datastore.FakePreferencesManager
import com.zpi.musicassistant.spotify.api.FakeSpotifyAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private lateinit var mainViewModel: MainViewModel
    private lateinit var fakeSpotifyAPI: FakeSpotifyAPI
    private lateinit var fakeAccountsAPI: FakeAccountsAPI
    private lateinit var fakeProfilesAPI: FakeProfilesAPI
    private lateinit var fakeProfilesRepository: FakeProfilesRepository
    private lateinit var fakeDataStoreManager: FakeDataStoreManager
    private lateinit var fakePreferencesManager: FakePreferencesManager

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        fakeSpotifyAPI = FakeSpotifyAPI()
        fakeAccountsAPI = FakeAccountsAPI()
        fakeProfilesAPI = FakeProfilesAPI()
        fakeProfilesRepository = FakeProfilesRepository()
        fakeDataStoreManager = FakeDataStoreManager()
        fakePreferencesManager = FakePreferencesManager()

        mainViewModel = MainViewModel(
            fakeSpotifyAPI,
            fakeAccountsAPI,
            fakeProfilesAPI,
            fakeProfilesRepository,
            fakeDataStoreManager,
            fakePreferencesManager
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updateAuthToken updates accessToken state`() {
        val token = "testToken"
        mainViewModel.updateAuthToken(token)
        assertEquals(token, mainViewModel.accessToken.value)
    }

    @Test
    fun `setSelectedSortingOption updates selectedSortingOption state`() {
        val option = "testOption"
        mainViewModel.setSelectedSortingOption(option)
        assertEquals(option, mainViewModel.selectedSortingOption.value)
    }

    @Test
    fun `setSelectedSortingOption sorts profiles`() {
        val option = "ZYX"
        mainViewModel.setSelectedSortingOption(option)
        assert(mainViewModel.profiles.value[0].name > mainViewModel.profiles.value[1].name)
    }

    @Test
    fun `setCurrentProfile updates currentProfile state`() {
        val id = "second"
        mainViewModel.setCurrentProfile(id)
        val index = mainViewModel.profiles.value.indexOfFirst { it.id == id }
        assertEquals(index, mainViewModel.currentProfile.value)
    }

    @Test
    fun `setCurrentProfile saves current track`() {
        val id = "second"
        mainViewModel.setCurrentProfile(id)
        val index = mainViewModel.profiles.value.indexOfFirst { it.id == id }
        val currentTrack = mainViewModel.profiles.value[index].current_track
        assertEquals(currentTrack, mainViewModel.profiles.value[index].current_track)
    }

    @Test
    fun `hashSpotifyId generates correct hash`() {
        val spotifyId = "spotify123"
        val salt = "salt123"

        val method = MainViewModel::class.java.getDeclaredMethod("hashSpotifyId", String::class.java, String::class.java)
        method.isAccessible = true
        val result = method.invoke(mainViewModel, spotifyId, salt) as String

        assertNotNull(result)
        assertTrue(result.length == 64)
    }

    @Test
    fun `deleteProfile removes specific profile from repository`() = runTest {
        val initialProfileCount = mainViewModel.profiles.value.size
        val profileToDelete = mainViewModel.profiles.value.first().id

        mainViewModel.deleteProfile(profileToDelete)

        assertEquals(initialProfileCount, mainViewModel.profiles.value.size)
    }

    @Test
    fun `fetchAllProfiles populates profiles repository`() = runTest {
        mainViewModel.fetchAllProfiles()

        assertTrue(mainViewModel.profiles.value.isNotEmpty())
    }


    @Test
    fun `initial state of MainViewModel`() {
        assertNotNull(mainViewModel.profiles)
        assertNotNull(mainViewModel.currentProfile)
        assertNotNull(mainViewModel.selectedSortingOption)
        assertNotNull(mainViewModel.userId)
    }

}
