package com.example.myapplication.screens.call

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.Manager.CallManager
import com.example.myapplication.Manager.CallState
import com.example.myapplication.Manager.MatrixClientManager
import kotlinx.coroutines.launch

@Composable
fun CallScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val callManager = remember {
        CallManager(context)
    }

    val callInfo by callManager.callState.collectAsState()

    val client = MatrixClientManager.getClient()
    val room = client?.getRoom("!eAMxyHyKmEGxFFuNxJ:matrix.org")

    Log.d("CallScreen", room.toString())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = callInfo?.state?.name ?: "IDLE",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                room?.let { nonNullRoom ->
                    scope.launch {
                        callManager.startAudioCall(nonNullRoom)
                    }
                } ?: Log.e("CallScreen", "Room is null, cannot start call")
            }
        ) {
            Icon(Icons.Filled.Phone, null)
            Spacer(Modifier.width(8.dp))
            Text("Start Audio Call")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    room?.let { nonNullRoom ->
                        scope.launch {
                            callManager.startVideoCall(nonNullRoom)
                        }
                    } ?: Log.e("CallScreen", "Room is null, cannot start call")
                }
            }
        ) {
            Icon(Icons.Filled.Videocam, null)
            Spacer(Modifier.width(8.dp))
            Text("Start Video Call")
        }

        if (callInfo?.state == CallState.CONNECTED) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                onClick = { callManager.endCall() }
            ) {
                Icon(Icons.Filled.CallEnd, null)
                Spacer(Modifier.width(8.dp))
                Text("End Call")
            }
        }
    }
}


