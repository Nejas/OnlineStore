package com.example.onlinestore.data.local.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.onlinestore.data.local.database.dao.ProductDao
import com.example.onlinestore.data.local.database.entities.ProductEntity
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import kotlin.test.Test


@ExperimentalCoroutinesApi
class ProductDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: ProductDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.productDao()
    }

    @Test
    fun `search should return matching products`() = runTest {
        // Given
        val products = listOf(
            ProductEntity("1", "SKU1", "iPhone", 1000.0,
                null, "", "Electronics", "Телефон", "Apple"),
            ProductEntity("2", "SKU2", "Samsung TV", 500.0,
                null, "","fdf","Телефон", "Samsung")
        )
        dao.insertAll(products)

        // When
        val results = dao.search("iPhone")

        // Then
        assertEquals(1, results.size)
        assertEquals("iPhone", results[0].name)
    }
}