package com.mikolai.parkartya.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.mikolai.parkartya.domain.persistence.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.content.edit
import com.mikolai.parkartya.domain.model.GameMode

class AppRepositoryImpl(context: Context) : AppRepository {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override suspend fun getIsFirstLaunch(): Boolean {
        return withContext(Dispatchers.IO) {
            sharedPreferences.getBoolean(KEY_IS_FIRST_LAUNCH, true)
        }
    }

    override suspend fun setIsFirstLaunch(isFirstLaunch: Boolean) {
        sharedPreferences.edit { putBoolean(KEY_IS_FIRST_LAUNCH, isFirstLaunch) }
    }

    override suspend fun getGameMode(): GameMode {
        return withContext(Dispatchers.IO) {
            val gameModeString = sharedPreferences.getString(KEY_GAME_MODE, GameMode.MULTI_DECK.name)
            GameMode.valueOf(gameModeString ?: GameMode.MULTI_DECK.name)
        }
    }

    override suspend fun setGameMode(gameMode: GameMode) {
        sharedPreferences.edit { putString(KEY_GAME_MODE, gameMode.name) }
    }

    override suspend fun getHasSeenTutorial(): Boolean {
        return withContext(Dispatchers.IO) {
            sharedPreferences.getBoolean(KEY_HAS_SEEN_TUTORIAL, false)
        }
    }

    override suspend fun setHasSeenTutorial(hasSeenTutorial: Boolean) {
        sharedPreferences.edit() { putBoolean(KEY_HAS_SEEN_TUTORIAL, hasSeenTutorial) }
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_IS_FIRST_LAUNCH = "is_first_launch"
        private const val KEY_GAME_MODE = "game_mode"
        private const val KEY_HAS_SEEN_TUTORIAL = "has_seen_tutorial"
    }
}
