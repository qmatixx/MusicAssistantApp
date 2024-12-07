package com.zpi.musicassistant.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainActivity
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.composables.TriggerEditorModal
import com.zpi.musicassistant.settings.SettingsViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier,
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    userId: String
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var showDeletionPopup by remember { mutableStateOf(false) }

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
            var dupa by remember { mutableStateOf(false) }
            Button(
                onClick = { dupa = !dupa }
            ) {
                Text(text = "dupa")
            }
            if (dupa) {
                TriggerEditorModal(
                    titleLabel = "Add a Trigger",
                    initialTrigger = null,
                    onTriggerSelected = { dataType, comparisonType, threshold, ->
                        Log.d("MyTag", "Trigger selected: $dataType, $comparisonType, $threshold")
                    },
                    onDialogDismiss = { dupa = false }
                )
            }
            Spacer(modifier = Modifier.weight(1f))

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onError,
                    contentColor = MaterialTheme.colorScheme.error
                ),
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
                        showDeletionPopup = true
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

        if (showDeletionPopup) {
            AlertDialog(
                onDismissRequest = { showDeletionPopup = false },
                title = { Text(text = "Account Deleted") },
                text = { Text(text = "Your account and all the data have been deleted. Thank you for using our app!") },
                confirmButton = {
                    Button(onClick = {
                        settingsViewModel.deleteAccount(
                        userId = userId,
                        onSuccess = {
                            showConfirmationDialog = false
                            showDeletionPopup = true
                            (navController.context as MainActivity).clearCacheAndExit()
                        },
                        onError = { deleteError = it },
                    ) }) {
                        Text(text = "OK")
                    }
                }
            )
        }
    }
}
