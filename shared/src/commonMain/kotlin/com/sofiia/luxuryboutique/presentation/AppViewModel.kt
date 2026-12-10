package com.sofiia.luxuryboutique.presentation

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.sofiia.luxuryboutique.domain.auth.session.IsAuthorizedUseCase
import com.sofiia.luxuryboutique.domain.auth.session.ObserveSessionExpiredUseCase
import com.sofiia.luxuryboutique.domain.onboarding.IsOnboardingPassedUseCase
import com.sofiia.luxuryboutique.presentation.navigation.Home
import com.sofiia.luxuryboutique.presentation.navigation.Login
import com.sofiia.luxuryboutique.presentation.navigation.Onboarding

/**
 * ViewModel головного екрана: вирішує, з якого екрана почати.
 *  - знайомство не пройдено → Onboarding;
 *  - користувач не авторизований → Login;
 *  - є збережені токени → одразу Home.
 */
@Stable
internal class AppViewModel(
    private val isOnboardingPassedUseCase: IsOnboardingPassedUseCase,
    private val isAuthorizedUseCase: IsAuthorizedUseCase,
    observeSessionExpiredUseCase: ObserveSessionExpiredUseCase,
) : ViewModel() {

    private val log = Logger.withTag("AppViewModel")

    // null — поки читаємо токени з безпечного сховища (це асинхронна операція)
    private val _startDestination = MutableStateFlow<NavKey?>(null)
    val startDestination: StateFlow<NavKey?> = _startDestination.asStateFlow()

    /** Сигнал, що сесія завершилась і треба повернутися на екран входу. */
    val sessionExpired: Flow<Unit> = observeSessionExpiredUseCase()

    init {
        viewModelScope.launch {
            val destination = when {
                !isOnboardingPassedUseCase() -> Onboarding
                !isAuthorizedUseCase() -> Login
                else -> Home
            }
            log.i { "Start destination: $destination" }
            _startDestination.value = destination
        }
    }
}
