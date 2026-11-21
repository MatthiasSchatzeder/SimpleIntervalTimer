package com.example.simpleintervaltimer.timer.data.repositories

import androidx.datastore.core.DataStore
import com.example.simpleintervaltimer.timer.data.datastore.AppData
import com.example.simpleintervaltimer.timer.data.datastore.StoredTimeInterval
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppDataRepository(private val dataStore: DataStore<AppData>) {
	val quickStartTimeInterval = dataStore.data.map { it.quickStartTimeInterval }.distinctUntilChanged()
	val storedTimeIntervals = dataStore.data.map { it.storedTimeIntervals }.distinctUntilChanged()

	suspend fun getVolumeLevel(): Float = dataStore.data.first().volumeLevel

	suspend fun updateVolumeLevel(volumeLevel: Float) {
		dataStore.updateData { it.copy(volumeLevel = volumeLevel) }
	}

	suspend fun updateQuickStartTimeInterval(interval: TimeInterval) {
		dataStore.updateData { it.copy(quickStartTimeInterval = interval) }
	}

	suspend fun saveQuickStartPreset(name: String, interval: TimeInterval) {
		val preset = StoredTimeInterval(
			name = name,
			workTime = interval.workTime,
			restTime = interval.restTime,
			intervals = interval.intervals
		)
		dataStore.updateData { current ->
			require(current.storedTimeIntervals.none { it.id == preset.id }) { "Interval ID already exists" }
			current.copy(
				quickStartTimeInterval = interval,
				storedTimeIntervals = current.storedTimeIntervals + preset
			)
		}
	}

	suspend fun getStoredTimeInterval(id: String): StoredTimeInterval? =
		storedTimeIntervals.first().firstOrNull { it.id == id }

	suspend fun updateStoredTimeInterval(interval: StoredTimeInterval) {
		dataStore.updateData { current ->
			current.copy(storedTimeIntervals = current.storedTimeIntervals.map {
				if (it.id == interval.id) interval else it
			})
		}
	}

	suspend fun deleteStoredTimeInterval(id: String) {
		dataStore.updateData { current ->
			current.copy(storedTimeIntervals = current.storedTimeIntervals.filterNot { it.id == id })
		}
	}
}
