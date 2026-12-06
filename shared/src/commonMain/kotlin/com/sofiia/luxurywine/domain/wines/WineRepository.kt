package com.sofiia.luxurywine.domain.wines

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine

internal interface WineRepository {
    suspend fun getAllWines(): Result<List<Wine>>
    suspend fun addWine(wine: NewWine): Result<Wine>
    suspend fun updateWine(wine: Wine): Result<Wine>
    suspend fun deleteWine(wineId: Int): Result<Int>
}
