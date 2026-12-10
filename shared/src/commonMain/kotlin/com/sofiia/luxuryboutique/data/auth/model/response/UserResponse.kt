package com.sofiia.luxuryboutique.data.auth.model.response

import kotlinx.serialization.Serializable

/** Відповідь GET /auth/me — дані користувача, якому належить токен. */
@Serializable
internal data class UserResponse(
    val id: Int,
    val username: String,
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val image: String = "",
)
