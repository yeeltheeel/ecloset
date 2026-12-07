package com.example.ecloset.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecloset.ui.screens.outfits.QuizBlock
import com.example.ecloset.ui.screens.outfits.filterItems
import com.example.ecloset.user.local.CategoryItem

// FilterDetails -> selectedFilters -> LazyRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBlock(
	modifier: Modifier,
	filterList: List<CategoryItem>
){
	var showFilters by remember { mutableStateOf(false) }
	var selectedFilters by remember { mutableStateOf(emptyList<CategoryItem>()) }

	Icon(
		modifier = Modifier
			.clickable{
				showFilters = true
			}
			.padding(
				horizontal = 8.dp
			),
		imageVector = Icons.Filled.FilterList,
		contentDescription = "Open filters",
		tint = MaterialTheme.colorScheme.primary
	)

	LazyRow(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			)
	){
		selectedFilters.forEach{ filter ->
			item (
				key = filter.id
			){
				FilterCard(
					title = stringResource(filter.titleId)
				)
			}
		}
	}

	if (showFilters){
		DetailsPopup(
			content = {
				FilterDetails(
					onDismiss = { occasion, location, colors, season ->
						// add to selectedFilters
						showFilters = false
					}
				)
			},
			onDismiss = {
				showFilters = false
			}
		)
	}
}

@Composable
fun FilterCard(
	title: String
){
	Card(
		modifier = Modifier
			.wrapContentWidth()
			.height(50.dp),
		onClick = {}
	){
		Text(
			text = title,
			style = MaterialTheme.typography.bodySmall
		)
	}
}

@Composable
fun FilterDetails(
	onDismiss: (
		occasion: String,
		location: String,
		colors: List<Int>,
		season: Int
			) -> Unit
){
	// filters
	// color
	// occasion
	// season
}
