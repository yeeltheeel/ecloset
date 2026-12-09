package com.example.ecloset.user.local.viewmodels

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.data.repo.WeatherRepository
import com.example.ecloset.user.local.LocationInfo
import com.example.ecloset.user.local.WeatherState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.ecloset.user.local.WeatherUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class WeatherViewModel @Inject constructor(
	private val weatherRepository: WeatherRepository
) : ViewModel() {

	private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
	val state: StateFlow<WeatherUiState> = _state.asStateFlow()

	private var lastLoadedAt: Long = 0L
	private var fetchJob: Job? = null
	private var periodicJob: Job? = null

	companion object {
		private const val REFRESH_INTERVAL_MS = 30 * 60 * 1000L // 30 min
		private const val STALE_AFTER_MS = 5 * 60 * 1000L       // 5 min
	}

	fun loadWeatherIfNeeded(latitude: Double, longitude: Double) {
		val isStale = System.currentTimeMillis() - lastLoadedAt > STALE_AFTER_MS
		if (isStale || _state.value is WeatherUiState.Error) {
			refresh(latitude, longitude)
		}
		startPeriodicRefresh(latitude, longitude)
	}

	fun refresh(latitude: Double, longitude: Double) {
		fetchJob?.cancel()
		fetchJob = viewModelScope.launch {
			_state.value = WeatherUiState.Loading

			val result = weatherRepository.getCurrentWeather(latitude, longitude)

			_state.value = result.fold(
				onSuccess = { weather ->
					lastLoadedAt = System.currentTimeMillis()
					WeatherUiState.Success(weather)
				},
				onFailure = { error ->
					WeatherUiState.Error(error.message ?: "Failed to load weather")
				}
			)
		}
	}

	fun getCurrentWeather(latitude: Double, longitude: Double) {}

	private fun startPeriodicRefresh(latitude: Double, longitude: Double) {
		if (periodicJob?.isActive == true) return
		periodicJob = viewModelScope.launch {
			while (isActive) {
				delay(REFRESH_INTERVAL_MS.milliseconds)
				refresh(latitude, longitude)
			}
		}
	}

	override fun onCleared() {
		fetchJob?.cancel()
		periodicJob?.cancel()
	}
}
