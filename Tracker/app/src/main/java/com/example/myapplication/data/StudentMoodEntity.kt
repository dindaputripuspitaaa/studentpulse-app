package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "mood_entries")
data class StudentMoodEntity(
    @PrimaryKey val date: LocalDate = LocalDate.now(),
    val moodLevel: Int, // 1-5
    val energyLevel: Int, // 1-5
    val sleepHours: Int = 7,
    val tipeHari: String, // "KULIAH" atau "LIBUR"
    val note: String = ""
)
