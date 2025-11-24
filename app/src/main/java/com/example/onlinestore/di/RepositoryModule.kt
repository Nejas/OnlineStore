package com.example.onlinestore.di

import com.example.onlinestore.data.repository.AuthRepository
import com.example.onlinestore.data.repository.CartRepository
import com.example.onlinestore.data.repository.ProductRepository
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.repository.ICartRepository
import com.example.onlinestore.domain.repository.IProductRepository
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(repository: AuthRepository): IAuthRepository

    @Binds
    abstract fun bindCartRepository(repository: CartRepository): ICartRepository

    @Binds
    abstract fun bindProductRepository(repository: ProductRepository): IProductRepository
}

