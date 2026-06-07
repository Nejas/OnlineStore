package com.example.onlinestore.data.remote.api


import com.example.onlinestore.data.local.datastore.UserPreferences
import okhttp3.Interceptor
import okhttp3.Response


class AuthInterceptor(
    private val preferences: UserPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = preferences.getToken()
        val requestBuilder = originalRequest.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")

        if (token.isNotEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}