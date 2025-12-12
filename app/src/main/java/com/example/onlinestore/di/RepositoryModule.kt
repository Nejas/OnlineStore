package com.example.onlinestore.di

import com.example.onlinestore.data.repository.AddressRepository
import com.example.onlinestore.data.repository.AuthRepository
import com.example.onlinestore.data.repository.CartRepository
import com.example.onlinestore.data.repository.OrderHistoryRepository
import com.example.onlinestore.data.repository.OrderRepository
import com.example.onlinestore.data.repository.ProductRepository
import com.example.onlinestore.data.repository.UserRepository
import com.example.onlinestore.domain.repository.IAddressRepository
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.repository.ICartRepository
import com.example.onlinestore.domain.repository.IOrderHistoryRepository
import com.example.onlinestore.domain.repository.IOrderRepository
import com.example.onlinestore.domain.repository.IProductRepository
import com.example.onlinestore.domain.repository.IUserRepository
import com.example.onlinestore.domain.usecases.user.ProfileUseCases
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

    @Binds
    abstract fun bindUserRepository(repository: UserRepository): IUserRepository

    companion object {
        @Provides
        fun provideProfileUseCases(repository: IUserRepository): ProfileUseCases {
            return ProfileUseCases(repository)
        }

    }
    @Binds
    abstract fun bindAddressRepository(repository: AddressRepository): IAddressRepository

    @Binds
    abstract fun bindOrderRepository(repository: OrderRepository): IOrderRepository
    @Binds
    abstract fun bindOrderHistoryRepository(repository: OrderHistoryRepository): IOrderHistoryRepository
}