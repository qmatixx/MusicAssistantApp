package com.zpi.musicassistant.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.zpi.musicassistant.R
import com.zpi.musicassistant.data.TriggerComparisonType
import com.zpi.musicassistant.data.TriggerDataType
import com.zpi.musicassistant.data.TriggerUserData

@Composable
fun TriggerEditorModal(
    titleLabel: String,
    initialTrigger: TriggerUserData,
    onTriggerSaved: (TriggerUserData) -> Unit,
    onDialogDismiss: () -> Unit,
) {
    val displayDataTypes = TriggerDataType.getDisplayNames()
    val displayComparisonTypes = TriggerComparisonType.getDisplayNames()

    var dataType by remember { mutableStateOf(
        if (initialTrigger.dataType.isEmpty()) ""
        else TriggerDataType.fromKey(initialTrigger.dataType)?.displayName ?: ""
    ) }
    var comparisonType by remember { mutableStateOf(
        if (initialTrigger.comparisonType.isEmpty()) ""
        else TriggerComparisonType.fromKey(initialTrigger.comparisonType)?.displayName ?: ""
    ) }
    var threshold by remember {
        mutableStateOf(initialTrigger.threshold?.toInt()?.toString() ?: "")
    }

    var thresholdError by remember { mutableStateOf(false) }
    var dataTypeError by remember { mutableStateOf(false) }
    var comparisonTypeError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { onDialogDismiss() }) {
        Surface(shape = RoundedCornerShape(10.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Dialog title
                Text(
                    text = titleLabel,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 20.dp)
                )
                // Dropdown for trigger type (dataType)
                Text(
                    text = "Metric",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                TriggerEditorDropdown(
                    isError = dataTypeError,
                    selectedItem = dataType,
                    onItemSelected = { dataType = it },
                    items = displayDataTypes
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row {
                    Column(modifier = Modifier.weight(1f)) {
                        // Dropdown for comparison type
                        Text(
                            text = "Condition",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        TriggerEditorDropdown(
                            isError = comparisonTypeError,
                            selectedItem = comparisonType,
                            onItemSelected = { comparisonType = it },
                            items = displayComparisonTypes
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    // Input for threshold
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Threshold",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        OutlinedTextField(
                            value = threshold,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty()) {
                                    threshold = newValue
                                } else {
                                    // Validate numeric input
                                    val validInput = newValue.toIntOrNull()
                                    if (validInput != null && newValue.length <= 3) {
                                        threshold = newValue // Update threshold if input is valid
                                    }
                                }
                            },
                            isError = thresholdError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                if (dataTypeError || comparisonTypeError || thresholdError) {
                    Text(
                        text = "Fill all the fields to save a trigger",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 5.dp)
                    )
                }
                // Cancel and Save buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Cancel button
                    TextButton(
                        modifier = Modifier.padding(10.dp),
                        onClick = { onDialogDismiss() }
                    ) {
                        Text(
                            text = stringResource(R.string.text_cancel),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }

                    // Save button
                    TextButton(
                        modifier = Modifier.padding(10.dp),
                        onClick = {
                            // Validate input
                            dataTypeError = dataType.isEmpty()
                            comparisonTypeError = comparisonType.isEmpty()
                            thresholdError = threshold.isEmpty()

                            if (!dataTypeError && !comparisonTypeError && !thresholdError) {
                                val triggerUserData = TriggerUserData(
                                    dataType = TriggerDataType
                                        .fromDisplayName(dataType)!!.key,
                                    threshold = threshold.toDouble(),
                                    comparisonType = TriggerComparisonType
                                        .fromDisplayName(comparisonType)!!.key
                                )
                                onTriggerSaved(triggerUserData)
                                onDialogDismiss()
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.text_save),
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TriggerEditorDropdown(
    isError: Boolean,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    items: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedItem,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                if (expanded) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_drop_up),
                        contentDescription = "Arrow up"
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_drop_down),
                        contentDescription = "Arrow down"
                    )
                }
            },
            isError = isError,
            modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    },
                    text = { Text(item) }
                )
            }
        }
    }
}