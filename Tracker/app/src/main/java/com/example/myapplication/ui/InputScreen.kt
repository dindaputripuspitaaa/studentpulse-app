package com.example.myapplication.ui

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.MoodEntry
import com.example.myapplication.data.MoodRepository
import com.example.myapplication.data.TipeHari
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun InputScreen(onSave: () -> Unit) {
    var selectedMood by remember { mutableIntStateOf(-1) }
    var energyLevel by remember { mutableFloatStateOf(0f) }
    var selectedDayType by remember { mutableStateOf(TipeHari.KULIAH) }
    var sleepHours by remember { mutableFloatStateOf(7f) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isAlreadyFilled = remember { MoodRepository.isAlreadyEntryToday() }
    val scrollState = rememberScrollState()

    val moods = listOf(
        "😢" to "Buruk",
        "😕" to "Sedih",
        "😐" to "Biasa",
        "🙂" to "Baik",
        "🤩" to "Senang"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundBeige, SoftBlue.copy(alpha = 0.1f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Catat Harimu ✨",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextDarkGray
            )
            Text(
                text = "Gimana kondisi mahasiswanya hari ini?",
                style = MaterialTheme.typography.bodyMedium,
                color = TextLightGray
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isAlreadyFilled) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftYellow.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⚠️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Kamu sudah mengisi data hari ini. Simpan ulang akan memperbarui data lama.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDarkGray
                        )
                    }
                }
            }

            // 1. Tipe Hari Section
            InputSectionTitle("Status Hari Ini")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TipeHariPill(
                    label = "Kuliah 📚",
                    isSelected = selectedDayType == TipeHari.KULIAH,
                    onClick = { selectedDayType = TipeHari.KULIAH },
                    modifier = Modifier.weight(1f)
                )
                TipeHariPill(
                    label = "Libur 🏠",
                    isSelected = selectedDayType == TipeHari.LIBUR,
                    onClick = { selectedDayType = TipeHari.LIBUR },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Mood Section
            InputSectionTitle("Suasana Hati")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                moods.forEachIndexed { index, (emoji, label) ->
                    MoodCircle(
                        emoji = emoji,
                        label = label,
                        isSelected = selectedMood == index,
                        onClick = { selectedMood = index }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Energi & Tidur Section
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    InputSectionTitle("Level Energi")
                    LevelCard(
                        value = "${energyLevel.toInt()}/5",
                        emoji = "⚡",
                        color = SoftYellow
                    ) {
                        Slider(
                            value = energyLevel,
                            onValueChange = { energyLevel = it },
                            valueRange = 0f..5f,
                            steps = 4,
                            colors = SliderDefaults.colors(thumbColor = SoftYellow, activeTrackColor = SoftYellow)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    InputSectionTitle("Jam Tidur")
                    LevelCard(
                        value = "${sleepHours.toInt()} Jam",
                        emoji = "🌙",
                        color = SoftLavender
                    ) {
                        Slider(
                            value = sleepHours,
                            onValueChange = { sleepHours = it },
                            valueRange = 0f..12f,
                            steps = 11,
                            colors = SliderDefaults.colors(thumbColor = SoftLavender, activeTrackColor = SoftLavender)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    if (selectedMood == -1) {
                        Toast.makeText(context, "Pilih mood kamu dulu ya! 😊", Toast.LENGTH_SHORT).show()
                    } else if (energyLevel == 0f) {
                        Toast.makeText(context, "Geser slider energi kamu, yuk! ⚡", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            val result = MoodRepository.saveEntry(
                                MoodEntry(
                                    moodLevel = selectedMood + 1,
                                    energyLevel = energyLevel.toInt(),
                                    sleepHours = sleepHours.toInt(),
                                    tipeHari = selectedDayType
                                )
                            )
                            Toast.makeText(context, result.getOrNull(), Toast.LENGTH_SHORT).show()
                            onSave()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPastel)
            ) {
                Text("Simpan Hari Ini ✨", color = TextDarkGray, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun InputSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = TextDarkGray,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp, start = 4.dp)
    )
}

@Composable
fun TipeHariPill(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) PrimaryPastel else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) TextDarkGray else TextLightGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun MoodCircle(emoji: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.2f else 1f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (isSelected) SoftPink else Color.White)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 28.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) TextDarkGray else TextLightGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun LevelCard(value: String, emoji: String, color: Color, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = value, fontWeight = FontWeight.ExtraBold, color = color, fontSize = 18.sp)
            }
            content()
        }
    }
}
