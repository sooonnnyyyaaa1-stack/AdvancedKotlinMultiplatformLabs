package com.sofiia.luxuryboutique.domain.auth.user

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.domain.auth.AuthRepository
import com.sofiia.luxuryboutique.domain.auth.User

internal class ObtainCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<User> {
        return authRepository.getCurrentUser()
    }
}
