@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.example.simpleintervaltimer.timer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
fun PrimaryButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
	content: @Composable RowScope.() -> Unit,
) {
	Button(
		onClick = onClick,
		modifier = modifier
			.then(
				if (compact) Modifier else Modifier
					.heightIn(min = 50.dp)
					.fillMaxWidth()
			)
			.widthIn(max = 500.dp),
		enabled = !disabled && !loading,
		shape = MaterialTheme.shapes.extraExtraLarge,
		contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
		colors = ButtonDefaults.buttonColors(
			containerColor = MaterialTheme.colorScheme.primary,
			contentColor = MaterialTheme.colorScheme.onPrimary,
			disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
			disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
		),
	) {
		if (loading) {
			LoadingIndicator(modifier = Modifier.size(24.dp))
		} else {
			content()
		}
	}
}

@Composable
fun PrimaryButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
) {
	PrimaryButton(
		onClick = onClick,
		modifier = modifier,
		disabled = disabled,
		loading = loading,
		compact = compact,
	) {
		Text(text = text)
	}
}

@Composable
fun SecondaryButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
	content: @Composable RowScope.() -> Unit,
) {
	OutlinedButton(
		onClick = onClick,
		modifier = modifier
			.then(
				if (compact) Modifier else Modifier
					.heightIn(min = 50.dp)
					.fillMaxWidth()
			)
			.widthIn(max = 500.dp),
		enabled = !disabled && !loading,
		shape = MaterialTheme.shapes.extraExtraLarge,
		contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
		border = ButtonDefaults.outlinedButtonBorder(enabled = !disabled),
		colors = ButtonDefaults.outlinedButtonColors(
			containerColor = MaterialTheme.colorScheme.surface,
			contentColor = MaterialTheme.colorScheme.onSurface,
			disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
			disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
		),
	) {
		if (loading) {
			LoadingIndicator(modifier = Modifier.size(24.dp))
		} else {
			content()
		}
	}
}

@Composable
fun SecondaryButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
) {
	SecondaryButton(
		onClick = onClick,
		modifier = modifier,
		disabled = disabled,
		loading = loading,
		compact = compact,
	) {
		Text(text = text)
	}
}

@Composable
fun DestructiveButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
	content: @Composable RowScope.() -> Unit,
) {
	Button(
		onClick = onClick,
		modifier = modifier
			.then(
				if (compact) Modifier else Modifier
					.heightIn(min = 50.dp)
					.fillMaxWidth()
			)
			.widthIn(max = 500.dp),
		enabled = !disabled && !loading,
		shape = MaterialTheme.shapes.extraExtraLarge,
		contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
		colors = ButtonDefaults.buttonColors(
			containerColor = MaterialTheme.colorScheme.error,
			contentColor = MaterialTheme.colorScheme.onError,
			disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
			disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
		),
	) {
		if (loading) {
			LoadingIndicator(modifier = Modifier.size(24.dp))
		} else {
			content()
		}
	}
}

@Composable
fun DestructiveButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	disabled: Boolean = false,
	loading: Boolean = false,
	compact: Boolean = false,
) {
	DestructiveButton(
		onClick = onClick,
		modifier = modifier,
		disabled = disabled,
		loading = loading,
		compact = compact,
	) {
		Text(text = text)
	}
}

@Composable
fun LabelButton(
	text: String,
	@DrawableRes iconResourceId: Int,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	OutlinedButton(
		onClick = onClick,
		modifier = modifier,
	) {
		Icon(painter = painterResource(iconResourceId), contentDescription = null)
		Spacer(modifier = Modifier.size(8.dp))
		Text(text)
	}
}

@Composable
fun AppIconButton(
	@DrawableRes iconResourceId: Int,
	contentDescription: String?,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	iconModifier: Modifier = Modifier,
) {
	IconButton(onClick = onClick, modifier = modifier) {
		Icon(
			painter = painterResource(iconResourceId),
			contentDescription = contentDescription,
			modifier = iconModifier,
		)
	}
}

@Preview
@Composable
private fun ButtonsPreview() {
	AppTheme {
		Surface {
			Column(
				modifier = Modifier.padding(8.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp)
			) {
				PrimaryButton("Primary", onClick = {})
				SecondaryButton("Secondary", onClick = {})
				DestructiveButton("Destructive", onClick = {})
				PrimaryButton("Primary", onClick = {}, compact = true)
				SecondaryButton("Secondary", onClick = {}, compact = true)
				DestructiveButton("Destructive", onClick = {}, compact = true)
				LabelButton("Label", R.drawable.ic_play_arrow, onClick = {})
			}
		}
	}
}
