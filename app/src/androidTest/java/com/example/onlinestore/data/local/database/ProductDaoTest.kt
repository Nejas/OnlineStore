package com.example.onlinestore.data.local.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.onlinestore.data.local.database.dao.ProductDao
import com.example.onlinestore.data.local.database.entities.ProductEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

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

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun searchReturnsMatchingProducts() = runTest {
        val products = listOf(
            ProductEntity("1", "SKU1", "iPhone", 1000.0, null, "", "Electronics", "Phone", "Apple"),
            ProductEntity("2", "SKU2", "Samsung TV", 500.0, null, "", "Electronics", "TV", "Samsung")
        )
        dao.insertAll(products)

        val results = dao.search("iPhone")

        assertEquals(1, results.size)
        assertEquals("iPhone", results[0].name)
    }
}
