package com.zpi.musicassistant.screens

import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.R
import com.zpi.musicassistant.backend.api.SongDetails
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Checkbox
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import com.zpi.musicassistant.navigation.HomeScreen

@Composable
fun SongPanel(
    songDetails: SongDetails,
    mediaPlayer: MediaPlayer,
    currentlyPlayingUrl: String?,
    onPlayNewSong: (String) -> Unit,
    isSelected: Boolean,
    onSongSelected: (Boolean) -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (isPlaying) {
                mediaPlayer.stop()
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = songDetails.imageUrl,
                contentDescription = "Song Image",
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            // Player
            IconButton(
                modifier = Modifier
                    .fillMaxSize(),
                onClick = {
                    if (isPlaying && currentlyPlayingUrl == songDetails.previewUrl) {
                        mediaPlayer.pause()
                        isPlaying = false
                    } else {
                        onPlayNewSong(songDetails.previewUrl)
                        mediaPlayer.reset()
                        mediaPlayer.setDataSource(songDetails.previewUrl)
                        mediaPlayer.prepare()
                        mediaPlayer.start()
                        isPlaying = true
                    }
                }
            ) {
                Icon(
                    painter = painterResource(if (isPlaying && currentlyPlayingUrl == songDetails.previewUrl) R.drawable.pause else R.drawable.play),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(start = 16.dp)
                .weight(1f)
        ) {
            Text(
                text = songDetails.title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = songDetails.artists,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Checkbox(
            checked = isSelected,
            onCheckedChange = { checked ->
                onSongSelected(checked)
            },
            modifier = Modifier.padding(end = 16.dp)
        )
    }
}

@Composable
fun SurveyScreen(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = false
    ) { page ->
        when (page) {
            0 -> FirstScreen(pagerState)
            1 -> SecondScreen(pagerState)
            2 -> ThirdScreen(pagerState, viewModel)
            3 -> FourthScreen(pagerState, navController)
        }
    }
}

@Composable
fun FirstScreen(
    pagerState: PagerState
) {
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.fillMaxHeight(0.1f))
            Image(
                painter = painterResource(id = R.drawable.logo_transparent),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.fillMaxHeight(0.2f))
            Text(
                text = stringResource(R.string.survey_screen_greeting),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.fillMaxHeight(0.2f))
            Text(
                text = stringResource(R.string.survey_screen_message1),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.fillMaxHeight(0.3f))
            Text(
                text = stringResource(R.string.survey_screen_message2),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.fillMaxHeight(0.3f))
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            )
            {
                IconButton(
                    modifier = Modifier.fillMaxSize(),
                    onClick = {
                        coroutineScope.launch {
                        pagerState.animateScrollToPage(1)
                    }
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow),
                        contentDescription = "Scroll to second screen"
                    )
                }
            }
        }
    }
}

@Composable
fun SecondScreen(
    pagerState: PagerState
) {
    val coroutineScope = rememberCoroutineScope()
    var isScreen2Finished by remember { mutableStateOf(false) }
    var currentImageSet by remember { mutableIntStateOf(1) }

    fun handleImageClick() {
        if (currentImageSet < 3) {
            currentImageSet += 1
        } else {
            currentImageSet = 1
            isScreen2Finished = true
        }
    }

    val images = listOf(
        listOf(R.drawable.guitar1, R.drawable.piano1, R.drawable.guitar2, R.drawable.piano2),
        listOf(R.drawable.hh1, R.drawable.techno1, R.drawable.hh2, R.drawable.techno2),
        listOf(R.drawable.metal1, R.drawable.vacaciones1, R.drawable.metal2, R.drawable.vacaciones2)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isScreen2Finished) "Thank you for your help. Scroll down to see more!" else "Which image is the most relevant to you?",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .padding(start = 70.dp, end = 70.dp)
            )
        }

        if (!isScreen2Finished) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2f)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(images[currentImageSet - 1]) { imageRes ->
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Selectable image",
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { handleImageClick() },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        if (isScreen2Finished) {
            IconButton(onClick = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(2)
                }
            }) {
                Icon(painter = painterResource(id = R.drawable.arrow), contentDescription = "Next")
            }
        }
    }
}

@Composable
fun ThirdScreen(
    pagerState: PagerState,
    viewModel: MainViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val songIds = listOf(
        "5xyaPwLmgoyGlDDu2H0Uix",
        "3tpI98Yae25hSvhh6mitA9",
        "4fVXcxsXPW5lhy5ut9biHB",
        "3renF2gJdJPDKIWwPPZQu6",
        "38EhHqsV5NX9JrC2D2qXNI"
    )
    val mediaPlayer = remember { MediaPlayer() }
    var currentlyPlayingUrl by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.release()
        }
    }

    var songs by remember { mutableStateOf<List<SongDetails>>(emptyList()) }
    val selectedSongs = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(Unit) {
        songs = songIds.map { viewModel.getTrackDetails(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Choose what songs you like!",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(songs) { songDetails ->
                SongPanel(
                    songDetails = songDetails,
                    mediaPlayer = mediaPlayer,
                    currentlyPlayingUrl = currentlyPlayingUrl,
                    onPlayNewSong = { newUrl ->
                        if (currentlyPlayingUrl != newUrl) {
                            mediaPlayer.stop()
                            currentlyPlayingUrl = newUrl
                        }
                    },
                    isSelected = selectedSongs[songDetails.previewUrl] ?: false,
                    onSongSelected = { isSelected ->
                        selectedSongs[songDetails.previewUrl] = isSelected
                    }
                )
            }
        }

        Button(
            onClick = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(3)
                }
            },
            modifier = Modifier
                .padding(bottom = 32.dp)
        ) {
            Text("Finish the Survey")
        }
    }
}



@Composable
fun FourthScreen(
    pagerState: PagerState,
    navController: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Thank you for completing the survey!",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall
        )

        LaunchedEffect(pagerState.currentPage) {
            if (pagerState.currentPage == 3) {
                delay(3000)
                navController.navigate(HomeScreen) {
                    popUpTo(HomeScreen) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }
}
