package com.example.debttracker

import android.app.Application

// Runs once when the app process starts, before any activity,
// so AppData is ready even if Android reopens the app on an inner screen
class DebtTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppData.initialize(this)
    }
}
