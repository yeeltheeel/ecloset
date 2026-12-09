package com.example.ecloset.user.local.viewmodels

import androidx.lifecycle.ViewModel
import com.example.ecloset.user.data.Presets.themePresetsEnum as ThemeColors
import com.example.ecloset.user.data.Presets.luminanceOptionsEnum as Luminescence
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
	private val _themeState = MutableStateFlow(ThemeState())
	val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

	fun setColor(newColor: ThemeColors){

	}

	fun setMode(newMode: Luminescence){

	}
}
