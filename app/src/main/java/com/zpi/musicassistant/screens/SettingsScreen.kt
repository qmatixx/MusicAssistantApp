package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.TempCommunicator
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.settings.SettingsViewModel
import com.zpi.musicassistant.viewmodels.TestViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: SettingsViewModel,
    testViewModel: TestViewModel,
    userId: String
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopScreenBar(
                title = "Settings",
                navController = navController
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TempCommunicator(testViewModel)
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { showConfirmationDialog = true },
                modifier = Modifier
                    .padding(bottom = 32.dp)
            ) {
                Text(text = stringResource(R.string.settings_screen_delete_account))
            }

            deleteError?.let {
                Text(
                    text = "Error deleting account: $it",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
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
    }
}
