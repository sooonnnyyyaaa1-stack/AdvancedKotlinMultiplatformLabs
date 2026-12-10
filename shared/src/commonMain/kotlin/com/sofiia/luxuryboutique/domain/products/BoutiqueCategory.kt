package com.sofiia.luxuryboutique.domain.products

/** Категорії dummyjson, з яких складається асортимент бутика. */
internal enum class BoutiqueCategory(val slug: String) {
    FRAGRANCES("fragrances"),
    MENS_WATCHES("mens-watches"),
    WOMENS_WATCHES("womens-watches"),
    WOMENS_JEWELLERY("womens-jewellery"),
    WOMENS_BAGS("womens-bags"),
    SUNGLASSES("sunglasses");

    companion object {
        fun fromSlug(slug: String?): BoutiqueCategory? = entries.firstOrNull { it.slug == slug }
    }
}
