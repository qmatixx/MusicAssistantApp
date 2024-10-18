package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.zpi.musicassistant.settings.SettingsViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: SettingsViewModel,
    userId: String
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Settings")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text(text = "Go Back")
        }

        Button(onClick = { showConfirmationDialog = true }) {
            Text(text = "Delete Account")
        }

        if (showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmationDialog = false },
                title = { Text(text = "Confirm Account Deletion") },
                text = { Text(text = "Are you sure you want to delete your account? This action cannot be undone.") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteAccount(userId, {
                            navController.popBackStack()
                        }, {
                            deleteError = it
                        })
                        showConfirmationDialog = false
                    }) {
                        Text(text = "Delete")
                    }
                },
                dismissButton = {
                    Button(onClick = { showConfirmationDialog = false }) {
                        Text(text = "Cancel")
                    }
                }
            )
        }

        deleteError?.let {
            Text(text = "Error deleting account: $it", color = androidx.compose.ui.graphics.Color.Red)
        }
    }
}
