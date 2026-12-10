package com.sofiia.luxuryboutique.data.security

import eu.anifantakis.lib.ksafe.KSafe

/**
 * Реалізація на KSafe: значення шифруються перед записом на диск,
 * а ключ шифрування зберігається в захищеному сховищі платформи
 * (Android Keystore, iOS Keychain, WebCrypto у браузері).
 */
internal class AppSecureStorage(
    private val ksafe: KSafe
) : SecureStorage {

    override suspend fun getAccessToken(): String {
        return ksafe.get(ACCESS_TOKEN_KEY, "")
    }

    override suspend fun setAccessToken(token: String) {
        ksafe.put(ACCESS_TOKEN_KEY, token)
    }

    override suspend fun getRefreshToken(): String {
        return ksafe.get(REFRESH_TOKEN_KEY, "")
    }

    override suspend fun setRefreshToken(token: String) {
        ksafe.put(REFRESH_TOKEN_KEY, token)
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        setAccessToken(accessToken)
        setRefreshToken(refreshToken)
    }

    override suspend fun clearTokens() {
        setAccessToken("")
        setRefreshToken("")
    }
}
