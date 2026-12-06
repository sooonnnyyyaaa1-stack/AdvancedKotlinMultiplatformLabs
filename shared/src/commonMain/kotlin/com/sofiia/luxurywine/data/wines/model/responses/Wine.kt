package com.sofiia.luxurywine.data.wines.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class Wine(
    val id: Int,
    val name: String = "",
    val producer: String = "",
    val category: String = "",
    val country: String = "",
    val region: String = "",
    val vintage: Int = 0,
    val volumeMl: Int = 750,
    val alcohol: Double = 0.0,
    val price: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val description: String = ""
)
