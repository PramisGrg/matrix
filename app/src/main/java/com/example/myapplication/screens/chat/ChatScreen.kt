package com.example.myapplication.screens.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    goToCallScreen : () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(
            onClick = {
                chatViewModel.joinRoom("!eAMxyHyKmEGxFFuNxJ:matrix.org")
            }
        ) {
            Text("Join Room")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                chatViewModel.inviteUser("!eAMxyHyKmEGxFFuNxJ:matrix.org",  "@kelvin_shrestha:matrix.org")
            }
        ) {
            Text("Invite User")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                chatViewModel.sendMessage("!eAMxyHyKmEGxFFuNxJ:matrix.org",  "I am hero 123 123")
            }
        ) {
            Text("Send Message")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
               goToCallScreen()
            }
        ) {
            Text("Go To Call Screen")
        }
    }
}
