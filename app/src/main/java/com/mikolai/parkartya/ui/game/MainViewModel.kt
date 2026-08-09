package com.mikolai.parkartya.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.persistence.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val isFirstLaunch = repository.getIsFirstLaunch()
            if (isFirstLaunch) {
                Timber.i("First launch detected. Navigating to ModeSelection.")
                _startDestination.value = NavigationRoute.ModeSelection.route
            } else {
                val savedMode = repository.getGameMode()
                Timber.i("Using saved game mode: ${savedMode.name}")
                _startDestination.value = NavigationRoute.Game.createRoute(savedMode.name)
            }
        }
    }
}