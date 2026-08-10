package com.mikolai.parkartya.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import com.mikolai.parkartya.BuildConfig

//TODO: savedStateHandle["modeId"]-be nem kerül semmi
//TODO: Kártya témája határozza meg a felső kártyát
//TODO: mp3 hangok lejátszása a kártya megjelenésekor
//TODO: konstansokba kiszervezni
@HiltAndroidApp
class CardGameApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if(BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}