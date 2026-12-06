package com.sofiia.luxurywine.domain.wines.remove

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.domain.wines.WineRepository

internal class RemoveWineUseCase(
    private val wineRepository: WineRepository
) {
    suspend operator fun invoke(wineId: Int): Result<Int> {
        return wineRepository.deleteWine(wineId)
    }
}
