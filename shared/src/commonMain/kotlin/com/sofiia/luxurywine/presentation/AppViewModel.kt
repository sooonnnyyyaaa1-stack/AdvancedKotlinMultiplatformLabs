package com.sofiia.luxurywine.presentation

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sofiia.luxurywine.data.common.onFailure
import com.sofiia.luxurywine.data.common.onSuccess
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.domain.wines.create.CreateWineUseCase
import com.sofiia.luxurywine.domain.wines.edit.EditWineUseCase
import com.sofiia.luxurywine.domain.wines.obtain.ObtainWinesUseCase
import com.sofiia.luxurywine.domain.wines.remove.RemoveWineUseCase
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Stable
class AppViewModel internal constructor(
    private val createWineUseCase: CreateWineUseCase,
    private val editWineUseCase: EditWineUseCase,
    private val obtainWinesUseCase: ObtainWinesUseCase,
    private val removeWineUseCase: RemoveWineUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    internal val state: StateFlow<AppState> = _state.asStateFlow()

    private val _events = Channel<AppEvent>(capacity = Channel.BUFFERED)
    val events: Flow<AppEvent> = _events.receiveAsFlow()

    init {
        fetchWines()
    }

    internal fun onAction(action: AppAction) {
        when (action) {
            AppAction.OnFetchWines -> fetchWines()
            AppAction.OnCreateWine -> createWine()
            is AppAction.OnUpdateWine -> updateWine(action.wine)
            is AppAction.OnDeleteWine -> deleteWine(action.wine)
        }
    }

    private fun fetchWines() {
        viewModelScope.launch {
            showProgress(true)
            delay(350.milliseconds)
            obtainWinesUseCase()
                .onSuccess { wines ->
                    _state.update { it.copy(wines = wines) }
                }
                .onFailure { errorMessage ->
                    _events.trySend(AppEvent.ShowGetErrorSnackbar(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun createWine() {
        viewModelScope.launch {
            showProgress(true)
            createWineUseCase(createNewWine())
                .onSuccess { wine ->
                    _state.update { it.copy(wines = listOf(wine) + it.wines) }
                    _events.trySend(AppEvent.ShowSuccessSnackbar("Додано: ${wine.name}"))
                }
                .onFailure { errorMessage ->
                    _events.trySend(AppEvent.ShowPostErrorSnackbar(errorMessage))
                }
            showProgress(false)
        }
    }

    /** Демонстраційне редагування: ціна зростає на 10 %, на складі +1 пляшка. */
    private fun updateWine(wine: Wine) {
        viewModelScope.launch {
            showProgress(true)
            delay(350.milliseconds)
            val updated = wine.copy(
                price = (wine.price * 1.1 * 100).roundToInt() / 100.0,
                stock = wine.stock + 1
            )
            editWineUseCase(updated)
                .onSuccess { saved ->
                    _state.update { state ->
                        state.copy(wines = state.wines.map { if (it.id == saved.id) saved else it })
                    }
                    _events.trySend(AppEvent.ShowSuccessSnackbar("Оновлено: ${saved.name}"))
                }
                .onFailure { errorMessage ->
                    _events.trySend(AppEvent.ShowPutErrorSnackbar(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun deleteWine(wine: Wine) {
        viewModelScope.launch {
            showProgress(true)
            delay(350.milliseconds)
            removeWineUseCase(wine.id)
                .onSuccess { deletedId ->
                    _state.update { state ->
                        state.copy(wines = state.wines.filterNot { it.id == deletedId })
                    }
                    _events.trySend(AppEvent.ShowSuccessSnackbar("Видалено: ${wine.name}"))
                }
                .onFailure { errorMessage ->
                    _events.trySend(AppEvent.ShowDeleteErrorSnackbar(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun showProgress(isVisible: Boolean) {
        _state.update { it.copy(isProgressVisible = isVisible) }
    }

    private fun createNewWine(): NewWine {
        return NewWine(
            name = "Pétrus Pomerol",
            producer = "Château Pétrus",
            category = "Червоне вино",
            country = "Франція",
            region = "Бордо, Помероль",
            vintage = 2016,
            alcohol = 14.0,
            price = 5200.0,
            rating = 4.9,
            stock = 2,
            description = "Легендарне мерло з глинистих ґрунтів Помероля."
        )
    }
}
