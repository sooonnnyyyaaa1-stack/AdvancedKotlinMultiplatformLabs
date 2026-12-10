package com.sofiia.luxuryboutique.data.products.service

import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.common.safeRequest
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.DeletedProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.data.products.model.responses.Products

internal class AppProductApiService(
    private val client: HttpClient
) : ProductApiService {

    override suspend fun getProductsByCategory(category: String): Result<Products> {
        return client.safeRequest {
            get("$BASE_URL$PRODUCTS_API/$CATEGORY/$category") {
                accept(ContentType.Application.Json)
            }
        }
    }

    override suspend fun getProductsPage(category: String, limit: Int, skip: Int): Result<Products> {
        return client.safeRequest {
            get("$BASE_URL$PRODUCTS_API/$CATEGORY/$category") {
                accept(ContentType.Application.Json)
                parameter(LIMIT_PARAM, limit)
                parameter(SKIP_PARAM, skip)
            }
        }
    }

    override suspend fun addProduct(product: NewProduct): Result<Product> {
        return client.safeRequest {
            post("$BASE_URL$PRODUCTS_API/$ADD_PRODUCT") {
                contentType(ContentType.Application.Json)
                setBody(product)
            }
        }
    }

    override suspend fun updateProduct(product: Product): Result<Product> {
        return client.safeRequest {
            put("$BASE_URL$PRODUCTS_API/${product.id}") {
                contentType(ContentType.Application.Json)
                setBody(product)
            }
        }
    }

    override suspend fun deleteProduct(productId: Int): Result<DeletedProduct> {
        return client.safeRequest {
            delete("$BASE_URL$PRODUCTS_API/$productId") {
                accept(ContentType.Application.Json)
            }
        }
    }
}
