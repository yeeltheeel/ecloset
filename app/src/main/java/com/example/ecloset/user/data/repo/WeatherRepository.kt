package com.example.ecloset.user.data.repo

import com.example.ecloset.user.data.ConnectionModeManager
import com.example.ecloset.user.local.CurrentWeather
import com.example.ecloset.user.local.datasource.LocalDataSource
import com.example.ecloset.user.remote.datasource.WeatherRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
	private val remoteDataSource: WeatherRemoteDataSource,
	private val localDataSource: LocalDataSource,
	private val modeManager: ConnectionModeManager,
) {
	suspend fun getCurrentWeather(
		latitude: Double,
		longitude: Double
	): Result<CurrentWeather> {
		return if (modeManager.isLocal()) {
			localDataSource.getCurrentWeather(latitude, longitude)
		} else {
			remoteDataSource.getCurrentWeather()
		}
	}
}
