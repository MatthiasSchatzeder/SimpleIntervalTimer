package com.example.simpleintervaltimer.common.navigation

import android.content.pm.ActivityInfo
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.simpleintervaltimer.MainApplication
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.presentation.LockScreenOrientation
import com.example.simpleintervaltimer.timer.presentation.edit_interval.EditStoredTimeIntervalScreen
import com.example.simpleintervaltimer.timer.presentation.home.HomeScreen
import com.example.simpleintervaltimer.timer.presentation.interval_list.IntervalListScreen
import com.example.simpleintervaltimer.timer.presentation.timer.TimerScreen

@Composable
fun App() {
	val application = LocalContext.current.applicationContext as MainApplication
	val navigationState = rememberAppNavigationState()
	val timerTransition = fadeIn(tween(250)) togetherWith fadeOut(tween(250))
	LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
	NavDisplay(
		backStack = navigationState.backStack,
		entryProvider = entryProvider {
			entry<HomeRoute> {
				TabScaffold(AppTab.HOME, navigationState::navigate) {
					HomeScreen(
						appDataRepository = application.appDataRepository,
						onStartTimer = { navigationState.navigate(TimerRoute(it)) }
					)
				}
			}
			entry<IntervalListRoute> {
				TabScaffold(AppTab.INTERVAL_LIST, navigationState::navigate) {
					IntervalListScreen(
						appDataRepository = application.appDataRepository,
						onStartTimer = { navigationState.navigate(TimerRoute(it)) },
						onEditTimeInterval = { navigationState.navigate(EditStoredTimeIntervalRoute(it)) }
					)
				}
			}
			entry<EditStoredTimeIntervalRoute> { route ->
				FullScreen {
					EditStoredTimeIntervalScreen(
						appDataRepository = application.appDataRepository,
						storedTimeIntervalId = route.storedTimeIntervalId,
						onEditFinished = navigationState::goBack
					)
				}
			}
			entry<TimerRoute>(
				metadata = NavDisplay.transitionSpec { timerTransition } +
						NavDisplay.popTransitionSpec { timerTransition } +
						NavDisplay.predictivePopTransitionSpec { timerTransition }
			) { route ->
				FullScreen {
					TimerScreen(
						timeInterval = route.timeInterval,
						appDataRepository = application.appDataRepository,
						onEndTimer = navigationState::goBack
					)
				}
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

@Composable
private fun TabScaffold(
	selectedTab: AppTab,
	onNavigate: (NavKey) -> Unit,
	content: @Composable () -> Unit
) {
	Scaffold(
		modifier = Modifier.fillMaxSize(),
		bottomBar = { BottomNavBar(selectedTab, onNavigate) }
	) { innerPadding ->
		Box(
			Modifier
				.padding(innerPadding)
				.consumeWindowInsets(innerPadding)
		) {
			content()
		}
	}
}

@Composable
private fun FullScreen(content: @Composable () -> Unit) {
	Surface(
		modifier = Modifier.fillMaxSize(),
		color = MaterialTheme.colorScheme.background
	) {
		Box(
			Modifier
				.fillMaxSize()
				.safeDrawingPadding()
		) {
			content()
		}
	}
}

internal enum class AppTab(@StringRes val nameRes: Int, val route: NavKey, @DrawableRes val iconRes: Int) {
	HOME(R.string.home, HomeRoute, R.drawable.ic_home),
	INTERVAL_LIST(R.string.my_intervals, IntervalListRoute, R.drawable.ic_list)
}

@Composable
private fun BottomNavBar(selectedTab: AppTab, onNavigate: (NavKey) -> Unit) {
	NavigationBar {
		AppTab.entries.forEach { tab ->
			NavigationBarItem(
				label = { Text(stringResource(tab.nameRes)) },
				icon = { Icon(painterResource(tab.iconRes), stringResource(tab.nameRes)) },
				selected = selectedTab == tab,
				onClick = { onNavigate(tab.route) }
			)
		}
	}
}

