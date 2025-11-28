package com.example.onlinestore.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    leftContent: @Composable ()->Unit = {},
    rightContent: @Composable ()->Unit ={},
    modifier: Modifier = Modifier
)
{
    TopAppBar(
        title = {
                leftContent()
        },
        actions = {
            rightContent()
        }
    )
}


@Preview
@Composable
fun Preview()
{
    TopBar({Text("Профиль",style = MaterialTheme.typography.titleMedium)})
}