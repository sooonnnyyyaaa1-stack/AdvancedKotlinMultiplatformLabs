package com.sofiia.luxurywine.data.wines.model.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class DeletedWine(
    val id: Int,
    val isDeleted: Boolean = false,
    val deletedOn: String = ""
)
