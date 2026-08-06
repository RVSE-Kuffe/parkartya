package com.mikolai.parkartya.data.repository

import android.content.Context
import com.google.gson.Gson
import com.mikolai.parkartya.R
import com.mikolai.parkartya.domain.model.Card
import com.mikolai.parkartya.domain.model.CardRarity
import com.mikolai.parkartya.domain.model.CardTheme
import com.mikolai.parkartya.domain.persistence.CardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class CardRepositoryImpl(private val context: Context) : CardRepository {
    private val gson = Gson()
    private val mutex = Mutex()
    private var cardsCache: List<Card>? = null

    override suspend fun getAllCards(): List<Card> = withContext(Dispatchers.IO) {
        cardsCache?.let { return@withContext it }

        mutex.withLock {
            cardsCache?.let { return@withContext it }
            loadCards().also { cardsCache = it }
        }
    }

    override suspend fun getCardsByTheme(theme: String): List<Card> = withContext(Dispatchers.IO) {
        try {
            val cardTheme = CardTheme.valueOf(theme.uppercase())
            getAllCards().filter { it.theme == cardTheme }
        } catch (e: IllegalArgumentException) {
            emptyList()
        }
    }

    private fun loadCards(): List<Card> {
        return try {
            val json = context.resources.openRawResource(R.raw.cards)
                .bufferedReader()
                .use { it.readText() }

            val wrapper = gson.fromJson(json, CardJsonWrapper::class.java)
            wrapper.cards.map { it.toDomainCard() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private data class CardJsonWrapper(val cards: List<CardJson>)

    private data class CardJson(
        val theme: String,
        val content: String,
        val rarity: String
    ) {
        fun toDomainCard(): Card {
            return Card(
                theme = CardTheme.valueOf(theme.uppercase()),
                content = content,
                rarity = CardRarity.valueOf(rarity.uppercase())
            )
        }
    }
}