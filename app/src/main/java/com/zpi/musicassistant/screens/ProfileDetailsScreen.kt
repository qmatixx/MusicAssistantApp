package com.zpi.musicassistant.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.DividerWithText
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.composables.TriggerEditorModal
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.data.TriggerUserData
import com.zpi.musicassistant.data.WearProfile
import com.zpi.musicassistant.viewmodels.SurveyViewModel
import com.zpi.musicassistant.navigation.SurveyScreen
import com.zpi.musicassistant.viewmodels.TriggersViewModel

@Composable
fun ProfileDetailsScreen(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: MainViewModel,
    profileId: String,
    surveyViewModel: SurveyViewModel,
    triggersViewModel: TriggersViewModel,
) {
    val profiles by viewModel.profiles.collectAsState()
    val profile = profiles.find { it.id == profileId }
    val profileData by surveyViewModel.profileData.collectAsState()

    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var isDeletingProfile by remember { mutableStateOf(false) }

    val triggers = triggersViewModel.triggerSettings.collectAsState()
    val currentTrigger = triggers.value.find { it.assignedProfile.id == profileId }
    val currentTriggerUserData = currentTrigger?.let {
        TriggerUserData(
            dataType = it.dataType,
            threshold = it.threshold,
            comparisonType = it.comparisonType
        )
    } ?: TriggerUserData()
    var showTriggerDialog by remember { mutableStateOf(false) }

    var showNameError by remember { mutableStateOf(false) }

    val icons = listOf(
        R.drawable.ic_bar, R.drawable.ic_bedtime, R.drawable.ic_bike, R.drawable.ic_book,
        R.drawable.ic_car, R.drawable.ic_coffee, R.drawable.ic_esport, R.drawable.ic_favorite,
        R.drawable.ic_fire, R.drawable.ic_flag, R.drawable.ic_flower, R.drawable.ic_headset,
        R.drawable.ic_lightbulb, R.drawable.ic_music, R.drawable.ic_rocket, R.drawable.ic_run,
        R.drawable.ic_spa, R.drawable.ic_star, R.drawable.ic_tennis, R.drawable.ic_umbrella,
        R.drawable.ic_volleyball, R.drawable.ic_yoga
    )

    if (isDeletingProfile) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
        return
    }

    LaunchedEffect(profile) {
        Log.d("ProfileDetailsScreen", "ProfileId: $profileId")
        profile?.let {
            surveyViewModel.initializeProfile(it)
        }
    }

    BackHandler {
        showNameError = profileData.name.isBlank()
        if (!showNameError){
            profile?.let {
                surveyViewModel.updateProfile()
            }
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            if (profile != null) {
                TopScreenBar(
                    title = profile.name,
                    navController = navController,
                    preAction = {
                        showNameError = profileData.name.isBlank()
                    },
                    action = {
                        surveyViewModel.updateProfile()
                    },
                    condition = showNameError
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            DividerWithText(
                text = stringResource(R.string.basic_information_divider_text),
                paddingVertical = 10.dp
            )
            if (profile != null) {
                BasicInfoForm(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    name = profileData.name,
                    onNameChange = { surveyViewModel.updateName(it) },
                    color = profileData.color,
                    onColorChange = { surveyViewModel.updateColor(it) },
                    icons = icons,
                    icon = profileData.icon,
                    onIconChange = { surveyViewModel.updateIcon(it) },
                    showNameError = showNameError
                )
            }
            DividerWithText(
                text = stringResource(R.string.profile_adjustment_divider_text),
                paddingVertical = 10.dp
            )
            // Survey adjustment
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clickable {
                        navController.navigate(SurveyScreen)
                        surveyViewModel.updateFromAddProfileScreen(false)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.text_adjust_profile_survey),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = "Arrow right icon",
                    modifier = Modifier.size(35.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            // Trigger add card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clickable { showTriggerDialog = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if(currentTrigger != null) {
                        stringResource(R.string.text_edit_trigger_wearable)
                    } else {
                        stringResource(R.string.text_add_trigger_wearable)
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = "Arrow right icon",
                    modifier = Modifier.size(35.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (showTriggerDialog) {
                TriggerEditorModal(
                    titleLabel = if(currentTrigger != null) {
                        stringResource(R.string.text_edit_trigger_wearable)
                    } else {
                        stringResource(R.string.text_add_trigger_wearable)
                    },
                    initialTrigger = currentTriggerUserData,
                    onTriggerSaved = { newTriggerUserData ->
                        if (currentTrigger != null) {
                            val updatedTrigger = currentTrigger.copy(
                                dataType = newTriggerUserData.dataType,
                                threshold = newTriggerUserData.threshold!!,
                                comparisonType = newTriggerUserData.comparisonType
                            )
                            triggersViewModel.updateTrigger(updatedTrigger)
                        } else {
                            val newTrigger = TriggerSettings(
                                id = profileId,
                                dataType = newTriggerUserData.dataType,
                                threshold = newTriggerUserData.threshold!!,
                                comparisonType = newTriggerUserData.comparisonType,
                                priorityLevel = triggers.value.size + 1,
                                assignedProfile = WearProfile(
                                    id = profileId,
                                    name = profileData.name
                                )
                            )
                            triggersViewModel.addTrigger(newTrigger)
                        }
                    },
                    onDialogDismiss = { showTriggerDialog = false }
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            // Delete trigger button
            if (currentTrigger != null) {
                Button(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onError,
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        triggersViewModel.deleteTrigger(currentTrigger)
                    }
                ) {
                    Text(text = "Delete trigger")
                }
            }
            // Delete profile button
            Button(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onError,
                    contentColor = MaterialTheme.colorScheme.error
                ),
                onClick = {
                    showDeleteConfirmation = true
                }
            ) {
                Text(text = stringResource(R.string.text_delete_profile))
            }

            if (showDeleteConfirmation) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmation = false },
                    title = { Text(text = stringResource(R.string.confirmation)) },
                    text = { Text(text = stringResource(R.string.confirm_delete_profile)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteConfirmation = false
                                isDeletingProfile = true
                                viewModel.deleteProfile(profileId)
                            }
                        ) {
                            Text(text = stringResource(R.string.confirm))
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { showDeleteConfirmation = false }
                        ) {
                            Text(text = stringResource(R.string.cancel))
                        }
                    }
                )
            }
        }
    }
}

