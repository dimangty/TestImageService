package org.example.project

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ImageState(
    val imagePath: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ImageViewModel {
    private val imageService = createImageService()
    
    private val _state = MutableStateFlow(ImageState())
    val state: StateFlow<ImageState> = _state.asStateFlow()
    
    suspend fun loadImage(url: String, key: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        
        val result = imageService.loadAndSaveImage(url, key)
        
        result.fold(
            onSuccess = { path ->
                _state.value = _state.value.copy(
                    imagePath = path,
                    isLoading = false,
                    error = null
                )
            },
            onFailure = { exception ->
                _state.value = _state.value.copy(
                    imagePath = null,
                    isLoading = false,
                    error = exception.message ?: "Unknown error"
                )
            }
        )
    }
    
    suspend fun loadImageFromCache(key: String) {
        val path = imageService.getImagePath(key)
        _state.value = _state.value.copy(imagePath = path)
    }
    
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}