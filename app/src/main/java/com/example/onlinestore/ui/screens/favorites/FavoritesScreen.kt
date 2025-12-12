package com.example.onlinestore.ui.screens.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.ui.components.ErrorState
import com.example.onlinestore.ui.components.ProductsGrid
import com.example.onlinestore.ui.screens.favorites.data.FavoritesEffect
import com.example.onlinestore.ui.screens.favorites.data.FavoritesIntent
import com.example.onlinestore.ui.screens.favorites.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = hiltViewModel(),
    onProductClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Обработка эффектов
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FavoritesEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is FavoritesEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is FavoritesEffect.NavigateToProductDetail -> {
                    onProductClick(effect.productId)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(FavoritesIntent.LoadFavorites)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                modifier = Modifier
                    .height(72.dp)
                    .padding(bottom = 8.dp)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)

    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                !state.error.isNullOrEmpty() -> {
                    ErrorState(
                        message = state.error ?: "Ошибка",
                        onRetry = {
                            viewModel.handleIntent(FavoritesIntent.Retry)
                        },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.favorites.isEmpty() -> {
                    EmptyFavoritesState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    ProductsGrid(
                        products = state.favorites,
                        onProductClick = { productId ->
                            viewModel.handleIntent(FavoritesIntent.ProductClicked(productId))
                        },
                        onAddToCart = { productId ->
                            //viewModel.handleIntent(FavoritesIntent.AddToCart(productId))
                        },
                        onFavoriteClick = { productId ->
                            viewModel.handleIntent(FavoritesIntent.ToggleFavorite(productId))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}


@Composable
private fun EmptyFavoritesState(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(32.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "В избранном пока ничего нет",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Добавляйте товары в избранное, чтобы вернуться к ним позже",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}