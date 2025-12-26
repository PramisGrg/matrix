package com.example.myapplication.screens.room

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RoomScreen(
    roomViewModel: RoomViewModel,
    gotToChatScreen: () -> Unit
    ) {
    val state by roomViewModel.roomState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = {
                Log.d("RoomScreen", "Button clicked!")
                roomViewModel.createRoom("Pramis Wow Room")
            },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Create Room")
        }

        Button(
            onClick = gotToChatScreen,
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Go To Chat")
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null -> {
                Text(
                    text = "Error: ${state.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.rooms) { room ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 16.dp)
                                .clickable { /* TODO: Navigate to ChatScreen */ }
                        ) {
                            Text(text = room.name, style = MaterialTheme.typography.titleMedium)
                            room.lastMessage?.let {
                                Text(text = it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

