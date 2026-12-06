package com.sofiia.luxurywine.data.wines

import com.sofiia.luxurywine.data.common.NetworkResult
import com.sofiia.luxurywine.data.wines.model.requests.NewWine
import com.sofiia.luxurywine.data.wines.model.responses.DeletedWine
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.data.wines.model.responses.Wines

/**
 * Каталог вин зберігається як JSON-файл у цьому ж репозиторії (api/wines.json)
 * і завантажується по мережі через GitHub.
 * Додавання, редагування та видалення надсилаються на тестовий сервер dummyjson,
 * який імітує збереження і повертає результат операції.
 */
internal const val CATALOG_URL =
    "https://raw.githubusercontent.com/sooonnnyyyaaa1-stack/AdvancedKotlinMultiplatformLabs/main/api/wines.json"

internal const val BASE_URL = "https://dummyjson.com/"
internal const val WINES_API = "products"
internal const val ADD_WINE = "add"

internal interface WineApiService {
    suspend fun getAllWines(): NetworkResult<Wines>
    suspend fun addWine(wine: NewWine): NetworkResult<Wine>
    suspend fun updateWine(wine: Wine): NetworkResult<Wine>
    suspend fun deleteWine(wineId: Int): NetworkResult<DeletedWine>
}
