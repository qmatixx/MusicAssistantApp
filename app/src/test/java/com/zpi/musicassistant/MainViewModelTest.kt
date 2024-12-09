package com.zpi.musicassistant

import com.zpi.musicassistant.backend.api.Account
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.datastore.FakeDataStoreManager
import com.zpi.musicassistant.datastore.FakePreferencesManager
import com.zpi.musicassistant.datastore.FakeProfileCacheManager
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

import org.junit.Before
import org.junit.Test
import retrofit2.Response

class MainViewModelTest {
    private lateinit var mockSpotifyAPI: SpotifyAPI
    private lateinit var mockAccountsAPI: AccountsAPI
    private lateinit var mockProfilesAPI: ProfilesAPI
    private lateinit var fakeProfileCacheManager: FakeProfileCacheManager
    private lateinit var fakeDataStoreManager: FakeDataStoreManager
    private lateinit var fakePreferencesManager: FakePreferencesManager
    private lateinit var mainViewModel: MainViewModel

    @Before
    fun setUp() {
        mockSpotifyAPI = mockk()
        mockAccountsAPI = mockk()
        mockProfilesAPI = mockk()
        fakeProfileCacheManager = FakeProfileCacheManager()
        fakeDataStoreManager = FakeDataStoreManager()
        fakePreferencesManager = FakePreferencesManager()

        mainViewModel = MainViewModel(
            spotifyAPI = mockSpotifyAPI,
            accountsAPI = mockAccountsAPI,
            profilesAPI = mockProfilesAPI,
            profileCacheManager = fakeProfileCacheManager,
            dataStoreManager = fakeDataStoreManager,
            preferencesManager = fakePreferencesManager
        )
    }

    @Test
    fun `fetchAndSaveUserIdIfNeeded should fetch user ID and save it`() = runBlocking {
        val mockUserId = "mockUserId"
        val mockSalt = "mockSalt"
        coEvery { mockSpotifyAPI.getCurrentUserId(any()) } returns mockUserId
        coEvery { fakePreferencesManager.getOrCreateSalt() } returns mockSalt
        coEvery { mockAccountsAPI.createAccount(any()) } returns Response.success(Account(mockUserId))

        mainViewModel.updateAuthToken("mockAccessToken")
        mainViewModel.fetchAndSaveUserIdIfNeeded()

        assert(fakeDataStoreManager.userId.first() == mockUserId)
    }
}