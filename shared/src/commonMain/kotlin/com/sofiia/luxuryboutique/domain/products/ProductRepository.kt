package com.sofiia.luxuryboutique.domain.products

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.data.products.model.responses.Products

internal interface ProductRepository {
    /** category == null — усі категорії бутика. */
    suspend fun getProducts(category: BoutiqueCategory?): Result<List<Product>>
    /** Одна сторінка товарів категорії (звичайна suspend-функція, без типів пагінації). */
    suspend fun getProductsPage(category: BoutiqueCategory, limit: Int, skip: Int): Result<Products>
    suspend fun addProduct(product: NewProduct): Result<Product>
    suspend fun updateProduct(product: Product): Result<Product>
    suspend fun deleteProduct(productId: Int): Result<Int>
}
