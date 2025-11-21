package com.example.onlinestore.data.repository

import com.example.onlinestore.data.local.database.dao.FavoritesDao
import com.example.onlinestore.data.local.database.dao.ProductDao
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.responses.ApiResponse
import com.example.onlinestore.data.remote.models.responses.ProductsResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.Response
import kotlin.test.assertTrue

@ExperimentalCoroutinesApi
class ProductRepositoryTest {

    private val apiService: StoreApiService = mock()
    private val productDao: ProductDao = mock()
    private val favoritesDao: FavoritesDao = mock()
    private val repository = ProductRepository(apiService, productDao, favoritesDao)

    @Test
    fun `should cache products when API call succeeds`() = runTest {
        // Given
        val apiResponse = mock<Response<ApiResponse<ProductsResponse>>> {
            on { isSuccessful } doReturn true
            on { body() } doReturn ApiResponse(
                success = true,
                data = mock() // Не важно что внутри
            )
        }
        whenever(apiService.getProducts()).thenReturn(apiResponse)

        // When
        repository.getProducts()

        // Then
        verify(productDao).insertAll(any())
    }

    @Test
    fun `should fallback to cache when API fails`() = runTest {
        // Given
        whenever(apiService.getProducts()).thenThrow(RuntimeException())
        whenever(productDao.getAll()).thenReturn(emptyList())

        // When
        val result = repository.getProducts()

        // Then
        assertTrue(result.isSuccess)
        verify(productDao).getAll()
    }

    @Test
    fun `toggleFavorite should add when not favorite`() = runTest {
        // Given
        val productId = "123"
        whenever(favoritesDao.isFavorite(productId)).thenReturn(false)

        // When
        repository.toggleFavorite(productId)

        // Then
        verify(favoritesDao).addFavorite(any())
        verify(favoritesDao, never()).removeFavorite(any())
    }
}