//@Composable
//fun ProfileBasicInfo(modifier: Modifier, profile: ProfileHomeScreen) {
//    Column(
//        modifier = modifier,
//        verticalArrangement = Arrangement.spacedBy(30.dp)
//    ) {
//        // Name
//        Row(
//            modifier = Modifier
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically,
//        ) {
//            Text(
//                text = "Name",
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            Spacer(modifier = Modifier.weight(1f))
//            Text(text = profile.name)
//        }
//        // Icon
//        Row(
//            modifier = Modifier
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically,
//        ) {
//            Text(
//                text = "Icon",
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            Spacer(modifier = Modifier.weight(1f))
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth(0.2f)
//                    .aspectRatio(1f)
//                    .clip(RoundedCornerShape(10.dp))
//                    .border(
//                        width = 1.dp,
//                        color = MaterialTheme.colorScheme.primary,
//                        shape = RoundedCornerShape(10.dp)
//                    ),
//                //.clickable { showIconPickerDialog = true },
//                contentAlignment = Alignment.Center
//            ) {
//                Image(
//                    painter = painterResource(id = profile.icon),
//                    contentDescription = "Profile icon",
//                    modifier = Modifier.fillMaxSize(0.8f),
//                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
//                )
//            }
//        }
//
//        // Profile color
//        Row(
//            modifier = Modifier
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = stringResource(R.string.text_color),
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            Spacer(modifier = Modifier.weight(1f))
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth(0.2f)
//                    .aspectRatio(2f)
//                    .clip(RoundedCornerShape(10.dp))
//                    .border(
//                        width = 1.dp,
//                        color = MaterialTheme.colorScheme.primary,
//                        shape = RoundedCornerShape(10.dp)
//                    )
//                    .background(Color(android.graphics.Color.parseColor(profile.color)))
//                    // .clickable { showColorPickerDialog = true }
//            )
//        }
//
//        // Profile trigger
//        Row(
//            modifier = Modifier
//                .fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = stringResource(R.string.text_trigger),
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            // TODO implement trigger display
//        }
//    }
//}