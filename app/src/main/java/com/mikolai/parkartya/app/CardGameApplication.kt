package com.mikolai.parkartya.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import com.mikolai.parkartya.BuildConfig

//TODO: Tapolásra is kiússzon a kártya
//TODO: Háttérben maradjon meg a pakli, kiúszáskor
//TODO: játékmód választó a gamescreen-en
//TODO: Kártya témája határozza meg a felső kártyát
//TODO: Rarity-nként eltérő kártya skin
@HiltAndroidApp
class CardGameApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if(BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}