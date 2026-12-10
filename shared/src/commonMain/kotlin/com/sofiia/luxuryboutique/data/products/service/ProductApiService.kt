package com.sofiia.luxuryboutique.data.products.service

import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.DeletedProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.data.products.model.responses.Products

internal const val BASE_URL = "https://dummyjson.com/"
internal const val PRODUCTS_API = "products"
internal const val CATEGORY = "category"
internal const val ADD_PRODUCT = "add"
internal const val LIMIT_PARAM = "limit"
internal const val SKIP_PARAM = "skip"

internal interface ProductApiService {
    suspend fun getProductsByCategory(category: String): Result<Products>

    /**
     * Одна сторінка товарів категорії: [limit] — скільки взяти, [skip] — скільки пропустити.
     * Відповідь містить total — за ним видно, чи є ще дані.
     */
    suspend fun getProductsPage(category: String, limit: Int, skip: Int): Result<Products>
    suspend fun addProduct(product: NewProduct): Result<Product>
    suspend fun updateProduct(product: Product): Result<Product>
    suspend fun deleteProduct(productId: Int): Result<DeletedProduct>
}
