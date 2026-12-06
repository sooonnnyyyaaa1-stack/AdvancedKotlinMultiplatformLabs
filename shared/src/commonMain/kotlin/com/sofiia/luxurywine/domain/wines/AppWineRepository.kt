package com.sofiia.luxurywine.domain.wines

import com.sofiia.luxurywine.data.common.NetworkResult
import com.sofiia.luxurywine.data.wines.WineApiService
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.DeletedWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.data.wines.model.responses.Wines

internal class AppWineRepository(
    private val wineApiService: WineApiService
) : WineRepository {

    override suspend fun getAllWines(): NetworkResult<Wines> {
        return wineApiService.getAllWines()
    }

    override suspend fun addWine(wine: NewWine): NetworkResult<Wine> {
        return wineApiService.addWine(wine)
    }

    override suspend fun updateWine(wine: Wine): NetworkResult<Wine> {
        return wineApiService.updateWine(wine)
    }

    override suspend fun deleteWine(wineId: Int): NetworkResult<DeletedWine> {
        return wineApiService.deleteWine(wineId)
    }
}
