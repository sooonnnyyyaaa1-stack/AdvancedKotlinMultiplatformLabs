package com.sofiia.luxuryboutique.domain.products.remove

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.domain.products.ProductRepository

internal class RemoveProductUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(productId: Int): Result<Int> {
        return productRepository.deleteProduct(productId)
    }
}
