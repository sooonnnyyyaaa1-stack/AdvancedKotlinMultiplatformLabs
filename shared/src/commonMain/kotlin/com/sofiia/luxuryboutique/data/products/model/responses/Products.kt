package com.sofiia.luxuryboutique.data.products.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class Products(
    val products: List<Product>,
    val total: Int,
    val skip: Int = 0,
    val limit: Int = 0
)
