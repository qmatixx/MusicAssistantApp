package com.zpi.musicassistant.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.dialog.Alert
import com.zpi.musicassistant.R
import com.zpi.musicassistant.data.TriggerDataType
import com.zpi.musicassistant.data.TriggerEvent

@Composable
fun TriggerDialog(
    triggerEvent: TriggerEvent,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Alert(
        icon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_sensor_on),
                contentDescription = "Sensors on",
                modifier = Modifier.size(24.dp).wrapContentSize(align = Alignment.Center),
                tint = MaterialTheme.colors.onSurface
            )
        },
        title = { Text(text = "Event detected", textAlign = TextAlign.Center) },
        negativeButton = {
            Button(
                colors = ButtonDefaults.secondaryButtonColors(),
                onClick = onDismiss
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Close",
                    tint = MaterialTheme.colors.onSurface
                )
            }
        },
        positiveButton = {
            Button(
                colors = ButtonDefaults.primaryButtonColors(
                    backgroundColor = MaterialTheme.colors.primaryVariant
                ),
                onClick = onConfirm
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = "Check",
                    tint = MaterialTheme.colors.onSurface
                )
            }
        },
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 24.dp, bottom = 32.dp),
    ) {
        Text(
            text = "${TriggerDataType.fromKey(triggerEvent.trigger.dataType)!!.displayName} " +
                    "of ${triggerEvent.eventValue.toInt()} detected. " +
                    "Switch current profile to ${triggerEvent.trigger.assignedProfile.name}?",
            textAlign = TextAlign.Center
        )
    }
}