package com.zpi.musicassistant.screens

import android.app.Activity
import android.graphics.drawable.Icon
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.composables.ShowProgressIndicator
import com.zpi.musicassistant.utils.EnvConfig
import com.zpi.musicassistant.utils.Player
import com.spotify.sdk.android.auth.AuthorizationClient
import com.spotify.sdk.android.auth.AuthorizationRequest
import com.spotify.sdk.android.auth.AuthorizationResponse
import com.zpi.musicassistant.backend.api.Profile
import com.zpi.musicassistant.navigation.AddProfileScreen
import com.zpi.musicassistant.navigation.ProfileDetailsScreen
import com.zpi.musicassistant.navigation.SettingsScreen
import com.zpi.musicassistant.navigation.SongsScreen

@Composable
fun HomeScreen(
    modifier: Modifier,
    navController: NavHostController,
    player: Player,
    viewModel: MainViewModel
){
    val userId = viewModel.userId.collectAsState()
    val accessToken = viewModel.accessToken.collectAsState()
    var authError by remember { mutableStateOf<String?>(null) }
    val localCtxActivity = LocalContext.current as? Activity

    // ProfileAPI
    val profiles by viewModel.profiles.collectAsState()
    val selectedProfile by viewModel.selectedProfile.collectAsState()
    var newProfileName by remember { mutableStateOf("") }

    // Dialog state to show all profiles
    var showProfilesDialog by remember { mutableStateOf(false) }
    var profileToShowDetails by remember { mutableStateOf<Profile?>(null) }

    val loginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            val response = AuthorizationClient.getResponse(result.resultCode, result.data)

            when (response.type) {
                AuthorizationResponse.Type.TOKEN -> {
                    viewModel.updateAuthToken(response.accessToken)
                }
                AuthorizationResponse.Type.ERROR -> {
                    authError = response.error
                }
                else -> {
                    authError = "Authorization cancelled or failed"
                }
            }
        }
    )

    // Create an AuthorizationRequest and launch the login activity
    fun launchSpotifyLogin() {
        val builder = AuthorizationRequest.Builder(
            EnvConfig.clientId,
            AuthorizationResponse.Type.TOKEN,
            EnvConfig.redirectUri
        )
        builder.setScopes(arrayOf("user-read-private", "app-remote-control", "streaming"))
        val request = builder.build()

        val intent = AuthorizationClient.createLoginActivityIntent(localCtxActivity, request)
        loginLauncher.launch(intent)
    }

    accessToken.value?.let {
        userId.value?.let {
            player.connect(LocalContext.current)
            Box(modifier = modifier) {
                Column {
                    UpperNavSortBar(
                        modifier = Modifier.padding(10.dp),
                        navController = navController
                    )

//                    Button(onClick = {
//                        navController.navigate(ProfileDetailsScreen(123))
//                    }) {
//                        Text("Go to Details Screen with ID 123")
//                    }

//                    TextField(
//                        value = newProfileName,
//                        onValueChange = { newProfileName = it },
//                        label = { Text("New Profile Name") }
//                    )

//                    Button(onClick = {
//                        val newProfile = Profile(
//                            id = profiles.size + 1, // Generate a new ID (simple logic for demo purposes)
//                            name = newProfileName,
//                            icon = null,
//                            characteristics = emptyList()
//                        )
//                        viewModel.addProfile(newProfile)
//                    }) {
//                        Text("Add Profile")
//                    }

//                    Button(onClick = { viewModel.fetchAllProfiles(); showProfilesDialog = true }) {
//                        Text("Fetch All Profiles")
//                    }

//                    // Display Profile Details if one is selected
//                    profileToShowDetails?.let { profile ->
//                        Text(text = "Profile ID: ${profile.id}")
//                        Text(text = "Name: ${profile.name}")
//                        Text(text = "Icon URL: ${profile.icon?.url}")
//                        profile.characteristics?.forEach { characteristic ->
//                            Text(text = "${characteristic.name}: ${characteristic.value}")
//                        }
//
//                        Button(onClick = {
//                            viewModel.deleteProfile(profile.id)
//                            profileToShowDetails = null // Clear selected profile after deletion
//                        }) {
//                            Text("Delete Profile")
//                        }
//                    }

                    // TODO change to floating songs bar
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.navigate(SongsScreen) }) {
                        Text("Go to Songs Screen")
                    }
                }
            }
        } ?: run {
            val scope = rememberCoroutineScope()
            LaunchedEffect(scope) {
                viewModel.fetchUserId()
            }
            ShowProgressIndicator(text = "Fetching User ID...")
        }
    } ?: run {
        LaunchedEffect(key1 = accessToken.value) {
            if (accessToken.value == null) {
                launchSpotifyLogin()
            }
        }
    }

    // Profiles Dialog to show list of all profiles
    if (showProfilesDialog) {
        AlertDialog(
            onDismissRequest = { showProfilesDialog = false },
            title = { Text(text = "Select a Profile") },
            text = {
                Column {
                    profiles.forEach { profile ->
                        Row {
                            Text(text = "Profile ID: ${profile.id}, Name: ${profile.name}")
                            Spacer(modifier = Modifier.weight(1f))
                            Button(onClick = {
                                profileToShowDetails = profile
                                showProfilesDialog = false // Close the dialog after selection
                            }) {
                                Text("Select")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showProfilesDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun UpperNavSortBar(modifier: Modifier, navController: NavHostController) {
    Row(modifier = modifier) {
        // TODO implement sort button
        Spacer(modifier = Modifier.weight(1f))
        // Add profile button
        IconButton(onClick = { navController.navigate(AddProfileScreen) }) {
            Icon(
                imageVector = Icons.Default.Add,
                modifier = Modifier.size(40.dp),
                contentDescription = "Add Profile"
            )
        }
        // Settings button
        IconButton(onClick = { navController.navigate(SettingsScreen) }) {
            Icon(
                imageVector = Icons.Default.Settings,
                modifier = Modifier.size(30.dp),
                contentDescription = "Settings"
            )
        }
    }
}

@Composable
fun ProfileList(profiles: List<Profile>, navController: NavHostController) {
    LazyColumn(
        modifier = Modifier
            .padding(start = 10.dp, end = 10.dp)
    ) {
        items(profiles) { profile ->
            ProfileCard(profile, navController)
        }
    }
}

@Composable
fun ProfileCard(profile: Profile, navController: NavHostController) {
    Box(
        modifier = Modifier.clickable {
            navController.navigate(ProfileDetailsScreen(profile.id))
        }
    ) {
        Column {
            Text(text = profile.name)
        }
    }
}
