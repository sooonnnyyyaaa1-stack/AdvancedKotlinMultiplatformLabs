package com.sofiia.luxuryboutique.data.products.model.requests

import kotlinx.serialization.Serializable

@Serializable
internal data class NewProduct(
    val title: String,
    val description: String,
    val category: String,
    val brand: String,
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0
)
