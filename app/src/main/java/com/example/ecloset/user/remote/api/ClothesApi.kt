package com.example.ecloset.user.remote.api

import com.example.ecloset.user.remote.dto.ClosetItemDto
import com.example.ecloset.user.remote.dto.ItemAnalysisResponse
import com.example.ecloset.user.remote.dto.ItemCreateRequest
import com.example.ecloset.user.remote.dto.ItemUpdateRequest
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ClothesApi {
	@GET("api/items")
	suspend fun getAllItems(): List<ClosetItemDto>

	@GET("api/items/{itemId}")
	suspend fun getItem(
		@Path("itemId") id: Int
	): ClosetItemDto

	@POST("api/items")
	suspend fun createItem(
		@Body request: ItemCreateRequest
	): ClosetItemDto

	@PUT("api/items/{itemId}")
	suspend fun updateItem(
		@Path("itemId") id: Int,
		@Body request: ItemUpdateRequest
	): ClosetItemDto

	@DELETE("api/items/{itemId}")
	suspend fun deleteItem(
		@Path("itemId") id: Int
	)

	@POST("api/items/{itemId}/wear")
	suspend fun wearItem(
		@Path("itemId") id: Int
	): ClosetItemDto

	@Multipart
	@POST("api/items/analyze")
	suspend fun analyzeItemImage(
		@Part image: MultipartBody.Part
	): ItemAnalysisResponse

	// filters

	@GET("api/items/weather")
	suspend fun getItemsByWeather(): List<ClosetItemDto>

	@GET("api/items/times-worn")
	suspend fun getItemsByTimesWorn(
		@Query("count") count: Int
	): List<ClosetItemDto>

	@GET("api/items/temperature")
	suspend fun getItemsByTemperature(
		@Query("temp") temp: Int
	): List<ClosetItemDto>

	@GET("api/items/occasion")
	suspend fun getItemsByOccasion(
		@Query("occasion") occasion: String
	): List<ClosetItemDto>

	@GET("api/items/material")
	suspend fun getItemsByMaterial(
		@Query("material") material: String
	): List<ClosetItemDto>

	@GET("api/items/color")
	suspend fun getItemsByColor(
		@Query("color") color: String
	): List<ClosetItemDto>

	@GET("api/items/category")
	suspend fun getItemsByCategory(
		@Query("category") category: String
	): List<ClosetItemDto>
}
