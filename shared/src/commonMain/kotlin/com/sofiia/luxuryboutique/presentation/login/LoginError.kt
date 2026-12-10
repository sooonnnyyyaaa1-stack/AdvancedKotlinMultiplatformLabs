package com.sofiia.luxuryboutique.presentation.login

import org.jetbrains.compose.resources.StringResource
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.login_error_invalid_credentials
import com.sofiia.luxuryboutique.resources.login_error_no_connection
import com.sofiia.luxuryboutique.resources.login_error_server
import com.sofiia.luxuryboutique.resources.login_error_unknown

/** Типи помилок входу та їх тексти для снекбара. */
internal enum class LoginError(val message: StringResource) {
    INVALID_CREDENTIALS(Res.string.login_error_invalid_credentials),
    NO_CONNECTION(Res.string.login_error_no_connection),
    SERVER(Res.string.login_error_server),
    UNKNOWN(Res.string.login_error_unknown);

    companion object {
        /** Визначає тип помилки за HTTP-кодом (null — сервер недоступний). */
        fun fromHttpCode(code: Int?): LoginError = when (code) {
            null -> NO_CONNECTION
            400, 401, 403, 404 -> INVALID_CREDENTIALS
            in 500..599 -> SERVER
            else -> UNKNOWN
        }
    }
}
