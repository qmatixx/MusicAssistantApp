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
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.R
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.utils.Player
import kotlinx.coroutines.launch
import com.zpi.musicassistant.navigation.TrackDetailsScreen

@Composable
fun SongsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    player: Player,
    songsViewModel: SongsViewModel,
    mainViewModel: MainViewModel
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    var selectedRating by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    var isPlaying by remember { mutableStateOf(false) }
    var isRated by remember { mutableStateOf(false) }

    val currentSongDetails by mainViewModel.currentSongDetails.collectAsState()

    val userId by mainViewModel.userId.collectAsState()

    // Reset rating when a new song starts playing
    LaunchedEffect(currentSongDetails) {
        selectedRating = 0
        isRated = false
    }

    LaunchedEffect(Unit) {
        songsViewModel.getNextSongs(5)
    }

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
            AsyncImage(
                model = currentSongDetails?.imageUrl,
                contentDescription = "Song Image",
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .aspectRatio(1f),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(screenHeight * 0.02f))

            Text(
                text = currentSongDetails?.title ?: "Title",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
            )
            Text(
                text = currentSongDetails?.artists ?: "Artist",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
            )

            Spacer(modifier = Modifier.height(screenHeight * 0.03f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { player.playPreviousSong() }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.previous),
                        contentDescription = "Previous Song"
                    )
                }

                IconButton(
                    onClick = {
                        isPlaying = !isPlaying
                        player.playPause()
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isPlaying) R.drawable.play_circle else R.drawable.pause_circle
                        ),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(60.dp)
                    )
                }

                IconButton(
                    onClick = { player.playNextSong() }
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
                    painter = painterResource(R.drawable.arrow_up),
                    contentDescription = "Back to Home"
                )
            }
        },
        actions = {
            Spacer(modifier = Modifier.fillMaxWidth(0.1f))
            Button(
                onClick = { navController.navigate(TrackDetailsScreen) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                modifier = Modifier
                    .wrapContentSize()
                    .height(screenWidth * 0.05f)
            ) {
                Text(
                    text = stringResource(R.string.songs_screen_song_details_button),
                    fontSize = (screenWidth * 0.025f).value.sp,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        },
        title = { },
        modifier = Modifier.padding(end = screenWidth * 0.02f)
    )
}
