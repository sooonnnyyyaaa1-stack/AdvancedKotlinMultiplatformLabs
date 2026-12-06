package com.sofiia.luxurywine.domain.wines.create

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.domain.wines.WineRepository

internal class CreateWineUseCase(
    private val wineRepository: WineRepository
) {
    suspend operator fun invoke(wine: NewWine): Result<Wine> {
        return wineRepository.addWine(wine)
    }
}
