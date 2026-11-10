package com.example.simpleintervaltimer.timer.data.data_sources

import androidx.datastore.core.DataStore
import com.example.simpleintervaltimer.timer.data.datastore.StoredTimeInterval
import com.example.simpleintervaltimer.timer.data.datastore.StoredTimeIntervals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class StoredTimeIntervalLocalDataSource(
	private val dataStore: DataStore<StoredTimeIntervals>
) {
	val storedTimeIntervalsFlow = dataStore.data.map { it.intervals }

	suspend fun addStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		dataStore.updateData { current ->
			require(current.intervals.none { it.id == storedTimeInterval.id }) { "Interval ID already exists" }
			current.copy(intervals = current.intervals + storedTimeInterval)
		}
	}

	suspend fun getStoredTimeInterval(storedTimeIntervalId: String): StoredTimeInterval? =
		storedTimeIntervalsFlow.first().firstOrNull { it.id == storedTimeIntervalId }

	suspend fun updateStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		dataStore.updateData { current ->
			current.copy(intervals = current.intervals.map {
				if (it.id == storedTimeInterval.id) storedTimeInterval else it
			})
		}
	}

	suspend fun deleteStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		dataStore.updateData { current ->
			current.copy(intervals = current.intervals.filterNot { it.id == storedTimeInterval.id })
		}
	}
}
