package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.songs.SongsViewModel
import com.zpi.musicassistant.utils.Player
import kotlinx.coroutines.launch

@Composable
fun SongsList(viewModel: SongsViewModel) {
    val songs by viewModel.nextSongs.collectAsState()

    Column {
        songs.forEach { song ->
            Text(text = "Song ID: ${song.id}")
        }
    }
}

@Composable
fun SongsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    player: Player,
    viewModel: SongsViewModel,
    userId: String
) {
    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedRating by remember { mutableStateOf(0) }
    val songs by viewModel.nextSongs.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.getNextSongs(5) // Fetch next songs on launch
    }

    Column(modifier = modifier.fillMaxSize()) {

        Button(onClick = { navController.popBackStack() }) {
            Text(text = "Go Back")
        }

        if (songs.isNotEmpty()) {
            Text(text = "Now Playing: ${songs[viewModel.currentSongIndex].id}")
        }

        // Play/Pause, Next/Previous buttons
        Row {
            Button(onClick = { player.playPause() }) {
                Text("Play/Pause")
            }
            Button(onClick = { player.playNextSong() }) {
                Text("Next Song")
            }
            Button(onClick = { player.playPreviousSong() }) {
                Text("Previous Song")
            }
        }

        // Fetch Next Songs
        Button(onClick = { viewModel.getNextSongs(5) }) {
            Text("Fetch Next Songs")
        }

        // Rate song
        Button(onClick = { showRatingDialog = true }) {
            Text("Rate Current Song")
        }

        // Dialog for rating
        if (showRatingDialog) {
            AlertDialog(
                onDismissRequest = { showRatingDialog = false },
                title = { Text(text = "Rate Song") },
                text = {
                    Column {
                        (1..5).forEach { star ->
                            Row {
                                RadioButton(
                                    selected = selectedRating == star,
                                    onClick = { selectedRating = star }
                                )
                                Text("$star Star${if (star > 1) "s" else ""}")
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        coroutineScope.launch {
                            viewModel.rateSong(userId, selectedRating)
                        }
                        showRatingDialog = false
                    }) {
                        Text("Submit")
                    }
                },
                dismissButton = {
                    Button(onClick = { showRatingDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Display fetched songs
        Column {
            songs.forEach { song ->
                Text("Song ID: ${song.id}")
            }
        }
    }
}
