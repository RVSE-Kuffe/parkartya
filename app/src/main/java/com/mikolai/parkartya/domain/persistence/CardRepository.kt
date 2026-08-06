package com.mikolai.parkartya.domain.persistence

import com.mikolai.parkartya.domain.model.Card

interface CardRepository {
    suspend fun getAllCards(): List<Card>
    suspend fun getCardsByTheme(theme: String): List<Card>
}