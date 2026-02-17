package com.example.satalignsolutions

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SatAlignApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
