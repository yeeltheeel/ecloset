package com.example.ecloset.ui.screens.outfits

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.ecloset.R
import com.example.ecloset.ui.components.PageHeader
import com.example.ecloset.user.local.viewmodels.NewOutfitViewmodel

@Composable
fun EditOutfitPage(
	modifier: Modifier = Modifier,
	navController: NavHostController,
	outfitViewmodel: NewOutfitViewmodel = hiltViewModel()
){
	Box(
		modifier = modifier.fillMaxSize()
	) {
		LazyColumn(
			modifier = Modifier
				.fillMaxWidth(),
			contentPadding = PaddingValues(top = 0.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			item {
				PageHeader(
					title = stringResource(R.string.edit_prompt) + " " +
							stringResource(R.string.outfit_text),
					navController = navController
				)
			}
		}
	}
}