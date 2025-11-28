package com.example.onlinestore.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ProfileCard(
    name:String,
    modifier: Modifier = Modifier)
{
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier)
    {
        Icon(
            imageVector = Icons.Rounded.AccountCircle,
            contentDescription = "Иконкка профиля",
            modifier = Modifier.size(140.dp)
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePreview()
{MaterialTheme {  ProfileCard("jhgfds hgf")}}