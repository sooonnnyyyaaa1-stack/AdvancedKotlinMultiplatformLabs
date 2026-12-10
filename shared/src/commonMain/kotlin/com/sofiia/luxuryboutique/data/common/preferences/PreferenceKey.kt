package com.sofiia.luxuryboutique.data.common.preferences

enum class PreferenceKey {
    ONBOARDING_COMPLETED,
    SELECTED_CATEGORY,
    LAUNCH_COUNT;

    val key get() = this.name
}
