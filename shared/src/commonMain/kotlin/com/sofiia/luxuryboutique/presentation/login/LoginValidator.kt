package com.sofiia.luxuryboutique.presentation.login

import org.jetbrains.compose.resources.StringResource
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.login_error_password_empty
import com.sofiia.luxuryboutique.resources.login_error_password_spaces
import com.sofiia.luxuryboutique.resources.login_error_password_too_short
import com.sofiia.luxuryboutique.resources.login_error_username_empty
import com.sofiia.luxuryboutique.resources.login_error_username_invalid
import com.sofiia.luxuryboutique.resources.login_error_username_too_long
import com.sofiia.luxuryboutique.resources.login_error_username_too_short

/**
 * Правила перевірки полів входу. Повертає текст помилки або null, якщо поле правильне.
 *
 * Правила узгоджені з тестовими акаунтами dummyjson (наприклад, emilys / emilyspass),
 * щоб у наступних лабах можна було підключити справжню авторизацію.
 */
internal object LoginValidator {
    const val USERNAME_MIN_LENGTH = 3
    const val USERNAME_MAX_LENGTH = 30
    const val PASSWORD_MIN_LENGTH = 8

    private val UsernameRegex = Regex("^[A-Za-z0-9._-]+$")
    private val WhitespaceRegex = Regex("\\s")

    fun validateUsername(username: String): StringResource? {
        val value = username.trim()
        return when {
            value.isEmpty() -> Res.string.login_error_username_empty
            value.length < USERNAME_MIN_LENGTH -> Res.string.login_error_username_too_short
            value.length > USERNAME_MAX_LENGTH -> Res.string.login_error_username_too_long
            !UsernameRegex.matches(value) -> Res.string.login_error_username_invalid
            else -> null
        }
    }

    fun validatePassword(password: String): StringResource? = when {
        password.isEmpty() -> Res.string.login_error_password_empty
        WhitespaceRegex.containsMatchIn(password) -> Res.string.login_error_password_spaces
        password.length < PASSWORD_MIN_LENGTH -> Res.string.login_error_password_too_short
        else -> null
    }
}
