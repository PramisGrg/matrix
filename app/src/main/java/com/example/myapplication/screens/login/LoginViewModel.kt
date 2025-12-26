package com.example.myapplication.screens.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.Manager.MatrixClientManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel : ViewModel() {
    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState

    fun login(homeserver: String, username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState(isLoading = true)

            val result = MatrixClientManager.login(homeserver, username, password)

            _loginState.value = if (result.isSuccess) {
                Log.d("LoginViewModel", "Login successful: $result")
                LoginState(isSuccess = true)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Login failed"
                Log.e("LoginViewModel", "Login failed: $errorMsg")
                LoginState(error = result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }
}