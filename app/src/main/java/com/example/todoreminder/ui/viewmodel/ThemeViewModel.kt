package com.example.todoreminder.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoreminder.datastore.ThemePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Controla o estado do tema (claro/escuro) e o persiste no DataStore.
 */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ThemePreferences(application)

    /** Estado observável do modo escuro. */
    val isDarkMode: StateFlow<Boolean> = prefs.isDarkMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Alterna entre claro e escuro. */
    fun toggleTheme() {
        viewModelScope.launch {
            prefs.setDarkMode(!isDarkMode.value)
        }
    }
}
