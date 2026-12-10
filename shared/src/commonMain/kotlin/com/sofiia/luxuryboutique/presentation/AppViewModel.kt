package com.sofiia.luxuryboutique.presentation

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import co.touchlab.kermit.Logger
import com.sofiia.luxuryboutique.domain.onboarding.IsOnboardingPassedUseCase
import com.sofiia.luxuryboutique.presentation.navigation.Login
import com.sofiia.luxuryboutique.presentation.navigation.Onboarding

/** ViewModel головного екрана: вирішує, з якого екрана почати. */
@Stable
internal class AppViewModel(
    isOnboardingPassedUseCase: IsOnboardingPassedUseCase
) : ViewModel() {

    val startDestination: NavKey = if (isOnboardingPassedUseCase()) Login else Onboarding

    init {
        Logger.withTag("AppViewModel").i { "Start destination: $startDestination" }
    }
}
