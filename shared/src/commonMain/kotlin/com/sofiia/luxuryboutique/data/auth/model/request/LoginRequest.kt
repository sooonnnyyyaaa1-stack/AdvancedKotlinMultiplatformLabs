package com.sofiia.luxuryboutique.data.auth.model.request

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequest(
    val username: String,
    val password: String,
    val expiresInMins: Int,
)
