package com.sofiia.luxuryboutique.data.auth.service

import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.sofiia.luxuryboutique.data.auth.model.request.LoginRequest
import com.sofiia.luxuryboutique.data.auth.model.request.RefreshRequest
import com.sofiia.luxuryboutique.data.auth.model.response.LoginResponse
import com.sofiia.luxuryboutique.data.auth.model.response.RefreshResponse
import com.sofiia.luxuryboutique.data.auth.model.response.UserResponse
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.common.safeRequest
import com.sofiia.luxuryboutique.data.products.service.BASE_URL

/**
 * @param authClient клієнт БЕЗ автоматичної підстановки токена — для входу та оновлення токенів
 * (так запит оновлення ніколи не зациклиться сам на собі).
 * @param apiClient основний клієнт, який додає access-токен до кожного запиту.
 */
internal class AppAuthApiService(
    private val authClient: HttpClient,
    private val apiClient: HttpClient,
) : AuthApiService {

    override suspend fun login(username: String, password: String): Result<LoginResponse> {
        return authClient.safeRequest {
            post("$BASE_URL$AUTH$LOGIN") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(username, password, ACCESS_TOKEN_LIFETIME_MINUTES))
            }
        }
    }

    override suspend fun refresh(refreshToken: String): Result<RefreshResponse> {
        return authClient.safeRequest {
            post("$BASE_URL$AUTH$REFRESH") {
                contentType(ContentType.Application.Json)
                setBody(RefreshRequest(refreshToken, ACCESS_TOKEN_LIFETIME_MINUTES))
            }
        }
    }

    override suspend fun getCurrentUser(): Result<UserResponse> {
        return apiClient.safeRequest {
            get("$BASE_URL$AUTH$ME") {
                accept(ContentType.Application.Json)
            }
        }
    }
}
