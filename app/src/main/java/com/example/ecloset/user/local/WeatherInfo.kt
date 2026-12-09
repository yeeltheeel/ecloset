package com.example.ecloset.user.local

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecloset.user.remote.api.WttrApiClient
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class WttrResponse(
	@SerializedName("current_condition")
	val currentCondition: List<CurrentCondition> = emptyList(),
	@SerializedName("nearest_area")
	val nearestArea: List<NearestArea> = emptyList()
)

data class CurrentCondition(
	@SerializedName("temp_C")
	val tempC: String = "0",
	@SerializedName("humidity")
	val humidity: String = "0",
	@SerializedName("windspeedKmph")
	val windSpeedKmph: String = "0",
	@SerializedName("weatherDesc")
	val weatherDesc: List<WeatherDesc> = emptyList()
)

data class WeatherDesc(
	@SerializedName("value")
	val value: String = ""
)

data class NearestArea(
	@SerializedName("areaName")
	val areaName: List<AreaName> = emptyList()
)

data class AreaName(
	@SerializedName("value")
	val value: String = ""
)

data class CurrentWeather(
	val temperature: Double,
	val humidity: Int,
	val windSpeed: Double,
	val weatherCode: Int,
	val description: String
)

sealed interface WeatherUiState {
	data object Loading : WeatherUiState
	data class Success(
		val weather: CurrentWeather
	) : WeatherUiState
	data class Error(
		val message: String
	) : WeatherUiState
}

data class WeatherState(
	val weatherData: CurrentWeather? = null,
	val error: Boolean = false
)
