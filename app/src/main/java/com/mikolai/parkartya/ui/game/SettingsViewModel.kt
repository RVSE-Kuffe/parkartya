package com.mikolai.parkartya.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.model.GameMode
import com.mikolai.parkartya.domain.persistence.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appRepository: AppRepository
) : ViewModel() {

    private val _currentMode = MutableStateFlow(GameMode.MULTI_DECK)
    val currentMode: StateFlow<GameMode> = _currentMode.asStateFlow()

    init {
        viewModelScope.launch {
            _currentMode.value = appRepository.getGameMode()
        }
    }

    fun selectMode(mode: GameMode, onModeChanged: (String) -> Unit) {
        viewModelScope.launch {
            if(mode != _currentMode.value) {
                Timber.i("Changing game mode to: ${mode.name}")
                appRepository.setGameMode(mode)
                _currentMode.value = mode
                onModeChanged(mode.name)
            }
        }
    }
}