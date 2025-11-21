package com.example.onlinestore.di

import com.example.onlinestore.data.repository.AuthRepository
import com.example.onlinestore.data.repository.CartRepository
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.repository.ICartRepository
import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import com.example.onlinestore.domain.usecases.auth.RegisterUseCase
import com.example.onlinestore.domain.usecases.cart.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import javax.inject.Singleton

@Module
@InstallIn(ViewModelComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(repository: AuthRepository): IAuthRepository

    @Binds
    abstract fun bindCartRepository(repository: CartRepository): ICartRepository
}

@Module
@InstallIn(ViewModelComponent::class)
object UseCasesModule {

    // Auth Use Cases
    @Provides
    fun provideLoginUseCase(repository: IAuthRepository): LoginUseCase {
        return LoginUseCase(repository)
    }

    @Provides
    fun provideRegisterUseCase(repository: IAuthRepository): RegisterUseCase {
        return RegisterUseCase(repository)
    }

    // Cart Use Cases
    @Provides
    fun provideGetCartItemsUseCase(repository: ICartRepository): GetCartItemsUseCase {
        return GetCartItemsUseCase(repository)
    }

    @Provides
    fun provideAddToCartUseCase(repository: ICartRepository): AddToCartUseCase {
        return AddToCartUseCase(repository)
    }

    @Provides
    fun provideUpdateCartItemUseCase(repository: ICartRepository): UpdateCartItemUseCase {
        return UpdateCartItemUseCase(repository)
    }

    @Provides
    fun provideRemoveFromCartUseCase(repository: ICartRepository): RemoveFromCartUseCase {
        return RemoveFromCartUseCase(repository)
    }

    @Provides
    fun provideClearCartUseCase(repository: ICartRepository): ClearCartUseCase {
        return ClearCartUseCase(repository)
    }

    @Provides
    fun provideGetCartTotalUseCase(repository: ICartRepository): GetCartTotalUseCase {
        return GetCartTotalUseCase(repository)
    }

    @Provides
    fun provideGetCartItemsCountUseCase(repository: ICartRepository): GetCartItemsCountUseCase {
        return GetCartItemsCountUseCase(repository)
    }
}