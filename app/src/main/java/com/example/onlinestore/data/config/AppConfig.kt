package com.example.onlinestore.data.config
object AppConfig
{
    //const val BASE_URL = "http://172.20.10.3:3000"
    const val BASE_URL = "http://192.168.31.178:3000"
    fun buildFullImageUrl(imagePath: String?): String {
        if (imagePath.isNullOrEmpty()) {
            return "https://via.placeholder.com/150"
        }

        // Если путь уже полный URL, возвращаем как есть
        if (imagePath.startsWith("http")) {
            return imagePath
        }

        // Базовый URL - можно вынести в константу или получать из BuildConfig
        val baseUrl = AppConfig.BASE_URL

        return if (imagePath.startsWith("/")) {
            "$baseUrl$imagePath"
        } else {
            "$baseUrl/$imagePath"
        }
    }
}