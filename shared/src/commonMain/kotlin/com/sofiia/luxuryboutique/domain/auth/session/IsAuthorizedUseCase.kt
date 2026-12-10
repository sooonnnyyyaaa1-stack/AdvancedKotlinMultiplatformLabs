package com.sofiia.luxuryboutique.domain.auth.session

import com.sofiia.luxuryboutique.domain.auth.AuthRepository

/** Ознака авторизованого користувача. */
internal class IsAuthorizedUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean {
        return authRepository.isAuthorized()
    }
}
