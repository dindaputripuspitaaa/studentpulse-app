package com.example.myapplication.data

import java.time.LocalDate

enum class TipeHari { KULIAH, LIBUR }

data class MoodEntry(
    val date: LocalDate = LocalDate.now(),
    val moodLevel: Int, // 1-5
    val energyLevel: Int, // 1-5
    val sleepHours: Int = 7,
    val tipeHari: TipeHari = TipeHari.KULIAH, // Status hari: Kuliah atau Libur
    val note: String = ""
)

data class InsightData(
    val title: String,
    val description: String,
    val icon: String,
    val colorType: String = "primary" // primary, secondary, accent
)

data class WeeklyStats(
    val avgMood: Float,
    val avgEnergy: Float,
    val avgSleep: Float,
    val studyVsHolidayInsight: String,
    val correlationMessage: String
)
