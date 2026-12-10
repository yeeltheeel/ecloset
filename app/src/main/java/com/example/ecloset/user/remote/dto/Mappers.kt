package com.example.ecloset.user.remote.dto

import androidx.compose.ui.graphics.Color
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.LocationInfo
import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.local.UserInfo
import com.example.ecloset.user.data.Presets.CategoriesEnum as Category
import com.example.ecloset.user.data.Presets.ColorsEnum as Colors

fun mapCategoryToUiEnum(swaggerCategory: String): Category {
	return when (swaggerCategory.uppercase()) {
		"T_SHIRT", "SHIRT", "SWEATER", "HOODIE", "DRESS" -> Category.TOPS
		"PANTS", "JEANS", "SKIRT", "SHORTS" -> Category.BOTTOMS
		"SHOES" -> Category.SHOES
		"JACKET" -> Category.CARDIGANS
		"COAT" -> Category.COATS
		"ACCESSORIES" -> Category.ACCESSORIES

		else -> Category.NONE
	}
}

// Helper to convert UI Enum back to Swagger String (for POST/PUT)
fun mapCategoryEnumToSwaggerString(category: Category): String {
	return when (category) {
		Category.TOPS -> "T_SHIRT" // Default top
		Category.BOTTOMS -> "PANTS"   // Default bottom
		Category.SHOES -> "SHOES"
		Category.ONEPIECES -> "DRESS"
		Category.CARDIGANS -> "JACKET"
		Category.COATS -> "COAT"
		Category.ACCESSORIES -> "ACCESSORIES"
		Category.NONE -> "T_SHIRT" // Fallback
	}
}

fun mapColorToUiEnum(swaggerColor: String): Colors {
	return when (swaggerColor.uppercase()) {
		"GREEN" -> Colors.GREEN
		"BROWN" -> Colors.BROWN
		"PURPLE" -> Colors.PURPLE
		"PINK" -> Colors.PINK
		"RED" -> Colors.RED
		"YELLOW" -> Colors.YELLOW
		"BLUE", "NAVY" -> Colors.BLUE
		"WHITE", "BEIGE" -> Colors.WHITE
		"BLACK" -> Colors.BLACK
		"GRAY" -> Colors.GRAY
		"ORANGE" -> Colors.YELLOW
		else -> Colors.BLACK
	}
}

fun mapColorEnumToSwaggerString(color: Colors): String {
	return when (color) {
		Colors.GREEN -> "GREEN"
		Colors.BROWN -> "BROWN"
		Colors.PURPLE -> "PURPLE"
		Colors.PINK -> "PINK"
		Colors.RED -> "RED"
		Colors.YELLOW -> "YELLOW"
		Colors.BLUE -> "BLUE"
		Colors.WHITE -> "WHITE"
		Colors.BLACK -> "BLACK"
		Colors.GRAY -> "GRAY"
	}
}

fun UserDto.toUi(): UserInfo {
	val loc = LocationInfo(
		location = "",
		latitude = latitude ?: 0.0,
		longitude = longitude ?: 0.0
	)
	val user = UserInfo(
		id = id,
		username = username,
		email = email,
		location = loc,
		avatarUrl = null // avatarUrl
	)
	return user
}

fun ClosetItemDto.toUi(): ClosetItemData {
	val title = "${this.color.uppercase()} ${this.category.uppercase()}"
	val categoryId = mapCategoryToUiEnum(category)
	val seasonId = season.name // seasonId
	val colorId = mapColorToUiEnum(color)

	val item = ClosetItemData(
		id        = itemId,
		title     = title,
		imageUrl  = imageUrl,
		category  = categoryId,
		season    = seasonId,
		occasion  = occasion,
		color     = colorId,
		material  = material,
		dateAdded = dateAdded
	)
	return item
}

fun OutfitItemDto.toUi(): OutfitItemData {
	val title = "${this.color.uppercase()} ${this.season.name.uppercase()} OUTFIT"
	val seasonId = season.name // seasonId
	val colorId = mapColorToUiEnum(color)

	val outfit = OutfitItemData(
		id = outfitId,
		title = title,
		imageUrl = imageUrl,
		season = seasonId,
		occasion = occasion,
		color = colorId,
		dateAdded = dateAdded
	)
	return outfit
}
