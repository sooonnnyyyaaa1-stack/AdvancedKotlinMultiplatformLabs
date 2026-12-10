package com.sofiia.luxuryboutique.presentation.onboarding

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import co.touchlab.kermit.Logger
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import com.sofiia.luxuryboutique.domain.onboarding.MarkOnboardingPassedUseCase

@Stable
internal class OnboardingViewModel(
    private val markOnboardingPassedUseCase: MarkOnboardingPassedUseCase
) : ViewModel() {

    private val log = Logger.withTag("OnboardingViewModel")

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _events = Channel<OnboardingEvent>(capacity = Channel.BUFFERED)
    val events: Flow<OnboardingEvent> = _events.receiveAsFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            is OnboardingAction.OnPageChanged -> {
                log.i { "Current page: ${action.page + 1}" }
                _state.update { it.copy(currentPage = action.page) }
            }
            OnboardingAction.OnSkip -> {
                log.i { "Onboarding skipped on page ${_state.value.currentPage + 1}" }
                completeOnboarding()
            }
            OnboardingAction.CompleteOnboarding -> {
                log.i { "Onboarding completed" }
                completeOnboarding()
            }
        }
    }

    private fun completeOnboarding() {
        markOnboardingPassedUseCase()
        _events.trySend(OnboardingEvent.OnOnboardingPassed)
    }
}
