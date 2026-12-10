package com.example.ecloset.user.remote.datasource

import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.remote.api.OutfitsApi
import com.example.ecloset.user.remote.api.safeApiCall
import com.example.ecloset.user.remote.dto.OutfitCreateRequest
import com.example.ecloset.user.remote.dto.OutfitItemDto
import com.example.ecloset.user.remote.dto.OutfitUpdateRequest
import com.example.ecloset.user.remote.dto.toUi
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class OutfitsRemoteDataSource @Inject constructor(
	private val api: OutfitsApi,
	private val gson: Gson
) {
	suspend fun getAllOutfits(): Result<List<OutfitItemData>> = safeApiCall {
		api.getAllOutfits().map { it.toUi() }
	}

	suspend fun getOutfit(id: Int): Result<OutfitItemData> = safeApiCall {
		api.getOutfit(id).toUi()
	}

	suspend fun deleteOutfit(id: Int): Result<Unit> = safeApiCall {
		api.deleteOutfit(id)
	}

	suspend fun wearOutfit(id: Int): Result<OutfitItemData> = safeApiCall {
		api.wearOutfit(id).toUi()
	}

	suspend fun addItemToOutfit(outfitId: Int, itemId: Int): Result<OutfitItemData> = safeApiCall {
		api.addItemToOutfit(outfitId, itemId).toUi()
	}

	suspend fun replaceItemInOutfit(outfitId: Int, oldId: Int, newId: Int): Result<OutfitItemData> = safeApiCall {
		api.replaceItemInOutfit(outfitId, oldId, newId).toUi()
	}

	// multipart create/update
	suspend fun createOutfit(req: OutfitCreateRequest, imageBytes: ByteArray): Result<OutfitItemData> = safeApiCall {
		val jsonData = gson.toJson(req)
		val dataPart = jsonData.toRequestBody("application/json".toMediaType())
		val imagePart = MultipartBody.Part.createFormData(
			"image", "outfit.jpg", imageBytes.toRequestBody("image/*".toMediaType())
		)
		api.createOutfit(dataPart, imagePart).toUi()
	}

	suspend fun updateOutfit(id: Int, req: OutfitUpdateRequest, imageBytes: ByteArray?): Result<OutfitItemData> = safeApiCall {
		val jsonData = gson.toJson(req)
		val dataPart = jsonData.toRequestBody("application/json".toMediaType())
		val imagePart = imageBytes?.let {
			MultipartBody.Part.createFormData(
				"image", "outfit.jpg", it.toRequestBody("image/*".toMediaType())
			)
		}
		api.updateOutfit(id, dataPart, imagePart).toUi()
	}

	// filters
	suspend fun getOutfitsByWeather(): Result<List<OutfitItemData>> = safeApiCall {
		api.getOutfitsByWeather().map { it.toUi() }
	}

	suspend fun getUnavailableOutfits(): Result<List<OutfitItemData>> = safeApiCall {
		api.getUnavailableOutfits().map { it.toUi() }
	}

	suspend fun getOutfitsByTimesWorn(count: Int): Result<List<OutfitItemData>> = safeApiCall {
		api.getOutfitsByTimesWorn(count).map { it.toUi() }
	}

	suspend fun getOutfitsByTemperature(temp: Int): Result<List<OutfitItemData>> = safeApiCall {
		api.getOutfitsByTemperature(temp).map { it.toUi() }
	}

	suspend fun getOutfitsByOccasion(occasion: String): Result<List<OutfitItemData>> = safeApiCall {
		api.getOutfitsByOccasion(occasion).map { it.toUi() }
	}

	suspend fun getOutfitsByColor(color: String): Result<List<OutfitItemData>> = safeApiCall {
		api.getOutfitsByColor(color).map { it.toUi() }
	}
}
