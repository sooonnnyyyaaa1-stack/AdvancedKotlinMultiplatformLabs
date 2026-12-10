package com.sofiia.luxuryboutique.data.auth.service

import com.sofiia.luxuryboutique.data.auth.model.response.LoginResponse
import com.sofiia.luxuryboutique.data.auth.model.response.RefreshResponse
import com.sofiia.luxuryboutique.data.auth.model.response.UserResponse
import com.sofiia.luxuryboutique.data.common.Result

internal const val AUTH = "auth"
internal const val LOGIN = "/login"
internal const val REFRESH = "/refresh"
internal const val ME = "/me"

/**
 * Скільки хвилин живе access-токен. Навмисно коротко (1 хв), щоб на захисті
 * було видно автоматичне оновлення токенів. У реальному застосунку — 30+ хв.
 */
internal const val ACCESS_TOKEN_LIFETIME_MINUTES = 1

internal interface AuthApiService {
    suspend fun login(username: String, password: String): Result<LoginResponse>
    suspend fun refresh(refreshToken: String): Result<RefreshResponse>
    suspend fun getCurrentUser(): Result<UserResponse>
}
