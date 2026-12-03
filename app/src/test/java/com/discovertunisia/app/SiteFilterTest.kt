package com.discovertunisia.app

import com.discovertunisia.app.data.Categories
import com.discovertunisia.app.data.Site
import com.discovertunisia.app.data.filterSites
import com.discovertunisia.app.data.normalized
import org.junit.Assert.assertEquals
import org.junit.Test

class SiteFilterTest {
    private fun site(id: Long, name: String, gov: String, cat: String) = Site(
        id = id, name = name, description = "", governorate = gov, category = cat,
        latitude = 0.0, longitude = 0.0, wikiTitle = name, source = "",
    )

    private val sites = listOf(
        site(1, "Médina de Tunis", "Tunis", Categories.PATRIMOINE),
        site(2, "Sidi Bou Saïd", "Tunis", Categories.CULTURE),
        site(3, "Île de Djerba", "Médenine", Categories.PLAGE),
    )

    @Test fun normalizedRemovesAccentsAndCase() {
        assertEquals("medina de tunis", "Médina de Tunis".normalized())
        assertEquals("ile de djerba", "  Île de Djerba ".normalized())
    }

    @Test fun emptyQueryAndNoFiltersReturnsEverything() {
        assertEquals(3, filterSites(sites, "", null, null).size)
    }

    @Test fun searchIsAccentAndCaseInsensitive() {
        assertEquals(listOf(1L), filterSites(sites, "MEDINA", null, null).map { it.id })
        assertEquals(listOf(2L), filterSites(sites, "said", null, null).map { it.id })
    }

    @Test fun filtersByGovernorateAndCategory() {
        assertEquals(listOf(1L, 2L), filterSites(sites, "", "Tunis", null).map { it.id })
        assertEquals(listOf(3L), filterSites(sites, "", null, Categories.PLAGE).map { it.id })
        assertEquals(listOf(2L), filterSites(sites, "", "Tunis", Categories.CULTURE).map { it.id })
    }

    @Test fun noMatchReturnsEmptyList() {
        assertEquals(emptyList<Site>(), filterSites(sites, "zzz", null, null))
        assertEquals(emptyList<Site>(), filterSites(sites, "", "Tunis", Categories.PLAGE))
    }
}
