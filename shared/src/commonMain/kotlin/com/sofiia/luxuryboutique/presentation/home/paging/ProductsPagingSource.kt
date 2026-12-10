package com.sofiia.luxuryboutique.presentation.home.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsPageUseCase

/**
 * Ключ сторінки: з якої категорії і з якого товару продовжувати.
 * Асортимент бутика складається з кількох категорій dummyjson, тому список
 * проходить їх по черзі: спочатку всі сторінки першої категорії, потім другої і так далі.
 */
internal data class ProductsPageKey(
    val categoryIndex: Int,
    val skip: Int,
)

/**
 * Джерело даних для Pager: завантажує товари сторінками через use case.
 *
 * @param categories категорії, які показуємо (одна вибрана або всі).
 */
internal class ProductsPagingSource(
    private val categories: List<BoutiqueCategory>,
    private val obtainProductsPageUseCase: ObtainProductsPageUseCase,
) : PagingSource<ProductsPageKey, Product>() {

    private val log = Logger.withTag("ProductsPagingSource")

    override suspend fun load(params: LoadParams<ProductsPageKey>): LoadResult<ProductsPageKey, Product> {
        // Перша сторінка, якщо ключа ще немає
        val key = params.key ?: ProductsPageKey(categoryIndex = 0, skip = 0)
        val category = categories.getOrNull(key.categoryIndex)
            ?: return LoadResult.Page(data = emptyList(), prevKey = null, nextKey = null)

        log.d { "Loading ${category.slug}: skip=${key.skip}, loadSize=${params.loadSize}" }

        return when (val result = obtainProductsPageUseCase(category, limit = params.loadSize, skip = key.skip)) {
            is Result.Success -> {
                val page = result.data
                val nextSkip = key.skip + page.products.size
                val hasMoreInCategory = page.products.isNotEmpty() && nextSkip < page.total
                val nextKey = when {
                    // У цій категорії ще є товари
                    hasMoreInCategory -> key.copy(skip = nextSkip)
                    // Категорія закінчилась — переходимо до наступної
                    key.categoryIndex + 1 < categories.size -> ProductsPageKey(key.categoryIndex + 1, skip = 0)
                    // Більше даних немає
                    else -> null
                }
                log.d { "Loaded ${page.products.size} of ${page.total}, nextKey=$nextKey" }
                LoadResult.Page(
                    data = page.products,
                    prevKey = null, // список гортається лише вниз
                    nextKey = nextKey,
                )
            }
            // Помилку перетворюємо на LoadResult.Error — UI покаже кнопку «Спробувати ще»
            is Result.Failure -> {
                log.w { "Page load failed: ${result.errorMessage}" }
                LoadResult.Error(ProductsLoadException(result.errorMessage, result.code))
            }
        }
    }

    /** null — після refresh() список завжди завантажується з першої сторінки. */
    override fun getRefreshKey(state: PagingState<ProductsPageKey, Product>): ProductsPageKey? = null
}

/** Помилка завантаження сторінки; code == null означає, що немає з'єднання. */
internal class ProductsLoadException(
    message: String,
    val code: Int?,
) : Exception(message)
