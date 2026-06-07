package com.example.onlinestore.ui.screens.product_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.onlinestore.ui.components.ErrorState
import com.example.onlinestore.ui.components.LoadingIndicator
import com.example.onlinestore.ui.screens.product_detail.data.ProductDetailState
import com.example.onlinestore.ui.screens.product_detail.viewmodel.ProductDetailEffect
import com.example.onlinestore.ui.screens.product_detail.viewmodel.ProductDetailIntent
import com.example.onlinestore.ui.screens.product_detail.viewmodel.ProductDetailViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProductDetailEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is ProductDetailEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                ProductDetailEffect.NavigateBack -> {
                    onBackClick()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            ProductDetailTopBar(
                onBackClick = {onBackClick()},
                onFavoriteClick = { viewModel.handleIntent(ProductDetailIntent.ToggleFavorite) },
                onShareClick = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Поделиться товаром пока нельзя")
                    }
                },
                isFavorite = state.product?.isFavorite ?: false
            )
        },
        bottomBar = {
            ProductDetailBottomBar(
                state = state,
                onAddToCart = { viewModel.handleIntent(ProductDetailIntent.AddToCart) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    LoadingIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.error != null -> {
                    ErrorState(
                        message = state.error!!,
                        onRetry = { viewModel.handleIntent(ProductDetailIntent.Retry) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.product != null -> {
                    ProductDetailContent(
                        state = state,
                        onColorSelected = { viewModel.handleIntent(ProductDetailIntent.SelectColor(it)) },
                        onSizeSelected = { viewModel.handleIntent(ProductDetailIntent.SelectSize(it)) },
                        onQuantityChanged = { viewModel.handleIntent(ProductDetailIntent.ChangeQuantity(it)) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDetailTopBar(
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    isFavorite: Boolean
) {
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад"
                )
            }
        },
        actions = {
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                    tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Поделиться"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        modifier = Modifier.height(62.dp)
    )
}


@Composable
private fun ProductDetailContent(
    state: ProductDetailState,
    onColorSelected: (String) -> Unit,
    onSizeSelected: (String) -> Unit,
    onQuantityChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val product = state.product!!

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        item {
            ProductImage(
                imageUrl = product.imageUrl,
                brand = product.brand,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            // Заголовок и цена
            ProductHeader(
                name = product.name,
                brand = product.brand,
                currentPrice = state.currentPrice,
                oldPrice = product.oldPrice,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            // Описание
            ProductDescription(
                description = product.description,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Выбор цвета
        if (state.availableColors.isNotEmpty()) {
            item {
                ColorSelector(
                    colors = state.availableColors,
                    selectedColor = state.selectedColor,
                    onColorSelected = onColorSelected,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Выбор размера
        if (state.availableSizes.isNotEmpty()) {
            item {
                SizeSelector(
                    sizes = state.availableSizes,
                    selectedSize = state.selectedSize,
                    onSizeSelected = onSizeSelected,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Характеристики
        if (product.tags.isNotEmpty()) {
            item {
                ProductTags(
                    tags = product.tags,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProductImage(
    imageUrl: String,
    brand: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(300.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageUrl.ifEmpty { "https://via.placeholder.com/400?text=$brand" },
            contentDescription = "Изображение товара",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ProductHeader(
    name: String,
    brand: String,
    currentPrice: Double,
    oldPrice: Double?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = brand,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        PriceDisplay(
            currentPrice = currentPrice,
            oldPrice = oldPrice
        )
    }
}

@Composable
private fun PriceDisplay(
    currentPrice: Double,
    oldPrice: Double?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${currentPrice.toInt()} ₽",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        if (oldPrice != null && oldPrice > currentPrice) {
            Text(
                text = "${oldPrice.toInt()} ₽",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
            )

            val discountPercentage = ((oldPrice - currentPrice) / oldPrice * 100).toInt()
            Text(
                text = "-$discountPercentage%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun ProductDescription(
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun ColorSelector(
    colors: List<String>,
    selectedColor: String?,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Цвет",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            colors.forEach { color ->
                ColorChip(
                    colorName = color,
                    isSelected = color == selectedColor,
                    onClick = { onColorSelected(color) }
                )
            }
        }
    }
}

@Composable
private fun ColorChip(
    colorName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = when (colorName.lowercase()) {
        "черный", "black" -> Color.Black
        "белый", "white" -> Color.White
        "красный", "red" -> Color.Red
        "синий", "blue" -> Color(0xFF2196F3)
        "зеленый", "green" -> Color(0xFF4CAF50)
        "желтый", "yellow" -> Color(0xFFFFEB3B)
        "розовый", "pink" -> Color(0xFFE91E63)
        "фиолетовый", "purple" -> Color(0xFF9C27B0)
        else -> Color.Gray
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Выбрано",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SizeSelector(
    sizes: List<String>,
    selectedSize: String?,
    onSizeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Размер",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            sizes.forEach { size ->
                FilterChip(
                    selected = size == selectedSize,
                    onClick = { onSizeSelected(size) },
                    label = { Text(size) },
                    modifier = Modifier.height(40.dp)
                )
            }
        }
    }
}


@Composable
private fun ProductTags(
    tags: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Теги",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tags.forEach { tag ->
                AssistChip(
                    onClick = { },
                    label = { Text(tag) }
                )
            }
        }
    }
}


@Composable
private fun ProductDetailBottomBar(
    state: ProductDetailState,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        tonalElevation = 8.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Итого",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val totalPrice = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        append("${state.totalPrice.toInt()} ₽")
                    }

                    if (state.quantity > 1) {
                        append(" ")
                        withStyle(
                            style = SpanStyle(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            append("(${state.currentPrice.toInt()} ₽ × ${state.quantity})")
                        }
                    }
                }

                Text(text = totalPrice)
            }

            Button(
                onClick = onAddToCart,
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = state.product?.isActive ?: false
            ) {
                Text(
                    text = if (state.product?.isActive ?: false) "В корзину" else "Нет в наличии",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
