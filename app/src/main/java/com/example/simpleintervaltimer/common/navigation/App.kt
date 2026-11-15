package com.example.simpleintervaltimer.common.navigation

import android.content.pm.ActivityInfo
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.presentation.LockScreenOrientation
import com.example.simpleintervaltimer.timer.presentation.edit_interval.EditStoredTimeIntervalScreen
import com.example.simpleintervaltimer.timer.presentation.home.HomeScreen
import com.example.simpleintervaltimer.timer.presentation.interval_list.IntervalListScreen
import com.example.simpleintervaltimer.timer.presentation.timer.TimerScreen

@Composable
fun App() {
	val navigationState = rememberAppNavigationState()
	val entries = entryProvider {
		entry<HomeRoute> {
			HomeScreen(onStartTimer = { navigationState.navigate(TimerRoute(it)) })
		}
		entry<IntervalListRoute> {
			IntervalListScreen(
				onStartTimer = { navigationState.navigate(TimerRoute(it)) },
				onEditTimeInterval = { navigationState.navigate(EditStoredTimeIntervalRoute(it)) }
			)
		}
		entry<EditStoredTimeIntervalRoute> { route ->
			EditStoredTimeIntervalScreen(
				storedTimeIntervalId = route.storedTimeIntervalId,
				onEditFinished = navigationState::goBack
			)
		}
		entry<TimerRoute> { route ->
			TimerScreen(timeInterval = route.timeInterval, onEndTimer = navigationState::goBack)
		}
	}
	Scaffold(
		bottomBar = { BottomNavBar(navigationState) }
	) { innerPadding ->
		LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
		NavDisplay(
			backStack = navigationState.backStack,
			entryProvider = entries,
			entryDecorators = listOf(
				rememberSaveableStateHolderNavEntryDecorator(),
				rememberViewModelStoreNavEntryDecorator()
			),
			onBack = navigationState::goBack,
			modifier = Modifier.padding(innerPadding),
			transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
			popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
			predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None }
		)
	}
}

internal enum class AppTab(@StringRes val nameRes: Int, val route: NavKey, val icon: ImageVector) {
	HOME(R.string.home, HomeRoute, Icons.Filled.Home),
	INTERVAL_LIST(R.string.my_intervals, IntervalListRoute, Icons.AutoMirrored.Filled.List)
}

@Composable
private fun BottomNavBar(navigationState: AppNavigationState) {
	AnimatedVisibility(
		visible = AppTab.entries.any { it.route == navigationState.currentRoute },
		enter = expandVertically(),
		exit = shrinkVertically()
	) {
		NavigationBar {
			AppTab.entries.forEach { tab ->
				NavigationBarItem(
					label = { Text(stringResource(tab.nameRes)) },
					icon = { Icon(tab.icon, stringResource(tab.nameRes)) },
					selected = navigationState.currentRoute == tab.route,
					onClick = { navigationState.navigate(tab.route) }
				)
			}
		}
	}
}

