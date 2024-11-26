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

    var selectedRating by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    val isPlaying by songsViewModel.isPlaying.collectAsState()
    var isRated by remember { mutableStateOf(false) }

    val receivedWearMessage = messageViewModel.receivedMessage.collectAsState()

    val userId = songsViewModel.userId.collectAsState().value

    val songs by songsViewModel.songs.collectAsState()
    val currentIndex by songsViewModel.currentIndex.collectAsState()

    // Reset rating when a new song starts playing
    LaunchedEffect(key1 = songs, key2 =  currentIndex) {
        selectedRating = 0
        isRated = false
    }

    LaunchedEffect(Unit) {
        songsViewModel.getNextSongs()
    }
//    // TODO REMOVE THIS IMMEDIATELY WHEN REFACTORING CODE
//    // TODO THIS KIND OF LOGIC SHOULDN'T BE HERE, MOVE IT TO SOME VIEWMODEL
//    fun handleReceivedMessage(message: String) {
//        when (message) {
//            "play" -> {
//                isPlaying = true
//                player.playPause()
//                messageViewModel.sendPlay(currentSongDetails)
//            }
//            "pause" -> {
//                isPlaying = false
//                player.playPause()
//                messageViewModel.sendPause(currentSongDetails)
//            }
//            "previous" -> {
//                player.playPreviousSong()
//                isPlaying = true
//                messageViewModel.sendPlay(currentSongDetails)
//            }
//            "next" -> {
//                player.playNextSong()
//                isPlaying = true
//                messageViewModel.sendPlay(currentSongDetails)
//            }
//        }
//    }
//    LaunchedEffect(receivedWearMessage.value) {
//        receivedWearMessage.value?.let { message ->
//            handleReceivedMessage(message)
//            messageViewModel.clearReceivedMessage()
//        }
//    }

    Scaffold(
        topBar = { SongsTopBar(navController = navController) }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (songs.isNotEmpty() && currentIndex in songs.indices) {
                AsyncImage(
                    model = songs[currentIndex].album_cover,
                    contentDescription = "Song Image",
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .aspectRatio(1f),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(screenHeight * 0.02f))

                Text(
                    text = songs[currentIndex].title ?: "Title",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
                )
                Text(
                    text = songs[currentIndex].artists ?: "Artist",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                )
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
//                    onClick = {
//                        player.playPreviousSong()
//                        isPlaying = true
//                        messageViewModel.sendPlay(currentSongDetails)
//                    }
                    onClick = { songsViewModel.playPreviousSong() }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.previous),
                        contentDescription = "Previous Song"
                    )
                }

                IconButton(
                    onClick = {
//                        isPlaying = !isPlaying
//                        player.playPause()
//                        if (isPlaying)
//                            messageViewModel.sendPlay(currentSongDetails)
//                        else
//                            messageViewModel.sendPause(currentSongDetails)
                        songsViewModel.playPause()
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (!isPlaying) R.drawable.play_circle else R.drawable.pause_circle
                        ),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(60.dp)
                    )
                }

                IconButton(
//                    onClick = {
//                        player.playNextSong()
//                        isPlaying = true
//                        messageViewModel.sendPlay(currentSongDetails)
//                    }
                    onClick = { songsViewModel.playNextSong() }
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
                                    onClick = { selectedRating = star },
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
fun SongsTopBar(navController: NavHostController) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    TopAppBar(
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(R.drawable.arrow_down),
                    contentDescription = "Back to Home"
                )
            }
        },
        actions = {
            IconButton(onClick = { navController.navigate(TrackDetailsScreen) }) {
                Icon(
                    painter = painterResource(R.drawable.info),
                    contentDescription = "Track Details"
                )
            }
        },
        title = { },
        modifier = Modifier.padding(end = screenWidth * 0.02f)
    )
}
