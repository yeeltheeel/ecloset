package com.example.ecloset.user.local.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecloset.R
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.data.repo.ClothesRepository
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.ClosetItemState
import com.example.ecloset.user.local.PreviewListState
import com.example.ecloset.user.remote.dto.ItemCreateRequest
import com.example.ecloset.user.remote.dto.ItemUpdateRequest
import com.example.ecloset.user.remote.dto.mapCategoryEnumToSwaggerString
import com.example.ecloset.user.remote.dto.mapCategoryToUiEnum
import com.example.ecloset.user.remote.dto.mapColorEnumToSwaggerString
import com.example.ecloset.user.remote.dto.mapColorToUiEnum
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.ecloset.user.data.Presets.CategoriesEnum as Category
import com.example.ecloset.user.data.Presets.ColorsEnum as Colors

@HiltViewModel
class NewItemViewmodel @Inject constructor(
	private val clothesRepo: ClothesRepository
) : ViewModel() {

	private val _newItem = MutableStateFlow(
		ClosetItemData(
			id = -1,
			title = "",
			imageUrl = null,
			category = Category.NONE,
			season = "",
			occasion = "",
			color = Colors.BLACK,
			material = ""
		)
	)
	val newItem: StateFlow<ClosetItemData> = _newItem.asStateFlow()

	// seasonId must be tracked separately because the request needs an Int
	private val _selectedSeasonId = MutableStateFlow(1)
	val selectedSeasonId: StateFlow<Int> = _selectedSeasonId.asStateFlow()

	private val _isAnalyzing = MutableStateFlow(false)   // while uploading photo
	val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

	private val _isSubmitting = MutableStateFlow(false)  // while saving (create/update)
	val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

	private val _error = MutableStateFlow<Int?>(null)    // string resource id
	val error: StateFlow<Int?> = _error.asStateFlow()

	// load
	fun loadExistingItem(itemId: Int) {
		viewModelScope.launch {
			_error.value = null
			clothesRepo.getItem(itemId).fold(
				onSuccess = { item -> _newItem.value = item },
				onFailure = { _error.value = R.string.error_generic }
			)
		}
	}

	// photo analyze -- returns url
	fun analyzePhoto(bytes: ByteArray) {
		viewModelScope.launch {
			_isAnalyzing.value = true
			_error.value = null

			clothesRepo.analyzePhoto(bytes).fold(
				onSuccess = { analysis ->
					_newItem.update {
						it.copy(
							imageUrl = analysis.imageUrl,
							category = mapCategoryToUiEnum(analysis.predictedCategory),
							color = mapColorToUiEnum(analysis.predictedColors.firstOrNull() ?: "BLACK")
						)
					}
				},
				onFailure = { _error.value = R.string.error_generic }
			)

			_isAnalyzing.value = false
		}
	}

	// save
	fun saveItem(isNew: Boolean) {
		val item = _newItem.value
		val seasonId = _selectedSeasonId.value

		viewModelScope.launch {
			_isSubmitting.value = true
			_error.value = null

			val result = if (isNew) {
				clothesRepo.createItem(
					ItemCreateRequest(
						category = mapCategoryEnumToSwaggerString(item.category),
						seasonId = seasonId,
						color = mapColorEnumToSwaggerString(item.color),
						material = item.material,
						occasion = item.occasion,
						brand = item.brand,
						price = item.price,
						initialTimesWorn = 0,
						imageUrl = item.imageUrl ?: ""
					)
				)
			} else {
				clothesRepo.updateItem(
					item.id,
					ItemUpdateRequest(
						category = mapCategoryEnumToSwaggerString(item.category),
						seasonId = seasonId,
						color = mapColorEnumToSwaggerString(item.color),
						material = item.material,
						occasion = item.occasion,
						brand = item.brand,
						price = item.price,
						imageUrl = item.imageUrl
					)
				)
			}

			result.fold(
				onSuccess = { /* Navigate back / close screen */ },
				onFailure = { _error.value = R.string.error_generic }
			)

			_isSubmitting.value = false
		}
	}

	// field updaters
	fun updateTitle(value: String)     = _newItem.update { it.copy(title = value) }
	fun updateCategory(value: Category) = _newItem.update { it.copy(category = value) }
	fun updateColor(value: Colors)      = _newItem.update { it.copy(color = value) }
	fun updateMaterial(value: String)   = _newItem.update { it.copy(material = value) }
	fun updateOccasion(value: String)   = _newItem.update { it.copy(occasion = value) }
	fun updateImageUrl(value: String?)  = _newItem.update { it.copy(imageUrl = value) }

	fun updateSeasonId(seasonId: Int, displayName: String) {
		_selectedSeasonId.value = seasonId
		_newItem.update { it.copy(season = displayName) }
	}

	fun clearError() { _error.value = null }
}
