package com.example.ecloset.user.local.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecloset.R
import com.example.ecloset.user.data.Presets
import com.example.ecloset.user.data.Presets.DEFAULT_THEME
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.data.repo.UserRepository
import com.example.ecloset.user.local.LocationInfo
import com.example.ecloset.user.local.ThemePreference
import com.example.ecloset.user.local.UpdateResult
import com.example.ecloset.user.local.UserInfo
import com.example.ecloset.user.local.UserState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
	private val userRepo: UserRepository,
	private val sessionManager: SessionManager
): ViewModel() {
	private val _userState = MutableStateFlow(UserState())
	val userState: StateFlow<UserState> = _userState.asStateFlow()

	private val _updateResult = MutableStateFlow<UpdateResult?>(null)
	val updateResult: StateFlow<UpdateResult?> = _updateResult.asStateFlow()

	companion object {
		private const val DEV_USER_ID = 1
	}

	init {
		// If in debug and no session, create one (Fixed to include refreshToken)
		if (sessionManager.currentUserId() == null) {
			sessionManager.setSession(
				userId = DEV_USER_ID,
				accessToken = "dev-token",
				refreshToken = "dev-refresh-token"
			)
		}

		viewModelScope.launch {
			sessionManager.session.collect { session ->
				if (session == null) {
					_userState.value = UserState()
				} else {
					loadAccount()
				}
			}
		}
	}

	fun loadAccount(){
		viewModelScope.launch {
			_userState.update { it.copy(isLoading = true, error = null) }

			userRepo.getProfile().fold(
				onSuccess = { user ->
					_userState.update {
						it.copy(
							user = user,
							isLoading = false,
							loggedIn = true
						)
					}
				},
				onFailure = { error ->
					_userState.update { it.copy(isLoading = false) }
					_updateResult.value = UpdateResult.Invalid(R.string.error_generic)
				}
			)
		}
	}

	fun updateAccount(updated: UserInfo){
		_userState.update {
			it.copy(user = updated)
		}
	}

	private inline fun updateUser(
		transform: (UserInfo) -> UserInfo
	) {
		_userState.update { state ->
			val current = state.user ?: return@update state
			state.copy(user = transform(current))
		}
	}

	fun updateUsername(username: String) {
		updateUser {
			it.copy(username = username)
		}
	}

	fun updateEmail(email: String) {
		updateUser {
			it.copy(email = email)
		}
	}

	fun updateAvatarUrl(url: String?) {
		updateUser {
			it.copy(avatarUrl = url)
		}
	}

	fun updateBirthday(birthday: LocalDate?) {
		updateUser {
			it.copy(birthday = birthday)
		}
	}

	fun updateLocationDynamic(enabled: Boolean) {
		updateUser {
			it.copy(locationDynamic = enabled)
		}
	}

	fun updateThemeDynamic(enabled: Boolean) {
		updateUser {
			val newThemePrefs = ThemePreference(
				themeDynamic = enabled,
				themeMode = it.themePrefs?.themeMode ?: DEFAULT_THEME.themeMode,
				themePreset = it.themePrefs?.themePreset ?: DEFAULT_THEME.themePreset
			)
			it.copy(themePrefs = newThemePrefs)
		}
	}

	fun updateThemePreset(preset: String) {
		updateUser {
			val newThemePrefs = ThemePreference(
				themeDynamic = it.themePrefs?.themeDynamic ?: DEFAULT_THEME.themeDynamic,
				themeMode = it.themePrefs?.themeMode ?: DEFAULT_THEME.themeMode,
				themePreset = preset
			)
			it.copy(themePrefs = newThemePrefs)
		}
	}

	fun updateThemeMode(mode: Presets.LuminanceOptionsEnum) {
		updateUser {
			val newThemePrefs = ThemePreference(
				themeDynamic = it.themePrefs?.themeDynamic ?: DEFAULT_THEME.themeDynamic,
				themeMode = mode,
				themePreset = it.themePrefs?.themePreset ?: DEFAULT_THEME.themePreset
			)
			it.copy(themePrefs = newThemePrefs)
		}
	}

	fun updateLocation(location: LocationInfo) {
		updateUser {
			it.copy(location = location)
		}
		// weatherViewModel.refresh(location.latitude, location.longitude)
	}

	fun logOut(){
		sessionManager.clear()
	}

	fun deleteAccount(userId: Int){
		viewModelScope.launch {
			userRepo.deleteProfile().fold(
				onSuccess = { logOut() },
				onFailure = { _updateResult.value = UpdateResult.Invalid(R.string.error_generic) }
			)
		}
	}
}