package com.suraj.selif.ui

/**
 * Selif — Main Activity ViewModel
 * Manages app-level UI state (theme, etc.)
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suraj.selif.data.datastore.UserPreferences
import com.suraj.selif.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    userPreferences: UserPreferences
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = userPreferences.themeMode
        .map { mode ->
            ThemeMode.entries.firstOrNull { it.name == mode } ?: ThemeMode.SYSTEM
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeMode.SYSTEM
        )

    val dynamicColor: StateFlow<Boolean> = userPreferences.dynamicColor
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )
}
