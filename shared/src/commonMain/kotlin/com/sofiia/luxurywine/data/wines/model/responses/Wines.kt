package com.sofiia.luxurywine.data.wines.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class Wines(
    val wines: List<Wine>,
    val total: Int
)
