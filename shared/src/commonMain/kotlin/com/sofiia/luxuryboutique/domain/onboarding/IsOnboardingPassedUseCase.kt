package com.sofiia.luxuryboutique.domain.onboarding

import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository

/** Чи користувач уже пройшов знайомство з застосунком. */
internal class IsOnboardingPassedUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Boolean {
        return preferencesRepository.isOnboardingPassed()
    }
}
