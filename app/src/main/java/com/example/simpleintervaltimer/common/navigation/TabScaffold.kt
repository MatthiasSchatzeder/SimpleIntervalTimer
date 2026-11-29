package com.example.simpleintervaltimer.common.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation3.runtime.NavKey
import com.example.simpleintervaltimer.R

@Composable
internal fun TabScaffold(
	selectedTab: AppTab,
	onNavigate: (NavKey) -> Unit,
	showTopBar: Boolean = false,
	actions: @Composable RowScope.() -> Unit = {},
	content: @Composable () -> Unit
) {
	Scaffold(
		modifier = Modifier.fillMaxSize(),
		topBar = {
			if (showTopBar) TopAppBar(title = {}, actions = actions)
		},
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

internal enum class AppTab(val label: String, val route: NavKey, @DrawableRes val iconRes: Int) {
	HOME("Home", HomeRoute, R.drawable.ic_home),
	INTERVAL_LIST("My Intervals", IntervalListRoute, R.drawable.ic_list)
}

@Composable
private fun BottomNavBar(selectedTab: AppTab, onNavigate: (NavKey) -> Unit) {
	NavigationBar {
		AppTab.entries.forEach { tab ->
			NavigationBarItem(
				label = { Text(tab.label) },
				icon = { Icon(painterResource(tab.iconRes), tab.label) },
				selected = selectedTab == tab,
				onClick = { onNavigate(tab.route) }
			)
		}
	}
}
