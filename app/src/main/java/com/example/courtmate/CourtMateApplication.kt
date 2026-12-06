package com.example.courtmate

import android.app.Application
import com.example.courtmate.data.repository.CourtMateRepository

class CourtMateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CourtMateRepository.initDatabase(this)
    }
}
