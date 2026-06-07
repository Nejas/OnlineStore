package com.example.onlinestore.data.config
import com.example.onlinestore.BuildConfig

object AppConfig
{
    const val PLACEHOLDER_IMAGE_URL = "https://via.placeholder.com/150"
    val BASE_URL: String = BuildConfig.BASE_URL

    fun buildFullImageUrl(imagePath: String?): String {
        if (imagePath.isNullOrEmpty()) {
            return PLACEHOLDER_IMAGE_URL
        }

        if (imagePath.startsWith("http")) {
            return imagePath
        }

        val baseUrl = BASE_URL.trimEnd('/')

        return if (imagePath.startsWith("/")) {
            "$baseUrl$imagePath"
        } else {
            "$baseUrl/$imagePath"
        }
    }
}
