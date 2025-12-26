package com.example.myapplication.navigation

sealed class Screen(val route: String) {
    object Login : Screen("Login")
    object Room : Screen("Room")
    object Chat: Screen("Chat")
    object Call : Screen("Call")
}