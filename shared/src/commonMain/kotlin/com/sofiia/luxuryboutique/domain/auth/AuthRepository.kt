package com.sofiia.luxuryboutique.domain.auth

import kotlinx.coroutines.flow.Flow
import com.sofiia.luxuryboutique.data.common.Result

internal interface AuthRepository {
    /** Вхід: при успіху токени зберігаються в безпечному сховищі. */
    suspend fun login(username: String, password: String): Result<Unit>

    /** Оновлення пари токенів за refresh-токеном. */
    suspend fun refreshTokens(): Result<Unit>

    /** Вихід: токени видаляються. */
    suspend fun logout()

    /** Ознака авторизованого користувача — чи є збережений refresh-токен. */
    suspend fun isAuthorized(): Boolean

    /** Дані поточного користувача (авторизований запит). */
    suspend fun getCurrentUser(): Result<User>

    /** Сигнал, що сесія завершилась (не вдалося оновити токени) і треба увійти знову. */
    val sessionExpired: Flow<Unit>
}
