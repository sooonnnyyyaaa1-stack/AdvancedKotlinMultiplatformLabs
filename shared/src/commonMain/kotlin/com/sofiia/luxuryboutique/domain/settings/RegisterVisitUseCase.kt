package com.sofiia.luxuryboutique.domain.settings

import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository

/** Збільшує лічильник відвідувань каталогу і повертає номер поточного візиту. */
internal class RegisterVisitUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Int {
        val visit = preferencesRepository.getVisitCount() + 1
        preferencesRepository.setVisitCount(visit)
        return visit
    }
}
