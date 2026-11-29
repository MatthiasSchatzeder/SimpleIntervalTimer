package com.example.simpleintervaltimer.timer.service

import android.os.SystemClock
import android.text.format.DateUtils
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import java.util.UUID

internal fun countdownSeconds(remainingMillis: Long): Long = (remainingMillis + 999) / 1000

internal fun formatCountdown(seconds: Long): String = if (seconds < 60) seconds.toString() else DateUtils.formatElapsedTime(seconds)

internal enum class Phase(val label: String) {
	PREPARE("Prepare"),
	GO("Go"),
	PAUSE("Pause"),
	DONE("Done")
}

internal data class Workout(
	val interval: TimeInterval,
	val id: String = UUID.randomUUID().toString(),
	val phase: Phase = Phase.PREPARE,
	val remainingIntervals: Int = interval.intervals,
	val deadline: Long? = SystemClock.elapsedRealtime() + PREPARE_MS,
	val pausedRemaining: Long = 0
) {
	val duration: Long
		get() = when (phase) {
			Phase.PREPARE -> PREPARE_MS
			Phase.GO -> interval.workTime
			Phase.PAUSE -> interval.restTime
			Phase.DONE -> 0
		}

	fun remaining(now: Long = SystemClock.elapsedRealtime()): Long = deadline?.let { (it - now).coerceAtLeast(0) } ?: pausedRemaining

	fun nextPhase(): Workout {
		val end = checkNotNull(deadline)
		return when (phase) {
			Phase.PREPARE, Phase.PAUSE -> copy(phase = Phase.GO, deadline = end + interval.workTime)
			Phase.GO -> if (remainingIntervals == 1) {
				copy(phase = Phase.DONE, remainingIntervals = 0, deadline = null, pausedRemaining = 0)
			} else {
				copy(phase = Phase.PAUSE, remainingIntervals = remainingIntervals - 1, deadline = end + interval.restTime)
			}

			Phase.DONE -> error("Workout already finished")
		}
	}

	private companion object {
		const val PREPARE_MS = 5_000L
	}
}
