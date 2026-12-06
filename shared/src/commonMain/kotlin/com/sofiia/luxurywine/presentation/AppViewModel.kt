package com.sofiia.luxurywine.presentation

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sofiia.luxurywine.data.common.NetworkResult
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.domain.wines.WineRepository
import kotlin.time.Duration.Companion.milliseconds

@Stable
class AppViewModel internal constructor(
    private val wineRepository: WineRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    internal val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        fetchWines()
    }

    internal fun fetchWines() {
        toggleProgressVisibility()
        viewModelScope.launch {
            resetPreviousResults()
            delay(350.milliseconds)
            when (val result = wineRepository.getAllWines()) {
                is NetworkResult.Success -> {
                    _state.update {
                        it.copy(
                            wines = result.data.wines,
                            result = result.data.toString()
                        )
                    }
                    toggleProgressVisibility()
                }
                is NetworkResult.Failure -> {
                    _state.update { it.copy(error = result.errorMessage) }
                    toggleProgressVisibility()
                }
            }
        }
    }

    internal fun createWine() {
        toggleProgressVisibility()
        viewModelScope.launch {
            resetPreviousResults()
            delay(350.milliseconds)
            when (val result = wineRepository.addWine(createNewWine())) {
                is NetworkResult.Success -> {
                    _state.update {
                        it.copy(
                            result = result.data.toString()
                        )
                    }
                    toggleProgressVisibility()
                }
                is NetworkResult.Failure -> {
                    _state.update { it.copy(error = result.errorMessage) }
                    toggleProgressVisibility()
                }
            }
        }
    }

    internal fun updateWine() {
        toggleProgressVisibility()
        viewModelScope.launch {
            resetPreviousResults()
            delay(350.milliseconds)
            when (val result = wineRepository.updateWine(_state.value.wines.first().let { it.copy(price = it.price * 1.1, stock = it.stock + 1) })) {
                is NetworkResult.Success -> {
                    _state.update {
                        it.copy(
                            result = result.data.toString()
                        )
                    }
                    toggleProgressVisibility()
                }
                is NetworkResult.Failure -> {
                    _state.update { it.copy(error = result.errorMessage) }
                    toggleProgressVisibility()
                }
            }
        }
    }

    internal fun deleteWine() {
        toggleProgressVisibility()
        viewModelScope.launch {
            resetPreviousResults()
            delay(350.milliseconds)
            when (val result = wineRepository.deleteWine(_state.value.wines.last().id)) {
                is NetworkResult.Success -> {
                    _state.update {
                        it.copy(
                            result = result.data.toString()
                        )
                    }
                    toggleProgressVisibility()
                }
                is NetworkResult.Failure -> {
                    _state.update { it.copy(error = result.errorMessage) }
                    toggleProgressVisibility()
                }
            }
        }
    }

    private fun toggleProgressVisibility() {
        _state.update { it.copy(isProgressVisible = !it.isProgressVisible) }
    }

    private fun resetPreviousResults() {
        _state.update { it.copy(result = null) }
        _state.update { it.copy(error = null) }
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
