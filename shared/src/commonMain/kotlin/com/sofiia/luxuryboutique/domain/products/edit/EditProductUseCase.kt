package com.sofiia.luxuryboutique.domain.products.edit

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.ProductRepository

internal class EditProductUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(product: Product): Result<Product> {
        return productRepository.updateProduct(product)
    }
}
