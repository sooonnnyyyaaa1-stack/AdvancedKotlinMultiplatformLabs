package com.sofiia.luxurywine.domain.wines.edit

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.domain.wines.WineRepository

internal class EditWineUseCase(
    private val wineRepository: WineRepository
) {
    suspend operator fun invoke(wine: Wine): Result<Wine> {
        return wineRepository.updateWine(wine)
    }
}
