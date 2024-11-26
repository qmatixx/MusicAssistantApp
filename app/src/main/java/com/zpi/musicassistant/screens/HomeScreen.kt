package com.zpi.musicassistant.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.composables.ShowProgressIndicator
import com.zpi.musicassistant.utils.EnvConfig
import com.zpi.musicassistant.utils.Player
import com.spotify.sdk.android.auth.AuthorizationClient
import com.spotify.sdk.android.auth.AuthorizationRequest
import com.spotify.sdk.android.auth.AuthorizationResponse
import com.zpi.musicassistant.R
import com.zpi.musicassistant.backend.api.ProfileHomeScreen
import com.zpi.musicassistant.navigation.AddProfileScreen
import com.zpi.musicassistant.navigation.ProfileDetailsScreen
import com.zpi.musicassistant.navigation.SettingsScreen
import com.zpi.musicassistant.navigation.SongsScreen
import com.zpi.musicassistant.viewmodels.SongsViewModel

@Composable
fun HomeScreen(
    modifier: Modifier,
    navController: NavHostController,
    player: Player,
    viewModel: MainViewModel,
    songsViewModel: SongsViewModel
){
    val userId = viewModel.userId.collectAsState()
    val accessToken = viewModel.accessToken.collectAsState()
    var authError by remember { mutableStateOf<String?>(null) }
    val localCtxActivity = LocalContext.current as? Activity

    // ProfileAPI
    val profiles by viewModel.profiles.collectAsState()
    val selectedProfile by viewModel.selectedProfile.collectAsState()
    var newProfileName by remember { mutableStateOf("") }

//    // Dialog state to show all profiles
//    var showProfilesDialog by remember { mutableStateOf(false) }
//    var profileToShowDetails by remember { mutableStateOf<Profile?>(null) }

//    // Current screen size from local configuration
//    val configuration = LocalContext.current.resources.configuration
//    val screenHeight = configuration.screenHeightDp.dp
//    val screenWidth = configuration.screenWidthDp.dp

//    // Mock profile list
//    // TODO remove when backend is ready
//    val mockProfiles = listOf(
//        Profile(1, "Studying", "#FF5733", R.drawable.ic_book, null),
//        Profile(2, "Party", "#1F618D", R.drawable.ic_rocket, null),
//        Profile(3, "Running", "#900C3F", R.drawable.ic_run, null),
//        Profile(4, "Chill", "#33FF57", R.drawable.ic_spa, null),
//    )
//    val scope = rememberCoroutineScope()
//    val context = LocalContext.current
//    LaunchedEffect(accessToken.value) {
//        accessToken.value?.let {
//            scope.launch {
//                val inputCsvPath = "assets://artists.csv"
//                val outputCsvPath = "${context.filesDir}/processed_songs.csv"
//                viewModel.processSongsCsv(inputCsvPath, outputCsvPath, context)
//            }
//        }
//    }

    LaunchedEffect(selectedProfile) {
        selectedProfile?.let { profile ->
            songsViewModel.setProfileId(profile.id)
        }
    }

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
            Scaffold(
                topBar = { UpperNavSortBar(navController = navController) },
                bottomBar = {
                    SmallSongPlayer(
                        navController = navController,
                        player = player,
                        songsViewModel = songsViewModel,
                        modifier = Modifier
                            .navigationBarsPadding()
                    )
                },
                content = { innerPadding ->
                    // LazyColumn with Profile Cards
                    // TODO change mockProfiles to profiles when backend is ready
                    ProfileList(
                        profiles = profiles,
                        navController = navController,
                        modifier = Modifier
                            .padding(innerPadding)
                    )
                }
            )
        } ?: run {
            val scope = rememberCoroutineScope()
            LaunchedEffect(scope) {
                viewModel.fetchAndSaveUserIdIfNeeded()
            }
            ShowProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                text = stringResource(R.string.fetch_user_id_login)
            )
        }
    } ?: run {
        LaunchedEffect(key1 = accessToken.value) {
            if (accessToken.value == null) {
                launchSpotifyLogin()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpperNavSortBar(navController: NavHostController) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    TopAppBar(
        title = {},
        actions = {
            Box(modifier = Modifier
                .clickable {  /* TODO implement sorting*/ }
                .clip(RoundedCornerShape(12.dp))
                .height(48.dp), // required height for the IconButton
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sort),
                        modifier = Modifier.size(35.dp),
                        contentDescription = "Sort Profiles"
                    )
                    // Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        // TODO change text to variable holding chosen sort option
                        text = "Sort",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            // Add profile button
            IconButton(onClick = { navController.navigate(AddProfileScreen) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "Add Profile"
                )
            }
            // Settings button
            IconButton(onClick = { navController.navigate(SettingsScreen) }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    modifier = Modifier.size(35.dp),
                    contentDescription = "Settings"
                )
            }
        },
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun SmallSongPlayer(
    navController: NavHostController,
    player: Player,
    songsViewModel: SongsViewModel,
    modifier: Modifier = Modifier
) {
//    val currentSongDetails by mainViewModel.currentSongDetails.collectAsState()
    val isPlaying by songsViewModel.isPlaying.collectAsState()
    val songs by songsViewModel.songs.collectAsState()
    val currentIndex by songsViewModel.currentIndex.collectAsState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clickable { navController.navigate(SongsScreen) }
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (songs.isNotEmpty() && currentIndex in songs.indices) {
                AsyncImage(
                    model = songs[currentIndex].album_cover,
                    contentDescription = "Current Track Image",
                    modifier = Modifier
                        .size(50.dp)
                        .padding(end = 8.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = songs[currentIndex].title ?: "Title",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                    Text(
                        text = songs[currentIndex].artists ?: "Artist",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
            else{
                Text(
                    text = "No songs available",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { player.playPreviousSong() }) {
                    Icon(
                        painter = painterResource(R.drawable.previous),
                        contentDescription = "Previous Song",
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = {
                    songsViewModel.setPlayingState(!isPlaying)
                    player.playPause()
                }) {
                    Icon(
                        painter = painterResource(
                            if (isPlaying) R.drawable.play_circle else R.drawable.pause_circle
                        ),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(onClick = { player.playNextSong() }) {
                    Icon(
                        painter = painterResource(R.drawable.next),
                        contentDescription = "Next Song",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}


@Composable
fun ProfileList(
    profiles: List<ProfileHomeScreen>,
    navController: NavHostController,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 10.dp, end = 10.dp)
    ) {
        items(profiles) { profile ->
            ProfileCard(profile, navController)
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ProfileCard(profile: ProfileHomeScreen, navController: NavHostController) {
    Box(
        modifier = Modifier
            .clickable {
                navController.navigate(ProfileDetailsScreen(profile.id))
            }
            .fillMaxWidth()
            .aspectRatio(1.8f)
            .background(
                // TODO change to gradient color
                color = Color(android.graphics.Color.parseColor(profile.color)),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(15.dp)
    ) {
        Column {
            // Profile icon
            Image(
                painter = painterResource(id = profile.icon),
                modifier = Modifier
                    .fillMaxWidth(0.25f)
                    .aspectRatio(1f)
                    .align(Alignment.Start),
                contentDescription = "Profile Icon",
                colorFilter = ColorFilter.tint(Color.LightGray)
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                // Profile name
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.LightGray,
                    modifier = Modifier.weight(1f)
                )
                // Profile play button
                // TODO change onClick to get profile tracks IDs and play them
                IconButton(
                    onClick = { navController.navigate(SongsScreen) },
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        modifier = Modifier.fillMaxSize(),
                        tint = Color.LightGray,
                        contentDescription = "Play Profile Music",
                    )
                }
            }
        }
    }
}
