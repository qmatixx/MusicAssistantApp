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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import com.zpi.musicassistant.MainViewModel
import com.zpi.musicassistant.R
import com.zpi.musicassistant.composables.ColorPickerModal
import com.zpi.musicassistant.composables.DividerWithText
import com.zpi.musicassistant.composables.IconPickerModal
import com.zpi.musicassistant.composables.TopScreenBar
import com.zpi.musicassistant.navigation.HomeScreen
import com.zpi.musicassistant.navigation.SurveyScreen


@Composable
fun AddProfileScreen(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: MainViewModel
) {
    // Profile data
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("#FFFFFF") }
    var icon by remember { mutableIntStateOf(R.drawable.ic_music) }
    var surveySwitch by remember { mutableStateOf(true) }
    var trigger by remember { mutableStateOf("") }
    var triggerSwitch by remember { mutableStateOf(false) }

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
            DividerWithText(text = "Basic information", paddingVertical = 10.dp)
            BasicInfoForm(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                name = name,
                onNameChange = { name = it },
                color = color,
                onColorChange = { color = it },
                icons = icons,
                icon = icon,
                onIconChange = { icon = it }
            )
            DividerWithText(text = "Configuration", paddingVertical = 10.dp)
            ConfigurationForm(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                initialSurveySwitch = surveySwitch,
                onSurveySwitchChange = { surveySwitch = it },
                initialTriggerSwitch = triggerSwitch,
                onTriggerSwitchChange = { triggerSwitch = it }
            )
            Button(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 50.dp),
                onClick = {
                    if (surveySwitch) {
                        navController.navigate(SurveyScreen)
                    } else {
                        navController.navigate(HomeScreen) {
                            popUpTo(HomeScreen) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            ) {
                Text(text = if (surveySwitch) "Continue" else "Add")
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
    onIconChange: (Int) -> Unit
) {
    var showColorPickerDialog by remember { mutableStateOf(false) }
    var showIconPickerDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // Profile name
        Text(
            text = "Name",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text(text = "Enter profile name...") },
        )
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        ) {
            // Profile color
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Color",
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
                    text = "Icon",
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
    initialTriggerSwitch: Boolean,
    onTriggerSwitchChange: (Boolean) -> Unit
) {
    var surveyChecked by remember { mutableStateOf(initialSurveySwitch) }
    var triggerChecked by remember { mutableStateOf(initialTriggerSwitch) }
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
                text = "Adjust your profile with short survey",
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
        // Trigger switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add a trigger for your wearable",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = triggerChecked,
                onCheckedChange = {
                    triggerChecked = it
                    onTriggerSwitchChange(it)
                }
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
                            text = "Disable survey",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Disabling the survey may result in less accurate " +
                                    "recommendations and slower profile adjustment. " +
                                    "Are you sure you want to proceed?"
                        )
                        // Row with decision buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            // Cancel button
                            TextButton(
                                modifier = Modifier.padding(10.dp),
                                onClick = { showAlertDialog = false }
                            ) {
                                Text(
                                    text = "No",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }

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
                                    text = "Yes",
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