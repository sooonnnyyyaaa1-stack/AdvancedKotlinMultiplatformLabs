package com.sofiia.luxuryboutique.presentation.onboarding

internal sealed interface OnboardingAction {
    data class OnPageChanged(val page: Int) : OnboardingAction
    data object OnSkip : OnboardingAction
    data object CompleteOnboarding : OnboardingAction
}
