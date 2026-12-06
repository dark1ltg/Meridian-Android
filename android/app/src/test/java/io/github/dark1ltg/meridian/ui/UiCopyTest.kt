package io.github.dark1ltg.meridian.ui

import io.github.dark1ltg.meridian.data.TrackRow
import io.github.dark1ltg.meridian.data.emptySnapshot
import io.github.dark1ltg.meridian.data.trackById
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class UiCopyTest {
    @Test
    fun playContextBecomesRenewOnceCurrent() {
        assertEquals("Play Context", playContextLabel(hasCurrent = false))
        assertEquals("Renew", playContextLabel(hasCurrent = true))
    }

    @Test
    fun loveFlashMatchesNewState() {
        assertEquals("Loved", loveFlashLabel(wasLoved = false))
        assertEquals("Unloved", loveFlashLabel(wasLoved = true))
    }

    @Test
    fun pinFlashDistinguishesMove() {
        assertEquals("Pinned", pinFlashLabel(alreadyPinned = false))
        assertEquals("Moved", pinFlashLabel(alreadyPinned = true))
    }

    @Test
    fun trackByIdPrefersQueueThenStarsThenCurrent() {
        val current = row(1, loved = true)
        val queued = row(1, loved = false)
        val starred = row(2, pinned = true)
        val snap = emptySnapshot().copy(
            current = current,
            queue = listOf(queued),
            stars = listOf(starred),
            search = listOf(row(3)),
        )
        assertSame(queued, snap.trackById(1))
        assertSame(starred, snap.trackById(2))
        assertEquals(3, snap.trackById(3)?.id)
        assertNull(snap.trackById(99))
    }

    private fun row(
        id: Int,
        loved: Boolean = false,
        pinned: Boolean = false,
    ) = TrackRow(
        id = id,
        path = "",
        title = "t$id",
        artist = "a",
        album = "",
        durationMs = 1_000,
        valence = 0.5f,
        energy = 0.5f,
        confidence = 0.8f,
        lowTrust = false,
        pinned = pinned,
        loved = loved,
        quadrant = "now",
    )
}
