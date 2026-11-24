package com.example.simpleintervaltimer.timer.service

import android.os.SystemClock
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import java.util.UUID

internal enum class Phase(val label: Int) {
	PREPARE(R.string.prepare), WORK(R.string.work), REST(R.string.rest), DONE(R.string.done)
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
			Phase.WORK -> interval.workTime
			Phase.REST -> interval.restTime
			Phase.DONE -> 0
		}

	fun remaining(now: Long = SystemClock.elapsedRealtime()): Long = deadline?.let { (it - now).coerceAtLeast(0) } ?: pausedRemaining

	fun nextPhase(): Workout {
		val end = checkNotNull(deadline)
		return when (phase) {
			Phase.PREPARE, Phase.REST -> copy(phase = Phase.WORK, deadline = end + interval.workTime)
			Phase.WORK -> if (remainingIntervals == 1) {
				copy(phase = Phase.DONE, remainingIntervals = 0, deadline = null, pausedRemaining = 0)
			} else {
				copy(phase = Phase.REST, remainingIntervals = remainingIntervals - 1, deadline = end + interval.restTime)
			}

			Phase.DONE -> error("Workout already finished")
		}
	}

	private companion object {
		const val PREPARE_MS = 5_000L
	}
}
