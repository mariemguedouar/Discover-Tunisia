package com.discovertunisia.app.data

import org.json.JSONArray

/** Lit le catalogue de démonstration (assets/sites.json). Pure : testable en JVM. */
object SeedParser {
    fun parse(json: String): List<Site> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Site(
                id = o.getLong("id"),
                name = o.getString("name"),
                description = o.getString("description"),
                governorate = o.getString("governorate"),
                category = o.getString("category"),
                latitude = o.getDouble("latitude"),
                longitude = o.getDouble("longitude"),
                wikiTitle = o.getString("wikiTitle"),
                source = o.getString("source"),
            )
        }
    }
}
