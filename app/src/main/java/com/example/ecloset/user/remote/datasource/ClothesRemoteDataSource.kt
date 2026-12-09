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
	suspend fun getAllItems() = safeApiCall {
		api.getAllItems()
	}

	suspend fun getItem(id: Int) = safeApiCall {
		api.getItem(id)
	}

	suspend fun createItem(req: ItemCreateRequest) = safeApiCall {
		api.createItem(req)
	}

	suspend fun updateItem(id: Int, req: ItemUpdateRequest) = safeApiCall {
		api.updateItem(id, req)
	}

	suspend fun deleteItem(id: Int) = safeApiCall {
		api.deleteItem(id)
	}

	suspend fun wearItem(id: Int) = safeApiCall {
		api.wearItem(id)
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
	suspend fun getItemsByWeather() = safeApiCall {
		api.getItemsByWeather()
	}

	suspend fun getItemsByTimesWorn(count: Int) = safeApiCall {
		api.getItemsByTimesWorn(count)
	}

	suspend fun getItemsByTemperature(temp: Int) = safeApiCall {
		api.getItemsByTemperature(temp)
	}

	suspend fun getItemsByOccasion(occasion: String) = safeApiCall {
		api.getItemsByOccasion(occasion)
	}

	suspend fun getItemsByMaterial(material: String) = safeApiCall {
		api.getItemsByMaterial(material)
	}

	suspend fun getItemsByColor(color: String) = safeApiCall {
		api.getItemsByColor(color)
	}

	suspend fun getItemsByCategory(category: String) = safeApiCall {
		api.getItemsByCategory(category)
	}
}
