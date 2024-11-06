package com.zpi.musicassistant.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.zpi.musicassistant.R

@Composable
fun IconPickerModal(
    icons: List<Int>,
    initialIcon: Int,
    columns: Int = 3,
    onIconSelected: (Int) -> Unit,
    onDialogDismiss: () -> Unit
) {
    var selectedIcon by remember { mutableIntStateOf(initialIcon) }

    Dialog(onDismissRequest = { onDialogDismiss() }) {
        Surface(shape = RoundedCornerShape(10.dp)) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.icon_picker_title),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.weight(1f)
                ) {
                    items(icons) { icon ->
                        Image(
                            painter = painterResource(id = icon),
                            contentDescription = "Selectable icon",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                // Highlight selected icon
                                .border(
                                    width = if (selectedIcon == icon) 3.dp else 0.dp,
                                    color = if (selectedIcon == icon)
                                        MaterialTheme.colorScheme.primary
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(10.dp)
                                // Change opacity of other icons
                                .graphicsLayer {
                                    alpha = if (selectedIcon == icon) 1f else 0.5f
                                }
                                .clickable {
                                    selectedIcon = icon
                                    onIconSelected(icon)
                                    onDialogDismiss()
                                },
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                // Cancel button
                TextButton(
                    modifier = Modifier.padding(top = 10.dp),
                    onClick = { onDialogDismiss() }
                ) {
                    Text(
                        text = stringResource(R.string.text_cancel),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}