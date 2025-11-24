// 📁 ui/screens/profile/ProfileScreen.kt
package com.example.onlinestore.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    //viewModel: ProfileViewModel = hiltViewModel(),
    onEditProfileClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onAddressesClick: () -> Unit = {},
    onSettingsClick: (String) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Профиль",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = onEditProfileClick,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Редактировать профиль")
        }

        Button(
            onClick = onOrdersClick,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Мои заказы")
        }

        Button(
            onClick = onFavoritesClick,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Избранное")
        }

        Button(
            onClick = onAddressesClick,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Мои адреса")
        }
    }
}