package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sofiia.luxuryboutique.data.common.onFailure
import com.sofiia.luxuryboutique.data.common.onSuccess
import com.sofiia.luxuryboutique.domain.auth.logout.LogoutUseCase
import com.sofiia.luxuryboutique.domain.auth.user.ObtainCurrentUserUseCase

@Stable
internal class HomeViewModel(
    private val obtainCurrentUserUseCase: ObtainCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val log = Logger.withTag("HomeViewModel")

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(capacity = Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    init {
        loadProfile()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnRefreshProfile -> loadProfile()
            HomeAction.OnOpenCatalog -> _events.trySend(HomeEvent.OpenCatalog)
            HomeAction.OnSignOut -> signOut()
        }
    }

    /** Авторизований запит GET /auth/me — якщо токен прострочено, Ktor сам його оновить. */
    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            obtainCurrentUserUseCase()
                .onSuccess { user ->
                    log.i { "Profile loaded: ${user.username}" }
                    _state.update { it.copy(user = user) }
                }
                .onFailure { errorMessage ->
                    log.w { "Profile failed: $errorMessage" }
                    _events.trySend(HomeEvent.ShowProfileError(errorMessage))
                }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
            _events.trySend(HomeEvent.SignedOut)
        }
    }
}
