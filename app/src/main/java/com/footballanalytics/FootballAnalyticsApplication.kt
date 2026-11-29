package com.footballanalytics

import android.app.Application
import com.google.dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FootballAnalyticsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any global configurations here
    }
}