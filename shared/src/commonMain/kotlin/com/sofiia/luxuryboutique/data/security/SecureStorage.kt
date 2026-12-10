package com.sofiia.luxuryboutique.data.security

internal const val ACCESS_TOKEN_KEY = "accessToken"
internal const val REFRESH_TOKEN_KEY = "refreshToken"

/** Зашифроване сховище токенів авторизації. */
internal interface SecureStorage {
    suspend fun getAccessToken(): String
    suspend fun setAccessToken(token: String)
    suspend fun getRefreshToken(): String
    suspend fun setRefreshToken(token: String)

    /** Зберегти обидва токени одразу (після входу або оновлення). */
    suspend fun saveTokens(accessToken: String, refreshToken: String)

    /** Видалити токени (вихід із акаунта або завершення сесії). */
    suspend fun clearTokens()
}
