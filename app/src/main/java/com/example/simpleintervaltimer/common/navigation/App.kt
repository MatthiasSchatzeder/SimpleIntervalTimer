package com.example.simpleintervaltimer.common.navigation

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.simpleintervaltimer.MainApplication
import com.example.simpleintervaltimer.common.presentation.LockScreenOrientation
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import com.example.simpleintervaltimer.timer.presentation.edit_interval.EditStoredTimeIntervalScreen
import com.example.simpleintervaltimer.timer.presentation.home.HomeScreen
import com.example.simpleintervaltimer.timer.presentation.interval_list.IntervalListScreen
import com.example.simpleintervaltimer.timer.presentation.timer.TimerScreen
import com.example.simpleintervaltimer.timer.service.WorkoutService

@Composable
fun App() {
	val application = LocalContext.current.applicationContext as MainApplication
	val navigationState = rememberAppNavigationState()
	val workout by WorkoutService.state.collectAsStateWithLifecycle()
	val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
	val startWorkout: (TimeInterval) -> Unit = { interval ->
		WorkoutService.start(application, interval)
		if (application.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
			permission.launch(Manifest.permission.POST_NOTIFICATIONS)
		}
	}
	LaunchedEffect(workout?.id) {
		val current = workout
		if (current != null) navigationState.navigate(TimerRoute(current.interval))
		else if (navigationState.currentRoute is TimerRoute) navigationState.goBack()
	}
	val timerTransition = fadeIn(tween(250)) togetherWith fadeOut(tween(250))
	LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
	NavDisplay(
		backStack = navigationState.backStack,
		entryProvider = entryProvider {
			entry<HomeRoute> {
				HomeScreen(
					onNavigate = navigationState::navigate,
					appDataRepository = application.appDataRepository,
					onStartTimer = startWorkout
				)
			}
			entry<IntervalListRoute> {
				IntervalListScreen(
					onNavigate = navigationState::navigate,
					appDataRepository = application.appDataRepository,
					onStartTimer = startWorkout,
					onEditTimeInterval = { navigationState.navigate(EditStoredTimeIntervalRoute(it)) }
				)
			}
			entry<EditStoredTimeIntervalRoute> { route ->
				EditStoredTimeIntervalScreen(
					appDataRepository = application.appDataRepository,
					storedTimeIntervalId = route.storedTimeIntervalId,
					onEditFinished = navigationState::goBack
				)
			}
			entry<TimerRoute>(
				metadata = NavDisplay.transitionSpec { timerTransition } +
						NavDisplay.popTransitionSpec { timerTransition } +
						NavDisplay.predictivePopTransitionSpec { timerTransition }
			) {
				TimerScreen(
					workout = workout,
					appDataRepository = application.appDataRepository
				)
			}
		},
		entryDecorators = listOf(
			rememberSaveableStateHolderNavEntryDecorator(),
			rememberViewModelStoreNavEntryDecorator()
		),
		onBack = navigationState::goBack,
		modifier = Modifier.fillMaxSize(),
		transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
		popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
		predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None }
	)
}
