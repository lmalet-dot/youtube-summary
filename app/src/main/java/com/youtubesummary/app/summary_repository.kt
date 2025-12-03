package com.youtubesummary.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Repository pour récupérer le transcript d'une vidéo YouTube.
 *
 * Approche :
 * 1) Tenter l'API "timedtext" (XML) pour une série de langues courantes.
 * 2) Si échec, récupérer la page YouTube et extraire ytInitialPlayerResponse -> captionTracks -> baseUrl.
 * 3) Si une baseUrl de caption est présente, la télécharger (format XML) et l'assembler.
 *
 * Ce fichier évite les dépendances XML avancées : on parse l'XML de timedtext par regex car la forme est simple.
 */
class SummaryRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // Liste raisonnable de langues (commune) — on peut l'adapter.
    private val commonLangs = listOf("en", "fr", "es", "de", "it", "pt", "ru", "ja", "ko", "zh", "ar")

    suspend fun getYouTubeTranscript(videoId: String): String? = withContext(Dispatchers.IO) {
        // 1) Essayer directement timedtext pour plusieurs langues
        for (lang in commonLangs) {
            try {
                val t = tryGetTimedText(videoId, lang)
                if (!t.isNullOrBlank() && t.length > 30) return@withContext t
            } catch (_: Exception) {
                // ignorer et essayer la langue suivante
            }
        }

        // 2) Récupérer la page vidéo et chercher captionTracks
        val page = fetchUrl("https://www.youtube.com/watch?v=$videoId") ?: return@withContext null

        // 2a) essayer d'extraire captionTracks de ytInitialPlayerResponse
        val baseUrls = extractCaptionBaseUrlsFromPlayerResponse(page)
        for (base in baseUrls) {
            try {
                val t = fetchCaptionFromBaseUrl(base)
                if (!t.isNullOrBlank() && t.length > 30) return@withContext t
            } catch (_: Exception) {
            }
        }

        // 2b) essayer de parse ytInitialData / autres endroits (fallback)
        val transcriptFromData = extractTranscriptFromPage(page)
        if (!transcriptFromData.isNullOrBlank() && transcriptFromData.length > 30) return@withContext transcriptFromData

        return@withContext null
    }

    private fun fetchUrl(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Android)")
            .get()
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    private fun tryGetTimedText(videoId: String, lang: String): String? {
        // L'API timedtext renvoie un XML simple : <transcript><text start="...">...</text>...</transcript>
        val url = "https://www.youtube.com/api/timedtext?v=$videoId&lang=$lang"
        val xml = fetchUrl(url) ?: return null
        return parseTimedTextXml(xml)
    }

    private fun fetchCaptionFromBaseUrl(baseUrl: String): String? {
        // baseUrl provient de captionTracks[].baseUrl ; il peut déjà contenir des paramètres.
        // On tente d'appeler tel quel puis en ajoutant &fmt=vtt ou &fmt=json3 si besoin.
        val attempts = listOf(baseUrl, "$baseUrl&fmt=vtt", "$baseUrl&fmt=srv1")
        for (u in attempts) {
            try {
                val txt = fetchUrl(u) ?: continue
                // si contenu XML avec <text>, parser
                if (txt.contains("<text")) return parseTimedTextXml(txt)
                // si VTT, on extrait les lignes non vides
                if (txt.contains("WEBVTT")) return parseVtt(txt)
                // sinon on renvoie tel quel si long
                if (txt.length > 30) return txt
            } catch (_: Exception) {}
        }
        return null
    }

    private fun parseTimedTextXml(xml: String): String? {
        // On récupère chaque <text ...>content</text> et on assemble en texte propre.
        val pattern = Pattern.compile("<text[^>]*>(.*?)</text>", Pattern.DOTALL)
        val matcher = pattern.matcher(xml)
        val sb = StringBuilder()
        while (matcher.find()) {
            var piece = matcher.group(1) ?: ""
            // YouTube timedtext escaping : &amp; &lt; &gt; etc, remplacer simplement
            piece = htmlUnescape(piece)
            // Les sauts de ligne souvent encodés en \n ou entier, on les normalise
            piece = piece.replace("\n", " ")
            if (sb.isNotEmpty()) sb.append(" ")
            sb.append(piece.trim())
        }
        val result = sb.toString().trim()
        return if (result.isEmpty()) null else result
    }

    private fun parseVtt(vtt: String): String {
        // Supprimer en-tête et timestamps
        val lines = vtt.split('\n')
        val sb = StringBuilder()
        for (line in lines) {
            val l = line.trim()
            if (l.isEmpty()) continue
            if (l.contains(":") && l.matches(Regex("^[0-9]{2}:[0-9]{2}:.*"))) continue // timestamp
            if (l == "WEBVTT") continue
            if (sb.isNotEmpty()) sb.append(" ")
            sb.append(l)
        }
        return sb.toString().trim()
    }

    private fun htmlUnescape(s: String): String {
        // Décodage minimal des entités courantes
        var r = s
        r = r.replace("&amp;", "&")
        r = r.replace("&lt;", "<")
        r = r.replace("&gt;", ">")
        r = r.replace("&quot;", '"'.toString())
        r = r.replace("&#39;", "'")
        // Certains caractères sont %xx encodés
        try {
            r = URLDecoder.decode(r, "UTF-8")
        } catch (_: Exception) {}
        return r
    }

    private fun extractCaptionBaseUrlsFromPlayerResponse(page: String): List<String> {
        val results = mutableListOf<String>()
        // Chercher ytInitialPlayerResponse = { ... } ; extraire objet JSON
        val marker = "ytInitialPlayerResponse"
        val idx = page.indexOf(marker)
        if (idx >= 0) {
            val start = page.indexOf('{', idx)
            if (start >= 0) {
                val jsonText = extractJsonObject(page, start)
                if (jsonText != null) {
                    try {
                        val jobj = JSONObject(jsonText)
                        // captions -> playerCaptionsTracklistRenderer -> captionTracks
                        val captions = jobj.optJSONObject("captions")
                        val player = captions?.optJSONObject("playerCaptionsTracklistRenderer")
                        val captionTracks = player?.optJSONArray("captionTracks")
                        if (captionTracks != null) {
                            for (i in 0 until captionTracks.length()) {
                                val ct = captionTracks.optJSONObject(i)
                                val base = ct?.optString("baseUrl")
                                if (!base.isNullOrBlank()) results.add(base)
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
        }
        return results
    }

    private fun extractJsonObject(text: String, startIndex: Int): String? {
        // Cherche la paire d'accolades qui ferme correctement depuis startIndex
        var depth = 0
        var inString = false
        var i = startIndex
        while (i < text.length) {
            val c = text[i]
            if (c == '"') {
                // toggle inString unless escaped
                var esc = false
                var j = i - 1
                while (j >= 0 && text[j] == '\\') { esc = !esc; j-- }
                if (!esc) inString = !inString
            }
            if (!inString) {
                if (c == '{') depth++
                else if (c == '}') {
                    depth--
                    if (depth == 0) {
                        return text.substring(startIndex, i + 1)
                    }
                }
            }
            i++
        }
        return null
    }

    private fun extractTranscriptFromPage(page: String): String? {
        // Tentative : chercher des champs "simpleText" ou listes accessibles dans ytInitialData
        val marker = "ytInitialData"
        val idx = page.indexOf(marker)
        if (idx >= 0) {
            val start = page.indexOf('{', idx)
            if (start >= 0) {
                val jsonText = extractJsonObject(page, start)
                if (jsonText != null) {
                    try {
                        val jobj = JSONObject(jsonText)
                        // Parcourir récursivement et chercher une longue chaîne de texte
                        val found = findLongTextInJson(jobj)
                        if (!found.isNullOrBlank()) return found
                    } catch (_: Exception) {}
                }
            }
        }
        return null
    }

    private fun findLongTextInJson(node: Any?): String? {
        when (node) {
            is JSONObject -> {
                val keys = node.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = node.opt(k)
                    val res = findLongTextInJson(v)
                    if (!res.isNullOrBlank() && res.length > 80) return res
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    val res = findLongTextInJson(node.opt(i))
                    if (!res.isNullOrBlank() && res.length > 80) return res
                }
            }
            is String -> {
                if (node.length > 80) return node
            }
        }
        return null
    }
}
