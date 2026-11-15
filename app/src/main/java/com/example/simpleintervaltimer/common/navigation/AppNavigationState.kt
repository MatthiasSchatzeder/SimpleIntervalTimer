package com.example.simpleintervaltimer.common.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import kotlinx.serialization.Serializable

@Serializable
internal data object HomeRoute : NavKey

@Serializable
internal data object IntervalListRoute : NavKey

@Serializable
internal data class TimerRoute(val timeInterval: TimeInterval) : NavKey

@Serializable
internal data class EditStoredTimeIntervalRoute(val storedTimeIntervalId: String) : NavKey

@Composable
internal fun rememberAppNavigationState(): AppNavigationState {
	val backStack = rememberNavBackStack(HomeRoute)
	return remember(backStack) { AppNavigationState(backStack) }
}

internal class AppNavigationState(val backStack: NavBackStack<NavKey>) {
	val currentRoute: NavKey
		get() = backStack.last()

	fun navigate(route: NavKey) {
		if (route == currentRoute) return
		if (AppTab.entries.any { it.route == route }) {
			// Keep Home at the base so Back from My Intervals returns Home.
			while (backStack.size > 1) backStack.removeLastOrNull()
			if (route != HomeRoute) backStack.add(route)
		} else {
			backStack.add(route)
		}
	}

	fun goBack() {
		if (backStack.size > 1) backStack.removeLastOrNull()
	}
}
