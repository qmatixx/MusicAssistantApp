package com.zpi.musicassistant.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.zpi.musicassistant.interfaces.IAccountsAPI
import com.zpi.musicassistant.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.mockito.Mockito.*
import retrofit2.Response
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: SettingsViewModel
    private lateinit var accountsAPI: IAccountsAPI
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        accountsAPI = mock(IAccountsAPI::class.java)
        viewModel = SettingsViewModel(accountsAPI)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `deleteAccount calls onSuccess when API response is successful`() = runTest(testDispatcher) {
        // Arrange
        val userId = "testUser"
        val mockResponse = Response.success<Unit>(null)
        `when`(accountsAPI.deleteAccount(userId)).thenReturn(mockResponse)

        var successCalled = false
        var errorMessage: String? = null

        // Act
        viewModel.deleteAccount(
            userId,
            onSuccess = { successCalled = true },
            onError = { errorMessage = it }
        )
        advanceUntilIdle()

        // Assert
        verify(accountsAPI).deleteAccount(userId)
        Assert.assertTrue("onSuccess should be called", successCalled)
        Assert.assertNull("onError should not be called", errorMessage)
    }

    @Test
    fun `deleteAccount calls onError when API response is not successful`() = runTest(testDispatcher) {
        // Arrange
        val userId = "testUser"
        val errorMessage = "Error deleting account"
        val mockResponse = Response.error<Unit>(400, okhttp3.ResponseBody.create(null, errorMessage))
        `when`(accountsAPI.deleteAccount(userId)).thenReturn(mockResponse)

        var successCalled = false
        var error: String? = null

        // Act
        viewModel.deleteAccount(
            userId,
            onSuccess = { successCalled = true },
            onError = { error = it }
        )
        advanceUntilIdle()

        // Assert
        verify(accountsAPI).deleteAccount(userId)
        Assert.assertFalse("onSuccess should not be called", successCalled)
        Assert.assertEquals("onError should be called with error message", errorMessage, error)
    }

    @Test
    fun `deleteAccount calls onError when an exception occurs`() = runTest(testDispatcher) {
        // Arrange
        val userId = "testUser"
        val exceptionMessage = "Network error"
        `when`(accountsAPI.deleteAccount(userId)).thenThrow(RuntimeException(exceptionMessage))

        var successCalled = false
        var error: String? = null

        // Act
        viewModel.deleteAccount(
            userId,
            onSuccess = { successCalled = true },
            onError = { error = it }
        )
        advanceUntilIdle()

        // Assert
        verify(accountsAPI).deleteAccount(userId)
        Assert.assertFalse("onSuccess should not be called", successCalled)
        Assert.assertEquals("onError should be called with exception message", exceptionMessage, error)
    }
}
