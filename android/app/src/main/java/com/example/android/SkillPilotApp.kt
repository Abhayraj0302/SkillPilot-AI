package com.example.android

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SkillPilotApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Log.d("SkillPilotApp", "API Base URL: ${BuildConfig.API_BASE_URL}")
        }
    }
}
