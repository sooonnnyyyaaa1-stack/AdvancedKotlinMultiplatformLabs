package com.sofiia.luxurywine.domain.wines.obtain

import com.sofiia.luxurywine.data.common.Result
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.domain.wines.WineRepository

internal class ObtainWinesUseCase(
    private val wineRepository: WineRepository
) {
    suspend operator fun invoke(): Result<List<Wine>> {
        return wineRepository.getAllWines()
    }
}
