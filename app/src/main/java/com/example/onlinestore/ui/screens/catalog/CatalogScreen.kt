// 📁 ui/screens/catalog/CatalogScreen.kt
package com.example.onlinestore.ui.screens.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
    //viewModel: CatalogViewModel = hiltViewModel(),
    onProductClick: (String) -> Unit = {},

    onCategoryClick: (String) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Каталог товаров",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )

        // TODO: Добавить список товаров, фильтры, поиск
        Text(
            text = "Список всех товаров будет здесь",
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}