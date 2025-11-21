package com.example.onlinestore.ui.navigation

enum class Graphes {
    AUTH,
    MAIN;
    val route: String get() = name.lowercase() + "_graph"
}