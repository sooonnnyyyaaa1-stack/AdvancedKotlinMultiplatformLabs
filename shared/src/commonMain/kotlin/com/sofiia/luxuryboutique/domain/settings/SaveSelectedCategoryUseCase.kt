package com.sofiia.luxuryboutique.domain.settings

import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

internal class SaveSelectedCategoryUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(category: BoutiqueCategory?) {
        preferencesRepository.setSelectedCategory(category?.slug)
    }
}
