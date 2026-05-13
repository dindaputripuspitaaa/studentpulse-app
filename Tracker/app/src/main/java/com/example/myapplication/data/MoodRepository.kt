package com.example.myapplication.data

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MoodRepository {
    private val entries = mutableMapOf<LocalDate, MoodEntry>()
    private var moodDao: MoodDao? = null

    fun initialize(context: Context) {
        if (moodDao == null) {
            moodDao = AppDatabase.getDatabase(context).moodDao()
        }
    }

    fun isAlreadyEntryToday(): Boolean = entries.containsKey(LocalDate.now())

    suspend fun saveEntry(entry: MoodEntry): Result<String> = withContext(Dispatchers.IO) {
        entries[entry.date] = entry
        
        val entity = StudentMoodEntity(
            date = entry.date,
            moodLevel = entry.moodLevel,
            energyLevel = entry.energyLevel,
            sleepHours = entry.sleepHours,
            tipeHari = entry.tipeHari.name,
            note = entry.note
        )
        moodDao?.insertEntry(entity)
        
        Result.success("Data berhasil disimpan! ✨")
    }

    suspend fun fetchAllFromDb() = withContext(Dispatchers.IO) {
        moodDao?.getAllEntries()?.forEach { entity ->
            entries[entity.date] = MoodEntry(
                date = entity.date,
                moodLevel = entity.moodLevel,
                energyLevel = entity.energyLevel,
                sleepHours = entity.sleepHours,
                tipeHari = TipeHari.valueOf(entity.tipeHari),
                note = entity.note
            )
        }
    }

    fun getAllEntries(): List<MoodEntry> = entries.values.toList().sortedByDescending { it.date }

    fun getStreak(): Int {
        val sortedDates = entries.keys.sortedDescending()
        if (sortedDates.isEmpty()) return 0
        
        var currentStreak = 0
        var checkDate = LocalDate.now()
        
        // Jika belum isi hari ini, cek dari kemarin
        if (!entries.containsKey(checkDate)) {
            checkDate = checkDate.minusDays(1)
        }

        for (date in sortedDates) {
            if (date == checkDate) {
                currentStreak++
                checkDate = checkDate.minusDays(1)
            } else if (date.isBefore(checkDate)) {
                break
            }
        }
        return currentStreak
    }

    fun getInsights(): List<InsightData> {
        val last7Days = entries.values.filter { it.date.isAfter(LocalDate.now().minusDays(7)) }
        if (last7Days.isEmpty()) return listOf(InsightData("Belum Ada Data", "Mulai catat harimu!", "📝"))

        val insights = mutableListOf<InsightData>()
        val sorted = last7Days.sortedByDescending { it.date }

        if (sorted.size >= 3 && sorted.take(3).all { it.moodLevel <= 2 }) {
            insights.add(InsightData(
                "Sinyal Burnout!", 
                "Mood-mu drop 3 hari terakhir. Jangan dipaksa nugas terus ya! 🛑", 
                "⚠️", 
                "accent"
            ))
        }

        val stats = getStudyVsHolidayAverages(last7Days)
        if (stats.first > 0 && stats.second > 0 && stats.second > stats.first) {
            insights.add(InsightData(
                "Pola Energi", 
                "Energimu saat LIBUR (%.1f) terbukti lebih tinggi dari hari KULIAH (%.1f). 📅".format(stats.second, stats.first), 
                "🔋", 
                "secondary"
            ))
        }

        val avgSleep = last7Days.map { it.sleepHours }.average()
        if (last7Days.size >= 3 && avgSleep < 6.0) {
            insights.add(InsightData(
                "Hutang Tidur Terdeteksi 😴",
                "Rata-rata tidurmu cuma ${"%.1f".format(avgSleep)} jam. Ini alasan kenapa energimu sering drop di kelas!",
                "🌙",
                "primary"
            ))
        }

        if (insights.isEmpty()) {
            insights.add(InsightData(
                "Langkah Pertama! 🚀",
                "Keren! Kamu sudah mulai rutin mencatat. Data ini akan sangat berguna buat evaluasi belajarmu nanti.",
                "✨",
                "primary"
            ))
        }

        return insights
    }

    private fun getStudyVsHolidayAverages(data: List<MoodEntry>): Pair<Double, Double> {
        val studyDays = data.filter { it.tipeHari == TipeHari.KULIAH }
        val holidayDays = data.filter { it.tipeHari == TipeHari.LIBUR }
        
        val avgStudy = if (studyDays.isNotEmpty()) studyDays.map { it.energyLevel }.average() else 0.0
        val avgHoliday = if (holidayDays.isNotEmpty()) holidayDays.map { it.energyLevel }.average() else 0.0
        
        return Pair(avgStudy, avgHoliday)
    }

    fun getWeeklyStats(): WeeklyStats {
        val last7Days = entries.values.filter { it.date.isAfter(LocalDate.now().minusDays(7)) }
        if (last7Days.isEmpty()) return WeeklyStats(0f, 0f, 0f, "Belum ada data", "No data")

        val (avgEStudy, avgEHoliday) = getStudyVsHolidayAverages(last7Days)
        
        val studyVsHolidayInsight = if (avgEStudy > 0 && avgEHoliday > 0) {
            "KULIAH (%.1f) vs LIBUR (%.1f)".format(avgEStudy, avgEHoliday)
        } else {
            "Butuh data kuliah & libur"
        }

        return WeeklyStats(
            last7Days.map { it.moodLevel }.average().toFloat(),
            last7Days.map { it.energyLevel }.average().toFloat(),
            last7Days.map { it.sleepHours.toFloat() }.average().toFloat(),
            studyVsHolidayInsight,
            "Analisis mingguan siap!"
        )
    }
}
