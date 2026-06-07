package com.example.onlinestore.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ProfileMenuItem(
    val title: String,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)

@Composable
fun ProfileMenu(
    onEditProfileClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onAddressesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier,
) {
    val profileItems = listOf(
        ProfileMenuItem("Редактировать профиль", onEditProfileClick),
        ProfileMenuItem("Мои заказы", onOrdersClick),
        ProfileMenuItem("Избранное", onFavoritesClick),
        ProfileMenuItem("Адреса доставки", onAddressesClick),
        ProfileMenuItem("Настройки", onSettingsClick),
        ProfileMenuItem("Выйти", onLogoutClick, isDestructive = true)
    )

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            profileItems.forEachIndexed { index, item ->
                ProfileMenuButton(
                    item = item,
                    modifier = Modifier.fillMaxWidth()
                )

                if (index < profileItems.size - 1) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuButton(
    item: ProfileMenuItem,
    modifier: Modifier = Modifier
) {
    val textColor = if (item.isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    TextButton(
        onClick = item.onClick,
        modifier = modifier.padding(horizontal = 12.dp)
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
