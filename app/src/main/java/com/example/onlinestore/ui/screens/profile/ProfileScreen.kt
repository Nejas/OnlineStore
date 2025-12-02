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
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.unit.dp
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

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProfileEffect.NavigateToLogin -> onLogout()
                is ProfileEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is ProfileEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is ProfileEffect.ShowLogoutConfirmation -> {
                    showLogoutDialog = true // Показываем диалог подтверждения
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (state.user == null && !state.isLoading) {
            viewModel.processIntent(ProfileIntent.LoadUserProfile)
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.processIntent(ProfileIntent.Logout)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        topBar = {
            ProfileCard(
                name = state.displayName,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 46.dp),
            )
        }
    ) { innerPadding ->
        ProfileMenu(
            onEditProfileClick = onEditProfileClick,
            onOrdersClick = onOrdersClick,
            onFavoritesClick = onFavoritesClick,
            onAddressesClick = onAddressesClick,
            onSettingsClick = onSettingsClick,
            onLogoutClick = {
                viewModel.processIntent(ProfileIntent.RequestLogout)
            },
            modifier = modifier.padding(innerPadding)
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