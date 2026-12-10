package com.sofiia.luxuryboutique.domain.products.obtain

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.ProductRepository

internal class ObtainProductsUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(category: BoutiqueCategory?): Result<List<Product>> {
        return productRepository.getProducts(category)
    }
}
