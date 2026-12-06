package com.sofiia.luxurywine.data.wines.model.requests

import kotlinx.serialization.Serializable

@Serializable
internal data class NewWine(
    val name: String,
    val producer: String,
    val category: String,
    val country: String,
    val region: String = "",
    val vintage: Int = 0,
    val volumeMl: Int = 750,
    val alcohol: Double,
    val price: Double,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val description: String = ""
)
