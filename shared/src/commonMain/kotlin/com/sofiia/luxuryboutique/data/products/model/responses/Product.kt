package com.sofiia.luxuryboutique.data.products.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class Product(
    val id: Int,
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val brand: String? = null,
    val price: Double = 0.0,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val thumbnail: String = ""
)
