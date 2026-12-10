package com.sofiia.luxuryboutique.domain.settings

import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

/** Остання категорія, яку користувач обрав у каталозі (null — «Усе»). */
internal class ObtainSelectedCategoryUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): BoutiqueCategory? {
        return BoutiqueCategory.fromSlug(preferencesRepository.getSelectedCategory())
    }
}
