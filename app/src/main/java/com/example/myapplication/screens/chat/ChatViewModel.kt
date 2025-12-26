package com.example.myapplication.screens.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.Manager.MatrixClientManager
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    fun joinRoom(roomIdOrAlias: String) {
        viewModelScope.launch {
            try {
                val client = MatrixClientManager.getClient() ?: return@launch

                val room = client.joinRoomById(roomIdOrAlias)

                Log.d("ChatViewModel", "Room name: ${room.displayName()}")
                Log.d("ChatViewModel", "Joined room: ${room.id()}")

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Failed to join room", e)
            }
        }
    }


    fun inviteUser(
        roomId: String,
        userId: String
    ) {
        viewModelScope.launch {
            try {
                val client = MatrixClientManager.getClient() ?: return@launch

                val room = client.getRoom(roomId)
                    ?: throw IllegalStateException("Room not found or not joined")

                Log.d("VhatViewModel", room.toString())

                val isEncrypted = room.isEncrypted()
                Log.d("ChatViewModel", isEncrypted.toString())

                room.inviteUserById(userId)

                Log.d(
                    "ChatViewModel",
                    "Invited $userId to room ${room.id()}"
                )

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Failed to invite user", e)
            }
        }
    }

    fun sendMessage(roomId: String, message: String) {
        viewModelScope.launch {
            try {
                val client = MatrixClientManager.getClient() ?: return@launch

                val room = client.joinRoomById(roomId)

                val content = """
                {
                    "msgtype": "m.text",
                    "body": "$message"
                }
            """.trimIndent()

                room.sendRaw(
                    eventType = "m.room.message",
                    content = content
                )

                Log.d("ChatViewModel", "Message sent successfully")

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Failed to send message", e)
            }
        }
    }
}