// data/local/database/AppDatabase.kt
package com.example.onlinestore.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.onlinestore.data.local.database.dao.CartDao
import com.example.onlinestore.data.local.database.dao.FavoritesDao
import com.example.onlinestore.data.local.database.dao.ProductDao
import com.example.onlinestore.data.local.database.entities.CartItemEntity
import com.example.onlinestore.data.local.database.entities.FavoriteEntity
import com.example.onlinestore.data.local.database.entities.ProductEntity

@Database(
    entities = [
        ProductEntity::class,
        FavoriteEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun cartDao(): CartDao
}