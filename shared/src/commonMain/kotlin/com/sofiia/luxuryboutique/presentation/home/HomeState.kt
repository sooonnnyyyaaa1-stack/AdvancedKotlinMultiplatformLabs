package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.runtime.Immutable
import com.sofiia.luxuryboutique.domain.auth.User

@Immutable
internal data class HomeState(
    val isLoading: Boolean = false,
    val user: User? = null,
)
