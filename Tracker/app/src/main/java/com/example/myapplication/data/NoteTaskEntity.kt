package com.example.myapplication.data

import androidx.room.*

@Entity(tableName = "notes_tasks")
data class NoteTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val type: NoteType,
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val relatedMood: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface NoteTaskDao {
    @Query("SELECT * FROM notes_tasks ORDER BY createdAt DESC")
    suspend fun getAll(): List<NoteTaskEntity>

    @Query("SELECT * FROM notes_tasks WHERE type = 'NOTE' ORDER BY createdAt DESC")
    suspend fun getNotesOnly(): List<NoteTaskEntity>

    @Query("SELECT * FROM notes_tasks WHERE type = 'TASK' ORDER BY createdAt DESC")
    suspend fun getTasksOnly(): List<NoteTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: NoteTaskEntity)

    @Update
    suspend fun update(item: NoteTaskEntity)

    @Delete
    suspend fun delete(item: NoteTaskEntity)
}
