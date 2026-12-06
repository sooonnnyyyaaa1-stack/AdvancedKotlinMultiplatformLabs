package com.sofiia.luxurywine.presentation

import androidx.compose.runtime.Immutable
import com.sofiia.luxurywine.data.wines.model.responses.Wine

@Immutable
internal data class AppState(
    val isProgressVisible: Boolean = false,
    val wines: List<Wine> = emptyList(),
    val result: String? = null,
    val error: String? = null,
)
