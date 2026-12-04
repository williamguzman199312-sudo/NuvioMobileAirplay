package com.nuvio.app.features.player

import com.nuvio.app.features.watchprogress.WatchProgressEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlayerMdbListResumeTest {
    private val runtimeMs = 175 * 60_000L

    @Test
    fun mdbListPositionFromTheRuntimeIsPlacedOnTheStreamDuration() {
        // 2.8 % of a movie MDBList lists at 175 minutes, played from an 81 minute stream.
        val entry = mdbList(percent = 2.8f)
        val resume = entry.mdbListEstimatedResume(entry.lastPositionMs)

        assertEquals(MdbListEstimatedResume(positionMs = entry.lastPositionMs, percent = 2.8f), resume)
        assertEquals(136_080L, resume?.positionIn(81 * 60_000L))
    }

    @Test
    fun anUnknownStreamDurationLeavesTheEstimate() {
        val resume = mdbList(percent = 2.8f).let { it.mdbListEstimatedResume(it.lastPositionMs) }

        assertNull(resume?.positionIn(0L))
        assertNull(resume?.positionIn(-1L))
    }

    @Test
    fun resumesFromOtherSourcesKeepTheirPath() {
        val trakt = mdbList(percent = 2.8f).copy(trackingProviderId = "trakt")
        val local = mdbList(percent = 2.8f).copy(trackingProviderId = null, progressPercent = null)

        assertNull(trakt.mdbListEstimatedResume(trakt.lastPositionMs))
        assertNull(local.mdbListEstimatedResume(local.lastPositionMs))
    }

    @Test
    fun aPositionThatDidNotComeFromTheEstimateIsLeftAlone() {
        val entry = mdbList(percent = 2.8f)

        assertNull(entry.mdbListEstimatedResume(60_000L))
        assertNull(entry.mdbListEstimatedResume(0L))
        assertNull(entry.mdbListEstimatedResume(null))
        assertNull(null.mdbListEstimatedResume(entry.lastPositionMs))
        assertNull(entry.copy(durationMs = 0L).mdbListEstimatedResume(entry.lastPositionMs))
    }

    private fun mdbList(percent: Float) = WatchProgressEntry(
        contentType = "movie",
        parentMetaId = "tt0000001",
        parentMetaType = "movie",
        videoId = "tt0000001",
        title = "Movie",
        lastPositionMs = (runtimeMs * percent.toDouble() / 100.0).toLong(),
        durationMs = runtimeMs,
        lastUpdatedEpochMs = 1_000L,
        progressPercent = percent,
        source = "mdblist_playback",
        trackingProviderId = "mdblist",
    )
}
