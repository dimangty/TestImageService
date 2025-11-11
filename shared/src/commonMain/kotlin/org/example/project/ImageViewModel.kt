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
    
    suspend fun loadImage() {
        val url = "https://avatars.mds.yandex.net/i?id=20b083a52271381ed67675e327630c3a4d475601-4277590-images-thumbs&n=13"
        val key = "test_image"
        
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
