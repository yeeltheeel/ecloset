package com.example.ecloset.user.data

import androidx.compose.ui.graphics.Color
import com.example.ecloset.R
import com.example.ecloset.user.local.CategoryItem
import com.example.ecloset.user.local.LocationInfo
import com.example.ecloset.user.local.ThemePreference

object Presets {
	// localize later (prob will be list<int>)
	val selectOptions = listOf("Static", "Dynamic")
	val luminanceOptions = listOf("Light", "Dark", "System")

	enum class SelectOptionsEnum {
		STATIC,
		DYNAMIC
	}

	val selectOptionsPresets = listOf(
		"Static",
		"Dynamic"
	)

	enum class LuminanceOptionsEnum {
		LIGHT,
		DARK,
		SYSTEM
	}

	val selectModePresets = listOf(
		"Light",
		"Dark",
		"System"
	)

	enum class ThemePresetsEnum {
		NONE,
		VIOLET,
		SAGE,
		AMBER,
		INDIGO,
		ROSE
	}

	val themePresets = listOf("None", "Violet", "Sage", "Amber", "Indigo", "Rose")
	//  Нет, Сиреневый, Зеленый, Оранжевый, Синий, Розовый (надо аналогично красиво)

	val selectThemePresets = listOf(
		"None",
		"Violet",
		"Sage",
		"Amber",
		"Indigo",
		"Rose"
	)

	val DEFAULT_THEME = ThemePreference(
		themeDynamic = false,
		themePreset = themePresets.first(),
		themeMode =LuminanceOptionsEnum.SYSTEM,

	)

	val locations = emptyList<LocationInfo>() // fetch remote, for weather

	val DEFAULT_LOCATION = LocationInfo(
		location = "",
		latitude = 0.0,
		longitude = 0.0
	)

	enum class CategoriesEnum {
		NONE,
		TOPS,
		BOTTOMS,
		ONEPIECES,
		SHOES,
		CARDIGANS,
		COATS,
		ACCESSORIES
	}

	enum class ColorsEnum {
		GREEN,
		BROWN,
		PURPLE,
		PINK,
		RED,
		YELLOW,
		BLUE,
		WHITE,
		BLACK,
		GRAY
	}

	data class ColorSelect(
		val id: ColorsEnum,
		val name: String, // will become int when localized
		val value: Color
	)

	val colorList = listOf(
		ColorSelect(ColorsEnum.GREEN, "Green", Color(0xFF107E19)),
		ColorSelect(ColorsEnum.BROWN, "Brown", Color(0xFF443129)),
		ColorSelect(ColorsEnum.PURPLE, "Purple", Color(0xFF8E49FF)),
		ColorSelect(ColorsEnum.PINK, "Pink", Color(0xFFFF72FC)),
		ColorSelect(ColorsEnum.RED, "Red", Color(0xFF6E0017)),
		ColorSelect(ColorsEnum.YELLOW, "Yellow", Color(0xFFE0AB00)),
		ColorSelect(ColorsEnum.BLUE, "Blue", Color(0xFF184DA1)),
		ColorSelect(ColorsEnum.WHITE, "White", Color(0xFFFFFFFF)),
		ColorSelect(ColorsEnum.BLACK, "Black", Color(0xFF000000)),
		ColorSelect(ColorsEnum.GRAY, "Gray", Color(0xFF6B6B6B))
	)

	val DEFAULT_COLOR = colorList[9]

	val clothesCategories = listOf(
		CategoryItem(
			id = CategoriesEnum.TOPS,
			titleId = R.string.items_tops
		),
		CategoryItem(
			id = CategoriesEnum.BOTTOMS,
			titleId = R.string.items_bottoms
		),
		CategoryItem(
			id = CategoriesEnum.SHOES,
			titleId = R.string.items_shoes
		),
		CategoryItem(
			id = CategoriesEnum.ONEPIECES,
			titleId = R.string.items_onepieces
		),
		CategoryItem(
			id = CategoriesEnum.CARDIGANS,
			titleId = R.string.items_cardigans
		),
		CategoryItem(
			id = CategoriesEnum.COATS,
			titleId = R.string.items_coats
		),
		CategoryItem(
			id = CategoriesEnum.ACCESSORIES,
			titleId = R.string.items_accessories
		)
	)
}