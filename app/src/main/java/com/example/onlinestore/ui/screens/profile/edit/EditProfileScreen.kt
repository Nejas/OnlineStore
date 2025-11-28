package com.example.onlinestore.ui.screens.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.ui.screens.profile.edit.viewmodel.EditProfileEffect
import com.example.onlinestore.ui.screens.profile.edit.viewmodel.EditProfileIntent
import com.example.onlinestore.ui.screens.profile.edit.viewmodel.EditProfileViewModel

// 📁 ui/screens/profile/edit/EditProfileScreen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showCancelDialog by remember { mutableStateOf(false) }

    // Обработка эффектов
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EditProfileEffect.NavigateBack -> onBackClick()
                is EditProfileEffect.ShowChangesSaved -> {
                    snackbarHostState.showSnackbar("Профиль успешно сохранен")
                }
                is EditProfileEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is EditProfileEffect.ShowCancelConfirmation -> {
                    showCancelDialog = true
                }
                is EditProfileEffect.ShowValidationError -> {
                    snackbarHostState.showSnackbar("Заполните обязательные поля")
                }
            }
        }
    }

    // Диалог подтверждения отмены
    if (showCancelDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Есть несохраненные изменения") },
            text = { Text("Вы уверены, что хотите отменить редактирование?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Да", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelDialog = false }
                ) {
                    Text("Нет")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Редактирование профиля") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.processIntent(EditProfileIntent.Cancel) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    } else {
                        IconButton(
                            onClick = { viewModel.processIntent(EditProfileIntent.SaveProfile) },
                            enabled = state.hasChanges && state.isValid && !state.isSaving
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Сохранить")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        // ... остальной UI код без изменений ...
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                // Поле имени
                OutlinedTextField(
                    value = state.firstName,
                    onValueChange = { newValue ->
                        viewModel.processIntent(
                            EditProfileIntent.UpdateField(firstName = newValue)
                        )
                    },
                    label = { Text("Имя*") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.firstName.isBlank(),
                    supportingText = {
                        if (state.firstName.isBlank()) {
                            Text("Обязательное поле")
                        }
                    }
                )

                // Поле фамилии
                OutlinedTextField(
                    value = state.lastName,
                    onValueChange = { newValue ->
                        viewModel.processIntent(
                            EditProfileIntent.UpdateField(lastName = newValue)
                        )
                    },
                    label = { Text("Фамилия*") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.lastName.isBlank(),
                    supportingText = {
                        if (state.lastName.isBlank()) {
                            Text("Обязательное поле")
                        }
                    }
                )

                // Поле телефона
                OutlinedTextField(
                    value = state.phone,
                    onValueChange = { newValue ->
                        viewModel.processIntent(
                            EditProfileIntent.UpdateField(phone = newValue)
                        )
                    },
                    label = { Text("Телефон") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Кнопка сохранения
                Button(
                    onClick = { viewModel.processIntent(EditProfileIntent.SaveProfile) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = state.hasChanges && state.isValid && !state.isSaving
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text("Сохранить изменения")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileScreenPreview() {
    EditProfileScreen()
}