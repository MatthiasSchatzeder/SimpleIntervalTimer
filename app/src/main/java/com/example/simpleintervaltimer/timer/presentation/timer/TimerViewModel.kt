package com.example.simpleintervaltimer.timer.presentation.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simpleintervaltimer.timer.data.repositories.AppDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerViewModel(private val appDataRepository: AppDataRepository) : ViewModel() {
	private val _volumeLevel = MutableStateFlow<Float?>(null)
	val volumeLevel = _volumeLevel.asStateFlow()
	private val _showCloseDialog = MutableStateFlow(false)
	val showCloseDialog = _showCloseDialog.asStateFlow()
	private val _showVolumeSlider = MutableStateFlow(false)
	val showVolumeSlider = _showVolumeSlider.asStateFlow()

	init {
		viewModelScope.launch { _volumeLevel.value = appDataRepository.getVolumeLevel() }
	}

	fun setCloseDialogVisible(visible: Boolean) {
		_showCloseDialog.value = visible
	}

	fun toggleVolumeSlider() {
		_showVolumeSlider.value = !_showVolumeSlider.value
	}

	fun setVolume(level: Float) {
		_volumeLevel.value = level
	}

	fun saveVolume() {
		val level = _volumeLevel.value ?: return
		viewModelScope.launch { appDataRepository.updateVolumeLevel(level) }
	}
}
