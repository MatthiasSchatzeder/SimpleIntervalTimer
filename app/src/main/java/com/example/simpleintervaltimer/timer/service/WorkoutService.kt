package com.example.simpleintervaltimer.timer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.text.format.DateUtils
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RawRes
import androidx.core.app.NotificationCompat
import com.example.simpleintervaltimer.MainActivity
import com.example.simpleintervaltimer.MainApplication
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

internal class WorkoutService : Service() {
	private val handler = Handler(Looper.getMainLooper())
	private val tick = Runnable { advance() }
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
	private val notifications by lazy { requireNotNull(getSystemService(NotificationManager::class.java)) }
	private val wakeLock by lazy {
		requireNotNull(getSystemService(PowerManager::class.java))
			.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SimpleIntervalTimer:workout")
			.apply { setReferenceCounted(false) }
	}
	private var player: MediaPlayer? = null
	private var volumeLevel = 1f
	private var nextCue = 3
	private var finishing = false
	private var volumeChanged = false
	private val endService = Runnable {
		if (finishing) {
			finishing = false
			stopForeground(STOP_FOREGROUND_REMOVE)
			stopSelf()
		}
	}

	override fun onCreate() {
		super.onCreate()
		notifications.createNotificationChannel(
			NotificationChannel(CHANNEL, "Active workout", NotificationManager.IMPORTANCE_LOW)
		)
		scope.launch {
			val volume = (application as MainApplication).appDataRepository.getVolumeLevel()
			if (!volumeChanged) setPlaybackVolume(volume)
		}
	}

