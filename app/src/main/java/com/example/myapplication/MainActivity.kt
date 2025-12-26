package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.navigation.Screen
import com.example.myapplication.screens.login.LoginScreen
import com.example.myapplication.screens.login.LoginViewModel
import com.example.myapplication.screens.room.RoomScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.matrix.rustcomponents.sdk.Client
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.screens.call.CallScreen
import com.example.myapplication.screens.chat.ChatScreen
import com.example.myapplication.screens.chat.ChatViewModel
import com.example.myapplication.screens.room.RoomViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationController(innerPadding)
                }
            }
        }
    }
}

@Composable
fun NavigationController(
    padding: PaddingValues
) {
    val navController = rememberNavController()
    var matrixClient by remember { mutableStateOf<Client?>(null) }


    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel()
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Room.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Room.route) {
            val roomViewModel: RoomViewModel = viewModel()
            RoomScreen(
                roomViewModel = roomViewModel,
                gotToChatScreen = {
                    navController.navigate(Screen.Chat.route)
                }
            )
        }

        composable(Screen.Chat.route){
            val chatViewModel: ChatViewModel = viewModel()
            ChatScreen(
                chatViewModel = chatViewModel,
                goToCallScreen = {
                    navController.navigate(Screen.Call.route)
                }
            )
        }

        composable(Screen.Call.route){
            CallScreen()
        }
    }
}