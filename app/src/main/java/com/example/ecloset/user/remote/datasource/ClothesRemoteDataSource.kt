package com.example.ecloset.user.remote.datasource

import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.remote.api.ClothesApi
import com.example.ecloset.user.remote.api.safeApiCall
import com.example.ecloset.user.remote.dto.ItemAnalysisResponse
import com.example.ecloset.user.remote.dto.ItemCreateRequest
import com.example.ecloset.user.remote.dto.ItemUpdateRequest
import com.example.ecloset.user.remote.dto.toUi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class ClothesRemoteDataSource @Inject constructor(
	private val api: ClothesApi
) {
	// basic crud
	suspend fun getAllItems(): Result<List<ClosetItemData>> = safeApiCall {
		api.getAllItems().map { it.toUi() }
	}

	suspend fun getItem(id: Int): Result<ClosetItemData> = safeApiCall {
		api.getItem(id).toUi()
	}

	suspend fun createItem(req: ItemCreateRequest): Result<ClosetItemData> = safeApiCall {
		api.createItem(req).toUi()
	}

	suspend fun updateItem(id: Int, req: ItemUpdateRequest): Result<ClosetItemData> = safeApiCall {
		api.updateItem(id, req).toUi()
	}

	suspend fun deleteItem(id: Int): Result<Unit> = safeApiCall {
		api.deleteItem(id)
	}

	suspend fun wearItem(id: Int): Result<ClosetItemData> = safeApiCall {
		api.wearItem(id).toUi()
	}

	// multipart
	suspend fun analyzePhoto(imageBytes: ByteArray): Result<ItemAnalysisResponse> = safeApiCall {
		val requestBody = imageBytes.toRequestBody(
			"image/*".toMediaType()
		)
		val part = MultipartBody.Part.createFormData("image", "photo.jpg", requestBody)
		api.analyzeItemImage(part)
	}

	// filters
	suspend fun getItemsByWeather(): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByWeather().map { it.toUi() }
	}

	suspend fun getItemsByTimesWorn(count: Int): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByTimesWorn(count).map { it.toUi() }
	}

	suspend fun getItemsByTemperature(temp: Int): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByTemperature(temp).map { it.toUi() }
	}

	suspend fun getItemsByOccasion(occasion: String): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByOccasion(occasion).map { it.toUi() }
	}

	suspend fun getItemsByMaterial(material: String): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByMaterial(material).map { it.toUi() }
	}

	suspend fun getItemsByColor(color: String): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByColor(color).map { it.toUi() }
	}

	suspend fun getItemsByCategory(category: String): Result<List<ClosetItemData>> = safeApiCall {
		api.getItemsByCategory(category).map { it.toUi() }
	}
}
