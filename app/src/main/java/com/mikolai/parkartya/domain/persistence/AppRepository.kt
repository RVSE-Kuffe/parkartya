package com.mikolai.parkartya.domain.persistence

import com.mikolai.parkartya.domain.model.GameMode

interface AppRepository {
    suspend fun getIsFirstLaunch(): Boolean
    suspend fun setIsFirstLaunch(isFirstLaunch: Boolean)
    suspend fun getGameMode(): GameMode
    suspend fun setGameMode(gameMode: GameMode)
    suspend fun getHasSeenTutorial(): Boolean
    suspend fun setHasSeenTutorial(hasSeenTutorial: Boolean)
}
