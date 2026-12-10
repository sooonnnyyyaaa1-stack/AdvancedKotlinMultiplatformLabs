package com.sofiia.luxuryboutique.domain.preferences

/** Налаштування користувача. Реалізація — у шарі data (multiplatform-settings). */
internal interface PreferencesRepository {
    fun isOnboardingPassed(): Boolean
    fun setOnboardingPassed(passed: Boolean)
    fun getSelectedCategory(): String?
    fun setSelectedCategory(slug: String?)
    fun getVisitCount(): Int
    fun setVisitCount(count: Int)
}
