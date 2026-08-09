package com.mikolai.parkartya.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import com.mikolai.parkartya.BuildConfig

@HiltAndroidApp
class CardGameApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if(BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}