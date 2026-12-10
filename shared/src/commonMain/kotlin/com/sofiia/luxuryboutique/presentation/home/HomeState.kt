package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.runtime.Immutable
import com.sofiia.luxuryboutique.domain.auth.User
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

@Immutable
internal data class HomeState(
    val isProfileLoading: Boolean = false,
    val user: User? = null,
    /** null — показуємо всі категорії бутика. */
    val selectedCategory: BoutiqueCategory? = null,
)
