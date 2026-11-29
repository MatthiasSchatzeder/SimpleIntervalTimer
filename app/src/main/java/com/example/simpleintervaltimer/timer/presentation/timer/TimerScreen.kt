package com.example.simpleintervaltimer.timer.presentation.timer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.presentation.KeepScreenOn
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.timer.presentation.components.AppIconButton
import com.example.simpleintervaltimer.timer.presentation.components.LoadingScreen
import com.example.simpleintervaltimer.timer.presentation.components.PrimaryButton
import com.example.simpleintervaltimer.timer.presentation.components.SimpleConfirmationDialog
import com.example.simpleintervaltimer.timer.presentation.components.TopBarScaffold
import com.example.simpleintervaltimer.timer.service.Phase
import com.example.simpleintervaltimer.timer.service.Workout
import com.example.simpleintervaltimer.timer.service.WorkoutService
import com.example.simpleintervaltimer.timer.service.countdownSeconds
import com.example.simpleintervaltimer.timer.service.formatCountdown
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
internal fun TimerScreen(
	workout: Workout?,
	appDataRepository: AppDataRepository
) {
	if (workout == null) return
	val timerViewModel = viewModel { TimerViewModel(appDataRepository) }
	val context = LocalContext.current
	val volumeLevel by timerViewModel.volumeLevel.collectAsStateWithLifecycle()
	val showCloseDialog by timerViewModel.showCloseDialog.collectAsStateWithLifecycle()
	val running = workout.deadline != null
	val endAction = {
		if (workout.phase == Phase.DONE) WorkoutService.end(context, workout) else timerViewModel.setCloseDialogVisible(true)
	}
	KeepScreenOn()
	BackHandler(onBack = endAction)
	SimpleConfirmationDialog(
		showDialog = showCloseDialog,
		title = "End Timer",
		text = "Are you sure you want to end the timer?",
		confirmButtonText = "End",
		dismissButtonText = "Cancel",
		destructive = true,
		onConfirm = {
			timerViewModel.setCloseDialogVisible(false)
			WorkoutService.end(context, workout)
		},
		onDismissRequest = { timerViewModel.setCloseDialogVisible(false) }
	)
	val volume = volumeLevel
	TopBarScaffold(
		onBack = endAction,
		actions = {
			if (volume != null && workout.phase != Phase.DONE) {
				TimerVolumeAction(
					volumeLevel = volume,
					onVolumeChange = {
						timerViewModel.setVolume(it)
						WorkoutService.setVolume(context, workout, it)
					},
					onVolumeChangeFinished = timerViewModel::saveVolume
				)
			}
		}
	) {
		if (volume == null) {
			LoadingScreen()
			return@TopBarScaffold
		}
		val remaining = remember(workout) { mutableLongStateOf(workout.remaining()) }
		val lifecycle = LocalLifecycleOwner.current.lifecycle
		LaunchedEffect(workout, lifecycle) {
			if (running) {
				lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
					do {
						withFrameNanos { remaining.longValue = workout.remaining() }
					} while (remaining.longValue > 0)
				}
			}
		}
		val seconds by remember(remaining) { derivedStateOf { countdownSeconds(remaining.longValue) } }
		Timer(
			remainingIntervals = when (workout.remainingIntervals) {
				0 -> ""
				1 -> "Last Interval"
				else -> workout.remainingIntervals.toString()
			},
			showDoneMessage = workout.phase == Phase.DONE,
			progress = {
				val duration = workout.duration
				if (duration > 0) (1f - remaining.longValue.toFloat() / duration).coerceIn(0f, 1f) else 1f
			},
			stateColor = when (workout.phase) {
				Phase.PREPARE -> MaterialTheme.colorScheme.onSurfaceVariant
				Phase.GO, Phase.DONE -> MaterialTheme.colorScheme.primary
				Phase.PAUSE -> MaterialTheme.colorScheme.outline
			},
			time = formatCountdown(seconds),
			stateName = workout.phase.label,
			pauseResumeButtonIconResource = if (running) R.drawable.ic_pause else R.drawable.ic_play_arrow,
			pauseResumeButtonContentDescription = if (running) "Pause" else "Resume",
			onPauseResumeButtonClick = { WorkoutService.pauseOrResume(context, workout) }
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimerVolumeAction(
	volumeLevel: Float,
	onVolumeChange: (Float) -> Unit,
	onVolumeChangeFinished: () -> Unit
) {
	var showVolumeSheet by rememberSaveable { mutableStateOf(false) }
	AppIconButton(
		iconResourceId = R.drawable.ic_volume_up,
		contentDescription = "Timer volume",
		onClick = { showVolumeSheet = true }
	)
	if (showVolumeSheet) {
		ModalBottomSheet(onDismissRequest = { showVolumeSheet = false }) {
			Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
				Text(text = "Timer volume", style = MaterialTheme.typography.titleLarge)
				val sliderState = rememberSliderState(value = volumeLevel)
				sliderState.value = volumeLevel
				Slider(
					state = sliderState,
					onValueChange = onVolumeChange,
					onValueChangeFinished = onVolumeChangeFinished,
					modifier = Modifier.fillMaxWidth()
				)
			}
		}
	}
}

@Composable
private fun Timer(
	modifier: Modifier = Modifier,
	showDoneMessage: Boolean,
	remainingIntervals: String,
	progress: () -> Float,
	stateColor: Color,
	time: String,
	stateName: String,
	pauseResumeButtonIconResource: Int,
	pauseResumeButtonContentDescription: String,
	onPauseResumeButtonClick: () -> Unit
) {
	if (showDoneMessage) {
		Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
			Text(text = "Done", style = MaterialTheme.typography.displayMedium)
		}
		return
	}

	Column(
		modifier = modifier.fillMaxSize(),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Column(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth(),
			verticalArrangement = Arrangement.Center,
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Text(
				modifier = Modifier.padding(bottom = 20.dp),
				text = remainingIntervals,
				style = MaterialTheme.typography.displaySmall,
				textAlign = TextAlign.Center
			)
			ProgressTimer(
				modifier = Modifier.weight(1f, fill = false),
				progress = progress,
				color = stateColor,
				timeString = time
			)
			Text(
				modifier = Modifier.padding(top = 20.dp),
				text = stateName,
				style = MaterialTheme.typography.displayMedium,
				textAlign = TextAlign.Center
			)
		}
		PrimaryButton(
			modifier = Modifier.padding(20.dp),
			onClick = onPauseResumeButtonClick,
			compact = true
		) {
			Icon(
				modifier = Modifier.size(70.dp),
				painter = painterResource(pauseResumeButtonIconResource),
				contentDescription = pauseResumeButtonContentDescription
			)
		}
	}
}

