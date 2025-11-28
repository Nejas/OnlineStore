    // data/local/datastore/UserPreferences.kt
    package com.example.onlinestore.data.local.datastore

    import androidx.datastore.core.DataStore
    import androidx.datastore.preferences.core.Preferences
    import androidx.datastore.preferences.core.edit
    import androidx.datastore.preferences.core.stringPreferencesKey
    import com.example.onlinestore.data.remote.models.responses.UserResponse
    import com.squareup.moshi.Moshi
    import kotlinx.coroutines.flow.first
    import kotlinx.coroutines.runBlocking
    import javax.inject.Inject
    import javax.inject.Singleton

    interface UserPreferences {
        suspend fun saveToken(token: String)
        suspend fun saveUser(user: UserResponse)
        suspend fun clear()
        fun getToken(): String
        fun getUser(): UserResponse?
        fun getUserId(): String?
    }

    @Singleton
    class UserPreferencesImpl @Inject constructor(
        private val dataStore: DataStore<Preferences>
    ) : UserPreferences {

        private companion object {
            val TOKEN_KEY = stringPreferencesKey("auth_token")
            val USER_KEY = stringPreferencesKey("user_data")
        }

        override suspend fun saveToken(token: String) {
            dataStore.edit { preferences ->
                preferences[TOKEN_KEY] = token
            }
        }

        override suspend fun saveUser(user: UserResponse) {
            val userJson = Moshi.Builder().build().adapter(UserResponse::class.java).toJson(user)
            dataStore.edit { preferences ->
                preferences[USER_KEY] = userJson
            }
        }

        override suspend fun clear() {
            dataStore.edit { preferences ->
                preferences.remove(TOKEN_KEY)
                preferences.remove(USER_KEY)
            }
        }

        override fun getToken(): String {
            return runBlocking {
                dataStore.data.first()[TOKEN_KEY] ?: ""
            }
        }

        override fun getUser(): UserResponse? {
            return runBlocking {
                val userJson = dataStore.data.first()[USER_KEY]
                userJson?.let {
                    try {
                        Moshi.Builder().build().adapter(UserResponse::class.java).fromJson(it)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }

        override fun getUserId(): String? {
            return getUser()?.userId // Используем существующий метод
        }
    }