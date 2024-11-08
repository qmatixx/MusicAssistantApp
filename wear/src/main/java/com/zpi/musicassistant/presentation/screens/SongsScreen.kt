package com.zpi.musicassistant.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text

@Composable
fun SongsScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(onClick = {
            // TODO call viewModel function to send request to phone app
        }) {
            Text(text = "Play")
        }
        Button(onClick = {
            // TODO call viewModel function to send request to phone app
        }) {
            Text(text = "Pause")
        }
    }
}