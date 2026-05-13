package com.example.myapplication.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.InsightData
import com.example.myapplication.data.MoodRepository
import com.example.myapplication.data.MoodEntry
import com.example.myapplication.data.TipeHari
import com.example.myapplication.data.NoteTaskEntity
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(notesViewModel: NotesViewModel = viewModel()) {
    var isDataLoaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Ambil data terbaru dari Repository (setelah di-load)
    val allEntries = MoodRepository.getAllEntries()
    val stats = MoodRepository.getWeeklyStats()
    val insights = MoodRepository.getInsights()
    val lastEntry = allEntries.firstOrNull()
    val streak = MoodRepository.getStreak()
    
    val recentNotes by notesViewModel.notes.collectAsState()
    val recentTasks by notesViewModel.tasks.collectAsState()

    // PAKSA LOAD DATA DARI DATABASE SAAT HALAMAN DIBUKA
    LaunchedEffect(Unit) {
        scope.launch {
            MoodRepository.fetchAllFromDb()
            notesViewModel.refreshData()
            isDataLoaded = true // Memaksa Re-render UI dengan data asli
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SecondaryPastel.copy(alpha = 0.15f), BackgroundBeige)
                )
            )
    ) {
        if (!isDataLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryPastel)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 48.dp)
            ) {
                item { GreetingCard(name = "Dinda", streak = streak) }
                
                item {
                    StatusSummaryCard(
                        mood = lastEntry?.moodLevel?.toString() ?: "-",
                        energy = lastEntry?.energyLevel?.toString() ?: "-"
                    )
                }

                if (recentNotes.isNotEmpty() || recentTasks.any { !it.isCompleted }) {
                    item {
                        SectionTitle("Pikiran & Tugas Terkini 🧠")
                        RecentActivityPreview(
                            notes = recentNotes.take(2),
                            tasks = recentTasks.filter { !it.isCompleted }.take(2)
                        )
                    }
                }

                item {
                    SectionTitle("Aktivitas Mingguan 📈")
                    WeeklyChartCard(allEntries.take(7).reversed())
                }

                item {
                    SectionTitle("Energi Mahasiswa 🔋")
                    StudyVsHolidayCard(allEntries)
                }

                item {
                    SectionTitle("Smart Insights ✨")
                    if (insights.isEmpty() || (insights.size == 1 && insights[0].title == "Belum Ada Data")) {
                        EmptyInsightState()
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            insights.forEach { insight ->
                                AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically()) {
                                    InsightItem(insight)
                                }
                            }
                        }
                    }
                }

                item {
                    SectionTitle("Rata-rata Kamu")
                    StatsCard(stats.avgMood, stats.avgEnergy)
                }
            }
        }
    }
}

@Composable
fun RecentActivityPreview(notes: List<NoteTaskEntity>, tasks: List<NoteTaskEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (notes.isNotEmpty()) {
                Text("Catatan Terakhir:", style = MaterialTheme.typography.labelMedium, color = TextLightGray)
                notes.forEach { note ->
                    Text(
                        text = "• ${note.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDarkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
            
            if (tasks.isNotEmpty()) {
                if (notes.isNotEmpty()) Spacer(modifier = Modifier.height(12.dp))
                Text("Tugas Belum Selesai:", style = MaterialTheme.typography.labelMedium, color = TextLightGray)
                tasks.forEach { task ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SoftPink))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextDarkGray,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
    )
}

@Composable
fun GreetingCard(name: String, streak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryPastel.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Semangat, $name! ✨",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextDarkGray,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SoftYellow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$streak Hari Beruntun!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDarkGray.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("👩‍🎓", fontSize = 28.sp)
                }
            }
        }
    }
}

@Composable
fun StatusSummaryCard(mood: String, energy: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusItemMini("Mood", mood, "🌈", SoftPink)
            Divider(modifier = Modifier.height(40.dp).width(1.dp), color = BackgroundBeige)
            StatusItemMini("Energi", energy, "⚡", SoftYellow)
        }
    }
}

@Composable
fun StatusItemMini(label: String, value: String, emoji: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 20.sp) }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextLightGray)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDarkGray)
        }
    }
}

@Composable
fun WeeklyChartCard(entries: List<MoodEntry>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            if (entries.isEmpty()) {
                Text(
                    text = "Belum ada data mingguan",
                    color = TextLightGray,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                Row(
                    modifier = Modifier.height(140.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    entries.forEach { entry ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.height(110.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(entry.moodLevel / 5f)
                                        .clip(CircleShape)
                                        .background(SoftPink)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(entry.energyLevel / 5f)
                                        .clip(CircleShape)
                                        .background(SoftYellow)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = entry.date.format(DateTimeFormatter.ofPattern("E")),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightGray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyVsHolidayCard(entries: List<MoodEntry>) {
    val studyDays = entries.filter { it.tipeHari == TipeHari.KULIAH }
    val holidays = entries.filter { it.tipeHari == TipeHari.LIBUR }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            val avgEStudy = if(studyDays.isNotEmpty()) studyDays.map { it.energyLevel }.average().toFloat() else 0f
            val avgEHoliday = if(holidays.isNotEmpty()) holidays.map { it.energyLevel }.average().toFloat() else 0f

            CuteProgressBar("Kampus 📖", avgEStudy, SoftBlue, studyDays.isEmpty())
            Spacer(modifier = Modifier.height(16.dp))
            CuteProgressBar("Libur 🏠", avgEHoliday, SoftGreen, holidays.isEmpty())
        }
    }
}

@Composable
fun CuteProgressBar(label: String, value: Float, color: Color, isEmpty: Boolean) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(if(isEmpty) "N/A" else "%.1f".format(value), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { if(isEmpty) 0f else value / 5f },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun InsightItem(insight: InsightData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = PrimaryPastel.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(insight.icon, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(insight.title, fontWeight = FontWeight.Bold, color = TextDarkGray, style = MaterialTheme.typography.titleSmall)
                Text(insight.description, color = TextLightGray, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
fun EmptyInsightState() {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✨", fontSize = 48.sp)
        Text("Belum ada rahasia data harianmu.", style = MaterialTheme.typography.bodyMedium, color = TextLightGray)
    }
}

@Composable
fun StatsCard(avgMood: Float, avgEnergy: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            CircularStatCute("Mood", avgMood, SoftPink)
            CircularStatCute("Energi", avgEnergy, SoftYellow)
        }
    }
}

@Composable
fun CircularStatCute(label: String, value: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { if (value > 0) value / 5f else 0f },
                modifier = Modifier.size(80.dp),
                color = color,
                strokeWidth = 10.dp,
                trackColor = color.copy(alpha = 0.1f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Text("%.1f".format(value), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDarkGray)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextLightGray)
    }
}
