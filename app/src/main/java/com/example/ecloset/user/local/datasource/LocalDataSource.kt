package com.example.ecloset.user.local.datasource

import com.example.ecloset.user.data.MockData
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.CurrentWeather
import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.local.UserInfo
import com.example.ecloset.user.remote.api.WttrApiClient
import com.example.ecloset.user.remote.dto.ChangePasswordRequest
import com.example.ecloset.user.remote.dto.ItemAnalysisResponse
import com.example.ecloset.user.remote.dto.ItemCreateRequest
import com.example.ecloset.user.remote.dto.ItemUpdateRequest
import com.example.ecloset.user.remote.dto.OutfitCreateRequest
import com.example.ecloset.user.remote.dto.OutfitUpdateRequest
import com.example.ecloset.user.remote.dto.UpdateUserRequestDto
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import com.example.ecloset.user.remote.dto.mapCategoryToUiEnum
import com.example.ecloset.user.remote.dto.mapColorToUiEnum
import com.example.ecloset.user.remote.dto.mapCategoryEnumToSwaggerString

@Singleton
class LocalDataSource @Inject constructor() {
	private val mockClothes = MockData.clothesList.toMutableList()
	private val mockOutfits = MockData.outfitsList.toMutableList()
	private var nextClothesId = (mockClothes.maxOfOrNull { it.id } ?: 0) + 1
	private var nextOutfitId = (mockOutfits.maxOfOrNull { it.id } ?: 0) + 1

	// weather
	suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<CurrentWeather> {
		return try {
			val location = "$latitude,$longitude"
			val response = WttrApiClient.api.getCurrentWeather(location)

			val cc = response.currentCondition.firstOrNull()
				?: return Result.failure(Exception("Empty response from wttr.in"))

			val mapped = CurrentWeather(
				temperature = cc.tempC.toDoubleOrNull() ?: 0.0,
				humidity = cc.humidity.toIntOrNull() ?: 0,
				windSpeed = cc.windSpeedKmph.toDoubleOrNull() ?: 0.0,
				weatherCode = -1,
				description = cc.weatherDesc.firstOrNull()?.value ?: "-"
			)
			Result.success(mapped)
		} catch (e: Exception) {
			Result.failure(e)
		}
	}

	// user
	fun getProfile(): Result<UserInfo> {
		return Result.success(MockData.testUser)
	}

	fun updateProfile(request: UpdateUserRequestDto): Result<UserInfo> {
		// Mock update: just return the test user
		return Result.success(MockData.testUser)
	}

	fun deleteProfile(): Result<Unit> {
		return Result.success(Unit)
	}

	fun changePassword(request: ChangePasswordRequest): Result<Unit> {
		return Result.success(Unit)
	}

	// clothes
	fun getAllItems(): Result<List<ClosetItemData>> {
		return Result.success(mockClothes.toList())
	}

	fun getItem(id: Int): Result<ClosetItemData> {
		val item = mockClothes.find { it.id == id }
			?: return Result.failure(Exception("Item not found"))
		return Result.success(item)
	}

	fun createItem(request: ItemCreateRequest): Result<ClosetItemData> {
		// Build a mock UI object from the request
		val newItem = ClosetItemData(
			id = nextClothesId++,
			title = "${request.color.uppercase()} ${request.category.uppercase()}",
			imageUrl = request.imageUrl,
			category = mapCategoryToUiEnum(request.category),
			season = "WINTER",
			occasion = request.occasion,
			color = mapColorToUiEnum(request.color),
			material = request.material,
			dateAdded = LocalDate.now()
		)
		mockClothes.add(newItem)
		return Result.success(newItem)
	}

	fun updateItem(id: Int, request: ItemUpdateRequest): Result<ClosetItemData> {
		val index = mockClothes.indexOfFirst { it.id == id }
		if (index == -1) return Result.failure(Exception("Item not found"))

		val updated = mockClothes[index].copy(
			title = "${request.color.uppercase()} ${request.category.uppercase()}",
			imageUrl = request.imageUrl ?: mockClothes[index].imageUrl,
			category = mapCategoryToUiEnum(request.category),
			occasion = request.occasion,
			color = mapColorToUiEnum(request.color),
			material = request.material
		)
		mockClothes[index] = updated
		return Result.success(updated)
	}

	fun deleteItem(id: Int): Result<Unit> {
		val removed = mockClothes.removeIf { it.id == id }
		return if (removed) Result.success(Unit) else Result.failure(Exception("Item not found"))
	}

	fun wearItem(id: Int): Result<ClosetItemData> {
		val index = mockClothes.indexOfFirst { it.id == id }
		if (index == -1)
			return Result.failure(Exception("Item not found"))

		// Since ClosetItemData doesn't have a timesWorn field exposed right now,
		// we just return the item as is. You can add timesWorn to ClosetItemData if needed.
		return Result.success(mockClothes[index])
	}

