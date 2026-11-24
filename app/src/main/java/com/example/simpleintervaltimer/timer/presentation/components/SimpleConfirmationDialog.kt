package com.example.simpleintervaltimer.timer.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
fun SimpleConfirmationDialog(
	modifier: Modifier = Modifier,
	showDialog: Boolean,
	title: String,
	text: String? = null,
	confirmButtonText: String,
	dismissButtonText: String,
	destructive: Boolean = false,
	onConfirm: () -> Unit,
	onDismissRequest: () -> Unit
) {
	if (!showDialog) return
	AlertDialog(
		modifier = modifier,
		title = { Text(title) },
		text = { text?.let { Text(it) } },
		onDismissRequest = { onDismissRequest() },
		confirmButton = {
			if (destructive) {
				DestructiveButton(text = confirmButtonText, onClick = onConfirm, compact = true)
			} else {
				PrimaryButton(text = confirmButtonText, onClick = onConfirm, compact = true)
			}
		},
		dismissButton = {
			SecondaryButton(text = dismissButtonText, onClick = onDismissRequest, compact = true)
		}
	)
}

@Preview(showBackground = true)
@Composable
fun SimpleConfirmationDialogPreview() {
	AppTheme {
		SimpleConfirmationDialog(
			showDialog = true,
			title = "Title: this is some long title of this button that is very long",
			confirmButtonText = stringResource(R.string.confirm),
			dismissButtonText = stringResource(R.string.dismiss),
			onConfirm = {},
			onDismissRequest = {}
		)
	}
}
