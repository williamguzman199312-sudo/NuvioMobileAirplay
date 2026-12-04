package com.nuvio.app.features.player

import com.nuvio.app.features.tracking.TrackingProviderId
import com.nuvio.app.features.watchprogress.WatchProgressEntry
import kotlin.math.roundToLong

/**
 * An MDBList resume handed to the player as a position.
 *
 * MDBList keeps only a percentage for a paused playback, and the projection turns it into a position
 * with the runtime MDBList lists. That runtime is not the length of the stream being played: a
 * stream shorter than it would start past the point the user left, and the next stop would report
 * that later point as progress. The percentage is kept here so the player can place it on the
 * stream's own duration once that is known.
 */
internal data class MdbListEstimatedResume(val positionMs: Long, val percent: Float) {
    /** The point the percentage stands for in a stream of [durationMs], or null while that is unknown. */
    fun positionIn(durationMs: Long): Long? =
        durationMs.takeIf { it > 0L }?.let { (it.toDouble() * percent / 100.0).roundToLong() }
}

/**
 * The MDBList resume behind [initialPositionMs], when the player was started from this entry's
 * runtime estimate. Resumes from every other source, and positions the player saved itself, give
 * null and keep the path they had.
 */
internal fun WatchProgressEntry?.mdbListEstimatedResume(initialPositionMs: Long?): MdbListEstimatedResume? {
    val entry = this ?: return null
    val positionMs = initialPositionMs?.takeIf { it > 0L } ?: return null
    if (entry.trackingProviderId != TrackingProviderId.MDBLIST.storageId) return null
    if (entry.durationMs <= 0L || entry.lastPositionMs != positionMs) return null
    val percent = entry.normalizedProgressPercent?.takeIf { it > 0f } ?: return null
    return MdbListEstimatedResume(positionMs, percent)
}
