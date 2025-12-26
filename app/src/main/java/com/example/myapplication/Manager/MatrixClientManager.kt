package com.example.myapplication.Manager

import org.matrix.rustcomponents.sdk.*
import kotlinx.coroutines.flow.MutableStateFlow

object MatrixClientManager {
    private var client: Client? = null
    private val _isLoggedIn = MutableStateFlow(false)
    suspend fun login(
        homeserver: String,
        username: String,
        password: String,
    ): Result<Client> {
        return try {
            val clientBuilder = ClientBuilder()
                .serverNameOrHomeserverUrl(homeserver)
                .username(username)
                .build()

            clientBuilder.login(username, password, null, null)

            client = clientBuilder
            _isLoggedIn.value = true
            Result.success(clientBuilder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun getClient(): Client? = client
}