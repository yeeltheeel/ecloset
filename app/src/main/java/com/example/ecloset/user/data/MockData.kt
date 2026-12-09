package com.example.ecloset.user.data

import com.example.ecloset.R
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.local.UserInfo
import java.time.LocalDate
import com.example.ecloset.user.data.Presets.CategoriesEnum as Category
import com.example.ecloset.user.data.Presets.ColorsEnum as Colors

object MockData {
	val testUser = UserInfo(
		id = 1,
		username = "yeel",
		email = "yeeltheeel@github.com",
		birthday = LocalDate.of(2002, 1, 3),
		avatarUrl = null
	)

	/* closet  */
	val clothesList = listOf(
		ClosetItemData(
			id = 1,
			title = "White cotton t-shirt",
			imageUrl = null,
			category = Category.TOPS,
			season = "Summer",
			material = "Cotton",
			color = Colors.WHITE,
			occasion = "Casual",
			dateAdded = LocalDate.of(2024, 1, 1)
		),
		ClosetItemData(
			id = 2,
			title = "Blue denim jeans",
			imageUrl = null,
			category = Category.TOPS,
			season = "All",
			material = "Denim",
			color = Colors.WHITE,
			occasion = "Casual",
			dateAdded = LocalDate.of(2024, 1, 2)
		),
		ClosetItemData(
			id = 3,
			title = "Black leather jacket",
			imageUrl = null,
			category = Category.CARDIGANS, // COATS
			season = "Autumn",
			material = "Leather",
			color = Colors.BLACK,
			occasion = "Party",
			dateAdded = LocalDate.of(2024, 1, 3)
		),
		ClosetItemData(
			id = 4,
			title = "Floral summer dress",
			imageUrl = null,
			category = Category.ONEPIECES,
			season = "Summer",
			material = "Chiffon",
			color = Colors.WHITE,
			occasion = "Date",
			dateAdded = LocalDate.of(2024, 1, 4)
		),
		ClosetItemData(
			id = 5,
			title = "Grey wool sweater",
			imageUrl = null,
			category = Category.CARDIGANS,
			season = "Winter",
			material = "Wool",
			color = Colors.GRAY,
			occasion = "Casual",
			dateAdded = LocalDate.of(2024, 1, 5)
		),
		ClosetItemData(
			id = 6,
			title = "Beige chino pants",
			imageUrl = null,
			category = Category.BOTTOMS,
			season = "Spring",
			material = "Cotton",
			color = Colors.BROWN,
			occasion = "Work",
			dateAdded = LocalDate.of(2024, 1, 6)
		),
		ClosetItemData(
			id = 7,
			title = "Red silk blouse",
			imageUrl = null,
			category = Category.TOPS,
			season = "Spring",
			material = "Silk",
			color = Colors.RED,
			occasion = "Work",
			dateAdded = LocalDate.of(2024, 1, 7)
		),
		ClosetItemData(
			id = 8,
			title = "Navy pencil skirt",
			imageUrl = null,
			category = Category.BOTTOMS,
			season = "All",
			material = "Polyester",
			color = Colors.BLUE,
			occasion = "Work",
			dateAdded = LocalDate.of(2024, 1, 8)
		),
		ClosetItemData(
			id = 9,
			title = "White sneakers",
			imageUrl = null,
			category = Category.SHOES,
			season = "All",
			material = "Canvas",
			color = Colors.WHITE,
			occasion = "Casual",
			dateAdded = LocalDate.of(2024, 1, 9)
		),
		ClosetItemData(
			id = 10,
			title = "Brown trench coat",
			imageUrl = null,
			category = Category.COATS,
			season = "Autumn",
			material = "Cotton",
			color = Colors.BROWN,
			occasion = "Work",
			dateAdded = LocalDate.of(2024, 1, 10)
		)
	)

	/* outfits  */
	val outfitsList = listOf(
		OutfitItemData(
			id = 1,
			title = "Casual summer day",
			imageUrl = null,
			season = "Summer",
			occasion = "Casual",
			color = Colors.WHITE,
			dateAdded = LocalDate.of(2024, 1, 11)
		),
		OutfitItemData(
			id = 2,
			title = "Office chic",
			imageUrl = null,
			season = "Spring",
			occasion = "Work",
			color = Colors.BLACK,
			dateAdded = LocalDate.of(2024, 1, 12)
		),
		OutfitItemData(
			id = 3,
			title = "Autumn evening look",
			imageUrl = null,
			season = "Autumn",
			occasion = "Party",
			color = Colors.RED,
			dateAdded = LocalDate.of(2024, 1, 13)
		)
	)

	/* main */
	val previewOutfits = outfitsList.take(3)
	val previewClothes = clothesList.take(3)

	val previewUnusedClothes = emptyList<ClosetItemData>()

}