package com.example.simpleintervaltimer.timer.presentation.timer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.presentation.KeepScreenOn
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.timer.presentation.components.LoadingScreen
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
		val showVolumeSlider by timerViewModel.showVolumeSlider.collectAsStateWithLifecycle()
		val done = workout.phase == Phase.DONE
		val running = workout.deadline != null
		val endAction = {
			if (done) WorkoutService.end(context, workout) else timerViewModel.setCloseDialogVisible(true)
		}
		KeepScreenOn()
		BackHandler(onBack = endAction)
		SimpleConfirmationDialog(
			showDialog = showCloseDialog,
			title = stringResource(R.string.end_timer),
			text = stringResource(R.string.end_timer_message),
			confirmButtonText = stringResource(R.string.end),
			dismissButtonText = stringResource(R.string.cancel),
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
		val displayTenths by remember(remaining) { derivedStateOf { remaining.longValue / 100 } }
		val seconds = displayTenths / 10
		val tenths = displayTenths % 10
		Timer(
			modifier = contentModifier,
			remainingIntervals = when (workout.remainingIntervals) {
				0 -> ""
				1 -> stringResource(R.string.last_interval)
				else -> workout.remainingIntervals.toString()
			},
			showDoneMessage = done,
			showVolumeSlider = showVolumeSlider,
			volumeLevel = volume,
			progress = {
				val duration = workout.duration
				if (duration > 0) (1f - remaining.longValue.toFloat() / duration).coerceIn(0f, 1f) else 1f
			},
			stateColor = when (workout.phase) {
				Phase.PREPARE -> Color.Yellow
				Phase.WORK -> Color.Green
				Phase.REST -> Color.Blue
				Phase.DONE -> Color.Cyan
			},
			time = if (seconds < 60) "%d,%d".format(seconds, tenths)
			else "%d:%02d,%d".format(seconds / 60, seconds % 60, tenths),
			stateNameRes = workout.phase.label,
			pauseResumeButtonIconResource = if (running) R.drawable.ic_pause else R.drawable.ic_play_arrow,
			pauseResumeButtonContentDescriptionRes = if (running) R.string.pause else R.string.resume,
			onPauseResumeButtonClick = { WorkoutService.pauseOrResume(context, workout) },
			onEndTimerButtonClick = endAction,
			onVolumeControlToggle = timerViewModel::toggleVolumeSlider,
			onVolumeChange = {
				timerViewModel.setVolume(it)
				WorkoutService.setVolume(context, workout, it)
			},
			onVolumeChangeFinished = timerViewModel::saveVolume
		)
	}
}

@Composable
private fun Timer(
	modifier: Modifier = Modifier,
	showDoneMessage: Boolean,
	showVolumeSlider: Boolean,
	volumeLevel: Float,
	remainingIntervals: String,
	progress: () -> Float,
	stateColor: Color,
	time: String,
	stateNameRes: Int,
	pauseResumeButtonIconResource: Int,
	pauseResumeButtonContentDescriptionRes: Int,
	onPauseResumeButtonClick: () -> Unit,
	onEndTimerButtonClick: () -> Unit,
	onVolumeControlToggle: () -> Unit,
	onVolumeChange: (Float) -> Unit,
	onVolumeChangeFinished: () -> Unit
) {
	Box(modifier = modifier.fillMaxSize()) {
		IconButton(
			modifier = Modifier
				.align(Alignment.TopStart)
				.padding(start = 8.dp, top = 8.dp),
			onClick = onEndTimerButtonClick
		) {
			Icon(
				modifier = Modifier.size(48.dp),
				painter = painterResource(R.drawable.ic_close),
				contentDescription = stringResource(R.string.end_timer)
			)
		}
		if (showDoneMessage) {
			Text(
				modifier = Modifier.align(Alignment.Center),
				text = stringResource(R.string.done),
				style = TextStyle(
					fontSize = 70.sp,
					fontWeight = FontWeight.Bold
				)
			)
			return@Box
		}

		Column(
			modifier = Modifier.align(Alignment.TopEnd),
			horizontalAlignment = Alignment.End
		) {
			IconButton(
				modifier = Modifier.padding(top = 8.dp, end = 8.dp),
				onClick = onVolumeControlToggle
			) {
				Icon(
					modifier = Modifier.size(48.dp),
					painter = painterResource(R.drawable.ic_volume_up),
					contentDescription = null
				)
			}
			if (showVolumeSlider) {
				val sliderState = rememberSliderState(value = volumeLevel)
				sliderState.value = volumeLevel
				Slider(
					state = sliderState,
					modifier = Modifier
						.fillMaxWidth()
						.padding(start = 20.dp, top = 8.dp, end = 20.dp),
					onValueChange = onVolumeChange,
					onValueChangeFinished = onVolumeChangeFinished
				)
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
					style = TextStyle(
						fontSize = 40.sp,
						fontWeight = FontWeight.Normal
					),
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
					text = stringResource(stateNameRes),
					style = TextStyle(
						fontSize = 70.sp,
						fontWeight = FontWeight.Bold
					),
					textAlign = TextAlign.Center
				)
				Button(
					modifier = Modifier.padding(all = 20.dp),
					onClick = onPauseResumeButtonClick
				) {
					Icon(
						modifier = Modifier.size(70.dp),
						painter = painterResource(pauseResumeButtonIconResource),
						contentDescription = stringResource(pauseResumeButtonContentDescriptionRes)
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
			style = TextStyle(
				fontSize = 80.sp,
				fontWeight = FontWeight.SemiBold
			)
		)
	}
}

@PreviewFontScale
@PreviewScreenSizes
@Preview
@Composable
fun TimerPreview() {
	AppTheme {
		Timer(
			showDoneMessage = false,
			remainingIntervals = "10",
			progress = { 0.5f },
			stateColor = Color.Green,
			time = "15,5",
			stateNameRes = R.string.work,
			pauseResumeButtonIconResource = R.drawable.ic_pause,
			pauseResumeButtonContentDescriptionRes = R.string.pause,
			onPauseResumeButtonClick = {},
			onEndTimerButtonClick = {},
			onVolumeControlToggle = {},
			onVolumeChange = {},
			onVolumeChangeFinished = {},
			showVolumeSlider = false,
			volumeLevel = 0.5f
		)
	}
}
