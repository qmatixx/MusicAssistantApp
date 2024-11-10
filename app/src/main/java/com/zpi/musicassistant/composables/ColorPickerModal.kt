package com.zpi.musicassistant.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.zpi.musicassistant.R

@Composable
fun ColorPickerModal(
    initialColorHex: String,
    onColorSelected: (String) -> Unit,
    onDialogDismiss: () -> Unit
) {
    var selectedColor by remember { mutableStateOf(initialColorHex) }

    Dialog(onDismissRequest = { onDialogDismiss() }) {
        Surface(shape = RoundedCornerShape(10.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                ColorPicker(
                    initialColorHex = selectedColor,
                    onColorChange = {
                        selectedColor = it
                    }
                )
                // Row with Cancel and Select buttons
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

                    // Select button
                    TextButton(
                        modifier = Modifier.padding(10.dp),
                        onClick = {
                            onColorSelected(selectedColor)
                            onDialogDismiss()
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.text_select),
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

@Composable
fun ColorPicker(
    initialColorHex: String,
    onColorChange: (String) -> Unit
) {
    // Controller for color picker
    val controller = rememberColorPickerController()
    // State for color selected on color picker
    var newColor by remember { mutableStateOf(parseStringToColor(initialColorHex)) }

    // Variable to hold initial color
    var initialColor by remember { mutableStateOf(parseStringToColor(initialColorHex)) }
    LaunchedEffect(Unit) {
        initialColor = newColor
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.color_picker_title),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
        HsvColorPicker(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(10.dp),
            controller = controller,
            onColorChanged = { colorEnvelope: ColorEnvelope ->
                newColor = colorEnvelope.color
                onColorChange(newColor.toHex())
            },
            initialColor = newColor,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.text_current_color),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(initialColor)
                )
            }
            Spacer(modifier = Modifier.weight(0.1f))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.text_new_color),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(newColor)
                )
            }
        }
    }
}


// Function to convert string to color
fun parseStringToColor(colorString: String): Color {
    return Color(android.graphics.Color.parseColor(colorString))
}

// Function to convert color to HEX string
fun Color.toHex(): String {
    val alpha = (alpha * 255).toInt()
    val red = (red * 255).toInt()
    val green = (green * 255).toInt()
    val blue = (blue * 255).toInt()
    return String.format("#%02X%02X%02X%02X", alpha, red, green, blue)
}