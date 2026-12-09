package com.example.ecloset.user.remote.datasource

import com.example.ecloset.user.local.CurrentWeather
import com.example.ecloset.user.local.WttrResponse
import com.example.ecloset.user.remote.api.WeatherApi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeatherRemoteDataSource @Inject constructor(
	private val api: WeatherApi,
	private val gson: Gson
) {
	suspend fun getCurrentWeather(): Result<CurrentWeather> = withContext(Dispatchers.IO) {
		try {
			val response = api.getCurrentWeather()
			val jsonString = response.string()

			val wttrResponse = gson.fromJson(jsonString, WttrResponse::class.java)
			val cc = wttrResponse.currentCondition.firstOrNull()

			if (cc != null) {
				val mapped = CurrentWeather(
					temperature = cc.tempC.toDoubleOrNull() ?: 0.0,
					humidity = cc.humidity.toIntOrNull() ?: 0,
					windSpeed = cc.windSpeedKmph.toDoubleOrNull() ?: 0.0,
					weatherCode = -1,
					description = cc.weatherDesc.firstOrNull()?.value ?: "-"
				)
				Result.success(mapped)
			} else {
				Result.failure(Exception("Empty response from server"))
			}
		} catch (e: Exception) {
			Result.failure(e)
		}
	}
}