	fun analyzePhoto(imageBytes: ByteArray): Result<ItemAnalysisResponse> {
		return Result.success(
			ItemAnalysisResponse(
				imageUrl = "https://www.esquireme.com/cloud/2021/09/08/download.jpeg",
				predictedCategory = "JACKET",
				categoryConfidence = 0.95,
				predictedColors = listOf("BLACK"),
				rawColors = listOf("#000000")
			)
		)
	}

	fun getItemsByWeather(): Result<List<ClosetItemData>> = Result.success(mockClothes.toList())
	fun getItemsByTimesWorn(count: Int): Result<List<ClosetItemData>> = Result.success(mockClothes.toList())
	fun getItemsByTemperature(temp: Int): Result<List<ClosetItemData>> = Result.success(mockClothes.toList())
	fun getItemsByOccasion(occasion: String): Result<List<ClosetItemData>> {
		return Result.success(mockClothes.filter { it.occasion == occasion })
	}
	fun getItemsByMaterial(material: String): Result<List<ClosetItemData>> {
		return Result.success(mockClothes.filter { it.material == material })
	}
	fun getItemsByColor(color: String): Result<List<ClosetItemData>> {
		val uiColor = mapColorToUiEnum(color)
		return Result.success(mockClothes.filter { it.color == uiColor })
	}
	fun getItemsByCategory(category: String): Result<List<ClosetItemData>> {
		val uiCategory = mapCategoryToUiEnum(category)
		return Result.success(mockClothes.filter { it.category == uiCategory })
	}

	// outfits
	fun getAllOutfits(): Result<List<OutfitItemData>> {
		return Result.success(mockOutfits.toList())
	}

	fun getOutfit(id: Int): Result<OutfitItemData> {
		val outfit = mockOutfits.find { it.id == id }
			?: return Result.failure(Exception("Outfit not found"))
		return Result.success(outfit)
	}

	fun createOutfit(request: OutfitCreateRequest, imageBytes: ByteArray): Result<OutfitItemData> {
		val newOutfit = OutfitItemData(
			id = nextOutfitId++,
			title = "${request.color.uppercase()} OUTFIT",
			imageUrl = "https://example.com/mock-outfit.png",
			season = "WINTER",
			occasion = request.occasion,
			color = mapColorToUiEnum(request.color),
			dateAdded = LocalDate.now()
		)
		mockOutfits.add(newOutfit)
		return Result.success(newOutfit)
	}

	fun updateOutfit(id: Int, request: OutfitUpdateRequest, imageBytes: ByteArray?): Result<OutfitItemData> {
		val index = mockOutfits.indexOfFirst { it.id == id }
		if (index == -1) return Result.failure(Exception("Outfit not found"))

		val updated = mockOutfits[index].copy(
			title = "${request.color.uppercase()} OUTFIT",
			occasion = request.occasion,
			color = mapColorToUiEnum(request.color)
		)
		mockOutfits[index] = updated
		return Result.success(updated)
	}

	fun deleteOutfit(id: Int): Result<Unit> {
		val removed = mockOutfits.removeIf { it.id == id }
		return if (removed) Result.success(Unit) else Result.failure(Exception("Outfit not found"))
	}

	fun wearOutfit(id: Int): Result<OutfitItemData> {
		val outfit = mockOutfits.find { it.id == id }
			?: return Result.failure(Exception("Outfit not found"))
		return Result.success(outfit)
	}

	fun addItemToOutfit(outfitId: Int, itemId: Int): Result<OutfitItemData> {
		val outfit = mockOutfits.find { it.id == outfitId }
			?: return Result.failure(Exception("Outfit not found"))
		// Mock logic: just return the outfit
		return Result.success(outfit)
	}

	fun replaceItemInOutfit(outfitId: Int, oldItemId: Int, newItemId: Int): Result<OutfitItemData> {
		val outfit = mockOutfits.find { it.id == outfitId }
			?: return Result.failure(Exception("Outfit not found"))
		return Result.success(outfit)
	}

	fun getOutfitsByWeather(): Result<List<OutfitItemData>> = Result.success(mockOutfits.toList())
	fun getUnavailableOutfits(): Result<List<OutfitItemData>> = Result.success(emptyList())
	fun getOutfitsByTimesWorn(count: Int): Result<List<OutfitItemData>> = Result.success(mockOutfits.toList())
	fun getOutfitsByTemperature(temp: Int): Result<List<OutfitItemData>> = Result.success(mockOutfits.toList())
	fun getOutfitsByOccasion(occasion: String): Result<List<OutfitItemData>> {
		return Result.success(mockOutfits.filter { it.occasion == occasion })
	}
	fun getOutfitsByColor(color: String): Result<List<OutfitItemData>> {
		val uiColor = mapColorToUiEnum(color)
		return Result.success(mockOutfits.filter { it.color == uiColor })
	}
}
