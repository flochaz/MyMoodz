package com.jcube.mymoodz.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jcube.mymoodz.model.Mood
import com.jcube.mymoodz.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodEntrySheet(
    viewModel: MoodViewModel,
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val selectedEmoji by viewModel.selectedEmoji.collectAsState()
    val selectedColor by viewModel.selectedColor.collectAsState()
    val selectedInfluences by viewModel.selectedInfluences.collectAsState()

    var note by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.selectEmoji(null)
            note = ""
            onDismiss()
        },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "How are you feeling?",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = selectedColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            MoodGridSheet(
                selectedEmoji = selectedEmoji,
                moods = Mood.ALL,
                onMoodSelected = { viewModel.selectEmoji(it.ifEmpty { null }) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "What influenced your mood?",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            InfluenceSelector(
                selectedIds = selectedInfluences,
                onToggle = { viewModel.toggleInfluence(it) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            NoteInputCompact(
                note = note,
                onNoteChange = { note = it },
                selectedEmoji = selectedEmoji
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    viewModel.saveMood(note)
                    note = ""
                    onDismiss()
                },
                enabled = selectedEmoji != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedEmoji != null) selectedColor
                    else Color.Gray.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = "Save Mood",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodGridSheet(
    selectedEmoji: String?,
    moods: List<Mood>,
    onMoodSelected: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        moods.forEach { mood ->
            val isSelected = selectedEmoji == mood.emoji
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .size(58.dp)
                    .background(
                        mood.color.copy(alpha = if (isSelected) 0.3f else 0.1f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onMoodSelected(if (isSelected) "" else mood.emoji) }
            ) {
                Text(text = mood.emoji, fontSize = 20.sp)
                Text(
                    text = mood.label,
                    fontSize = 9.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) mood.color else Color.Gray,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun NoteInputCompact(
    note: String,
    onNoteChange: (String) -> Unit,
    selectedEmoji: String?
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused && selectedEmoji != null) {
            Mood.colorForEmoji(selectedEmoji).copy(alpha = 0.8f)
        } else {
            Color.Gray.copy(alpha = 0.4f)
        },
        label = "borderColor"
    )

    val shape = RoundedCornerShape(10.dp)

    BasicTextField(
        value = note,
        onValueChange = onNoteChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp, max = 100.dp)
            .background(Color(0xFFF5F5F5), shape)
            .border(1.dp, borderColor, shape)
            .padding(10.dp)
            .onFocusChanged { isFocused = it.isFocused },
        textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF333333)),
        cursorBrush = SolidColor(Mood.colorForEmoji(selectedEmoji ?: "")),
        decorationBox = { innerTextField ->
            if (note.isEmpty()) {
                Text("Add a short note (optional)", color = Color.Gray, fontSize = 14.sp)
            }
            innerTextField()
        }
    )
}
