package com.example.ecloset.user.remote.dto

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class OutfitItemDto(
	@SerializedName("outfitId")
	val outfitId: Int,
	@SerializedName("season")
	val season: SeasonDto,
	@SerializedName("color")
	val color: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("dateAdded")
	val dateAdded: LocalDate,
	@SerializedName("timesWorn")
	val timesWorn: Int,
	@SerializedName("unavailable")
	val unavailable: Boolean,
	@SerializedName("imageUrl")
	val imageUrl: String?,
	@SerializedName("items")
	val items: List<ClosetItemDto>
)

data class OutfitCreateRequest(
	@SerializedName("seasonId")
	val seasonId: Int,
	@SerializedName("color")
	val color: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("itemIds")
	val itemIds: List<Int>
)

data class OutfitUpdateRequest(
	@SerializedName("seasonId")
	val seasonId: Int,
	@SerializedName("color")
	val color: String,
	@SerializedName("occasion")
	val occasion: String,
	@SerializedName("itemIds")
	val itemIds: List<Int>
)
