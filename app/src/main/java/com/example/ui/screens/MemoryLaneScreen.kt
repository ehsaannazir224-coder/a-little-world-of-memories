package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.MemoryEntryEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.TagPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold

@Composable
fun MemoryLaneScreen(
    memories: List<MemoryEntryEntity>,
    onAddSlot: () -> Unit,
    onSaveMemory: (MemoryEntryEntity) -> Unit,
    onDeleteMemory: (Int) -> Unit
) {
    var editingEntry by remember { mutableStateOf<MemoryEntryEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 76.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    TagPill(text = "Editable Timeline", accent = SoftPink)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Memory Lane",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Blank placeholders ready for your own real dates, matches, and moments. No invented stories — only what you choose to write.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = CircleShape,
                        color = WarmGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onAddSlot)
                            .testTag("add_memory_slot_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Add Blank Memory Slot",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmGold
                            )
                        }
                    }
                }
            }

            if (memories.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timeline,
                                contentDescription = null,
                                tint = SoftPink,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Your timeline is ready",
                                style = MaterialTheme.typography.titleMedium,
                                color = MoonlightText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap 'Add Blank Memory Slot' above to save your own real memories.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(memories, key = { _, item -> item.id }) { index, entry ->
                    MemoryTimelineRow(
                        index = index + 1,
                        entry = entry,
                        isLast = index == memories.lastIndex,
                        onEdit = { editingEntry = entry },
                        onDelete = { onDeleteMemory(entry.id) }
                    )
                }
            }
        }
    }

    editingEntry?.let { entry ->
        EditMemoryDialog(
            entry = entry,
            onDismiss = { editingEntry = null },
            onSave = { updated ->
                onSaveMemory(updated)
                editingEntry = null
            }
        )
    }
}

@Composable
private fun MemoryTimelineRow(
    index: Int,
    entry: MemoryEntryEntity,
    isLast: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isEmpty = entry.dateLabel.isBlank() && entry.title.isBlank() && entry.description.isBlank()

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        // Timeline spine dot & vertical line
        Column(
            modifier = Modifier
                .width(28.dp)
                .padding(top = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(if (isEmpty) LavenderGlow.copy(alpha = 0.45f) else WarmGold, CircleShape)
            )
            if (!isLast) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(104.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(GlassBorder, LavenderGlow.copy(alpha = 0.12f))
                            )
                        )
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        GlassCard(
            modifier = Modifier
                .weight(1f)
                .testTag("memory_slot_$index"),
            highlighted = !isEmpty,
            onClick = onEdit
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagPill(
                    text = if (entry.dateLabel.isNotBlank()) entry.dateLabel else "Memory #${index.toString().padStart(2, '0')} • Add date",
                    accent = if (entry.dateLabel.isNotBlank()) WarmGold else LavenderGlow
                )
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_memory_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit memory slot $index",
                            tint = LavenderGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_memory_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete memory slot $index",
                            tint = MistText.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (entry.title.isNotBlank()) entry.title else "Tap to write a memory title...",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontStyle = if (entry.title.isBlank()) FontStyle.Italic else FontStyle.Normal
                ),
                color = if (entry.title.isNotBlank()) MoonlightText else MistText.copy(alpha = 0.72f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (entry.description.isNotBlank()) entry.description else "Editable space for what happened, a funny quote, or a small detail you never want to forget.",
                style = MaterialTheme.typography.bodySmall,
                color = if (entry.description.isNotBlank()) MistText else MistText.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun EditMemoryDialog(
    entry: MemoryEntryEntity,
    onDismiss: () -> Unit,
    onSave: (MemoryEntryEntity) -> Unit
) {
    var dateText by remember { mutableStateOf(entry.dateLabel) }
    var titleText by remember { mutableStateOf(entry.title) }
    var descText by remember { mutableStateOf(entry.description) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = WarmGold,
        unfocusedBorderColor = GlassBorder,
        focusedTextColor = MoonlightText,
        unfocusedTextColor = MoonlightText,
        focusedLabelColor = WarmGold,
        unfocusedLabelColor = MistText,
        cursorColor = WarmGold
    )

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            highlighted = true
        ) {
            Text(
                text = "Edit Memory Placeholder",
                style = MaterialTheme.typography.headlineMedium,
                color = WarmGold
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = dateText,
                onValueChange = { dateText = it },
                label = { Text("Date (e.g., 14 Oct)") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_date_input")
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Title") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_title_input")
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = descText,
                onValueChange = { descText = it },
                label = { Text("Personal experience or note") },
                minLines = 3,
                maxLines = 6,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_description_input")
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = MistText)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            entry.copy(
                                dateLabel = dateText.trim(),
                                title = titleText.trim(),
                                description = descText.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmGold,
                        contentColor = DeepNavy
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("save_memory_button")
                ) {
                    Text("Save Memory")
                }
            }
        }
    }
}
