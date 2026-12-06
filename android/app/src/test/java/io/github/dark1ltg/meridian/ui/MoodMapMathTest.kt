package io.github.dark1ltg.meridian.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import io.github.dark1ltg.meridian.data.TrackRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodMapMathTest {
    @Test
    fun moodAndScreenRoundTrip() {
        val pan = Offset.Zero
        val zoom = 1f
        val w = 1440f
        val h = 1440f
        val (v, e) = screenToMood(moodToPx(0.31f, 0.72f, w, h, pan, zoom), w, h, pan, zoom)
        assertEquals(0.31f, v, 0.002f)
        assertEquals(0.72f, e, 0.002f)
    }

    @Test
    fun zoomedRoundTrip() {
        val pan = Offset(40f, -18f)
        val zoom = 2.1f
        val w = 1440f
        val h = 1440f
        val origin = moodToPx(0.44f, 0.61f, w, h, pan, zoom)
        val (v, e) = screenToMood(origin, w, h, pan, zoom)
        assertEquals(0.44f, v, 0.003f)
        assertEquals(0.61f, e, 0.003f)
    }

    @Test
    fun digInZoomKeepsFocusMoodUnderFingers() {
        val w = 1440f
        val h = 1440f
        val pan = Offset(30f, -20f)
        val oldZoom = 2f
        val focus = moodToPx(0.55f, 0.42f, w, h, pan, oldZoom)
        val newZoom = 5f
        val nextPan = panAfterZoom(focus, w, h, pan, oldZoom, newZoom)
        val after = moodToPx(0.55f, 0.42f, w, h, nextPan, newZoom)
        assertEquals(focus.x, after.x, 1.5f)
        assertEquals(focus.y, after.y, 1.5f)
    }

    @Test
    fun collisionLabelsStaggerOrDropOverlaps() {
        val a = row(1, 0.5f, 0.5f)
        val b = row(2, 0.5f, 0.5f).copy(title = "SameSpotOther")
        val anchor = Offset(200f, 200f)
        val placed = placeStarLabels(listOf(anchor to a, anchor to b), maxLabels = 8)
        assertEquals(2, placed.size)
        assertTrue(placed[0].drawAt != placed[1].drawAt)
        val stacked = placeStarLabels(
            List(12) { i -> anchor to row(i, 0.5f, 0.5f).copy(title = "Track$i") },
            maxLabels = 12,
        )
        assertTrue(stacked.size < 12)
        assertTrue(stacked.size >= 2)
    }

    @Test
    fun nearestPicksClosestStar() {
        val a = row(1, 0.2f, 0.8f)
        val b = row(2, 0.8f, 0.2f)
        val hit = nearest(listOf(a, b), moodToPx(0.21f, 0.79f, 200f, 200f), 200, 200, 40f)
        assertSame(a, hit)
        assertNull(nearest(listOf(a, b), Offset(1000f, 1000f), 200, 200, 20f))
    }

    @Test
    fun skipStarHitTestWhileAimingLens() {
        assertFalse(shouldHitTestStars(aimingLens = true, pinning = false))
        assertFalse(shouldHitTestStars(aimingLens = false, pinning = true))
        assertTrue(shouldHitTestStars(aimingLens = false, pinning = false))
    }

    @Test
    fun titleHoldArmsPinNotStarDrag() {
        assertFalse(shouldLatchStarPin(holdArmed = false))
        assertTrue(shouldLatchStarPin(holdArmed = true))
        assertEquals(1000L, MapLod.PIN_HOLD_MS)
        assertEquals(HapticFeedbackType.LongPress, PIN_HOLD_HAPTIC)
        assertTrue(MapLod.LABEL_START < MapLod.RING_GRAB_ZOOM)
        assertFalse(lensGrabActive(onLens = true, holdingTitle = true))
        assertTrue(lensGrabActive(onLens = true, holdingTitle = false))
        assertFalse(lensGrabActive(onLens = false, holdingTitle = true))
    }

    @Test
    fun pinFollowsStarNotTitleGrab() {
        val w = 400f
        val h = 400f
        val pan = Offset.Zero
        val zoom = 2f
        val star = Offset(200f, 200f)
        val grab = Offset(260f, 180f)
        val still = pinMoodFromGrab(star, grab, grab, w, h, pan, zoom)
        val atStar = screenToMood(star, w, h, pan, zoom)
        assertEquals(atStar.first, still.first, 0.002f)
        assertEquals(atStar.second, still.second, 0.002f)
        val finger = screenToMood(grab, w, h, pan, zoom)
        assertTrue(kotlin.math.abs(still.first - finger.first) > 0.01f)
        val moved = pinMoodFromGrab(star, grab, Offset(280f, 180f), w, h, pan, zoom)
        assertTrue(moved.first > still.first)
    }

    @Test
    fun unlabeledStarCanBeHeldWhenTitleDropped() {
        val labeled = row(1, 0.5f, 0.5f).copy(title = "Shown")
        val dropped = row(2, 0.62f, 0.5f).copy(title = "Hidden")
        val labels = listOf(
            PlacedStarLabel(
                starId = 1,
                anchor = moodToPx(0.5f, 0.5f, 400f, 400f, Offset.Zero, 2f),
                drawAt = Offset(210f, 190f),
                title = "Shown",
            ),
        )
        val droppedPos = moodToPx(0.62f, 0.5f, 400f, 400f, Offset.Zero, 2f)
        val held = unlabeledStarHoldTarget(
            droppedPos,
            listOf(labeled, dropped),
            labels,
            400f,
            400f,
            Offset.Zero,
            2f,
            compact = false,
        )
        assertEquals(2, held?.starId)
        val labeledPos = moodToPx(0.5f, 0.5f, 400f, 400f, Offset.Zero, 2f)
        assertNull(
            unlabeledStarHoldTarget(
                labeledPos,
                listOf(labeled, dropped),
                labels,
                400f,
                400f,
                Offset.Zero,
                2f,
                compact = false,
            ),
        )
        assertNull(
            unlabeledStarHoldTarget(
                droppedPos,
                listOf(labeled, dropped),
                labels,
                400f,
                400f,
                Offset.Zero,
                1f,
                compact = false,
            ),
        )
        assertNull(
            unlabeledStarHoldTarget(
                droppedPos,
                listOf(labeled, dropped),
                labels,
                400f,
                400f,
                Offset.Zero,
                2f,
                compact = true,
            ),
        )
    }

    @Test
    fun hitStarLabelUsesPlacedTitleBox() {
        val star = row(7, 0.5f, 0.5f).copy(title = "Held Title")
        val placed = placeStarLabels(listOf(Offset(200f, 200f) to star), maxLabels = 4)
        assertEquals(1, placed.size)
        val box = starLabelBox(placed[0])
        assertEquals(7, hitStarLabel(box.center, placed)?.starId)
        assertNull(hitStarLabel(Offset(0f, 0f), placed))
        assertTrue(collectStarLabels(listOf(star), 400f, 400f, Offset.Zero, 1f, compact = false).isEmpty())
        val zoomed = collectStarLabels(listOf(star), 400f, 400f, Offset.Zero, 2f, compact = false)
        assertEquals(1, zoomed.size)
        assertTrue(collectStarLabels(listOf(star), 400f, 400f, Offset.Zero, 2f, compact = true).isEmpty())
    }

    @Test
    fun lensAimAllowsTighterNeighborhood() {
        val aim = LensAim(radius = 0.22f)
        aim.resizeBy(0.2f)
        assertEquals(LENS_RADIUS_MIN, aim.radius, 0.0001f)
        aim.resizeBy(0.01f)
        assertEquals(LENS_RADIUS_MIN, aim.radius, 0.0001f)
    }

    @Test
    fun dugInPinchResizesOnRingNotDiskCenter() {
        val rr = 400f
        assertTrue(pinchResizesLens(dist = 0f, radiusPx = rr, zoom = 1f, compact = false))
        assertFalse(pinchResizesLens(dist = 0f, radiusPx = rr, zoom = 4f, compact = false))
        assertTrue(pinchResizesLens(dist = rr, radiusPx = rr, zoom = 4f, compact = false))
        assertFalse(pinchResizesLens(dist = rr * 2f, radiusPx = rr, zoom = 4f, compact = false))
        assertTrue(pinchResizesLens(dist = 0f, radiusPx = rr, zoom = 4f, compact = true))
        assertFalse(pointerMovesLens(dist = 0f, radiusPx = rr, zoom = 4f, compact = false))
        assertTrue(pointerMovesLens(dist = rr, radiusPx = rr, zoom = 4f, compact = false))
    }

    @Test
    fun panClampKeepsMapOnScreenAtDeepZoom() {
        val w = 1440f
        val h = 1440f
        val zoom = MapLod.ZOOM_MAX
        val pad = minOf(w, h) * 0.12f
        val lost = clampPan(Offset(80_000f, -80_000f), w, h, zoom)
        fun mapMinX(panX: Float) = (w / 2f) * (1f - zoom) - panX * zoom
        val minX = mapMinX(lost.x)
        val maxX = minX + w * zoom
        assertTrue(maxX >= pad - 0.5f)
        assertTrue(minX <= w - pad + 0.5f)
        val origin = clampPan(Offset.Zero, w, h, 1f)
        assertEquals(0f, origin.x, 0.5f)
        assertEquals(0f, origin.y, 0.5f)
    }

    @Test
    fun wallpaperFollowsMapPanZoom() {
        val w = 1440f
        val h = 1440f
        val pan = Offset(40f, -18f)
        val zoom = 2.1f
        val p = fieldToPx(0.44f, 0.61f, w, h, pan, zoom)
        val mood = moodToPx(0.44f, 1f - 0.61f, w, h, pan, zoom)
        assertEquals(mood.x, p.x, 0.01f)
        assertEquals(mood.y, p.y, 0.01f)
    }

    @Test
    fun digInLensHitRadiusIsCapped() {
        val w = 1440f
        val h = 1440f
        val uncapped = lensHitRadiusPx(0.22f, w, h, zoom = 1f)
        assertEquals(0.22f * 1440f, uncapped, 0.5f)
        val deep = lensHitRadiusPx(0.22f, w, h, zoom = MapLod.ZOOM_MAX)
        assertEquals(MapLod.LENS_HIT_CAP * 1440f, deep, 0.5f)
        assertTrue(deep < 0.22f * 1440f * MapLod.ZOOM_MAX)
    }

    @Test
    fun inLensCountsNeighborhood() {
        val inside = row(1, 0.50f, 0.50f)
        val rim = row(2, 0.70f, 0.50f)
        val out = row(3, 0.90f, 0.90f)
        assertTrue(inLens(inside, 0.50f, 0.50f, 0.22f))
        assertTrue(inLens(rim, 0.50f, 0.50f, 0.22f))
        assertFalse(inLens(out, 0.50f, 0.50f, 0.22f))
    }

    @Test
    fun moodAxisLabelsTrackPanAndZoom() {
        val w = 1440f
        val h = 1440f
        val kinetic = MOOD_AXIS_LABELS.first { it.text == "Kinetic" }
        val glow = MOOD_AXIS_LABELS.first { it.text == "Glow" }
        val atRest = moodToPx(kinetic.valence, kinetic.energy, w, h, Offset.Zero, 1f)
        assertEquals(w * 0.5f, atRest.x, 1f)
        assertEquals(0f, atRest.y, 1f)
        val zoomed = moodToPx(glow.valence, glow.energy, w, h, Offset.Zero, 2f)
        val panned = moodToPx(glow.valence, glow.energy, w, h, Offset(80f, 0f), 2f)
        // Pan right moves world left on screen — same as stars.
        assertTrue(panned.x < zoomed.x)
        assertEquals(zoomed.y, panned.y, 0.5f)
    }

    private fun row(id: Int, valence: Float, energy: Float) = TrackRow(
        id = id,
        path = "",
        title = "t$id",
        artist = "a",
        album = "",
        durationMs = 1_000,
        valence = valence,
        energy = energy,
        confidence = 0.8f,
        lowTrust = false,
        pinned = false,
        loved = false,
        quadrant = "now",
    )
}
