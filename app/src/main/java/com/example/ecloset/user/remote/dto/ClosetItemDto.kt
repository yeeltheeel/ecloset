package com.example.ecloset.user.remote.dto

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class SeasonDto(
	@SerializedName("seasonId")
	val seasonId: Int,
	@SerializedName("name")
	val name: String,
	@SerializedName("minTemp")
	val minTemp: Int,
	@SerializedName("maxTemp")
	val maxTemp: Int
)

data class ClosetItemDto(
	@SerializedName("itemId")
	val itemId: Int,
	@SerializedName("category")
	val category: String,
	@SerializedName("season")
	val season: SeasonDto,
	@SerializedName("color")
	val color: String,
	@SerializedName("material")
	val material: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("dateAdded")
	val dateAdded: LocalDate,
	@SerializedName("timesWorn")
	val timesWorn: Int,
	@SerializedName("imageUrl")
	val imageUrl: String?,
	@SerializedName("brand")
	val brand: String?,
	@SerializedName("price")
	val price: Double?
)

data class ItemCreateRequest(
	@SerializedName("category")
	val category: String,
	@SerializedName("seasonId")
	val seasonId: Int,
	@SerializedName("color")
	val color: String,
	@SerializedName("material")
	val material: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("brand")
	val brand: String? = null,
	@SerializedName("price")
	val price: Double? = null,
	@SerializedName("initialTimesWorn")
	val initialTimesWorn: Int = 0,
	@SerializedName("imageUrl")
	val imageUrl: String
)

data class ItemUpdateRequest(
	@SerializedName("category")
	val category: String,
	@SerializedName("seasonId")
	val seasonId: Int,
	@SerializedName("color")
	val color: String,
	@SerializedName("material")
	val material: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("brand")
	val brand: String? = null,
	@SerializedName("price")
	val price: Double? = null,
	@SerializedName("imageUrl")
	val imageUrl: String? = null
)

data class ItemAnalysisResponse(
	@SerializedName("imageUrl")
	val imageUrl: String,
	@SerializedName("predictedCategory")
	val predictedCategory: String,
	@SerializedName("categoryConfidence")
	val categoryConfidence: Double,
	@SerializedName("predictedColors")
	val predictedColors: List<String>,
	@SerializedName("rawColors")
	val rawColors: List<String>
)
