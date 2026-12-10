package com.sofiia.luxuryboutique.domain.auth.session

import kotlinx.coroutines.flow.Flow
import com.sofiia.luxuryboutique.domain.auth.AuthRepository

/** Повідомляє, коли сесія завершилась і користувача треба повернути на екран входу. */
internal class ObserveSessionExpiredUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Unit> {
        return authRepository.sessionExpired
    }
}
