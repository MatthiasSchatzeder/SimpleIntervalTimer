package com.example.simpleintervaltimer.timer.data.repositories

import com.example.simpleintervaltimer.timer.data.data_sources.StoredTimeIntervalLocalDataSource
import com.example.simpleintervaltimer.timer.data.datastore.StoredTimeInterval

class StoredTimeIntervalRepository(
	private val storedTimeIntervalLocalDataSource: StoredTimeIntervalLocalDataSource,
) {
	val storedTimeIntervalsFlow = storedTimeIntervalLocalDataSource.storedTimeIntervalsFlow

	suspend fun addStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		storedTimeIntervalLocalDataSource.addStoredTimeInterval(storedTimeInterval)
	}

	suspend fun getStoredTimeInterval(storedTimeIntervalId: String): StoredTimeInterval? {
		return storedTimeIntervalLocalDataSource.getStoredTimeInterval(storedTimeIntervalId)
	}

	suspend fun updateStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		storedTimeIntervalLocalDataSource.updateStoredTimeInterval(storedTimeInterval)
	}

	suspend fun deleteStoredTimeInterval(storedTimeInterval: StoredTimeInterval) {
		storedTimeIntervalLocalDataSource.deleteStoredTimeInterval(storedTimeInterval)
	}
}
