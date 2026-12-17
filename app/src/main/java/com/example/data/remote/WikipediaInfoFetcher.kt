package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class WikipediaArtistInfo(
    val title: String,
    val extract: String,
    val description: String = "",
    val thumbnailUrl: String? = null,
    val pageUrl: String? = null,
    val lang: String = "ru"
)

@Serializable
private data class WikiSummaryResponse(
    val type: String? = null,
    val title: String? = null,
    val extract: String? = null,
    val description: String? = null,
    val thumbnail: WikiThumbDto? = null,
    val originalimage: WikiThumbDto? = null,
    @SerialName("content_urls") val contentUrls: WikiContentUrlsDto? = null
)

@Serializable
private data class WikiThumbDto(
    val source: String? = null
)

@Serializable
private data class WikiContentUrlsDto(
    val desktop: WikiPageUrlDto? = null,
    val mobile: WikiPageUrlDto? = null
)

@Serializable
private data class WikiPageUrlDto(
    val page: String? = null
)

@Serializable
private data class WikiSearchEnvelope(
    val query: WikiSearchQueryDto? = null
)

@Serializable
private data class WikiSearchQueryDto(
    val search: List<WikiSearchHitDto> = emptyList()
)

@Serializable
private data class WikiSearchHitDto(
    val title: String? = null,
    val snippet: String? = null
)

object WikipediaResponseParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val placeholderArtists = setOf(
        "неизвестный",
        "неизвестный артист",
        "unknown",
        "unknown artist",
        "various artists",
        "va"
    )

    fun extractPrimaryArtist(rawArtist: String): String {
        val cleaned = rawArtist
            .split(",", ";", "&", " feat.", " feat ", " ft.", " ft ", " x ", " × ")
            .firstOrNull()
            ?.trim()
            .orEmpty()
        return cleaned.ifBlank { rawArtist.trim() }
    }

    fun isQueryableArtist(rawArtist: String?): Boolean {
        val norm = rawArtist?.trim()?.lowercase(Locale.ROOT).orEmpty()
        return norm.isNotBlank() && norm !in placeholderArtists
    }

    fun parseSummaryJson(rawJson: String, lang: String): WikipediaArtistInfo? {
        if (rawJson.isBlank()) return null
        val dto = runCatching {
            json.decodeFromString(WikiSummaryResponse.serializer(), rawJson)
        }.getOrNull() ?: return null
        if (dto.type == "disambiguation" || dto.type == "no-extract") return null
        val title = dto.title?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val extract = dto.extract?.trim()?.takeIf { it.length >= 24 } ?: return null
        val thumb = dto.originalimage?.source ?: dto.thumbnail?.source
        val pageUrl = dto.contentUrls?.mobile?.page ?: dto.contentUrls?.desktop?.page
        return WikipediaArtistInfo(
            title = title,
            extract = extract,
            description = dto.description?.trim().orEmpty(),
            thumbnailUrl = thumb?.takeIf { it.startsWith("http") },
            pageUrl = pageUrl?.takeIf { it.startsWith("http") },
            lang = lang
        )
    }

    fun parseSearchTitles(rawJson: String): List<String> {
        if (rawJson.isBlank()) return emptyList()
        val env = runCatching {
            json.decodeFromString(WikiSearchEnvelope.serializer(), rawJson)
        }.getOrNull() ?: return emptyList()
        return env.query?.search.orEmpty()
            .mapNotNull { it.title?.trim()?.takeIf { t -> t.isNotBlank() } }
    }
}

