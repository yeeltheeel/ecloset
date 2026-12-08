package com.example.ecloset.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ecloset.ui.screens.main.MainPage
import com.example.ecloset.ui.screens.main.AnalyticsPage
import com.example.ecloset.ui.screens.closet.NewItemPage
import com.example.ecloset.ui.screens.outfits.NewOutfitPage
import com.example.ecloset.ui.screens.closet.ClosetPage
import com.example.ecloset.ui.screens.outfits.OutfitPage
import com.example.ecloset.ui.screens.user.UserProfile
import com.example.ecloset.ui.screens.user.AboutPage
import com.example.ecloset.ui.screens.auth.LoginPage
import com.example.ecloset.ui.screens.auth.RegistrationPage
import com.example.ecloset.ui.screens.auth.OtpPage
import com.example.ecloset.ui.screens.closet.EditItemPage
import com.example.ecloset.ui.screens.outfits.EditOutfitPage
import com.example.ecloset.user.local.viewmodels.UserViewModel

object Routes {
	const val MAIN = "main"
	const val ANALYTICS = "analytics"

	const val ADD_ITEM = "add clothing"
	const val ADD_OUTFIT = "add outfit"

	const val CLOSET = "closet"
	const val OUTFITS = "outfits"

	const val EDIT_ITEM = "edit clothing"
	const val EDIT_OUTFIT = "edit outfit"

	const val USER_SETTINGS = "user profile"
	const val ABOUT = "about"

	const val LOGIN = "login"
	const val REGISTER = "registration"

	const val OTP = "otp"
}

@Composable
fun NavActionHost(
	modifier: Modifier,
	navController: NavHostController,
	innerPadding: PaddingValues,
	userViewModel: UserViewModel,
	snackbarHostState: SnackbarHostState
) {
	val userState by userViewModel.userState.collectAsState()
	val startDest = if (userState.loggedIn) Routes.MAIN else Routes.LOGIN

	NavHost(
		navController = navController,
		startDestination = startDest,
		modifier = modifier
	) {
		composable(Routes.MAIN) {
			MainPage(
				modifier = modifier,
				navController = navController,
				userViewModel = userViewModel
			)
		}
		composable(Routes.ANALYTICS) {
			AnalyticsPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.ADD_ITEM) {
			NewItemPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.ADD_OUTFIT) {
			NewOutfitPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.CLOSET) {
			ClosetPage(
				modifier = modifier,
				navController = navController,
				snackbarHostState = snackbarHostState
			)
		}
		composable(Routes.OUTFITS) {
			OutfitPage(
				modifier = modifier,
				navController = navController,
				snackbarHostState = snackbarHostState
			)
		}
		composable(Routes.EDIT_ITEM) {
			EditItemPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.EDIT_OUTFIT) {
			EditOutfitPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.USER_SETTINGS) {
			UserProfile(
				modifier = modifier,
				navController = navController,
				userViewModel = userViewModel
			)
		}
		composable(Routes.ABOUT) {
			AboutPage(
				modifier = modifier,
				navController = navController,
			)
		}
		composable(Routes.LOGIN) {
			LoginPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.REGISTER) {
			RegistrationPage(
				modifier = modifier,
				navController = navController
			)
		}
		composable(Routes.OTP) {
			OtpPage(
				modifier = modifier,
				navController = navController
			)
		}
	}
}
