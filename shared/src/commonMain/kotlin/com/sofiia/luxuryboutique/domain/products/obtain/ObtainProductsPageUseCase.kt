package com.sofiia.luxuryboutique.domain.products.obtain

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.responses.Products
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.ProductRepository

/** Завантажує одну сторінку товарів категорії через репозиторій. */
internal class ObtainProductsPageUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(category: BoutiqueCategory, limit: Int, skip: Int): Result<Products> {
        return productRepository.getProductsPage(category = category, limit = limit, skip = skip)
    }
}
