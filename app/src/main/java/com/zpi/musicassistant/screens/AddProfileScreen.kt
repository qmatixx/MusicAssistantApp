package com.zpi.musicassistant.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.ColorPickerModal
import com.zpi.musicassistant.composables.DividerWithText
import com.zpi.musicassistant.composables.IconPickerModal
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.composables.TriggerEditorModal
import com.zpi.musicassistant.data.TriggerUserData
import com.zpi.musicassistant.navigation.HomeScreen
import com.zpi.musicassistant.navigation.SurveyScreen
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.SurveyViewModel


@Composable
fun AddProfileScreen(
    modifier: Modifier,
    navController: NavHostController,
    surveyViewModel: SurveyViewModel,
    songsViewModel: SongsViewModel
) {

    val profileData by surveyViewModel.profileData.collectAsState()
//    val profileId by surveyViewModel.profileId.collectAsState()
    val triggerData by surveyViewModel.triggerData.collectAsState()
    val isTriggerAdded by surveyViewModel.isTriggerAdded.collectAsState()

    var showNameError by remember { mutableStateOf(false) }

    //TODO take max profile name length from backend
    val maxNameLength = 30
    // TODO replace with API call
    val icons = listOf(
        R.drawable.ic_bar, R.drawable.ic_bedtime, R.drawable.ic_bike, R.drawable.ic_book,
        R.drawable.ic_car, R.drawable.ic_coffee, R.drawable.ic_esport, R.drawable.ic_favorite,
        R.drawable.ic_fire, R.drawable.ic_flag, R.drawable.ic_flower, R.drawable.ic_headset,
        R.drawable.ic_lightbulb, R.drawable.ic_music, R.drawable.ic_rocket, R.drawable.ic_run,
        R.drawable.ic_spa, R.drawable.ic_star, R.drawable.ic_tennis, R.drawable.ic_umbrella,
        R.drawable.ic_volleyball, R.drawable.ic_yoga
    )

    Scaffold(
        topBar = {
            TopScreenBar(
                title = stringResource(R.string.add_profile_screen_title),
                navController = navController
            )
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
            BasicInfoForm(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                name = profileData.name,
                onNameChange = {
                    if (it.length <= maxNameLength)
                        surveyViewModel.updateName(it)
                    else
                        surveyViewModel.updateName(it.substring(0, maxNameLength))
                },
                color = profileData.color,
                onColorChange = { surveyViewModel.updateColor(it) },
                icons = icons,
                icon = profileData.icon,
                onIconChange = { surveyViewModel.updateIcon(it) },
                showNameError = showNameError
            )
            DividerWithText(
                text = stringResource(R.string.configuration_divider_text),
                paddingVertical = 10.dp
            )
            ConfigurationForm(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                initialSurveySwitch = profileData.isSurveyEnabled,
                onSurveySwitchChange = { surveyViewModel.updateSurveyEnabled(it) },
                isTriggerAdded = isTriggerAdded,
                onTriggerAdded = { triggerUserData ->
                    surveyViewModel.updateTriggerAdded(true)
                    surveyViewModel.updateTriggerUserData(triggerUserData)
                },
                currentTriggerUserData = triggerData
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 50.dp),
                onClick = {
                    if (profileData.name.isBlank()) {
                        showNameError = true
                    } else {
                        showNameError = false
                        if (profileData.isSurveyEnabled) {
                            navController.navigate(SurveyScreen)
                        } else {
                            surveyViewModel.createProfile()
//                            profileId?.let { songsViewModel.fetchRecommendationsForNewProfile(it) }
                            navController.navigate(HomeScreen) {
                                popUpTo(HomeScreen) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            ) {
                Text(
                    text = if (profileData.isSurveyEnabled)
                        stringResource(R.string.text_take_a_survey)
                    else stringResource(R.string.text_finish)
                )
            }
        }
    }
}

@Composable
fun BasicInfoForm(
    modifier: Modifier,
    name: String,
    onNameChange: (String) -> Unit,
    color: String,
    onColorChange: (String) -> Unit,
    icons: List<Int>,
    icon: Int,
    onIconChange: (Int) -> Unit,
    showNameError: Boolean
) {
    var showColorPickerDialog by remember { mutableStateOf(false) }
    var showIconPickerDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // Profile name
        Text(
            text = stringResource(R.string.text_name),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            placeholder = {
                Text(text = stringResource(R.string.text_field_profile_name_placeholder))
            },
            singleLine = true,
            supportingText = {
                if (showNameError) {
                    Text(
                        text = stringResource(R.string.error_empty_name),
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(text = "")
                }
            }
        )
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        ) {
            // Profile color
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.text_color),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .background(Color(android.graphics.Color.parseColor(color)))
                        .clickable { showColorPickerDialog = true }
                )
                if (showColorPickerDialog) {
                    ColorPickerModal(
                        initialColorHex = color,
                        onColorSelected = onColorChange,
                        onDialogDismiss = { showColorPickerDialog = false }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Profile icon
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.text_icon),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { showIconPickerDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = icon),
                        contentDescription = "Profile icon",
                        modifier = Modifier.fillMaxSize(0.8f),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                }
                if (showIconPickerDialog) {
                    IconPickerModal(
                        icons = icons,
                        initialIcon = icon,
                        onIconSelected = onIconChange,
                        onDialogDismiss = { showIconPickerDialog = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationForm(
    modifier: Modifier,
    initialSurveySwitch: Boolean,
    onSurveySwitchChange: (Boolean) -> Unit,
    isTriggerAdded: Boolean,
    onTriggerAdded: (TriggerUserData) -> Unit,
    currentTriggerUserData: TriggerUserData
) {
    var surveyChecked by remember { mutableStateOf(initialSurveySwitch) }
    var showTriggerDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // Survey switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.text_adjust_profile_survey),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = surveyChecked,
                onCheckedChange = {
                    if (!it) {
                        // Show alert dialog if survey is being switched off
                        showAlertDialog = true
                    } else {
                        // Switch survey on without showing alert dialog
                        surveyChecked = true
                        onSurveySwitchChange(true)
                    }
                }
            )
        }
        // Trigger add card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clickable { showTriggerDialog = true },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.text_add_trigger_wearable),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            if (isTriggerAdded) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle),
                    contentDescription = "Check circle icon",
                    modifier = Modifier.size(30.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = "Arrow right icon",
                    modifier = Modifier.size(35.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showTriggerDialog) {
            TriggerEditorModal(
                titleLabel = stringResource(R.string.text_add_trigger_wearable),
                initialTrigger = currentTriggerUserData,
                onTriggerSaved = { onTriggerAdded(it) },
                onDialogDismiss = { showTriggerDialog = false }
            )
        }

        if (showAlertDialog) {
            BasicAlertDialog(onDismissRequest = { showAlertDialog = false }) {
                Surface(shape = RoundedCornerShape(10.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_warning),
                            contentDescription = "Warning icon",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(R.string.alert_dialog_title_disable_survey),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.alert_dialog_content_disable_survey)
                        )
                        // Row with decision buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            // Confirm button
                            TextButton(
                                modifier = Modifier.padding(10.dp),
                                onClick = {
                                    surveyChecked = false
                                    onSurveySwitchChange(false)
                                    showAlertDialog = false
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.text_yes),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                            // Cancel button
                            TextButton(
                                modifier = Modifier.padding(10.dp),
                                onClick = { showAlertDialog = false }
                            ) {
                                Text(
                                    text = stringResource(R.string.text_no),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}