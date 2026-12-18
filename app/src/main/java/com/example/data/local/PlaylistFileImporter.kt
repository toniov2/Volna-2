package com.example.data.local

/**
 * Pure parser for importing playlists from M3U / M3U8, CSV / TSV, and plain TXT files.
 * Returns normalized pairs of (title, artist) so callers can match against the library
 * or create track placeholders cleanly.
 */
data class ImportedTrackEntry(
    val title: String,
    val artist: String,
    val album: String? = null,
    val durationSec: Int? = null
)

object PlaylistFileImporter {

    fun parse(content: String, fileName: String = ""): List<ImportedTrackEntry> {
        val cleaned = content.removePrefix("\uFEFF").trim()
        if (cleaned.isEmpty()) return emptyList()
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when {
            ext == "m3u" || ext == "m3u8" || cleaned.startsWith("#EXTM3U") -> parseM3u(cleaned)
            ext == "csv" -> parseDelimited(cleaned, ',')
            ext == "tsv" -> parseDelimited(cleaned, '\t')
            cleaned.lines().firstOrNull()?.contains(',') == true &&
                (cleaned.lowercase().contains("title") || cleaned.lowercase().contains("track")) ->
                parseDelimited(cleaned, ',')
            else -> parsePlainText(cleaned)
        }.distinctBy { "${it.title.lowercase()}|${it.artist.lowercase()}" }
    }

    private fun parseM3u(content: String): List<ImportedTrackEntry> {
        val results = mutableListOf<ImportedTrackEntry>()
        var pendingDuration: Int? = null
        var pendingRawTitle: String? = null
        for (rawLine in content.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                val meta = line.substringAfter(":")
                pendingDuration = meta.substringBefore(",").trim().toIntOrNull()?.takeIf { it > 0 }
                pendingRawTitle = meta.substringAfter(",", "").trim().takeIf { it.isNotEmpty() }
            } else if (!line.startsWith("#")) {
                val label = pendingRawTitle ?: line.substringAfterLast('/').substringBeforeLast('.')
                val entry = splitArtistAndTitle(label, pendingDuration)
                if (entry != null) results.add(entry)
                pendingDuration = null
                pendingRawTitle = null
            }
        }
        return results
    }

    private fun parseDelimited(content: String, delimiter: Char): List<ImportedTrackEntry> {
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        val headerCols = splitCsvLine(lines.first(), delimiter).map { it.trim().lowercase() }
        val hasHeader = headerCols.any {
            it in setOf("title", "track", "track name", "song", "name", "название")
        }
        val titleIdx = headerCols.indexOfFirst {
            it in setOf("title", "track", "track name", "song", "name", "название")
        }.takeIf { it >= 0 } ?: 0
        val artistIdx = headerCols.indexOfFirst {
            it in setOf("artist", "artist name", "artists", "author", "исполнитель")
        }.takeIf { it >= 0 } ?: 1
        val albumIdx = headerCols.indexOfFirst {
            it in setOf("album", "album name", "альбом")
        }
        val dataLines = if (hasHeader) lines.drop(1) else lines
        return dataLines.mapNotNull { line ->
            val cols = splitCsvLine(line, delimiter)
            val title = cols.getOrNull(titleIdx)?.trim().orEmpty()
            if (title.isEmpty()) return@mapNotNull null
            val artist = cols.getOrNull(artistIdx)?.trim().orEmpty().ifEmpty { "Unknown Artist" }
            val album = if (albumIdx >= 0) cols.getOrNull(albumIdx)?.trim()?.takeIf { it.isNotEmpty() } else null
            ImportedTrackEntry(title = title, artist = artist, album = album)
        }
    }

    private fun parsePlainText(content: String): List<ImportedTrackEntry> {
        return content.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .mapNotNull { splitArtistAndTitle(it, null) }
    }

    private fun splitArtistAndTitle(raw: String, durationSec: Int?): ImportedTrackEntry? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return null
        val separators = listOf(" - ", " — ", " – ")
        for (sep in separators) {
            if (cleaned.contains(sep)) {
                val artist = cleaned.substringBefore(sep).trim().ifEmpty { "Unknown Artist" }
                val title = cleaned.substringAfter(sep).trim()
                if (title.isNotEmpty()) {
                    return ImportedTrackEntry(title = title, artist = artist, durationSec = durationSec)
                }
            }
        }
        return ImportedTrackEntry(title = cleaned, artist = "Unknown Artist", durationSec = durationSec)
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    out.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
            i++
        }
        out.add(sb.toString())
        return out
    }
}
