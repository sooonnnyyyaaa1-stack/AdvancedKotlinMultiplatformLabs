package com.sofiia.luxurywine.data.wines

import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.sofiia.luxurywine.data.common.NetworkResult
import com.sofiia.luxurywine.data.common.safeRequest
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.DeletedWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.data.wines.model.responses.Wines

internal class AppWineApiService(
    private val client: HttpClient
) : WineApiService {

    override suspend fun getAllWines(): NetworkResult<Wines> {
        return client.safeRequest {
            // raw.githubusercontent.com віддає файл як text/plain, тому тип не обмежуємо
            get(CATALOG_URL)
        }
    }

    override suspend fun addWine(wine: NewWine): NetworkResult<Wine> {
        return client.safeRequest {
            post("$BASE_URL$WINES_API/$ADD_WINE") {
                contentType(ContentType.Application.Json)
                setBody(wine)
            }
        }
    }

    override suspend fun updateWine(wine: Wine): NetworkResult<Wine> {
        return client.safeRequest {
            put("$BASE_URL$WINES_API/${wine.id}") {
                contentType(ContentType.Application.Json)
                setBody(wine)
            }
        }
    }

    override suspend fun deleteWine(wineId: Int): NetworkResult<DeletedWine> {
        return client.safeRequest {
            delete("$BASE_URL$WINES_API/$wineId") {
                accept(ContentType.Application.Json)
            }
        }
    }
}
