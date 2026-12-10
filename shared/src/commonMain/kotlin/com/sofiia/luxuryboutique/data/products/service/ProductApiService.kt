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

internal interface ProductApiService {
    suspend fun getProductsByCategory(category: String): Result<Products>
    suspend fun addProduct(product: NewProduct): Result<Product>
    suspend fun updateProduct(product: Product): Result<Product>
    suspend fun deleteProduct(productId: Int): Result<DeletedProduct>
}
