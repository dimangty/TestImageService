@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.example.project

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.writeToURL
import platform.Foundation.NSData

class IOSImageService : ImageService {
    
    private val fileManager = NSFileManager.defaultManager
    
    private val imageDirectory: String by lazy {
        val documentsPath = fileManager.URLsForDirectory(
            NSDocumentDirectory, 
            NSUserDomainMask
        ).first() as NSURL
        val imageDirUrl = documentsPath.URLByAppendingPathComponent("cached_images")!!
        
        if (!fileManager.fileExistsAtPath(imageDirUrl.path!!)) {
            fileManager.createDirectoryAtURL(imageDirUrl, true, null, null)
        }
        
        imageDirUrl.path!!
    }

    override suspend fun loadAndSaveImage(url: String, key: String): Result<String> {
        return withContext(Dispatchers.Main) {
            try {
                val nsUrl = NSURL.Companion.URLWithString(url)
                    ?: return@withContext Result.failure(Exception("Invalid URL: $url"))
                
                val data = NSData.Companion.dataWithContentsOfURL(nsUrl)
                    ?: return@withContext Result.failure(Exception("Failed to load data from URL"))
                
                val imagePath = "$imageDirectory/$key.jpg"
                val fileUrl = NSURL.fileURLWithPath(imagePath)
                
                val success = data.writeToURL(fileUrl, true)
                if (success) {
                    Result.success(imagePath)
                } else {
                    Result.failure(Exception("Failed to save image to file"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getImagePath(key: String): String? {
        return withContext(Dispatchers.Main) {
            val imagePath = "$imageDirectory/$key.jpg"
            if (fileManager.fileExistsAtPath(imagePath)) {
                imagePath
            } else {
                null
            }
        }
    }

    override suspend fun deleteImage(key: String): Boolean {
        return withContext(Dispatchers.Main) {
            val imagePath = "$imageDirectory/$key.jpg"
            val fileUrl = NSURL.fileURLWithPath(imagePath)
            try {
                fileManager.removeItemAtURL(fileUrl, null)
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}

actual fun createImageService(): ImageService {
    return IOSImageService()
}