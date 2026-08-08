package com.mikolai.parkartya.app

import android.content.Context
import com.mikolai.parkartya.data.repository.AppRepositoryImpl
import com.mikolai.parkartya.data.repository.CardRepositoryImpl
import com.mikolai.parkartya.domain.persistence.AppRepository
import com.mikolai.parkartya.domain.persistence.CardRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCardRepository(
        @ApplicationContext context: Context
    ): CardRepository {
        return CardRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideAppRepository(
        @ApplicationContext context: Context
    ): AppRepository {
        return AppRepositoryImpl(context)
    }
}