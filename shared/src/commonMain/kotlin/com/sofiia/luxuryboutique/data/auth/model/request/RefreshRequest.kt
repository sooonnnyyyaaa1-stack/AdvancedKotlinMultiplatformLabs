package com.sofiia.luxuryboutique.data.auth.model.request

import kotlinx.serialization.Serializable

@Serializable
internal data class RefreshRequest(
    val refreshToken: String,
    val expiresInMins: Int,
)
