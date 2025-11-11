package org.example.project

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class AndroidImageService(private val context: Context) : ImageService {
    
    private val imageDir by lazy {
        File(context.filesDir, "cached_images").apply {
            if (!exists()) mkdirs()
        }
    }

    override suspend fun loadAndSaveImage(url: String, key: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val imageFile = File(imageDir, "$key.jpg")
                val connection = URL(url).openConnection()
                connection.inputStream.use { input ->
                    FileOutputStream(imageFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Result.success(imageFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getImagePath(key: String): String? {
        return withContext(Dispatchers.IO) {
            val imageFile = File(imageDir, "$key.jpg")
            if (imageFile.exists()) imageFile.absolutePath else null
        }
    }

    override suspend fun deleteImage(key: String): Boolean {
        return withContext(Dispatchers.IO) {
            val imageFile = File(imageDir, "$key.jpg")
            imageFile.delete()
        }
    }
}

actual fun createImageService(): ImageService {
    return AndroidImageService(androidContext)
}

lateinit var androidContext: Context

fun initAndroidImageService(context: Context) {
    androidContext = context
}