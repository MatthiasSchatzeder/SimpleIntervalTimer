package com.example.simpleintervaltimer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

private val defaultTypography = Typography()

internal val AppTypography = Typography(
	displayLarge = defaultTypography.displayLarge.withMonospace(),
	displayMedium = defaultTypography.displayMedium.withMonospace(),
	displaySmall = defaultTypography.displaySmall.withMonospace(),
	headlineLarge = defaultTypography.headlineLarge.withMonospace(),
	headlineMedium = defaultTypography.headlineMedium.withMonospace(),
	headlineSmall = defaultTypography.headlineSmall.withMonospace(),
	titleLarge = defaultTypography.titleLarge.withMonospace(),
	titleMedium = defaultTypography.titleMedium.withMonospace(),
	titleSmall = defaultTypography.titleSmall.withMonospace(),
	bodyLarge = defaultTypography.bodyLarge.withMonospace(),
	bodyMedium = defaultTypography.bodyMedium.withMonospace(),
	bodySmall = defaultTypography.bodySmall.withMonospace(),
	labelLarge = defaultTypography.labelLarge.withMonospace(),
	labelMedium = defaultTypography.labelMedium.withMonospace(),
	labelSmall = defaultTypography.labelSmall.withMonospace(),
)

private fun TextStyle.withMonospace() = copy(fontFamily = FontFamily.Monospace)
