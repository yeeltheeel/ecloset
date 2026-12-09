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
	suspend fun getAllOutfits() = safeApiCall {
		api.getAllOutfits()
	}

	suspend fun getOutfit(id: Int) = safeApiCall {
		api.getOutfit(id)
	}

	suspend fun deleteOutfit(id: Int) = safeApiCall {
		api.deleteOutfit(id)
	}

	suspend fun wearOutfit(id: Int) = safeApiCall {
		api.wearOutfit(id)
	}

	suspend fun addItemToOutfit(outfitId: Int, itemId: Int) = safeApiCall {
		api.addItemToOutfit(outfitId, itemId)
	}

	suspend fun replaceItemInOutfit(outfitId: Int, oldId: Int, newId: Int) = safeApiCall {
		api.replaceItemInOutfit(outfitId, oldId, newId)
	}

	// mutlipart create/update
	suspend fun createOutfit(req: OutfitCreateRequest, imageBytes: ByteArray): Result<OutfitItemDto> = safeApiCall {
		val jsonData = gson.toJson(req)
		val dataPart = jsonData.toRequestBody("application/json".toMediaType())
		val imagePart = MultipartBody.Part.createFormData(
			"image", "outfit.jpg", imageBytes.toRequestBody("image/*".toMediaType())
		)
		api.createOutfit(dataPart, imagePart)
	}

	suspend fun updateOutfit(id: Int, req: OutfitUpdateRequest, imageBytes: ByteArray?): Result<OutfitItemDto> = safeApiCall {
		val jsonData = gson.toJson(req)
		val dataPart = jsonData.toRequestBody("application/json".toMediaType())
		val imagePart = imageBytes?.let {
			MultipartBody.Part.createFormData(
				"image", "outfit.jpg", it.toRequestBody("image/*".toMediaType())
			)
		}
		api.updateOutfit(id, dataPart, imagePart)
	}

	// filters
	suspend fun getOutfitsByWeather() = safeApiCall {
		api.getOutfitsByWeather()
	}

	suspend fun getUnavailableOutfits() = safeApiCall {
		api.getUnavailableOutfits()
	}

	suspend fun getOutfitsByTimesWorn(count: Int) = safeApiCall {
		api.getOutfitsByTimesWorn(count)
	}

	suspend fun getOutfitsByTemperature(temp: Int) = safeApiCall {
		api.getOutfitsByTemperature(temp)
	}

	suspend fun getOutfitsByOccasion(occasion: String) = safeApiCall {
		api.getOutfitsByOccasion(occasion)
	}

	suspend fun getOutfitsByColor(color: String) = safeApiCall {
		api.getOutfitsByColor(color)
	}
}