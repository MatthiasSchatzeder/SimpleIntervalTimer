package com.example.simpleintervaltimer

import android.app.Application
import com.example.simpleintervaltimer.timer.data.datastore.appDataStore
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository

class MainApplication : Application() {
	val appDataRepository by lazy { AppDataRepository(appDataStore) }
}
