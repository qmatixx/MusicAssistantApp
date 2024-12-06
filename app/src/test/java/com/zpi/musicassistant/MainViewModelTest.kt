package com.zpi.musicassistant

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.PreferencesManager
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*

import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {

    private lateinit var viewModel: MainViewModel
    private lateinit var mockSpotifyAPI: SpotifyAPI
    private lateinit var mockAccountsAPI: AccountsAPI
    private lateinit var mockProfilesAPI: ProfilesAPI
    private lateinit var mockProfileCacheManager: ProfileCacheManager
    private lateinit var mockDataStoreManager: DataStoreManager
    private lateinit var mockPreferencesManager: PreferencesManager

    @Before
    fun setUp() {
        mockSpotifyAPI = mockk()
        mockAccountsAPI = mockk()
        mockProfilesAPI = mockk()
        mockProfileCacheManager = mockk()
        mockDataStoreManager = mockk()

        viewModel = MainViewModel(
            mockSpotifyAPI,
            mockAccountsAPI,
            mockProfilesAPI,
            mockProfileCacheManager,
            mockDataStoreManager,
            mockPreferencesManager
        )
    }

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @After
    fun tearDown() {
    }

    @Test
    fun `test updateAuthToken updates accessToken`() = runTest {
        val testToken = "test_access_token"
        viewModel.updateAuthToken(testToken)
        assertEquals(testToken, viewModel.accessToken.value)
    }

    @Test
    fun getUserId() {
    }

    @Test
    fun getProfiles() {
    }

    @Test
    fun getCurrentIndex() {
    }

    @Test
    fun getSelectedSortingOption() {
    }

    @Test
    fun setSelectedSortingOption() {
    }

    @Test
    fun setCurrentIndex() {
    }

    @Test
    fun saveCache() {
    }

    @Test
    fun updateAuthToken() {
    }

    @Test
    fun fetchAndSaveUserIdIfNeeded() {
    }

    @Test
    fun deleteProfile() {
    }
}