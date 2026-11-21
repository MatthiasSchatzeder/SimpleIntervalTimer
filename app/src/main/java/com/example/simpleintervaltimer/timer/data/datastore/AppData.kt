package com.example.simpleintervaltimer.timer.data.datastore

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import kotlinx.serialization.Required
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

val Context.appDataStore by dataStore(
	fileName = "app-data.json",
	serializer = AppDataSerializer
)

@Serializable
data class AppData(
	val quickStartTimeInterval: TimeInterval = TimeInterval(30_000, 30_000, 10),
	val storedTimeIntervals: List<StoredTimeInterval> = emptyList(),
	val volumeLevel: Float = 1f
)

@Serializable
data class StoredTimeInterval(
	@Required val id: String = UUID.randomUUID().toString(),
	val name: String = "Time Interval",
	val workTime: Long = 30_000L,
	val restTime: Long = 30_000L,
	val intervals: Int = 10
)

private object AppDataSerializer : Serializer<AppData> {
	private val json = Json {
		ignoreUnknownKeys = true
		encodeDefaults = true
	}

	override val defaultValue = AppData()

	override suspend fun readFrom(input: InputStream): AppData = try {
		json.decodeFromString<AppData>(input.readBytes().decodeToString())
	} catch (exception: SerializationException) {
		throw CorruptionException("Unable to read app data", exception)
	}

	override suspend fun writeTo(t: AppData, output: OutputStream) {
		output.write(json.encodeToString(t).encodeToByteArray())
	}
}
