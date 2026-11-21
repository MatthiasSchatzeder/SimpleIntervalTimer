package com.example.simpleintervaltimer.timer.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import com.example.simpleintervaltimer.timer.domain.models.TimeInterval
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuickStartViewModel(
	private val appDataRepository: AppDataRepository
) : ViewModel() {
	private val _uiState = MutableStateFlow(UiState())
	val uiState: StateFlow<UiState> = _uiState

	init {
		viewModelScope.launch {
			_uiState.value = UiState(isLoading = true)
			appDataRepository.quickStartTimeInterval.collect { interval ->
				_uiState.value = _uiState.value.copy(isLoading = false, timeInterval = interval)
			}
		}
	}

	data class UiState(
		val isLoading: Boolean = false,
		val showNameInput: Boolean = false,
		val timeInterval: TimeInterval = TimeInterval(30_000, 30_000, 10)
	)

	fun setInterval(timeInterval: TimeInterval) {
		_uiState.value = _uiState.value.copy(timeInterval = timeInterval)
	}

	fun showNameInput() {
		_uiState.value = _uiState.value.copy(showNameInput = true)
	}

	fun dismissNameInput() {
		_uiState.value = _uiState.value.copy(showNameInput = false)
	}

	fun saveInterval(intervalName: String) {
		dismissNameInput()
		val interval = _uiState.value.timeInterval
		val name = intervalName.ifBlank { DEFAULT_TIME_INTERVAL_NAME }
		viewModelScope.launch {
			appDataRepository.saveQuickStartPreset(name, interval)
		}
	}

	fun startTimer(onStartTimer: (timeInterval: TimeInterval) -> Unit) {
		val interval = _uiState.value.timeInterval
		viewModelScope.launch {
			appDataRepository.updateQuickStartTimeInterval(interval)
		}
		onStartTimer(interval)
	}

	companion object {
		const val DEFAULT_TIME_INTERVAL_NAME = "My Time Interval"
	}
}
