package com.example.ecloset.user.remote.api

import com.example.ecloset.user.remote.dto.OutfitItemDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface OutfitsApi {
	@GET("api/outfits")
	suspend fun getAllOutfits(): List<OutfitItemDto>

	@GET("api/outfits/{outfitId}")
	suspend fun getOutfit(
		@Path("outfitId") id: Int
	): OutfitItemDto

	@Multipart
	@POST("api/outfits")
	suspend fun createOutfit(
		@Part("data") data: RequestBody,
		@Part image: MultipartBody.Part
	): OutfitItemDto

	@Multipart
	@PUT("api/outfits/{outfitId}")
	suspend fun updateOutfit(
		@Path("outfitId") id: Int,
		@Part("data") data: RequestBody,
		@Part image: MultipartBody.Part? = null
	): OutfitItemDto

	@DELETE("api/outfits/{outfitId}")
	suspend fun deleteOutfit(
		@Path("outfitId") id: Int
	)

	@POST("api/outfits/{outfitId}/wear")
	suspend fun wearOutfit(
		@Path("outfitId") id: Int
	): OutfitItemDto

	@POST("api/outfits/{outfitId}/items/{itemId}")
	suspend fun addItemToOutfit(
		@Path("outfitId") outfitId: Int,
		@Path("itemId") itemId: Int
	): OutfitItemDto

	@PUT("api/outfits/{outfitId}/items/{oldItemId}/replace/{newItemId}")
	suspend fun replaceItemInOutfit(
		@Path("outfitId") outfitId: Int,
		@Path("oldItemId") oldItemId: Int,
		@Path("newItemId") newItemId: Int
	): OutfitItemDto

	// filters
	@GET("api/outfits/weather")
	suspend fun getOutfitsByWeather(): List<OutfitItemDto>

	@GET("api/outfits/unavailable")
	suspend fun getUnavailableOutfits(): List<OutfitItemDto>

	@GET("api/outfits/times-worn")
	suspend fun getOutfitsByTimesWorn(
		@Query("count") count: Int
	): List<OutfitItemDto>

	@GET("api/outfits/temperature")
	suspend fun getOutfitsByTemperature(
		@Query("temp") temp: Int
	): List<OutfitItemDto>

	@GET("api/outfits/occasion")
	suspend fun getOutfitsByOccasion(
		@Query("occasion") occasion: String
	): List<OutfitItemDto>

	@GET("api/outfits/color")
	suspend fun getOutfitsByColor(
		@Query("color") color: String
	): List<OutfitItemDto>
}
