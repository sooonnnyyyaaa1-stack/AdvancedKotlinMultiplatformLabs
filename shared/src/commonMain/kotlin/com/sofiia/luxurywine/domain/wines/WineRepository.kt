package com.sofiia.luxurywine.domain.wines

import com.sofiia.luxurywine.data.common.NetworkResult
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.DeletedWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.data.wines.model.responses.Wines

internal interface WineRepository {
    suspend fun getAllWines(): NetworkResult<Wines>
    suspend fun addWine(wine: NewWine): NetworkResult<Wine>
    suspend fun updateWine(wine: Wine): NetworkResult<Wine>
    suspend fun deleteWine(wineId: Int): NetworkResult<DeletedWine>
}
