package com.example.simpleintervaltimer.timer.data.datastore

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.serialization.Required
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

// A single DataStore instance per application/file, shared by all screens.
val Context.storedTimeIntervalsDataStore by dataStore(
	fileName = "stored-time-intervals.json",
	serializer = StoredTimeIntervalsSerializer
)

@Serializable
data class StoredTimeInterval(
	@Required val id: String = UUID.randomUUID().toString(),
	val name: String = "Time Interval",
	val workTime: Long = 30_000L,
	val restTime: Long = 30_000L,
	val intervals: Int = 10
)

@Serializable
data class StoredTimeIntervals(val intervals: List<StoredTimeInterval> = emptyList())

object StoredTimeIntervalsSerializer : Serializer<StoredTimeIntervals> {
	private val json = Json {
		ignoreUnknownKeys = true
		encodeDefaults = true
	}

	override val defaultValue = StoredTimeIntervals()

	override suspend fun readFrom(input: InputStream): StoredTimeIntervals = try {
		json.decodeFromString(StoredTimeIntervals.serializer(), input.readBytes().decodeToString())
	} catch (exception: SerializationException) {
		throw CorruptionException("Unable to read saved time intervals", exception)
	}

	override suspend fun writeTo(t: StoredTimeIntervals, output: OutputStream) {
		output.write(json.encodeToString(StoredTimeIntervals.serializer(), t).encodeToByteArray())
	}
}
