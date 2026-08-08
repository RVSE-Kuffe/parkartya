package com.mikolai.parkartya.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikolai.parkartya.domain.persistence.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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
                _startDestination.value = NavigationRoute.ModeSelection.route
            } else {
                val savedMode = repository.getGameMode()
                _startDestination.value = NavigationRoute.Game.createRoute(savedMode.name)
            }
        }
    }
}