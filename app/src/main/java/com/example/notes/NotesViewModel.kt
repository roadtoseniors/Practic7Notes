package com.example.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NotesRepository(app)

    @Volatile
    private var all: List<Note> = emptyList()

    @Volatile
    var settings = AppSettings(false, false)
        private set

    val notes = MutableLiveData<List<Note>>()
    var query = ""   // текст поиска (переживает поворот экрана)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            all = repo.loadNotes()
            settings = repo.loadSettings()
            notes.postValue(sorted())
        }
    }

    // после возврата с экрана настроек
    fun reloadSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            settings = repo.loadSettings()
            notes.postValue(sorted())
        }
    }

    fun save(note: Note) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = all.toMutableList()
            val i = list.indexOfFirst { it.id == note.id }
            if (i >= 0) list[i] = note else list.add(note)
            all = list
            repo.saveNotes(list)
            notes.postValue(sorted())
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = all.filter { it.id != id }
            all = list
            repo.saveNotes(list)
            notes.postValue(sorted())
        }
    }

    // закреплённые сверху, дальше по названию или по дате
    private fun sorted(): List<Note> {
        val byPin = compareByDescending<Note> { it.pinned }
        val cmp = if (settings.sortByTitle) {
            byPin.thenBy { it.title.lowercase() }
        } else {
            byPin.thenByDescending { it.createdAt }
        }
        return all.sortedWith(cmp)
    }
}
