package com.example.simpleintervaltimer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable

@Composable
fun AppTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	content: @Composable () -> Unit
) {
	MaterialExpressiveTheme(
		colorScheme = if (darkTheme) darkScheme else lightScheme,
		typography = AppTypography,
		content = content
	)
}
