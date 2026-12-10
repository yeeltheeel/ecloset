package com.example.ecloset.user.data.repo

import com.example.ecloset.user.data.ConnectionMode
import com.example.ecloset.user.data.ConnectionModeManager
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.local.datasource.LocalDataSource
import com.example.ecloset.user.remote.datasource.OutfitsRemoteDataSource
import com.example.ecloset.user.remote.dto.OutfitCreateRequest
import com.example.ecloset.user.remote.dto.OutfitItemDto
import com.example.ecloset.user.remote.dto.OutfitUpdateRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OutfitsRepository @Inject constructor(
	private val remote: OutfitsRemoteDataSource,
	private val local: LocalDataSource,
	private val modeManager: ConnectionModeManager
) {
	private val isLocal get() = modeManager.isLocal()

	// crud
	suspend fun getAllOutfits(): Result<List<OutfitItemData>> {
		return if (isLocal) local.getAllOutfits() else remote.getAllOutfits()
	}

	fun getPreview(limit: Int = 10): Flow<List<OutfitItemData>> = flow {
		val result = getAllOutfits()
		if (result.isSuccess) {
			emit(result.getOrThrow().take(limit))
		} else {
			throw result.exceptionOrNull() ?: Exception("Unknown error")
		}
	}

	suspend fun getOutfit(id: Int): Result<OutfitItemData> {
		return if (isLocal) local.getOutfit(id) else remote.getOutfit(id)
	}

	suspend fun createOutfit(request: OutfitCreateRequest, imageBytes: ByteArray): Result<OutfitItemData> {
		return if (isLocal) local.createOutfit(request, imageBytes) else remote.createOutfit(request, imageBytes)
	}

	suspend fun updateOutfit(id: Int, request: OutfitUpdateRequest, imageBytes: ByteArray?): Result<OutfitItemData> {
		return if (isLocal) local.updateOutfit(id, request, imageBytes) else remote.updateOutfit(id, request, imageBytes)
	}

	suspend fun deleteOutfit(id: Int): Result<Unit> {
		return if (isLocal) local.deleteOutfit(id) else remote.deleteOutfit(id)
	}

	// actions
	suspend fun wearOutfit(id: Int): Result<OutfitItemData> {
		return if (isLocal) local.wearOutfit(id) else remote.wearOutfit(id)
	}

	suspend fun addItemToOutfit(outfitId: Int, itemId: Int): Result<OutfitItemData> {
		return if (isLocal) local.addItemToOutfit(outfitId, itemId) else remote.addItemToOutfit(outfitId, itemId)
	}

	suspend fun replaceItemInOutfit(outfitId: Int, oldItemId: Int, newItemId: Int): Result<OutfitItemData> {
		return if (isLocal) local.replaceItemInOutfit(outfitId, oldItemId, newItemId) else remote.replaceItemInOutfit(outfitId, oldItemId, newItemId)
	}

	// filters
	suspend fun getOutfitsByWeather(): Result<List<OutfitItemData>> {
		return if (isLocal) local.getOutfitsByWeather() else remote.getOutfitsByWeather()
	}

	suspend fun getUnavailableOutfits(): Result<List<OutfitItemData>> {
		return if (isLocal) local.getUnavailableOutfits() else remote.getUnavailableOutfits()
	}

	suspend fun getOutfitsByTimesWorn(count: Int): Result<List<OutfitItemData>> {
		return if (isLocal) local.getOutfitsByTimesWorn(count) else remote.getOutfitsByTimesWorn(count)
	}

	suspend fun getOutfitsByTemperature(temp: Int): Result<List<OutfitItemData>> {
		return if (isLocal) local.getOutfitsByTemperature(temp) else remote.getOutfitsByTemperature(temp)
	}

	suspend fun getOutfitsByOccasion(occasion: String): Result<List<OutfitItemData>> {
		return if (isLocal) local.getOutfitsByOccasion(occasion) else remote.getOutfitsByOccasion(occasion)
	}

	suspend fun getOutfitsByColor(color: String): Result<List<OutfitItemData>> {
		return if (isLocal) local.getOutfitsByColor(color) else remote.getOutfitsByColor(color)
	}
}