	override fun onBind(intent: Intent?): IBinder? = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		val current = _state.value
		when {
			intent?.action == START -> {
				if (current == null || current.phase == Phase.DONE) {
					val encoded = requireNotNull(intent.getStringExtra(INTERVAL))
					startWorkout(Json.decodeFromString<TimeInterval>(encoded))
				}
			}

			current == null || current.phase == Phase.DONE -> {
				if (!finishing) stopSelf(startId)
			}

			intent != null && current.id == intent.getStringExtra(ID) -> when (intent.action) {
				PAUSE -> pause()
				RESUME -> resume(current)
				VOLUME -> {
					volumeChanged = true
					setPlaybackVolume(intent.getFloatExtra(VOLUME, volumeLevel))
				}

				END -> {
					handler.removeCallbacks(tick)
					_state.value = null
					releasePlayer()
					releaseWakeLock()
					stopForeground(STOP_FOREGROUND_REMOVE)
					stopSelf()
				}
			}
		}
		return START_NOT_STICKY
	}

	private fun startWorkout(interval: TimeInterval) {
		val workout = Workout(interval)
		finishing = false
		handler.removeCallbacks(endService)
		releasePlayer()
		nextCue = 3
		_state.value = workout
		keepAwake(workout)
		advance(startingWorkout = true)
	}

	private fun pause() {
		advance()
		val current = _state.value ?: return
		if (current.deadline == null) return
		handler.removeCallbacks(tick)
		releasePlayer()
		releaseWakeLock()
		val paused = current.copy(deadline = null, pausedRemaining = current.remaining())
		_state.value = paused
		notifications.notify(NOTIFICATION, notification(paused))
	}

	private fun resume(current: Workout) {
		if (current.deadline != null) return
		val resumed = current.copy(deadline = SystemClock.elapsedRealtime() + current.pausedRemaining)
		_state.value = resumed
		keepAwake(resumed)
		advance()
	}

	private fun advance(startingWorkout: Boolean = false) {
		handler.removeCallbacks(tick)
		val original = _state.value ?: return
		if (original.deadline == null) return
		val now = SystemClock.elapsedRealtime()
		var workout = original
		while (workout.phase != Phase.DONE && workout.remaining(now) == 0L) {
			workout = workout.nextPhase()
		}
		val remaining = workout.remaining(now)
		val seconds = (remaining + 999) / 1000
		_state.value = workout
		val notification = notification(workout, seconds)
		if (startingWorkout) {
			startForeground(NOTIFICATION, notification)
		} else {
			notifications.notify(NOTIFICATION, notification)
		}
		if (original != workout) {
			if (workout.phase == Phase.DONE) {
				finishing = true
				handler.postDelayed(endService, 5_000)
				play(R.raw.end_timer_beep, endService::run)
				return
			}
			keepAwake(workout)
			play(R.raw.end_interval_beep)
			nextCue = minOf(3L, (remaining - 1) / 1000).toInt()
		}
		if (nextCue > 0 && remaining <= nextCue * 1000L) {
			play(R.raw.beep)
			nextCue = ((remaining - 1) / 1000).toInt()
		}
		val nextDisplayedSecond = (seconds - 1) * 1000
		handler.postDelayed(tick, (workout.remaining() - nextDisplayedSecond).coerceAtLeast(0))
	}

	private fun keepAwake(workout: Workout) {
		wakeLock.acquire(workout.remaining() + 10_000)
	}

	private fun releaseWakeLock() {
		if (wakeLock.isHeld) wakeLock.release()
	}

	private fun play(@RawRes sound: Int, onFinished: () -> Unit = {}) {
		releasePlayer()
		val playback = MediaPlayer.create(this, sound)
		if (playback == null) {
			onFinished()
			return
		}
		player = playback

		fun finishPlayback(completedPlayer: MediaPlayer) {
			if (player !== completedPlayer) return
			releasePlayer()
			onFinished()
		}
		playback.setOnCompletionListener { finishPlayback(it) }
		playback.setOnErrorListener { failedPlayer, _, _ ->
			finishPlayback(failedPlayer)
			true
		}
		playback.setVolume(volumeLevel, volumeLevel)
		try {
			playback.start()
		} catch (_: IllegalStateException) {
			finishPlayback(playback)
		}
	}

	private fun setPlaybackVolume(volume: Float) {
		volumeLevel = volume
		player?.setVolume(volume, volume)
	}

	private fun releasePlayer() {
		val playback = player
		player = null
		playback?.release()
	}

	private fun notification(workout: Workout, seconds: Long = 0): Notification {
		val deadline = workout.deadline
		val label = if (deadline == null && workout.phase != Phase.DONE) "Paused" else workout.phase.label
		val timerVisibility = if (deadline == null) View.GONE else View.VISIBLE
		val content = RemoteViews(packageName, R.layout.notification_workout)
		content.setTextViewText(R.id.workout_phase, label)
		content.setViewVisibility(R.id.workout_countdown, timerVisibility)
		content.setViewVisibility(R.id.workout_separator, timerVisibility)
		if (deadline != null) {
			content.setTextViewText(R.id.workout_countdown, DateUtils.formatElapsedTime(seconds))
		}
		val open = Intent(this, MainActivity::class.java)
			.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
		return NotificationCompat.Builder(this, CHANNEL)
			.setSmallIcon(R.drawable.ic_stopwatch)
			.setContentTitle(label)
			.setShowWhen(false)
			.setStyle(NotificationCompat.DecoratedCustomViewStyle())
			.setCustomContentView(content)
			.setContentIntent(PendingIntent.getActivity(this, 0, open, PENDING_FLAGS))
			.setOngoing(true)
			.setOnlyAlertOnce(true)
			.setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
			.build()
	}

	override fun onDestroy() {
		handler.removeCallbacksAndMessages(null)
		scope.cancel()
		releaseWakeLock()
		releasePlayer()
		if (_state.value?.phase != Phase.DONE) _state.value = null
		super.onDestroy()
	}

	companion object {
		private const val CHANNEL = "workout"
		private const val NOTIFICATION = 1
		private const val PENDING_FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		private const val START = "start"
		private const val PAUSE = "pause"
		private const val RESUME = "resume"
		private const val END = "end"
		private const val VOLUME = "volume"
		private const val INTERVAL = "interval"
		private const val ID = "workout_id"
		private val _state = MutableStateFlow<Workout?>(null)
		val state = _state.asStateFlow()

		fun start(context: Context, interval: TimeInterval) {
			context.startForegroundService(
				Intent(context, WorkoutService::class.java)
					.setAction(START).putExtra(INTERVAL, Json.encodeToString(interval))
			)
		}

		private fun command(context: Context, workout: Workout, action: String) =
			Intent(context, WorkoutService::class.java).setAction(action).putExtra(ID, workout.id)

		fun pauseOrResume(context: Context, workout: Workout) {
			context.startService(command(context, workout, if (workout.deadline == null) RESUME else PAUSE))
		}

		fun end(context: Context, workout: Workout) {
			if (workout.phase == Phase.DONE) _state.compareAndSet(workout, null)
			else context.startService(command(context, workout, END))
		}

		fun setVolume(context: Context, workout: Workout, volume: Float) {
			context.startService(command(context, workout, VOLUME).putExtra(VOLUME, volume))
		}
	}
}
