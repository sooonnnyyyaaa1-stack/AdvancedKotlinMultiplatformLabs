package com.sofiia.luxuryboutique.data.products

import co.touchlab.kermit.Logger
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.common.map
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.data.products.model.responses.Products
import com.sofiia.luxuryboutique.data.products.service.ProductApiService
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.ProductRepository

/**
 * Тестовий сервер dummyjson лише імітує збереження: нові товари в нього не записуються.
 * Тому товари, додані в застосунку, отримують локальний id (від LOCAL_ID_START),
 * а їх редагування та видалення виконуються без запиту на сервер.
 */
private const val LOCAL_ID_START = 1001

internal class AppProductRepository(
    private val productApiService: ProductApiService
) : ProductRepository {

    private val log = Logger.withTag("ProductRepository")
    private var nextLocalId = LOCAL_ID_START

    override suspend fun getProducts(category: BoutiqueCategory?): Result<List<Product>> {
        val categories = category?.let { listOf(it) } ?: BoutiqueCategory.entries
        log.d { "Loading categories: ${categories.joinToString { it.slug }}" }

        val results = coroutineScope {
            categories
                .map { async { productApiService.getProductsByCategory(it.slug).map { it.products } } }
                .awaitAll()
        }

        results.filterIsInstance<Result.Failure>().firstOrNull()?.let { failure ->
            log.w { "Loading failed: ${failure.errorMessage}" }
            return failure
        }

        val products = results
            .filterIsInstance<Result.Success<List<Product>>>()
            .flatMap { it.data }
            .sortedByDescending { it.price }
        log.i { "Loaded ${products.size} products" }
        return Result.Success(products)
    }

    override suspend fun getProductsPage(
        category: BoutiqueCategory,
        limit: Int,
        skip: Int,
    ): Result<Products> {
        log.d { "Loading page: ${category.slug}, limit=$limit, skip=$skip" }
        return productApiService.getProductsPage(category.slug, limit, skip)
    }

    override suspend fun addProduct(product: NewProduct): Result<Product> {
        return productApiService.addProduct(product).map { created ->
            created.copy(id = nextLocalId++)
        }
    }

    override suspend fun updateProduct(product: Product): Result<Product> {
        if (product.id >= LOCAL_ID_START) return Result.Success(product)
        return productApiService.updateProduct(product).map { product }
    }

    override suspend fun deleteProduct(productId: Int): Result<Int> {
        if (productId >= LOCAL_ID_START) return Result.Success(productId)
        return productApiService.deleteProduct(productId).map { it.id }
    }
}
