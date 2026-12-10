package com.sofiia.luxuryboutique.domain.auth.login

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.domain.auth.AuthRepository

internal class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<Unit> {
        return authRepository.login(username.trim(), password)
    }
}
