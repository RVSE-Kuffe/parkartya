package com.mikolai.parkartya.domain.model

data class Card(
    val theme: CardTheme,
    val content: String,
    val rarity: CardRarity
)
