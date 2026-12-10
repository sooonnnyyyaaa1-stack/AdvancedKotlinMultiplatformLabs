package com.sofiia.luxuryboutique.domain.products.create

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.ProductRepository

internal class CreateProductUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(product: NewProduct): Result<Product> {
        return productRepository.addProduct(product)
    }
}
