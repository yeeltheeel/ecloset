package com.example.ecloset.user.local.viewmodels

import androidx.lifecycle.ViewModel
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.local.WeatherState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.ecloset.user.local.WeatherUiState
import javax.inject.Inject

@HiltViewModel
class WeatherViewmodel @Inject constructor(
	private val sessionManager: SessionManager
): ViewModel() {
	private val _weatherState = MutableStateFlow(WeatherState())
	val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()
}
