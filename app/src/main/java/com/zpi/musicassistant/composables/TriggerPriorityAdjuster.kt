package com.zpi.musicassistant.composables

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zpi.musicassistant.R
import com.zpi.musicassistant.data.TriggerComparisonType
import com.zpi.musicassistant.data.TriggerDataType
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.data.WearProfile

@SuppressLint("MutableCollectionMutableState")
@Composable
fun TriggerPriorityAdjuster(
    initialTriggers: List<TriggerSettings>,
    onTriggersPriorityUpdated: (List<TriggerSettings>) -> Unit
) {
    val triggersState = remember {
        mutableStateOf(initialTriggers.sortedBy { it.priorityLevel }.toMutableList())
    }
    var isPriorityChanged by remember { mutableStateOf(false) }

    var showInfoDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Trigger priority section title
            Text(
                text = stringResource(R.string.text_trigger_priority),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            // Icon button for dialog with info about trigger priority
            IconButton(onClick = { showInfoDialog = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.info),
                    contentDescription = "Info",
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(triggersState.value) { index, trigger ->
                TriggerCard(
                    trigger = trigger,
                    onUpClicked = {
                        if (index > 0) {
                            triggersState.value = triggersState.value.toMutableList().apply {
                                swapIndexesAndPriority(index, index - 1)
                            }
                            isPriorityChanged = true
                        }
                    },
                    onDownClicked = {
                        if (index < triggersState.value.lastIndex) {
                            triggersState.value = triggersState.value.toMutableList().apply {
                                swapIndexesAndPriority(index, index + 1)
                            }
                            isPriorityChanged = true
                        }
                    },
                    isFirst = index == 0,
                    isLast = index == triggersState.value.lastIndex
                )
            }
        }
        Button(
            onClick = {
                onTriggersPriorityUpdated(triggersState.value)
                isPriorityChanged = false
            },
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .align(Alignment.CenterHorizontally),
            enabled = isPriorityChanged
        ) {
            Text(text = stringResource(R.string.text_save))
        }
    }
    if (showInfoDialog) {
        TriggerInfoDialog(onDialogDismiss = { showInfoDialog = false })
    }
}

@Composable
private fun TriggerCard(
    trigger: TriggerSettings,
    onUpClicked: () -> Unit,
    onDownClicked: () -> Unit,
    isFirst: Boolean,
    isLast: Boolean
) {
    val triggerDataType = TriggerDataType.fromKey(trigger.dataType)?.displayName ?: ""
    val triggerComparisonType = TriggerComparisonType
        .fromKey(trigger.comparisonType)?.displayName ?: ""
    val triggerThreshold = trigger.threshold.toInt().toString()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = trigger.assignedProfile.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.size(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = triggerDataType,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = " $triggerComparisonType $triggerThreshold",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            if (!isFirst) {
                Button(onClick = { onUpClicked() }) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_up),
                        contentDescription = "Arrow Up",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (!isFirst && !isLast) {
                Spacer(modifier = Modifier.size(5.dp))
            }
            if (!isLast) {
                Button(onClick = { onDownClicked() }) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_down),
                        contentDescription = "Arrow Down",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TriggerInfoDialog(onDialogDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDialogDismiss) {
        Surface(shape = RoundedCornerShape(10.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.info),
                    contentDescription = "Info",
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(30.dp)
                )
                Text(text = stringResource(R.string.text_trigger_priority_info))
                Spacer(modifier = Modifier.height(20.dp))
                // Dismiss button
                TextButton(
                    modifier = Modifier.padding(10.dp),
                    onClick = { onDialogDismiss() }
                ) {
                    Text(
                        text = stringResource(R.string.text_dismiss),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun TriggerCardPreview() {
    val mockTrigger = TriggerSettings(
        id = "1",
        dataType = TriggerDataType.HEART_RATE_BPM.key,
        threshold = 60.0,
        comparisonType = TriggerComparisonType.GREATER_THAN_OR_EQUAL.key,
        priorityLevel = 1,
        assignedProfile = WearProfile("1", "Chill Vibes")
    )
    TriggerCard(
        trigger = mockTrigger,
        onUpClicked = {},
        onDownClicked = {},
        isFirst = false,
        isLast = false
    )
}

private fun MutableList<TriggerSettings>.swapIndexesAndPriority(index1: Int, index2: Int) {
    val item1 = this[index1].copy()
    val item2 = this[index2].copy()
    this[index1] = item2.copy(priorityLevel = item1.priorityLevel)
    this[index2] = item1.copy(priorityLevel = item2.priorityLevel)
}