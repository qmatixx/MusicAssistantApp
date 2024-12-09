package com.zpi.musicassistant.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zpi.musicassistant.data.TriggerSettings

@Composable
fun DraggableTriggerList(
    triggers: List<TriggerSettings>,
    onTriggersUpdated: (List<TriggerSettings>) -> Unit
) {
//    val dragDropState = rememberDragDropState { fromIndex, toIndex ->
//        val updatedList = triggers.toMutableList().apply {
//            add(toIndex, removeAt(fromIndex))
//        }.mapIndexed { index, trigger ->
//            trigger.copy(priorityLevel = index + 1) // Update priority levels
//        }
//        onTriggersUpdated(updatedList)
//    }
//
//    LazyColumn(
//        state = dragDropState.listState
//    ) {
//        itemsIndexed(triggers) { index, trigger ->
//            DraggableItem(
//                dragDropState = dragDropState,
//                index = index,
//                modifier = Modifier.draggableItemModifier(index),
//                content = {
//                    TriggerItemContent(trigger)
//                }
//            )
//        }
//    }
}

@Composable
private fun TriggerCard(trigger: TriggerSettings) {
    Box(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
        Text(text = trigger.dataType)
    }
//    Card {
//
//    }
}