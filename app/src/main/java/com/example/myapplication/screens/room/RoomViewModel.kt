package com.example.myapplication.screens.room

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.Manager.MatrixClientManager
import com.example.myapplication.data.RoomSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.matrix.rustcomponents.sdk.CreateRoomParameters
import org.matrix.rustcomponents.sdk.RoomPreset
import org.matrix.rustcomponents.sdk.RoomVisibility

data class RoomState(
    val rooms: List<RoomSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class RoomViewModel : ViewModel() {

    private val _roomState = MutableStateFlow(RoomState(isLoading = true))
    val roomState: StateFlow<RoomState> = _roomState

    init {
        loadRooms()
    }

    fun createRoom(roomName: String) {
        viewModelScope.launch {
            Log.d("RoomViewModel", "Reached here")
            try {
                val client = MatrixClientManager.getClient() ?: return@launch

                val params = CreateRoomParameters(
                    name = roomName,
                    topic = "Welcome to Pramis Room",
                    isEncrypted = true,
                    isDirect = false,
                    visibility = RoomVisibility.Private,
                    preset = RoomPreset.PRIVATE_CHAT,
                    invite = null,
                    avatar = null
                )
               val newRoomId = client.createRoom(params)

                Log.d("Room Created successfully", newRoomId)
            } catch (e: Exception) {
                Log.e("RoomViewModel", "Failed to create room", e)
                _roomState.update { it.copy(isLoading = false, error = "Create failed: ${e.message}") }
            }
        }
    }

    private fun loadRooms() {
        viewModelScope.launch {
            try {
                val client = MatrixClientManager.getClient() ?: return@launch
                Log.d("RoomViewModel", client.toString())

                val homeserver = client.homeserver()
                Log.d("RoomViewModel", homeserver)

                client.syncService()
                kotlinx.coroutines.delay(3000)


                val joinedRooms = client.rooms()
                Log.d("RoomViewModel", joinedRooms.toString())

                val summaries = joinedRooms.map { room ->
                    RoomSummary(
                        roomId = room.id(),
                        name = "Hi",
                        lastMessage = "Hello 90:090"
                    )
                }

                _roomState.update { it.copy(rooms = summaries, isLoading = false) }

            } catch (e: Exception) {
                Log.e("RoomViewModel", "Error loading rooms", e)
                _roomState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
