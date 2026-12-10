package com.sofiia.luxuryboutique.data.products.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class DeletedProduct(
    val id: Int,
    val isDeleted: Boolean = false,
    val deletedOn: String = ""
)
