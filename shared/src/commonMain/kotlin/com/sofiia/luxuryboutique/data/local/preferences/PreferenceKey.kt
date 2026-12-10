package com.sofiia.luxuryboutique.data.local.preferences

internal enum class PreferenceKey {
    IS_ONBOARDING_PASSED,
    SELECTED_CATEGORY,
    VISIT_COUNT;

    val key get() = this.name
}
