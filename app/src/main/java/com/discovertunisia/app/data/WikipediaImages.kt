package com.discovertunisia.app.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Retrouve l'image principale d'une page Wikipédia (fr) via l'API MediaWiki.
 * Les images proviennent de Wikimedia Commons (licences libres, voir la page du fichier).
 * Retourne null hors ligne ou si la page n'a pas d'image : l'application affiche alors
 * un visuel de remplacement.
 */
object WikipediaImages {
    /**
     * Wikimedia refuse (HTTP 403) les requêtes sans User-Agent descriptif, y compris celui
     * d'OkHttp par défaut utilisé par Coil : ce User-Agent est donc aussi envoyé pour les images.
     * Voir https://foundation.wikimedia.org/wiki/Policy:User-Agent_policy
     */
    const val USER_AGENT =
        "DiscoverTunisia/1.0 (Android; projet universitaire ISAE Gafsa; https://github.com/SeifSlimen/mimi)"

    fun fetchThumbnail(title: String): String? {
        val url = "https://fr.wikipedia.org/w/api.php?action=query&format=json&redirects=1" +
            "&prop=pageimages&piprop=thumbnail&pithumbsize=960&titles=" +
            URLEncoder.encode(title, "UTF-8")
        return try {
            val body = httpGet(url) ?: return null
            val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return null
            val keys = pages.keys()
            while (keys.hasNext()) {
                val src = pages.getJSONObject(keys.next()).optJSONObject("thumbnail")?.optString("source")
                if (!src.isNullOrBlank()) return src
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun httpGet(url: String): String? {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("User-Agent", USER_AGENT)
            if (connection.responseCode == 200) connection.inputStream.bufferedReader().use { it.readText() } else null
        } finally {
            connection.disconnect()
        }
    }
}
