package com.sofiia.luxurywine.data.wines

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.data.common.map
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.data.wines.service.WineApiService
import com.sofiia.luxurywine.domain.wines.WineRepository

/**
 * Тестовий сервер dummyjson лише імітує збереження: нові товари в нього не записуються.
 * Тому вина, додані в застосунку, отримують локальний id (від LOCAL_ID_START),
 * а їх редагування та видалення виконуються без запиту на сервер.
 */
private const val LOCAL_ID_START = 1001

internal class AppWineRepository(
    private val wineApiService: WineApiService
) : WineRepository {

    private var nextLocalId = LOCAL_ID_START

    override suspend fun getAllWines(): Result<List<Wine>> {
        return wineApiService.getAllWines().map { it.wines }
    }

    override suspend fun addWine(wine: NewWine): Result<Wine> {
        return wineApiService.addWine(wine).map {
            wine.toWine(id = nextLocalId++)
        }
    }

    override suspend fun updateWine(wine: Wine): Result<Wine> {
        if (wine.isLocalOnly()) return Result.Success(wine)
        return wineApiService.updateWine(wine).map { wine }
    }

    override suspend fun deleteWine(wineId: Int): Result<Int> {
        if (wineId >= LOCAL_ID_START) return Result.Success(wineId)
        return wineApiService.deleteWine(wineId).map { wineId }
    }

    private fun Wine.isLocalOnly() = id >= LOCAL_ID_START

    private fun NewWine.toWine(id: Int) = Wine(
        id = id,
        name = name,
        producer = producer,
        category = category,
        country = country,
        region = region,
        vintage = vintage,
        volumeMl = volumeMl,
        alcohol = alcohol,
        price = price,
        rating = rating,
        stock = stock,
        description = description
    )
}
