package com.example.onlinestore.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.models.ProductVariant
import com.example.onlinestore.ui.components.ProductCard
import com.example.onlinestore.ui.components.SearchBar
import com.example.onlinestore.ui.navigation.ErrorState
import com.example.onlinestore.ui.screens.home.viewmodel.HomeEffect
import com.example.onlinestore.ui.screens.home.viewmodel.HomeIntent
import com.example.onlinestore.ui.screens.home.viewmodel.HomeViewModel
import com.example.onlinestore.ui.theme.OnlineStoreTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is HomeEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is HomeEffect.NavigateToProductDetail -> {
                    onProductClick(effect.productId)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(HomeIntent.LoadInitialData)
    }
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                SearchBar(
                    query = state.searchQuery,
                    onQueryChange = { query ->
                        viewModel.handleIntent(HomeIntent.SearchQueryChanged(query))
                    },
                    onSearch = { query ->
                        viewModel.handleIntent(HomeIntent.SearchQueryChanged(query))
                    },
                    modifier = Modifier.padding(top = 46.dp)
                )
            }
        )
        {innerPadding ->
            Box(modifier = modifier.fillMaxSize().padding(innerPadding)) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    !state.error.isNullOrEmpty() -> {
                        ErrorState(
                            message = state.error ?: "Произошла неизвестная ошибка",
                            onRetry = {
                                viewModel.handleIntent(HomeIntent.Retry)
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    state.products.isEmpty() -> {
                        EmptyState(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        ProductsGrid(
                            products = state.products,
                            onProductClick = { productId ->
                                viewModel.handleIntent(HomeIntent.ProductClicked(productId))
                            },
                            onAddToCart = { productId ->
                                viewModel.handleIntent(HomeIntent.AddToCart(productId))
                            },
                            onFavoriteClick = { productId ->
                                viewModel.handleIntent(HomeIntent.ToggleFavorite(productId))
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                }
            }
        }
    }
}

@Composable
private fun ProductsGrid(
    products: List<Product>,
    onProductClick: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onFavoriteClick: (String) -> Unit,
    columnsCount:Int = 2,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columnsCount),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onProductClick = onProductClick,
                onFavoriteClick = onFavoriteClick,
                onAddToCart = onAddToCart,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(32.dp)
    ) {
        Text(
            text = "Товары не найдены",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Попробуйте обновить страницу или изменить запрос поиска",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}
