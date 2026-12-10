package com.sofiia.luxuryboutique.data.auth

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.sofiia.luxuryboutique.data.auth.service.AuthApiService
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.common.map
import com.sofiia.luxuryboutique.data.common.onFailure
import com.sofiia.luxuryboutique.data.common.onSuccess
import com.sofiia.luxuryboutique.data.security.SecureStorage
import com.sofiia.luxuryboutique.domain.auth.AuthRepository
import com.sofiia.luxuryboutique.domain.auth.User

internal class AppAuthRepository(
    private val secureStorage: SecureStorage,
    private val authApiService: AuthApiService,
    private val apiClient: HttpClient,
) : AuthRepository {

    private val log = Logger.withTag("AuthRepository")

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val sessionExpired: Flow<Unit> = _sessionExpired.asSharedFlow()

    override suspend fun login(username: String, password: String): Result<Unit> {
        return authApiService.login(username, password)
            .map { response ->
                secureStorage.saveTokens(response.accessToken, response.refreshToken)
                // Основний клієнт кешує токени — скидаємо кеш, щоб він підхопив нові
                clearCachedTokens()
                log.i { "Logged in as ${response.username}" }
            }
            .onFailure { log.w { "Login failed: $it" } }
    }

    override suspend fun refreshTokens(): Result<Unit> {
        val refreshToken = secureStorage.getRefreshToken()
        if (refreshToken.isEmpty()) {
            return Result.Failure("No refresh token", code = 401)
        }
        log.i { "Refreshing tokens…" }
        return authApiService.refresh(refreshToken)
            .map { secureStorage.saveTokens(it.accessToken, it.refreshToken) }
            .onSuccess { log.i { "Tokens refreshed" } }
            .onFailure { error ->
                log.w { "Refresh failed: $error" }
                // Refresh-токен недійсний — сесію завершено, користувач має увійти знову
                secureStorage.clearTokens()
                _sessionExpired.tryEmit(Unit)
            }
    }

    override suspend fun logout() {
        secureStorage.clearTokens()
        clearCachedTokens()
        log.i { "Logged out" }
    }

    override suspend fun isAuthorized(): Boolean {
        return secureStorage.getRefreshToken().isNotEmpty()
    }

    override suspend fun getCurrentUser(): Result<User> {
        return authApiService.getCurrentUser().map {
            User(
                id = it.id,
                username = it.username,
                firstName = it.firstName,
                lastName = it.lastName,
                email = it.email,
            )
        }
    }

    private fun clearCachedTokens() {
        apiClient.authProvider<BearerAuthProvider>()?.clearToken()
    }
}
