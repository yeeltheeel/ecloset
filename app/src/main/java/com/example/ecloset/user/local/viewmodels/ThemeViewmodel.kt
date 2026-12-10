package com.example.ecloset.user.local.viewmodels

import androidx.lifecycle.ViewModel
import com.example.ecloset.user.data.Presets.ThemePresetsEnum as ThemeColors
import com.example.ecloset.user.data.Presets.LuminanceOptionsEnum as Luminescence
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.local.ThemeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ThemeViewmodel @Inject constructor(
	private val sessionManager: SessionManager
): ViewModel() {
	private val currentUserId = sessionManager.currentUserId() ?:
		error("ThemeViewModel requires an authenticated session")
	private val _themeState = MutableStateFlow(ThemeState())
	val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

	init{

	}

	fun setColor(newColor: ThemeColors){

	}

	fun setMode(newMode: Luminescence){

	}
}
