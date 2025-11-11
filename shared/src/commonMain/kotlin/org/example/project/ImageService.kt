package org.example.project

interface ImageService {
    suspend fun loadAndSaveImage(url: String, key: String): Result<String>
    suspend fun getImagePath(key: String): String?
    suspend fun deleteImage(key: String): Boolean
}

expect fun createImageService(): ImageService