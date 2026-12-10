package com.example.ecloset.user.data.repo

import com.example.ecloset.user.data.ConnectionMode
import com.example.ecloset.user.data.ConnectionModeManager
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.datasource.LocalDataSource
import com.example.ecloset.user.remote.datasource.ClothesRemoteDataSource
import com.example.ecloset.user.remote.dto.ClosetItemDto
import com.example.ecloset.user.remote.dto.ItemAnalysisResponse
import com.example.ecloset.user.remote.dto.ItemCreateRequest
import com.example.ecloset.user.remote.dto.ItemUpdateRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.emptyList

@Singleton
class ClothesRepository @Inject constructor(
	private val remote: ClothesRemoteDataSource,
	private val local: LocalDataSource,
	private val modeManager: ConnectionModeManager
) {
	private val isLocal get() = modeManager.isLocal()

	// crud
	suspend fun getAllItems(): Result<List<ClosetItemData>> {
		return if (isLocal) local.getAllItems() else remote.getAllItems()
	}

	fun getPreview(limit: Int = 10): Flow<List<ClosetItemData>> = flow {
		val result = getAllItems()
		if (result.isSuccess) {
			emit(result.getOrThrow().take(limit))
		} else {
			throw result.exceptionOrNull() ?: Exception("Unknown error")
		}
	}

	suspend fun getItem(id: Int): Result<ClosetItemData> {
		return if (isLocal) local.getItem(id) else remote.getItem(id)
	}

	suspend fun createItem(request: ItemCreateRequest): Result<ClosetItemData> {
		return if (isLocal) local.createItem(request) else remote.createItem(request)
	}

	suspend fun updateItem(id: Int, request: ItemUpdateRequest): Result<ClosetItemData> {
		return if (isLocal) local.updateItem(id, request) else remote.updateItem(id, request)
	}

	suspend fun deleteItem(id: Int): Result<Unit> {
		return if (isLocal) local.deleteItem(id) else remote.deleteItem(id)
	}

	suspend fun wearItem(id: Int): Result<ClosetItemData> {
		return if (isLocal) local.wearItem(id) else remote.wearItem(id)
	}

	// ai
	suspend fun analyzePhoto(imageBytes: ByteArray): Result<ItemAnalysisResponse> {
		return if (isLocal) local.analyzePhoto(imageBytes) else remote.analyzePhoto(imageBytes)
	}

	// filters
	suspend fun getItemsByWeather(): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByWeather() else remote.getItemsByWeather()
	}

	suspend fun getItemsByTimesWorn(count: Int): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByTimesWorn(count) else remote.getItemsByTimesWorn(count)
	}

	suspend fun getItemsByTemperature(temp: Int): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByTemperature(temp) else remote.getItemsByTemperature(temp)
	}

	suspend fun getItemsByOccasion(occasion: String): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByOccasion(occasion) else remote.getItemsByOccasion(occasion)
	}

	suspend fun getItemsByMaterial(material: String): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByMaterial(material) else remote.getItemsByMaterial(material)
	}

	suspend fun getItemsByColor(color: String): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByColor(color) else remote.getItemsByColor(color)
	}

	suspend fun getItemsByCategory(category: String): Result<List<ClosetItemData>> {
		return if (isLocal) local.getItemsByCategory(category) else remote.getItemsByCategory(category)
	}
}