class WikipediaInfoFetcher(
    private val okHttpClient: OkHttpClient
) {
    private val cache = ConcurrentHashMap<String, CachedWikiResult>()

    private data class CachedWikiResult(val info: WikipediaArtistInfo?)

    suspend fun fetchArtistInfo(
        artistName: String,
        preferRussian: Boolean
    ): WikipediaArtistInfo? = withContext(Dispatchers.IO) {
        val primary = WikipediaResponseParser.extractPrimaryArtist(artistName)
        if (!WikipediaResponseParser.isQueryableArtist(primary)) return@withContext null

        val langs = if (preferRussian) listOf("ru", "en") else listOf("en", "ru")
        val cacheKey = "artist|${if (preferRussian) "ru" else "en"}|${primary.lowercase(Locale.ROOT)}"
        cache[cacheKey]?.let { return@withContext it.info }

        var resolved: WikipediaArtistInfo? = null
        for (lang in langs) {
            // 1. Direct REST summary lookup
            fetchSummaryByTitle(lang, primary)?.let {
                resolved = it
                break
            }
            // 2. Music-contextualized search fallback
            val suffix = if (lang == "ru") "музыкант" else "musician"
            val searchTitle = searchBestTitle(lang, "$primary $suffix")
                ?: searchBestTitle(lang, primary)
            if (!searchTitle.isNullOrBlank()) {
                fetchSummaryByTitle(lang, searchTitle)?.let {
                    resolved = it
                    break
                }
            }
        }
        cache[cacheKey] = CachedWikiResult(resolved)
        resolved
    }

    suspend fun fetchTrackInfo(
        trackTitle: String,
        artistName: String,
        preferRussian: Boolean
    ): WikipediaArtistInfo? = withContext(Dispatchers.IO) {
        val cleanTitle = LrclibParser.cleanTrackTitle(trackTitle)
        if (cleanTitle.isBlank()) return@withContext null
        val primaryArtist = WikipediaResponseParser.extractPrimaryArtist(artistName)
            .takeIf { WikipediaResponseParser.isQueryableArtist(it) }

        val langs = if (preferRussian) listOf("ru", "en") else listOf("en", "ru")
        val cacheKey = "track|${if (preferRussian) "ru" else "en"}|${cleanTitle.lowercase(Locale.ROOT)}|${primaryArtist.orEmpty().lowercase(Locale.ROOT)}"
        cache[cacheKey]?.let { return@withContext it.info }

        var resolved: WikipediaArtistInfo? = null
        for (lang in langs) {
            val songWord = if (lang == "ru") "песня" else "song"
            val query = listOfNotNull(cleanTitle, primaryArtist, songWord).joinToString(" ")
            val candidates = searchTitles(lang, query)
            for (candidate in candidates.take(2)) {
                val candLower = candidate.lowercase(Locale.ROOT)
                val titleLower = cleanTitle.lowercase(Locale.ROOT)
                if (!candLower.contains(titleLower.take(6))) continue
                val summary = fetchSummaryByTitle(lang, candidate)
                if (summary != null) {
                    resolved = summary
                    break
                }
            }
            if (resolved != null) break
        }
        cache[cacheKey] = CachedWikiResult(resolved)
        resolved
    }

    private fun fetchSummaryByTitle(lang: String, pageTitle: String): WikipediaArtistInfo? {
        val normalized = pageTitle.trim().replace(' ', '_')
        val url = "https://$lang.wikipedia.org/api/rest_v1/page/summary".toHttpUrl().newBuilder()
            .addPathSegment(normalized)
            .build()
            .toString()
        val body = executeGet(url) ?: return null
        return WikipediaResponseParser.parseSummaryJson(body, lang)
    }

    private fun searchBestTitle(lang: String, query: String): String? =
        searchTitles(lang, query).firstOrNull()

    private fun searchTitles(lang: String, query: String): List<String> {
        val url = "https://$lang.wikipedia.org/w/api.php".toHttpUrl().newBuilder()
            .addQueryParameter("action", "query")
            .addQueryParameter("list", "search")
            .addQueryParameter("srsearch", query)
            .addQueryParameter("srlimit", "3")
            .addQueryParameter("utf8", "1")
            .addQueryParameter("format", "json")
            .build()
            .toString()
        val body = executeGet(url) ?: return emptyList()
        return WikipediaResponseParser.parseSearchTitles(body)
    }

    private fun executeGet(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "VolnaMusic/0.3 (Android; https://github.com/toniov2/Volna)")
            .header("Accept", "application/json")
            .get()
            .build()
        return runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            }
        }.getOrNull()
    }
}