@Composable
private fun ProgressTimer(
	modifier: Modifier,
	progress: () -> Float,
	color: Color,
	timeString: String
) {
	Box(
		modifier = modifier
			.sizeIn(maxWidth = 300.dp, maxHeight = 300.dp)
			.aspectRatio(1f),
		contentAlignment = Alignment.Center
	) {
		CircularProgressIndicator(
			progress = progress,
			modifier = Modifier.fillMaxSize(),
			color = color,
			strokeWidth = 10.dp
		)
		Text(
			text = timeString,
			style = MaterialTheme.typography.displayLarge
		)
	}
}

//@PreviewFontScale
//@PreviewScreenSizes
@Preview
@Composable
fun TimerPreview() {
	TimerPreviewContent(paused = false)
}

@Preview(name = "Paused")
@Composable
private fun PausedTimerPreview() {
	TimerPreviewContent(paused = true)
}

@Composable
private fun TimerPreviewContent(paused: Boolean) {
	AppTheme {
		TopBarScaffold(onBack = {}, actions = { TimerVolumeAction(0.5f, {}, {}) }) {
			Timer(
				showDoneMessage = false,
				remainingIntervals = "10",
				progress = { 0.5f },
				stateColor = if (paused) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
				time = "15",
				stateName = if (paused) Phase.PAUSE.label else Phase.GO.label,
				pauseResumeButtonIconResource = if (paused) R.drawable.ic_play_arrow else R.drawable.ic_pause,
				pauseResumeButtonContentDescription = if (paused) "Resume" else "Pause",
				onPauseResumeButtonClick = {}
			)
		}
	}
}
