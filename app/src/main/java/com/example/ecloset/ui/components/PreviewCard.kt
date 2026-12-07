package com.example.ecloset.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import androidx.navigation.internal.NavContext
import coil3.compose.AsyncImage
import com.example.ecloset.R
import com.example.ecloset.ui.navigation.Routes
import com.example.ecloset.user.data.Presets.clothesCategories
import com.example.ecloset.user.local.CategoryItem
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.OutfitItemData
import com.example.ecloset.user.local.PreviewCardData
import com.example.ecloset.user.data.Presets.colorList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewGridCard(
	data: PreviewCardData,
	navController: NavHostController
){
	var showDetails by remember { mutableStateOf(false) }

	Card(
		onClick = {
			showDetails = true
		},
		modifier = Modifier
			.width(150.dp)
			.height(170.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceVariant,
			contentColor = MaterialTheme.colorScheme.onSurfaceVariant
		),
		elevation = CardDefaults.cardElevation(
			defaultElevation = 2.dp
		)
	) {
		val contentType: String =  when (data) {
			is OutfitItemData -> {
				"outfit"
			}
			else -> {
				"item"
			}
		}
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.fillMaxHeight()
				.padding(8.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			// use contentType in other places
			if (contentType == "outfit") {
				// mb a field
				val allAvailable = true
				if (!allAvailable) {
					Box(
						modifier = Modifier
							.fillMaxSize()
							.background(Color(0x802A2A2A))
					){ }
				}
			}

			val previewModel: Any? = when (data) {
				is OutfitItemData -> {
					data.imageUrl ?: R.drawable.fashion_design
				}
				is ClosetItemData -> {
					data.imageUrl ?: R.drawable.hanger
				}
				else -> { null }
			}

			val tintVar: Boolean = when (data) {
				is OutfitItemData -> {
					data.imageUrl == null
				}
				is ClosetItemData -> {
					data.imageUrl == null
				}
				else -> { true }
			}

			AsyncImage(
				model = previewModel,
				contentDescription = "preview image",
				contentScale = ContentScale.Fit,
				colorFilter = if (tintVar) {
					ColorFilter.tint(MaterialTheme.colorScheme.tertiary)
				} else {
					null
				},
				modifier = Modifier
					.height(130.dp)
					.padding(16.dp)
			)
			Text(
				text = data.title,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.tertiary,
				textAlign = TextAlign.Center,
				maxLines = 2
			)
		}
	}

	if (showDetails){
		DetailsPopup(
			onDismiss = {
				showDetails = false
			},
			content = {
				CardDetails(
					data = data,
					navController = navController
				)
			}
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetails(
	data: PreviewCardData,
	navController: NavHostController
){
	var showDialog by remember { mutableStateOf(false) }

	LazyColumn(
		modifier = Modifier
			.fillMaxWidth()
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		item{
			val previewModel: Any? = when (data) {
				is OutfitItemData -> {
					data.imageUrl ?: R.drawable.thimking
				}
				is ClosetItemData -> {
					data.imageUrl ?: R.drawable.hanger
				}
				else -> { null }
			}

			AsyncImage(
				model = previewModel,
				contentDescription = "preview image",
				contentScale = ContentScale.Fit,
				modifier = Modifier
					.fillMaxWidth()
					//.aspectRatio(1f)
					//.height(130.dp)
					.padding(16.dp)
			)
		}
		item{
			Text(
				text = data.title,
				style = MaterialTheme.typography.titleLarge
			)
		}
		item {
			val type: String? = when (data) {
				is OutfitItemData -> {
					stringResource(R.string.outfit_text)
				}

				is ClosetItemData -> {
					stringResource(R.string.item_text)
				}

				else -> {
					""
				}
			}
			Text(
				text = type + ", " + data.dateAdded.toString(),
				style = MaterialTheme.typography.bodyMedium
			)
		}
		item{
			// find color by id
			when (data) {
				is OutfitItemData -> {
					Text(
						text = data.season,
						style = MaterialTheme.typography.bodyMedium
					)
					Text(
						text = data.occasion,
						style = MaterialTheme.typography.bodyMedium
					)
					LabelText(
						text = colorList[data.color - 1].name,
						color = colorList[data.color - 1].value
					)
				}
				is ClosetItemData -> {
					Text(
						text = data.season,
						style = MaterialTheme.typography.bodyMedium
					)
					Text(
						text = stringResource(clothesCategories[data.category].titleId),
						style = MaterialTheme.typography.bodyMedium
					)
					Text(
						text = data.occasion,
						style = MaterialTheme.typography.bodyMedium
					)
					LabelText(
						text = colorList[data.color - 1].name,
						color = colorList[data.color - 1].value
					)
					Text(
						text = data.material,
						style = MaterialTheme.typography.bodyMedium
					)
				}
			}
		}
		item{
			Button(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
						horizontal = 90.dp,
						vertical = 8.dp
					),
				onClick = {
					when (data) {
						is OutfitItemData -> {
							navController.navigate(Routes.EDIT_OUTFIT)
						}
						is ClosetItemData -> {
							navController.navigate(Routes.EDIT_ITEM)
						}
					}
				}
			) {
				Text(
					text = stringResource(R.string.edit_prompt),
					modifier = Modifier
						.fillMaxWidth()
						.padding(
							horizontal = 12.dp,
							vertical = 8.dp
						),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onPrimary,
					textAlign = TextAlign.Center
				)
			}

			Button(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
						horizontal = 90.dp,
						vertical = 8.dp
					),
				onClick = { showDialog = true }
			) {
				Text(
					text = stringResource(R.string.remove_prompt),
					modifier = Modifier
						.fillMaxWidth()
						.padding(
							horizontal = 12.dp,
							vertical = 8.dp
						),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onPrimary,
					textAlign = TextAlign.Center
				)
			}
		}
	}

	if (showDialog){
		val text = when (data) {
			is OutfitItemData -> {
				stringResource(R.string.remove_prompt) + " " +
						stringResource(R.string.outfit_text)
			}
			is ClosetItemData -> {
				stringResource(R.string.remove_prompt) + " " +
						stringResource(R.string.item_text)
			}
			else -> { ""}
		}
		ConfirmDialog(
			title = text,
			message = stringResource(R.string.remove_warning),
			onConfirm = {
				showDialog = false
			},
			onCancel = {
				showDialog = false
			}
		)
	}
}

@Composable
fun CategoryCard(
	category: CategoryItem,
	color: Color = MaterialTheme.colorScheme.onSecondaryContainer,
	backgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer
){
	Card(
		modifier = Modifier
			//.aspectRatio(1f)
			.height(50.dp),
		colors = CardDefaults.cardColors(
			containerColor = backgroundColor
		),
		elevation = CardDefaults.cardElevation(
			defaultElevation = 2.dp
		)
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(12.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Text(
				text = stringResource(category.titleId),
				style = MaterialTheme.typography.titleMedium,
				color = color,
				maxLines = 1
			)
		}
	}
}

@Composable
fun EmptyPreviewCard(){
	Card(
		onClick = {},
		modifier = Modifier
			.width(150.dp)
			.height(75.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceVariant,
			contentColor = MaterialTheme.colorScheme.onSurfaceVariant
		),
		elevation = CardDefaults.cardElevation(
			defaultElevation = 2.dp
		)
	){
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.fillMaxHeight()
				.padding(8.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
		) {
			Text(
				text = stringResource(R.string.no_content),
				style = MaterialTheme.typography.titleSmall,
				color = MaterialTheme.colorScheme.tertiary,
				maxLines = 1
			)
		}
	}
}
