package com.example.simpleintervaltimer.timer.presentation.timer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import com.example.simpleintervaltimer.timer.service.Phase
import com.example.simpleintervaltimer.timer.service.Workout
import com.example.simpleintervaltimer.timer.service.WorkoutService
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
internal fun TimerScreen(
	workout: Workout?,
	appDataRepository: AppDataRepository
) {
	Surface(
		modifier = Modifier.fillMaxSize(),
		color = MaterialTheme.colorScheme.background
	) {
		if (workout == null) return@Surface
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
		val contentModifier = Modifier.safeDrawingPadding()
		val volume = volumeLevel
		if (volume == null) {
			LoadingScreen(contentModifier)
			return@Surface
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
		val remainingTenths by remember(remaining) { derivedStateOf { remaining.longValue / 100 } }
		val seconds = remainingTenths / 10
		Timer(
			modifier = contentModifier,
			remainingIntervals = when (workout.remainingIntervals) {
				0 -> ""
				1 -> "Last Interval"
				else -> workout.remainingIntervals.toString()
			},
			showDoneMessage = workout.phase == Phase.DONE,
			volumeLevel = volume,
			progress = {
				val duration = workout.duration
				if (duration > 0) (1f - remaining.longValue.toFloat() / duration).coerceIn(0f, 1f) else 1f
			},
			stateColor = when (workout.phase) {
				Phase.PREPARE -> MaterialTheme.colorScheme.onSurfaceVariant
				Phase.WORK, Phase.DONE -> MaterialTheme.colorScheme.primary
				Phase.REST -> MaterialTheme.colorScheme.outline
			},
			time = when {
				seconds < 10 -> "%d,%d".format(seconds, remainingTenths % 10)
				seconds < 60 -> "%d".format(seconds)
				else -> "%d:%02d".format(seconds / 60, seconds % 60)
			},
			stateName = workout.phase.label,
			pauseResumeButtonIconResource = if (running) R.drawable.ic_pause else R.drawable.ic_play_arrow,
			pauseResumeButtonContentDescription = if (running) "Pause" else "Resume",
			onPauseResumeButtonClick = { WorkoutService.pauseOrResume(context, workout) },
			onEndTimerButtonClick = endAction,
			onVolumeChange = {
				timerViewModel.setVolume(it)
				WorkoutService.setVolume(context, workout, it)
			},
			onVolumeChangeFinished = timerViewModel::saveVolume
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Timer(
	modifier: Modifier = Modifier,
	showDoneMessage: Boolean,
	volumeLevel: Float,
	remainingIntervals: String,
	progress: () -> Float,
	stateColor: Color,
	time: String,
	stateName: String,
	pauseResumeButtonIconResource: Int,
	pauseResumeButtonContentDescription: String,
	onPauseResumeButtonClick: () -> Unit,
	onEndTimerButtonClick: () -> Unit,
	onVolumeChange: (Float) -> Unit,
	onVolumeChangeFinished: () -> Unit
) {
	Box(modifier = modifier.fillMaxSize()) {
		AppIconButton(
			iconResourceId = R.drawable.ic_close,
			contentDescription = "End Timer",
			modifier = Modifier
				.align(Alignment.TopStart)
				.padding(start = 8.dp, top = 8.dp),
			onClick = onEndTimerButtonClick,
			iconModifier = Modifier.size(48.dp)
		)
		if (showDoneMessage) {
			Text(
				modifier = Modifier.align(Alignment.Center),
				text = "Done",
				style = MaterialTheme.typography.displayMedium
			)
			return@Box
		}

		var showVolumeSheet by rememberSaveable { mutableStateOf(false) }
		AppIconButton(
			iconResourceId = R.drawable.ic_volume_up,
			contentDescription = "Timer volume",
			modifier = Modifier
				.align(Alignment.TopEnd)
				.padding(top = 8.dp, end = 8.dp),
			onClick = { showVolumeSheet = true },
			iconModifier = Modifier.size(48.dp)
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

		Column(
			modifier = Modifier.fillMaxSize(),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier.weight(1f),
				contentAlignment = Alignment.BottomCenter
			) {
				Text(
					modifier = Modifier
						.fillMaxWidth()
						.padding(bottom = 20.dp),
					text = remainingIntervals,
					style = MaterialTheme.typography.displaySmall,
					textAlign = TextAlign.Center
				)
			}
			ProgressTimer(
				progress = progress,
				color = stateColor,
				timeString = time
			)
			Column(
				modifier = Modifier.weight(1f),
				horizontalAlignment = Alignment.CenterHorizontally
			) {
				Text(
					modifier = Modifier
						.fillMaxWidth()
						.padding(top = 20.dp),
					text = stateName,
					style = MaterialTheme.typography.displayMedium,
					textAlign = TextAlign.Center
				)
				PrimaryButton(
					modifier = Modifier.padding(all = 20.dp),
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
	}
}

@Composable
private fun ProgressTimer(
	progress: () -> Float,
	color: Color,
	timeString: String
) {
	Box(contentAlignment = Alignment.Center) {
		CircularProgressIndicator(
			progress = progress,
			modifier = Modifier.size(300.dp),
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
		Surface {
			Timer(
				showDoneMessage = false,
				remainingIntervals = "10",
				progress = { 0.5f },
				stateColor = if (paused) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
				time = "15",
				stateName = if (paused) Phase.REST.label else Phase.WORK.label,
				pauseResumeButtonIconResource = if (paused) R.drawable.ic_play_arrow else R.drawable.ic_pause,
				pauseResumeButtonContentDescription = if (paused) "Resume" else "Pause",
				onPauseResumeButtonClick = {},
				onEndTimerButtonClick = {},
				onVolumeChange = {},
				onVolumeChangeFinished = {},
				volumeLevel = 0.5f
			)
		}
	}
}
