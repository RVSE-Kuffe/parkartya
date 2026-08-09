package com.mikolai.parkartya.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.model.GameMode
import com.mikolai.parkartya.domain.persistence.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ModeSelectionViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    fun selectMode(mode: GameMode, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            Timber.d("Selected game mode: ${mode.name}")
            repository.setIsFirstLaunch(false)
            repository.setGameMode(mode)
            onComplete(mode.name)
        }
    }
}