package com.example.myapplication.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.*
import com.example.myapplication.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotesScreen(viewModel: NotesViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    val notes by viewModel.notes.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val currentMood by viewModel.currentDayMood.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(AccentPastel.copy(alpha = 0.15f), BackgroundBeige)
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = PrimaryPastel,
                    contentColor = TextDarkGray,
                    shape = RoundedCornerShape(20.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Default.Add, "Add Note", modifier = Modifier.size(30.dp))
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Ruang Catat ✨",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDarkGray
                )
                Text(
                    text = "Tumpahin semua ide & tugasmu di sini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextLightGray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Empathy Banner (Mood Integrated)
                if (currentMood != null && currentMood!! <= 2) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftPink.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("☁️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Mood kamu lagi kurang oke ya? Istirahat dulu yuk, ngerjain tugasnya pelan-pelan aja. ❤️",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDarkGray,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Custom Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TabPill(
                        label = "Catatan 📝",
                        isSelected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    TabPill(
                        label = "Tugas 🎯",
                        isSelected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                val currentList = if (selectedTab == 0) notes else tasks
                
                if (currentList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(bottom = 100.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (selectedTab == 0) "📒" else "✅", fontSize = 60.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (selectedTab == 0) "Belum ada catatan.\nYuk, tulis sesuatu!" else "Semua tugas beres!\nKamu hebat! ✨",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLightGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(currentList, key = { it.id }) { item ->
                            NoteTaskCardCute(
                                item = item,
                                onToggle = { viewModel.toggleTaskCompletion(item) },
                                onDelete = { viewModel.deleteItem(item) }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AddNoteDialogCute(
                onDismiss = { showAddDialog = false },
                onConfirm = { title, content, type, date ->
                    viewModel.addNoteTask(title, content, type, date, currentMood)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun TabPill(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) AccentPastel.copy(alpha = 0.4f) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) TextDarkGray else TextLightGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
fun NoteTaskCardCute(item: NoteTaskEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.type == NoteType.TASK) {
                IconButton(onClick = onToggle, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (item.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = "Toggle",
                        tint = if (item.isCompleted) SoftGreen else PrimaryPastel,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentPastel.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Notes, contentDescription = null, tint = AccentPastel, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isCompleted) TextLightGray else TextDarkGray,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (item.content.isNotEmpty()) {
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLightGray,
                        maxLines = 2
                    )
                }
                if (item.dueDate != null && !item.isCompleted) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Event, null, modifier = Modifier.size(12.dp), tint = SoftPink)
                        Spacer(modifier = Modifier.width(4.dp))
                        val dateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(item.dueDate))
                        Text(
                            text = "Deadline: $dateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.dueDate < System.currentTimeMillis()) SoftPink else TextLightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, "Delete", tint = SoftPink.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteDialogCute(onDismiss: () -> Unit, onConfirm: (String, String, NoteType, Long?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NoteType.NOTE) }
    
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis() + 86400000 // Default bsk
    )
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("OK", color = PrimaryPastel, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = Color.White,
        title = {
            Text(
                "Buat Baru ✍️",
                fontWeight = FontWeight.ExtraBold,
                color = TextDarkGray,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Type Selector in Dialog
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BackgroundBeige)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (type == NoteType.NOTE) Color.White else Color.Transparent)
                            .clickable { type = NoteType.NOTE }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Catatan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (type == NoteType.TASK) Color.White else Color.Transparent)
                            .clickable { type = NoteType.TASK }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tugas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Judul...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPastel,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f)
                    )
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("Tulis di sini...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPastel,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f)
                    )
                )

                if (type == NoteType.TASK) {
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(Date(datePickerState.selectedDateMillis ?: System.currentTimeMillis()))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(PrimaryPastel.copy(alpha = 0.1f))
                            .clickable { showDatePicker = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Event, contentDescription = null, tint = PrimaryPastel)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Deadline", style = MaterialTheme.typography.labelSmall, color = TextLightGray)
                            Text(dateStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextDarkGray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if(title.isNotEmpty()) {
                        onConfirm(
                            title, 
                            content, 
                            type, 
                            if(type == NoteType.TASK) datePickerState.selectedDateMillis else null
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPastel)
            ) {
                Text("Simpan ✨", color = TextDarkGray, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextLightGray)
            }
        }
    )
}
