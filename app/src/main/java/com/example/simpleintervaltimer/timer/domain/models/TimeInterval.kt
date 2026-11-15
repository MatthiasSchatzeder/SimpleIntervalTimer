package com.example.simpleintervaltimer.timer.domain.models

import com.example.simpleintervaltimer.common.helper.getDisplayMinutes
import com.example.simpleintervaltimer.common.helper.getDisplaySeconds
import kotlinx.serialization.Serializable

@Serializable
data class TimeInterval(val workTime: Long, val restTime: Long, val intervals: Int) {

	fun getDisplayWorkTime() = "%02d:%02d".format(workTime.getDisplayMinutes(), workTime.getDisplaySeconds())

	fun getDisplayRestTime() = "%02d:%02d".format(restTime.getDisplayMinutes(), restTime.getDisplaySeconds())
}
