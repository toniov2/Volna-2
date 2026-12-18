package com.example

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import com.example.data.classifySpotifyHttpError
import com.example.data.local.PlaylistFileImporter
import com.example.data.model.DownloadStatus
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.remote.LrclibEntry
import com.example.data.remote.LrclibParser
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.components.shouldShowPhoneLandscapeCoverFlow
import com.example.ui.matchesTrackQuery
import com.example.ui.theme.computeUnifiedRouteDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VolnaDspAndFeaturesTest {

    @Before
    fun resetDsp() {
        VolnaStereoDspProcessor.updateSettings(
            balance = 0f,
            mono = false,
            normalize = false,
            preampDb = 0f
        )
        VolnaStereoDspProcessor.configure(
            AudioProcessor.AudioFormat(44100, 2, C.ENCODING_PCM_16BIT)
        )
        VolnaStereoDspProcessor.flush(AudioProcessor.StreamMetadata.DEFAULT)
    }

    private fun runStereoSample(left: Short, right: Short): Pair<Short, Short> {
        val input = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
        input.putShort(left)
        input.putShort(right)
        input.flip()

        VolnaStereoDspProcessor.queueInput(input)
        val out = VolnaStereoDspProcessor.getOutput().order(ByteOrder.nativeOrder())
        val outL = out.short
        val outR = out.short
        return outL to outR
    }

    @Test
    fun stereoBalanceCenter_preservesChannels() {
        VolnaStereoDspProcessor.updateSettings(balance = 0f, mono = false)
        val (outL, outR) = runStereoSample(10000, -10000)
        assertTrue("Left channel preserved near 10000, got $outL", kotlin.math.abs(outL - 10000) <= 2)
        assertTrue("Right channel preserved near -10000, got $outR", kotlin.math.abs(outR - (-10000)) <= 2)
    }

    @Test
    fun stereoBalanceFullLeft_mutesRightChannel() {
        VolnaStereoDspProcessor.updateSettings(balance = -1f, mono = false)
        val (outL, outR) = runStereoSample(12000, 12000)
        assertTrue("Left channel remains active ($outL)", outL > 11000)
        assertEquals("Right channel must be muted at full left balance", 0.toShort(), outR)
    }

    @Test
    fun stereoBalanceFullRight_mutesLeftChannel() {
        VolnaStereoDspProcessor.updateSettings(balance = 1f, mono = false)
        val (outL, outR) = runStereoSample(12000, 12000)
        assertEquals("Left channel must be muted at full right balance", 0.toShort(), outL)
        assertTrue("Right channel remains active ($outR)", outR > 11000)
    }

    @Test
    fun monoMode_averagesLeftAndRightEqually() {
        VolnaStereoDspProcessor.updateSettings(balance = 0f, mono = true)
        val (outL, outR) = runStereoSample(16000, 4000)
        assertEquals("Mono channels must match", outL, outR)
        assertTrue("Mono level near average 10000, got $outL", kotlin.math.abs(outL - 10000) <= 5)
    }

    @Test
    fun bassBoostAndSpatial3d_processStereoSignalCleanly() {
        VolnaStereoDspProcessor.updateSettings(
            balance = 0f,
            mono = false,
            bassStrength = 800,
            spatial3dEnabled = true,
            spatial3dStrength = 750
        )
        val frames = 64
        val input = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.nativeOrder())
        repeat(frames) { idx ->
            val phase = (idx / 16f) * kotlin.math.PI.toFloat() * 2f
            val l = (kotlin.math.sin(phase) * 9000f).toInt().toShort()
            val r = (kotlin.math.cos(phase) * 5000f).toInt().toShort()
            input.putShort(l)
            input.putShort(r)
        }
        input.flip()

        VolnaStereoDspProcessor.queueInput(input)
        val out = VolnaStereoDspProcessor.getOutput().order(ByteOrder.nativeOrder())
        assertEquals(frames * 4, out.remaining())

        var totalEnergy = 0L
        var channelDiffSum = 0L
        while (out.remaining() >= 4) {
            val l = out.short.toInt()
            val r = out.short.toInt()
            totalEnergy += kotlin.math.abs(l) + kotlin.math.abs(r)
            channelDiffSum += kotlin.math.abs(l - r)
        }
        assertTrue("Processed output must contain non-zero audio energy", totalEnergy > 10_000L)
        assertTrue("3D spatializer must preserve stereo separation", channelDiffSum > 5_000L)

        VolnaStereoDspProcessor.updateSettings(bassStrength = 0, spatial3dEnabled = false)
    }

    @Test
    fun trackPlayableOfflineAndFormatLabel() {
        val offlineTrack = Track(
            id = "t1",
            title = "Midnight",
            artist = "Volna",
            album = "Hi-Res",
            durationMs = 180_000L,
            sourceType = TrackSource.LOCAL_FILE,
            localCachePath = "content://audio/1",
            downloadStatus = DownloadStatus.DOWNLOADED,
            audioFormat = "FLAC",
            bitrateKbps = 1411
        )
        assertTrue(offlineTrack.isPlayableOffline)
        assertEquals("FLAC • 1411 kbps", offlineTrack.formatLabel)

        val uncachedSpotify = offlineTrack.copy(
            sourceType = TrackSource.SPOTIFY,
            localCachePath = null,
            downloadStatus = DownloadStatus.NOT_DOWNLOADED
        )
        assertFalse(uncachedSpotify.isPlayableOffline)
    }

    @Test
    fun searchQuery_matchesCyrillicYoFoldingAndMultiTokens() {
        val track = Track(
            id = "t_ru",
            title = "Тёплый рассвет",
            artist = "Северный Сигнал",
            album = "Горизонт",
            genreTag = "Эмбиент",
            durationMs = 210_000L,
            sourceType = TrackSource.LOCAL_FILE
        )
        assertTrue(matchesTrackQuery(track, "теплый"))
        assertTrue(matchesTrackQuery(track, "ТЁПЛЫЙ сигнал"))
        assertTrue(matchesTrackQuery(track, "эмбиент рассвет"))
        assertFalse(matchesTrackQuery(track, "металл"))
    }

    @Test
    fun lrclibParser_cleansTitlesFiltersPlaceholdersAndPicksSyncedDurationMatch() {
        assertEquals(
            "Solar Drift",
            LrclibParser.cleanTrackTitle("  Solar Drift [Official Video] (HD).flac ")
        )
        assertFalse(LrclibParser.isMeaningfulArtist("Лазурный Горизонт"))
        assertFalse(LrclibParser.isMeaningfulArtist("Неизвестный артист"))
        assertTrue(LrclibParser.isMeaningfulArtist("Кибер Океан"))

        val jsonPayload = """
            [
              {"id":1,"trackName":"Wave","duration":200.0,"instrumental":true,"syncedLyrics":"[00:01.00] Skip"},
              {"id":2,"trackName":"Wave","duration":180.0,"instrumental":false,"plainLyrics":"Plain text"},
              {"id":3,"trackName":"Wave","duration":182.0,"instrumental":false,"syncedLyrics":"[00:05.00] Synced close"},
              {"id":4,"trackName":"Wave","duration":260.0,"instrumental":false,"syncedLyrics":"[00:05.00] Synced far"}
            ]
        """.trimIndent()
        val parsed = LrclibParser.parseList(jsonPayload)
        assertEquals(4, parsed.size)

        val picked = LrclibParser.pickBestCandidate(parsed, expectedDurationSec = 181)
        assertEquals("[00:05.00] Synced close", picked)
        assertNull(LrclibParser.extractBestText(LrclibEntry(id = 9, instrumental = true, syncedLyrics = "[00:01.00] x")))
    }

    @Test
    fun coverFlowTrigger_activatesOnlyOnPhoneInLandscape() {
        assertTrue(
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 392,
                widthDp = 840f,
                heightDp = 392f,
                isTvMode = false,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = false
            )
        )
        assertFalse(
            "Portrait phone must not trigger Cover Flow",
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 392,
                widthDp = 392f,
                heightDp = 840f,
                isTvMode = false,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = false
            )
        )
        assertFalse(
            "Tablets (sw >= 600dp) must never trigger Cover Flow",
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 720,
                widthDp = 1180f,
                heightDp = 720f,
                isTvMode = false,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = false
            )
        )
        assertFalse(
            "TV devices must never trigger Cover Flow",
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 540,
                widthDp = 960f,
                heightDp = 540f,
                isTvMode = true,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = false
            )
        )
        assertFalse(
            "Dismissed rotation hides Cover Flow until returning to portrait",
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 392,
                widthDp = 840f,
                heightDp = 392f,
                isTvMode = false,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = true
            )
        )
        assertFalse(
            "Disabled Cover Flow setting hides Cover Flow even on phone landscape",
            shouldShowPhoneLandscapeCoverFlow(
                smallestScreenWidthDp = 392,
                widthDp = 840f,
                heightDp = 392f,
                isTvMode = false,
                hasTracks = true,
                showOnboarding = false,
                isDismissedForRotation = false,
                coverFlowEnabled = false
            )
        )
    }

    @Test
    fun unifiedRouteDirection_handlesTabsAndBackstackConsistently() {
        assertEquals(1, computeUnifiedRouteDirection(fromTab = 0, toTab = 2, isPop = false))
        assertEquals(-1, computeUnifiedRouteDirection(fromTab = 2, toTab = 1, isPop = false))
        assertEquals(1, computeUnifiedRouteDirection(fromTab = null, toTab = null, isPop = false))
        assertEquals(-1, computeUnifiedRouteDirection(fromTab = 0, toTab = 0, isPop = true))
        assertEquals(-1, computeUnifiedRouteDirection(fromTab = null, toTab = null, isPop = true))
    }

    @Test
    fun spotifyHttpErrorClassifier_explainsAllowlistScopeAndExpiredToken() {
        val allowlist = classifySpotifyHttpError(403, "User not registered in the Developer Dashboard", isEnglish = true)
        assertTrue(allowlist.contains("User Management"))

        val scope = classifySpotifyHttpError(403, "Insufficient client scope", isEnglish = false)
        assertTrue(scope.contains("прав доступа"))

        val expired = classifySpotifyHttpError(401, "The access token expired", isEnglish = true)
        assertTrue(expired.contains("401"))
    }

    @Test
    fun playlistFileImporter_parsesM3uCsvTsvAndPlainTextWithDedup() {
        val m3u = """
            #EXTM3U
            #EXTINF:215,Daft Punk - Instant Crush
            /music/daft/instant_crush.flac
            #EXTINF:180,Daft Punk - Instant Crush
            /music/daft/instant_crush_copy.flac
            #EXTINF:240,Кино — Группа крови
            /music/kino/gruppa.mp3
        """.trimIndent()
        val m3uEntries = PlaylistFileImporter.parse(m3u, "favorites.m3u8")
        assertEquals(2, m3uEntries.size)
        assertEquals("Instant Crush", m3uEntries[0].title)
        assertEquals("Daft Punk", m3uEntries[0].artist)
        assertEquals(215, m3uEntries[0].durationSec)
        assertEquals("Группа крови", m3uEntries[1].title)
        assertEquals("Кино", m3uEntries[1].artist)

        val csv = """
            Title,Artist,Album
            "Midnight City, Radio Edit",M83,Hurry Up
            Starboy,The Weeknd,Starboy
        """.trimIndent()
        val csvEntries = PlaylistFileImporter.parse(csv, "export.csv")
        assertEquals(2, csvEntries.size)
        assertEquals("Midnight City, Radio Edit", csvEntries[0].title)
        assertEquals("M83", csvEntries[0].artist)
        assertEquals("Hurry Up", csvEntries[0].album)

        val tsv = "Название\tИсполнитель\nСеверное сияние\tВолна\n"
        val tsvEntries = PlaylistFileImporter.parse(tsv, "list.tsv")
        assertEquals(1, tsvEntries.size)
        assertEquals("Северное сияние", tsvEntries[0].title)
        assertEquals("Волна", tsvEntries[0].artist)

        val txt = """
            # My playlist
            Radiohead – Weird Fishes
            Alone Track Title
        """.trimIndent()
        val txtEntries = PlaylistFileImporter.parse(txt, "tracks.txt")
        assertEquals(2, txtEntries.size)
        assertEquals("Weird Fishes", txtEntries[0].title)
        assertEquals("Radiohead", txtEntries[0].artist)
        assertEquals("Alone Track Title", txtEntries[1].title)
    }
}
