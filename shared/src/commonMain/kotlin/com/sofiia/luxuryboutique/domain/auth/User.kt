package com.sofiia.luxuryboutique.domain.auth

/** Авторизований користувач. */
internal data class User(
    val id: Int,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
)
