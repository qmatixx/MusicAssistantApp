package com.zpi.musicassistant.screens

import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.R
import com.zpi.musicassistant.viewmodels.SongsViewModel
import kotlinx.coroutines.launch
import com.zpi.musicassistant.navigation.TrackDetailsScreen
import com.zpi.musicassistant.viewmodels.MessageViewModel

@Composable
fun SongsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    messageViewModel: MessageViewModel,
    songsViewModel: SongsViewModel
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    val coroutineScope = rememberCoroutineScope()

    val isPlaying by songsViewModel.isPlaying.collectAsState()

    val ratings by songsViewModel.ratings.collectAsState()
    var selectedRating by remember { mutableIntStateOf(0) }
    var isRated by remember { mutableStateOf(false) }

    val userId = songsViewModel.userId.collectAsState().value

    val receivedWearMessage = messageViewModel.receivedMessage.collectAsState()

    val tracks by songsViewModel.tracks.collectAsState()
    val currentIndex by songsViewModel.currentTrack.collectAsState()

    val profiles by songsViewModel.profiles.collectAsState()
    val currentProfile by songsViewModel.currentProfile.collectAsState()

    // Reset rating when a new song starts playing
    LaunchedEffect(key1 = tracks, key2 =  currentIndex) {
        selectedRating = 0
        isRated = false
    }

    LaunchedEffect(Unit) {
        songsViewModel.getNextSongs()
    }

    LaunchedEffect(currentIndex) {
        val songId = tracks.getOrNull(currentIndex)?.id ?: return@LaunchedEffect
        selectedRating = songsViewModel.getSongRating(songId)
        isRated = selectedRating > 0
    }

    fun handleReceivedMessage(message: String) {
        when (message) {
            "play", "pause" -> {
                songsViewModel.playPause()
                messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                messageViewModel.clearReceivedMessage()
            }
            "previous" -> {
                songsViewModel.playPreviousSong()
                messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                messageViewModel.clearReceivedMessage()
            }
            "next" -> {
                songsViewModel.playNextSong()
                messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                messageViewModel.clearReceivedMessage()
            }
        }
    }
    LaunchedEffect(receivedWearMessage.value) {
        receivedWearMessage.value?.let { message ->
            handleReceivedMessage(message)
//            messageViewModel.clearReceivedMessage()
        }
    }

    Scaffold(
        topBar = { SongsTopBar(navController = navController, profiles[currentProfile].name) }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (tracks.isNotEmpty() && currentIndex in tracks.indices) {
                AsyncImage(
                    model = tracks[currentIndex].album.images[0].url,
                    contentDescription = "Song Image",
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .aspectRatio(1f),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(screenHeight * 0.02f))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tracks[currentIndex].name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                    Text(
                        text = tracks[currentIndex].artists.joinToString(", ") { it.name },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.padding(horizontal = 16.dp)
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

            Spacer(modifier = Modifier.height(screenHeight * 0.03f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { 
                        songsViewModel.playPreviousSong()
                        messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.previous),
                        contentDescription = "Previous Song"
                    )
                }

                IconButton(
                    onClick = {
                        songsViewModel.playPause()
                        messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isPlaying) R.drawable.pause_circle else R.drawable.play_circle
                        ),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(60.dp)
                    )
                }

                IconButton(
                    onClick = { 
                        songsViewModel.playNextSong() 
                        messageViewModel.sendPlayPause(tracks[currentIndex], isPlaying)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.next),
                        contentDescription = "Next Song"
                    )
                }
            }

            Spacer(modifier = Modifier.height(screenHeight * 0.03f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight * 0.2f)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!isRated) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            (1..5).forEach { star ->
                                IconButton(
                                    onClick = {
                                        selectedRating = star
                                    },
                                    modifier = Modifier.size(screenWidth * 0.08f)
                                ) {
                                    Icon(
                                        imageVector = if (star <= selectedRating) Icons.Filled.Star else Icons.Outlined.Star,
                                        contentDescription = "$star Star${if (star > 1) "s" else ""}",
                                        tint = if (star <= selectedRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(screenHeight * 0.01f))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedRating == 0) {
                                Text(
                                    text = stringResource(R.string.songs_screen_rating),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                Button(onClick = {
                                    coroutineScope.launch {
                                        songsViewModel.rateSong(userId!!, selectedRating)
                                        selectedRating = 0
                                        isRated = true
                                    }
                                }) {
                                    Text(
                                        text = stringResource(R.string.songs_screen_rating_button),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.songs_screen_rating_thanks),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = (screenWidth * 0.03f).value.sp),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongsTopBar(
    navController: NavHostController,
    title: String
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    TopAppBar(
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(R.drawable.arrow_down),
                    contentDescription = "Back to Home",
                    modifier = Modifier.size(35.dp)
                )
            }
        },
        actions = {
            IconButton(onClick = { navController.navigate(TrackDetailsScreen) }) {
                Icon(
                    painter = painterResource(R.drawable.info),
                    contentDescription = "Track Details",
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        modifier = Modifier.padding(end = screenWidth * 0.02f)
    )
}
