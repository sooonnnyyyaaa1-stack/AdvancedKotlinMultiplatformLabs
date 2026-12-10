package com.sofiia.luxuryboutique.domain.auth.logout

import com.sofiia.luxuryboutique.domain.auth.AuthRepository

internal class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
