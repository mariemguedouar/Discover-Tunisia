package com.discovertunisia.app.data

import java.text.Normalizer

object Categories {
    const val CULTURE = "Culture"
    const val NATURE = "Nature"
    const val PLAGE = "Plage"
    const val PATRIMOINE = "Patrimoine"
    const val DESERT = "Désert"
    val all = listOf(CULTURE, NATURE, PLAGE, PATRIMOINE, DESERT)
}

private val DIACRITICS = Regex("\\p{Mn}+")

/** Minuscules sans accents, pour une recherche tolérante ("kairouan" trouve "Kairouan"). */
fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(DIACRITICS, "").lowercase().trim()

/** Recherche par nom + filtres optionnels par gouvernorat et par catégorie. */
fun filterSites(sites: List<Site>, query: String, governorate: String?, category: String?): List<Site> {
    val q = query.normalized()
    return sites.filter { site ->
        (q.isEmpty() || site.name.normalized().contains(q)) &&
            (governorate == null || site.governorate == governorate) &&
            (category == null || site.category == category)
    }
}
