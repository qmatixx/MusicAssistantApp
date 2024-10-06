package com.example.musicassistant.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.musicassistant.utils.Player

@Composable
fun HomeScreen(modifier: Modifier, player: Player){
    Box(modifier = modifier) {
        Column {
            Text(text = "Spotify Integration App")
            Button(onClick = { player.play() }) {
                Text(text = "Play")
            }
            Button(onClick = { player.pause() }) {
                Text(text = "Pause")
            }
        }
    }
}