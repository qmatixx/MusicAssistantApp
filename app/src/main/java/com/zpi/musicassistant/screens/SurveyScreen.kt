package com.zpi.musicassistant.screens

import android.util.Log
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
import com.zpi.musicassistant.R
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Checkbox
import coil3.compose.AsyncImage
import com.zpi.musicassistant.backend.api.Track
import kotlinx.coroutines.delay
import com.zpi.musicassistant.navigation.HomeScreen
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.SurveyViewModel

@Composable
fun SurveyScreen(
    modifier: Modifier,
    navController: NavHostController,
    surveyViewModel: SurveyViewModel,
    songsViewModel: SongsViewModel
) {
    val profileData by surveyViewModel.profileData.collectAsState()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    LaunchedEffect(profileData) {
        Log.d("SurveyScreen", "Profile data from survey screen: $profileData")
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp),
        userScrollEnabled = false
    ) { page ->
        when (page) {
            0 -> FirstScreen(pagerState)
            1 -> SecondScreen(pagerState, surveyViewModel)
            2 -> ThirdScreen(pagerState, surveyViewModel, songsViewModel)
            3 -> FourthScreen(pagerState, navController, surveyViewModel, songsViewModel)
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
        Spacer(modifier = Modifier.fillMaxHeight(0.1f))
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
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 40.dp)
                .size(80.dp)
                .clickable {
                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.arrow),
                contentDescription = "Scroll to second screen",
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun SecondScreen(
    pagerState: PagerState,
    surveyViewModel: SurveyViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    var isScreen2Finished by remember { mutableStateOf(false) }
    var currentImageSet by remember { mutableIntStateOf(1) }

    fun handleImageClick(imageRes: Pair<Int, String>) {
        if (currentImageSet < 3) {
            currentImageSet += 1
            surveyViewModel.updateClickedImages(imageRes.second)
        } else {
            currentImageSet = 1
            isScreen2Finished = true
            surveyViewModel.updateClickedImages(imageRes.second)
            surveyViewModel.sendImageIds()
        }
    }

    // Randomly chose the images
    // Make there aren't the same categories in one set
    // If one category was chosen before, make sure it will be shown again
    val categories = listOf("guitar", "piano", "hh", "techno", "metal", "vacaciones")
    val numbers = listOf(1, 2, 3, 4, 5, 6, 7, 8)
    fun getRandomImage(usedCategories: MutableSet<String>, usedImages: MutableSet<String>): Pair<Int, String> {
        val availableCategories = categories.filterNot { usedCategories.contains(it) }

        while (true) {
            val randomCategory = if (availableCategories.isNotEmpty()) {
                availableCategories.random().also { usedCategories.add(it) }
            } else {
                categories.random()
            }

            val categoryNumbers = numbers.filterNot { num ->
                usedImages.contains("$randomCategory$num")
            }

            if (categoryNumbers.isEmpty()) continue

            val randomNumber = categoryNumbers.random()
            val resourceName = "$randomCategory$randomNumber"

            if (usedImages.add(resourceName)) {
                return try {
                    val resId = R.drawable::class.java.getField(resourceName).getInt(null)
                    (resId to resourceName)
                } catch (e: Exception) {
                    (R.drawable.piano1 to "piano1")
                }
            }
        }
    }

    val images = List(3) { _ ->
        val usedCategories = mutableSetOf<String>()
        val usedImages = mutableSetOf<String>()

        List(4) {
            getRandomImage(usedCategories, usedImages)
        }
    }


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
                text = if (isScreen2Finished) stringResource(R.string.survey_screen_images_thanks) else stringResource(R.string.survey_screen_images),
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
                        painter = painterResource(id = imageRes.first),
                        contentDescription = "Selectable image",
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { handleImageClick(imageRes) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        if (isScreen2Finished) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp)
                    .size(80.dp)
                    .clickable {
                        coroutineScope.launch { pagerState.animateScrollToPage(2) }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow),
                    contentDescription = "Next",
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun ThirdScreen(
    pagerState: PagerState,
    surveyViewModel: SurveyViewModel,
    songsViewModel: SongsViewModel,
) {
    val coroutineScope = rememberCoroutineScope()
    var currentlyPlayingId by remember { mutableStateOf<String?>(null) }

    val profileData by surveyViewModel.profileData.collectAsState()
    var selectedIds by remember { mutableStateOf(profileData.batch?.tracks?.associate { it.id to false } ?: emptyMap()) }


//    LaunchedEffect(Unit) {
//        songs = songIds.map { viewModel.getTrackDetails(it) }
//    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.survey_screen_songs),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (profileData.batch == null)
            Text("No tracks available", style = MaterialTheme.typography.bodyMedium)
        else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(profileData.batch?.tracks!!) { track ->
                    SongPanel(
                        songsViewModel = songsViewModel,
                        track = track,
                        currentlyPlayingId = currentlyPlayingId,
                        onPlayNewSong = { newId ->
                            if (currentlyPlayingId != newId) {
                                songsViewModel.playerPause()
                                currentlyPlayingId = newId
                            }
                        },
                        isSelected = selectedIds[track.id] ?: false,
                        onSongSelected = { isSelected ->
                            selectedIds = selectedIds.toMutableMap().apply {
                                this[track.id] = isSelected
                            }
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                surveyViewModel.sendTrackIds(selectedIds.filterValues { it }.keys.toList())
                coroutineScope.launch {
                    pagerState.animateScrollToPage(3)
                }
            },
            modifier = Modifier
                .padding(bottom = 40.dp)
        ) {
            Text("Finish the Survey")
        }
    }
}



@Composable
fun FourthScreen(
    pagerState: PagerState,
    navController: NavHostController,
    surveyViewModel: SurveyViewModel,
    songsViewModel: SongsViewModel
) {
    val isFromAddProfileScreen by surveyViewModel.isFromAddProfileScreen.collectAsState()
//    val profileId by surveyViewModel.profileId.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .clickable {
                navController.navigate(HomeScreen) {
                    popUpTo("profileFlow") { inclusive = true }
                    launchSingleTop = true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.survey_screen_thanks),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall
        )

        LaunchedEffect(pagerState.currentPage) {
            if (pagerState.currentPage == 3) {
                Log.d("SurveyScreen", "Survey finished with $isFromAddProfileScreen")
                if (isFromAddProfileScreen){
                    surveyViewModel.createProfile()
//                    profileId?.let { songsViewModel.fetchRecommendationsForNewProfile(it) }
                }
                else
                    surveyViewModel.updateProfile()
                delay(3000)
                navController.navigate(HomeScreen) {
                    popUpTo("profileFlow") { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }
}

@Composable
fun SongPanel(
    songsViewModel: SongsViewModel,
    track: Track,
    currentlyPlayingId: String?,
    onPlayNewSong: (String) -> Unit,
    isSelected: Boolean,
    onSongSelected: (Boolean) -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (isPlaying) {
                songsViewModel.playerPause()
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
                model = track.album.images[0].url,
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
                    if (isPlaying && currentlyPlayingId == track.id) {
                        songsViewModel.playerPause()
                        isPlaying = false
                    } else {
                        track.id.let { id ->
                            onPlayNewSong(id)
                            songsViewModel.playMiddlePart(id)
                            isPlaying = true
                        }
                    }
                }
            ) {
                Icon(
                    painter = painterResource(if (isPlaying && currentlyPlayingId == track.id) R.drawable.pause else R.drawable.play),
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
                text = track.name,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = track.artists.joinToString(", ") { it.name },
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