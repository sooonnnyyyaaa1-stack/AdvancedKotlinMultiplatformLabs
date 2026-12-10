package com.sofiia.luxuryboutique.domain.onboarding

import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository

/** Зберігає результат проходження знайомства. */
internal class MarkOnboardingPassedUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke() {
        preferencesRepository.setOnboardingPassed(true)
    }
}
