package com.discovertunisia.app

import com.discovertunisia.app.data.Categories
import com.discovertunisia.app.data.SeedParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Vérifie que le catalogue de démonstration est valide et assez varié pour tester les filtres. */
class SeedCatalogTest {
    private val sites = SeedParser.parse(File("src/main/assets/sites.json").readText())

    @Test fun idsAreUnique() {
        assertEquals(sites.size, sites.map { it.id }.toSet().size)
    }

    @Test fun catalogIsVariedEnoughForFilters() {
        assertTrue(sites.size >= 20)
        assertTrue(sites.map { it.governorate }.toSet().size >= 8)
        assertEquals(Categories.all.toSet(), sites.map { it.category }.toSet())
    }

    @Test fun everySiteIsCompleteAndLocatedInTunisia() {
        sites.forEach { s ->
            assertTrue("${s.name}: nom/description vides", s.name.isNotBlank() && s.description.isNotBlank())
            assertTrue("${s.name}: source manquante", s.source.isNotBlank() && s.wikiTitle.isNotBlank())
            assertTrue("${s.name}: catégorie inconnue", s.category in Categories.all)
            assertTrue("${s.name}: latitude hors Tunisie", s.latitude in 30.0..37.6)
            assertTrue("${s.name}: longitude hors Tunisie", s.longitude in 7.5..11.7)
        }
    }
}
