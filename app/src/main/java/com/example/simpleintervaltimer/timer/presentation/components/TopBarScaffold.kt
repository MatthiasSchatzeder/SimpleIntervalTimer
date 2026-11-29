package com.example.simpleintervaltimer.timer.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.simpleintervaltimer.R

@Composable
internal fun TopBarScaffold(
	title: String? = null,
	onBack: () -> Unit,
	actions: @Composable RowScope.() -> Unit = {},
	content: @Composable () -> Unit
) {
	Scaffold(
		topBar = {
			TopAppBar(
				title = { if (title != null) Text(title) },
				navigationIcon = {
					AppIconButton(
						iconResourceId = R.drawable.ic_keyboard_arrow_up,
						contentDescription = "Back",
						onClick = onBack,
						iconModifier = Modifier.rotate(if (LocalLayoutDirection.current == LayoutDirection.Ltr) -90f else 90f)
					)
				},
				actions = actions
			)
		}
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
