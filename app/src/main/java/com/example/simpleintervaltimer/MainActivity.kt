package com.example.simpleintervaltimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.simpleintervaltimer.common.navigation.App
import com.example.simpleintervaltimer.timer.data.datastore.appDataStore
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.ui.theme.SimpleIntervalTimerTheme

class MainActivity : ComponentActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		val appDataRepository = AppDataRepository(applicationContext.appDataStore)
		setContent {
			SimpleIntervalTimerTheme {
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				) {
					App(appDataRepository)
				}
			}
		}
	}
}
