package com.sofiia.luxuryboutique.presentation.onboarding

internal sealed interface OnboardingEvent {
    data object OnOnboardingPassed : OnboardingEvent
}
