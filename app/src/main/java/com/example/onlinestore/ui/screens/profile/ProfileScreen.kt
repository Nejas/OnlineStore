package com.example.onlinestore.ui.screens.profile
import com.example.onlinestore.ui.components.ProfileMenu
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import android.widget.Toast
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.ui.components.ProfileCard
import com.example.onlinestore.ui.screens.profile.viewmodel.ProfileEffect
import com.example.onlinestore.ui.screens.profile.viewmodel.ProfileIntent
import com.example.onlinestore.ui.screens.profile.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
    onEditProfileClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onAddressesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Детальное логирование состояния (можно убрать в продакшене)
    println("🎯 ProfileScreen: === RECOMPOSING ===")
    println("🎯 ProfileScreen: state.user = ${state.user}")
    println("🎯 ProfileScreen: state.isLoading = ${state.isLoading}")
    println("🎯 ProfileScreen: state.displayName = '${state.displayName}'")
    println("🎯 ProfileScreen: === END RECOMPOSE ===")

    // Обработка эффектов
    LaunchedEffect(Unit) {
        println("🎯 ProfileScreen: LaunchedEffect started")
        viewModel.effect.collect { effect ->
            println("🎯 ProfileScreen: Effect received: $effect")
            when (effect) {
                is ProfileEffect.NavigateToLogin -> onLogout()
                is ProfileEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is ProfileEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is ProfileEffect.ShowLogoutConfirmation -> {
                    showLogoutDialog = true
                }
            }
        }
    }

    // Загрузка профиля только при первом открытии или если данные отсутствуют
    LaunchedEffect(Unit) {
        if (state.user == null && !state.isLoading) {
            println("🎯 ProfileScreen: Loading user profile (user is null)")
            viewModel.processIntent(ProfileIntent.LoadUserProfile)
        } else {
            println("🎯 ProfileScreen: Skipping load - user exists or already loading")
        }
    }

    // Диалог подтверждения выхода
    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.processIntent(ProfileIntent.Logout)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        ProfileCard(
            name = state.displayName,
            modifier = Modifier.fillMaxWidth(),
        )

        ProfileMenu(
            onEditProfileClick = onEditProfileClick,
            onOrdersClick = onOrdersClick,
            onFavoritesClick = onFavoritesClick,
            onAddressesClick = onAddressesClick,
            onSettingsClick = onSettingsClick,
            onLogoutClick = {
                viewModel.processIntent(ProfileIntent.Logout)
            }
        )
    }
}

@Composable
fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выход из аккаунта") },
        text = { Text("Вы уверены, что хотите выйти?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Выйти", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}



@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen { }
}