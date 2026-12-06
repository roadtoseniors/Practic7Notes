package com.example.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NotesRepository(app)

    fun save(dark: Boolean, sortByTitle: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveSettings(AppSettings(dark, sortByTitle))
        }
    }
}
