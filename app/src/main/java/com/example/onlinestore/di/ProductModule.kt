package com.example.onlinestore.di

import com.example.onlinestore.domain.repository.IProductRepository
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ProductModule {

    @Provides
    fun provideProductUseCases(repository: IProductRepository): ProductUseCases {
        return ProductUseCases(repository)
    }

    @Provides
    fun provideGetProductsUseCase(productUseCases: ProductUseCases): ProductUseCases.GetProducts {
        return ProductUseCases.GetProducts(productUseCases.repository)
    }

    @Provides
    fun provideGetCategoriesUseCase(productUseCases: ProductUseCases): ProductUseCases.GetCategories {
        return ProductUseCases.GetCategories(productUseCases.repository)
    }

    @Provides
    fun provideGetProductDetailUseCase(productUseCases: ProductUseCases): ProductUseCases.GetProductDetail {
        return ProductUseCases.GetProductDetail(productUseCases.repository)
    }

    @Provides
    fun provideSearchProductsUseCase(productUseCases: ProductUseCases): ProductUseCases.SearchProducts {
        return ProductUseCases.SearchProducts(productUseCases.repository)
    }

    @Provides
    fun provideToggleFavoriteUseCase(productUseCases: ProductUseCases): ProductUseCases.ToggleFavorite {
        return ProductUseCases.ToggleFavorite(productUseCases.repository)
    }

    @Provides
    fun provideGetFavoritesUseCase(productUseCases: ProductUseCases): ProductUseCases.GetFavorites {
        return ProductUseCases.GetFavorites(productUseCases.repository)
    }
}