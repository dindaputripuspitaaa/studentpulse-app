package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.myapplication.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).noteTaskDao()
    private val moodDao = AppDatabase.getDatabase(application).moodDao()

    private val _notes = MutableStateFlow<List<NoteTaskEntity>>(emptyList())
    val notes: StateFlow<List<NoteTaskEntity>> = _notes

    private val _tasks = MutableStateFlow<List<NoteTaskEntity>>(emptyList())
    val tasks: StateFlow<List<NoteTaskEntity>> = _tasks

    private val _currentDayMood = MutableStateFlow<Int?>(null)
    val currentDayMood: StateFlow<Int?> = _currentDayMood

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _notes.value = dao.getNotesOnly()
            _tasks.value = dao.getTasksOnly()
            _currentDayMood.value = moodDao.getAllEntries().firstOrNull()?.moodLevel
        }
    }

    fun addNoteTask(title: String, content: String, type: NoteType, dueDate: Long? = null, relatedMood: Int? = null) {
        viewModelScope.launch {
            dao.insert(NoteTaskEntity(title = title, content = content, type = type, dueDate = dueDate, relatedMood = relatedMood))
            refreshData()
        }
    }

    fun toggleTaskCompletion(item: NoteTaskEntity) {
        viewModelScope.launch {
            dao.update(item.copy(isCompleted = !item.isCompleted))
            refreshData()
        }
    }

    fun deleteItem(item: NoteTaskEntity) {
        viewModelScope.launch {
            dao.delete(item)
            refreshData()
        }
    }
}
