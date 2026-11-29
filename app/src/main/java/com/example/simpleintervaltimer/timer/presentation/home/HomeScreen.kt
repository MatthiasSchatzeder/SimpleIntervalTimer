package com.example.simpleintervaltimer.timer.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.simpleintervaltimer.R
import com.example.simpleintervaltimer.common.navigation.AppTab
import com.example.simpleintervaltimer.common.navigation.TabScaffold
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import com.example.simpleintervaltimer.timer.presentation.components.AppIconButton
import com.example.simpleintervaltimer.timer.presentation.components.PrimaryButton
import com.example.simpleintervaltimer.timer.presentation.components.SecondaryButton
import com.example.simpleintervaltimer.timer.presentation.components.time_interval_input.TimeIntervalInput
import com.example.simpleintervaltimer.ui.theme.AppTheme

@Composable
internal fun HomeScreen(
	appDataRepository: AppDataRepository,
	onNavigate: (NavKey) -> Unit,
	onStartTimer: (timeInterval: TimeInterval) -> Unit,
	modifier: Modifier = Modifier,
	homeViewModel: HomeViewModel = viewModel {
		HomeViewModel(appDataRepository)
	}
) {
	val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
	InputTextDialog(
		showDialog = !uiState.isLoading && uiState.showNameInput,
		onDismissRequest = { homeViewModel.dismissNameInput() },
		onConfirm = { name -> homeViewModel.saveInterval(name) }
	)
	HomeScreen(
		modifier = modifier,
		uiState = uiState,
		onNavigate = onNavigate,
		onIntervalChanged = homeViewModel::setInterval,
		onSave = homeViewModel::showNameInput,
		onStart = { homeViewModel.startTimer(onStartTimer) }
	)
}

@Composable
private fun HomeScreen(
	modifier: Modifier,
	uiState: HomeViewModel.UiState,
	onNavigate: (NavKey) -> Unit,
	onIntervalChanged: (TimeInterval) -> Unit,
	onSave: () -> Unit,
	onStart: () -> Unit
) {
	TabScaffold(
		selectedTab = AppTab.HOME,
		onNavigate = onNavigate,
		showTopBar = true,
		actions = {
			if (!uiState.isLoading) {
				AppIconButton(
					iconResourceId = R.drawable.ic_save,
					contentDescription = "Save interval",
					onClick = onSave
				)
			}
		}
	) {
		if (uiState.isLoading) return@TabScaffold
		Column(
			modifier = modifier
				.fillMaxSize()
				.padding(16.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
		) {
			TimeIntervalInput(
				initialTimeInterval = uiState.timeInterval,
				onTimeIntervalChanged = onIntervalChanged
			)
			Spacer(modifier = Modifier.height(8.dp))
			PrimaryButton(
				onClick = onStart
			) {
				Text(text = "Start Timer")
			}
		}
	}
}

@Composable
fun InputTextDialog(
	modifier: Modifier = Modifier,
	showDialog: Boolean,
	onDismissRequest: () -> Unit,
	onConfirm: (String) -> Unit
) {
	if (!showDialog) return
	var text by remember { mutableStateOf("") }
	AlertDialog(
		modifier = modifier,
		onDismissRequest = { onDismissRequest() },
		title = { Text("Enter Name") },
		text = {
			OutlinedTextField(
				value = text,
				textStyle = MaterialTheme.typography.bodyLarge,
				onValueChange = { text = it },
				label = { Text(text = "Name") }
			)
		},
		confirmButton = {
			PrimaryButton(
				text = "Confirm",
				onClick = { onConfirm(text) },
				compact = true
			)
		},
		dismissButton = {
			SecondaryButton(
				text = "Cancel",
				onClick = onDismissRequest,
				compact = true
			)
		}
	)
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
	AppTheme {
		HomeScreen(
			modifier = Modifier,
			uiState = HomeViewModel.UiState(isLoading = false),
			onNavigate = {},
			onIntervalChanged = {},
			onSave = {},
			onStart = {}
		)
	}
}
