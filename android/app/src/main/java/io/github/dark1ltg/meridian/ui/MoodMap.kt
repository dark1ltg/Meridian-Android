package io.github.dark1ltg.meridian.ui

import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import io.github.dark1ltg.meridian.data.EngineSnapshot
import io.github.dark1ltg.meridian.data.TrackRow
import io.github.dark1ltg.meridian.ui.theme.LowTrust
import io.github.dark1ltg.meridian.ui.theme.quadrantColor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Live lens aim. Mutable fields are Compose state so the ring and HUD can
 * move at pointer rate without rebuilding [EngineSnapshot] or the starfield.
 *
 * Marked [Stable] so [MoodMap] can skip composition while only [x]/[y]/[radius]
 * change (Titan 2 class: 1440×1440 @ 120 Hz, ~8–16 ms/frame).
 */
/** Mood-space lens radius clamp (matches engine max; UI floor keeps the ring grabbable). */
internal const val LENS_RADIUS_MIN = 0.05f
internal const val LENS_RADIUS_MAX = 0.48f

@Stable
class LensAim(
    x: Float = 0.5f,
    y: Float = 0.5f,
    radius: Float = 0.22f,
) {
    var x by mutableFloatStateOf(x.coerceIn(0f, 1f))
        internal set
    var y by mutableFloatStateOf(y.coerceIn(0f, 1f))
        internal set
    var radius by mutableFloatStateOf(radius.coerceIn(LENS_RADIUS_MIN, LENS_RADIUS_MAX))
        internal set
    var dragging by mutableStateOf(false)
        internal set

    fun syncFrom(lx: Float, ly: Float, r: Float) {
        if (dragging) return
        x = lx.coerceIn(0f, 1f)
        y = ly.coerceIn(0f, 1f)
        radius = r.coerceIn(LENS_RADIUS_MIN, LENS_RADIUS_MAX)
    }

    fun moveTo(lx: Float, ly: Float) {
        x = lx.coerceIn(0f, 1f)
        y = ly.coerceIn(0f, 1f)
    }

    fun resizeBy(factor: Float) {
        radius = (radius * factor).coerceIn(LENS_RADIUS_MIN, LENS_RADIUS_MAX)
    }
}

@Composable
fun MoodMap(
    snapshot: EngineSnapshot,
    onLens: (Float, Float, Float) -> Unit,
    onPlay: (Int) -> Unit,
    onPin: (Int, Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    showSky: Boolean = true,
    compact: Boolean = false,
    previewZoom: Float = 1f,
    onHover: (String) -> Unit = {},
    lensAim: LensAim? = null,
    /** 0..1 opacity for Kinetic/Still/Shadow/Glow edge words (world-anchored). */
    axesAlpha: Float = 1f,
) {
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val minDimPx = with(density) {
        minOf(config.screenWidthDp.dp.toPx(), config.screenHeightDp.dp.toPx())
    }
    val fieldCount = MapLod.galaxyBudget(compact, snapshot.stars.size, minDimPx)
    val field = remember(fieldCount) { galaxyField(seed = 42, count = fieldCount) }
    val aim = lensAim ?: remember { LensAim(snapshot.lensX, snapshot.lensY, snapshot.lensRadius) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var zoom by remember { mutableFloatStateOf(MapLod.clampZoom(previewZoom)) }
    var hover by remember { mutableStateOf<Pair<Offset, String>?>(null) }
    val latestOnLens = rememberUpdatedState(onLens)
    val latestOnPlay = rememberUpdatedState(onPlay)
    val latestOnPin = rememberUpdatedState(onPin)
    val latestOnHover = rememberUpdatedState(onHover)
    val latestStars = rememberUpdatedState(snapshot.stars)
    val latestHaptic = rememberUpdatedState(LocalHapticFeedback.current)
    val scope = rememberCoroutineScope()
    val settleJob = remember { mutableStateOf<Job?>(null) }
    val labelPaint = remember {
        AndroidPaint().apply {
            color = android.graphics.Color.argb(210, 246, 240, 232)
            textSize = 26f
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val axisPaint = remember {
        AndroidPaint().apply {
            color = android.graphics.Color.argb(200, 184, 192, 212)
            textSize = 28f
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val shadePath = remember { Path() }
    LaunchedEffect(snapshot.lensX, snapshot.lensY, snapshot.lensRadius) {
        aim.syncFrom(snapshot.lensX, snapshot.lensY, snapshot.lensRadius)
    }
    fun commitLens() {
        settleJob.value?.cancel()
        settleJob.value = null
        latestOnLens.value(aim.x, aim.y, aim.radius)
    }
    fun scheduleLensCommit() {
        settleJob.value?.cancel()
        settleJob.value = scope.launch {
            delay(MapLod.LENS_COMMIT_IDLE_MS)
            latestOnLens.value(aim.x, aim.y, aim.radius)
        }
    }
    Box(
        modifier
            .fillMaxSize()
            .pointerInput(compact) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val stars = latestStars.value
                    var localPan = pan
                    var localZoom = zoom
                    val star = nearest(stars, down.position, size.width, size.height, 44f, localPan, localZoom)
                    val lensPx = moodToPx(aim.x, aim.y, w, h, localPan, localZoom)
                    val rr = lensHitRadiusPx(aim.radius, w, h, localZoom)
                    val onLens = pointerMovesLens(
                        dist = hypot(
                            (down.position.x - lensPx.x).toDouble(),
                            (down.position.y - lensPx.y).toDouble(),
                        ).toFloat(),
                        radiusPx = rr,
                        zoom = localZoom,
                        compact = compact,
                    )
                    val labels = collectStarLabels(stars, w, h, localPan, localZoom, compact)
                    // Title under the finger wins (even inside the lens). A packed star
                    // whose title was dropped can still be held on the star itself.
                    val holdTarget = hitStarLabel(down.position, labels)
                        ?: unlabeledStarHoldTarget(
                            pos = down.position,
                            stars = stars,
                            labels = labels,
                            w = w,
                            h = h,
                            pan = localPan,
                            zoom = localZoom,
                            compact = compact,
                        )
                    val nearLens = lensGrabActive(onLens = onLens, holdingTitle = holdTarget != null)
                    if (holdTarget != null) {
                        hover = holdTarget.anchor to holdTarget.title
                        latestOnHover.value(holdTarget.title)
                    } else if (star != null) {
                        val sp = moodToPx(star.valence, star.energy, w, h, localPan, localZoom)
                        hover = sp to "${star.title} · ${star.artist}"
                        latestOnHover.value(hover!!.second)
                    }
                    var pinId: Int? = null
                    var lastPin = holdTarget?.let {
                        screenToMood(it.anchor, w, h, localPan, localZoom)
                    } ?: screenToMood(down.position, w, h, localPan, localZoom)
                    var moved = false
                    var travel = 0f
                    var aimed = false
                    // Lock first multi-touch decision so pinch doesn't flip resize↔zoom mid-gesture.
                    var pinchMode: PinchMode? = null
                    val pinSlop = 18f
                    val playId = holdTarget?.starId ?: star?.id
                    fun armTitlePin(held: PlacedStarLabel) {
                        pinId = held.starId
                        lastPin = screenToMood(held.anchor, w, h, localPan, localZoom)
                        hover = held.anchor to held.title
                        latestOnHover.value(held.title)
                        performPinHoldHaptic(latestHaptic.value)
                    }
                    try {
                        gestureLoop@ while (true) {
                            val waitingHold = holdTarget != null && pinId == null &&
                                travel < pinSlop && !aimed && pinchMode == null
                            val remaining = if (waitingHold) {
                                MapLod.PIN_HOLD_MS - (android.os.SystemClock.uptimeMillis() - down.uptimeMillis)
                            } else {
                                Long.MAX_VALUE
                            }
                            val heldForArm = holdTarget
                            if (waitingHold && remaining <= 0L && heldForArm != null) {
                                armTitlePin(heldForArm)
                                continue
                            }
                            val event = if (waitingHold) {
                                withTimeoutOrNull(remaining) { awaitPointerEvent() }
                            } else {
                                awaitPointerEvent()
                            }
                            if (event == null) {
                                holdTarget?.let { armTitlePin(it) }
                                continue
                            }
                            val pressed = event.changes.filter { it.pressed }
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = true)
                            val liveLens = moodToPx(aim.x, aim.y, w, h, localPan, localZoom)
                            val liveRr = lensHitRadiusPx(aim.radius, w, h, localZoom)
                            if (pressed.size >= 2) {
                                pinId = null
                                if (zoomChange != 1f) {
                                    if (pinchMode == null) {
                                        val onRing = pinchResizesLens(
                                            dist = hypot(
                                                (centroid.x - liveLens.x).toDouble(),
                                                (centroid.y - liveLens.y).toDouble(),
                                            ).toFloat(),
                                            radiusPx = liveRr,
                                            zoom = localZoom,
                                            compact = compact,
                                        )
                                        pinchMode = if (onRing) PinchMode.Resize else PinchMode.Zoom
                                    }
                                    when (pinchMode) {
                                        PinchMode.Resize -> {
                                            aim.dragging = true
                                            aim.resizeBy(zoomChange)
                                            aimed = true
                                            scheduleLensCommit()
                                        }
                                        PinchMode.Zoom, null -> {
                                            val nextZoom = MapLod.clampZoom(localZoom * zoomChange)
                                            if (nextZoom != localZoom) {
                                                localPan = clampPan(
                                                    panAfterZoom(
                                                        focus = centroid,
                                                        w = w,
                                                        h = h,
                                                        pan = localPan,
                                                        oldZoom = localZoom,
                                                        newZoom = nextZoom,
                                                    ),
                                                    w,
                                                    h,
                                                    nextZoom,
                                                )
                                                pan = localPan
                                                localZoom = nextZoom
                                                zoom = localZoom
                                            }
                                        }
                                    }
                                } else if (panChange.x != 0f || panChange.y != 0f) {
                                    // Two-finger pan when scale is idle.
                                    localPan = clampPan(
                                        Offset(
                                            localPan.x - panChange.x / localZoom,
                                            localPan.y - panChange.y / localZoom,
                                        ),
                                        w,
                                        h,
                                        localZoom,
                                    )
                                    pan = localPan
                                }
                                pressed.forEach { if (it.positionChanged()) it.consume() }
                                moved = true
                            } else if (pressed.size == 1 && (panChange.x != 0f || panChange.y != 0f)) {
                                travel += hypot(panChange.x.toDouble(), panChange.y.toDouble()).toFloat()
                                if (travel < pinSlop) {
                                    if (event.changes.none { it.pressed }) break@gestureLoop
                                    continue
                                }
                                val p = pressed[0].position
                                if (shouldHitTestStars(aimingLens = nearLens || compact || aimed, pinning = pinId != null)) {
                                    val tip = nearest(stars, p, size.width, size.height, 56f, localPan, localZoom)
                                    if (tip != null && pinId == null) {
                                        val sp = moodToPx(tip.valence, tip.energy, w, h, localPan, localZoom)
                                        hover = sp to "${tip.title} · ${tip.artist}"
                                        latestOnHover.value(hover!!.second)
                                    }
                                }
                                if (pinId != null) {
                                    val held = holdTarget
                                    lastPin = if (held != null) {
                                        pinMoodFromGrab(
                                            starAnchor = held.anchor,
                                            grab = down.position,
                                            current = p,
                                            w = w,
                                            h = h,
                                            pan = localPan,
                                            zoom = localZoom,
                                        )
                                    } else {
                                        screenToMood(p, w, h, localPan, localZoom)
                                    }
                                    hover = if (held != null) {
                                        Offset(
                                            held.anchor.x + (p.x - down.position.x),
                                            held.anchor.y + (p.y - down.position.y),
                                        ) to held.title
                                    } else {
                                        p to (hover?.second ?: "")
                                    }
                                    latestOnHover.value(hover!!.second)
                                } else if (nearLens || compact) {
                                    val mood = screenToMood(p, w, h, localPan, localZoom)
                                    aim.dragging = true
                                    aim.moveTo(mood.first, mood.second)
                                    aimed = true
                                    scheduleLensCommit()
                                } else {
                                    localPan = clampPan(
                                        Offset(
                                            localPan.x - panChange.x / localZoom,
                                            localPan.y - panChange.y / localZoom,
                                        ),
                                        w,
                                        h,
                                        localZoom,
                                    )
                                    pan = localPan
                                }
                                pressed.forEach { if (it.positionChanged()) it.consume() }
                                moved = true
                            }
                            if (event.changes.none { it.pressed }) break@gestureLoop
                        }
                    } finally {
                        if (aimed) commitLens()
                        aim.dragging = false
                        hover = null
                        latestOnHover.value("")
                    }
                    val commitPinId = pinId
                    if (commitPinId != null) {
                        latestOnPin.value(commitPinId, lastPin.first, lastPin.second)
                    } else if (!moved && !aimed && playId != null) {
                        latestOnPlay.value(playId)
                    }
                }
            },
    ) {
        StarFieldLayer(
            stars = snapshot.stars,
            currentId = snapshot.current?.id,
            field = field,
            pan = pan,
            zoom = zoom,
            hover = hover,
            showSky = showSky,
            compact = compact,
            labelPaint = labelPaint,
            axisPaint = axisPaint,
            axesAlpha = axesAlpha,
        )
        LensChromeLayer(
            aim = aim,
            pan = pan,
            zoom = zoom,
            shadePath = shadePath,
        )
    }
}

@Composable
private fun StarFieldLayer(
    stars: List<TrackRow>,
    currentId: Int?,
    field: List<FieldStar>,
    pan: Offset,
    zoom: Float,
    hover: Pair<Offset, String>?,
    showSky: Boolean,
    compact: Boolean,
    labelPaint: AndroidPaint,
    axisPaint: AndroidPaint,
    axesAlpha: Float,
) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (showSky) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1A0A3A), Color(0xFF090614), Color(0xFF030208)),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = min(w, h) * 0.95f,
                ),
            )
            drawGalaxy(field, MapLod.galaxyAlpha(zoom), pan, zoom)
        }
        val glow = MapLod.glowScale(zoom)
        stars.forEach { star ->
            val p = moodToPx(star.valence, star.energy, w, h, pan, zoom)
            if (!MapLod.onScreen(p.x, p.y, w, h)) return@forEach
            val color = if (star.lowTrust || star.confidence < 0.45f) {
                LowTrust
            } else {
                quadrantColor(star.quadrant)
            }
            val selected = currentId == star.id
            val core = when (star.quadrant) {
                "now" -> 3.4f
                "deep" -> 3.1f
                "fill" -> 3.0f
                else -> 2.7f
            } * (0.85f + star.confidence.coerceIn(0.3f, 1f) * 0.35f) * MapLod.starSizeScale(zoom) * glow
            if (MapLod.shouldBloom(zoom, star.quadrant, selected)) {
                drawBloomStar(p, color, core, selected)
            } else {
                drawCircle(color.copy(alpha = 0.85f), (core * 0.7f).coerceAtLeast(1.4f), p)
            }
        }
        if (showSky && !compact && axesAlpha > 0.01f) {
            drawMoodAxisLabels(w, h, pan, zoom, axisPaint, axesAlpha)
        }
        collectStarLabels(stars, w, h, pan, zoom, compact).forEach { placed ->
            drawStarLabelAt(placed.drawAt, placed.title, labelPaint)
        }
        hover?.let { (p, text) ->
            if (!compact) drawStarLabelAt(Offset(p.x + 10f, p.y - 26f), text, labelPaint)
        }
    }
}

/** Edge midpoints of the unit mood square — same space as stars / lens. */
internal data class MoodAxisLabel(val text: String, val valence: Float, val energy: Float)

internal val MOOD_AXIS_LABELS = listOf(
    MoodAxisLabel("Kinetic", valence = 0.5f, energy = 1f),
    MoodAxisLabel("Still", valence = 0.5f, energy = 0f),
    MoodAxisLabel("Shadow", valence = 0f, energy = 0.5f),
    MoodAxisLabel("Glow", valence = 1f, energy = 0.5f),
)

internal fun DrawScope.drawMoodAxisLabels(
    w: Float,
    h: Float,
    pan: Offset,
    zoom: Float,
    paint: AndroidPaint,
    alpha: Float,
) {
    val a = (paint.alpha * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
    if (a <= 0) return
    val saved = paint.alpha
    paint.alpha = a
    for (label in MOOD_AXIS_LABELS) {
        val p = moodToPx(label.valence, label.energy, w, h, pan, zoom)
        if (!MapLod.onScreen(p.x, p.y, w, h, pad = 48f)) continue
        val tw = paint.measureText(label.text)
        // Nudge text inward from the edge so it stays readable when the anchor is on-screen.
        val x = when {
            label.valence <= 0.01f -> p.x + 10f
            label.valence >= 0.99f -> p.x - tw - 10f
            else -> p.x - tw * 0.5f
        }
        val y = when {
            label.energy >= 0.99f -> p.y + paint.textSize
            label.energy <= 0.01f -> p.y - 6f
            else -> p.y + paint.textSize * 0.35f
        }
        drawContext.canvas.nativeCanvas.drawText(label.text, x, y, paint)
    }
    paint.alpha = saved
}

@Composable
private fun LensChromeLayer(
    aim: LensAim,
    pan: Offset,
    zoom: Float,
    shadePath: Path,
) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lens = moodToPx(aim.x, aim.y, w, h, pan, zoom)
        // Visual ring matches capped hit size so dig-in doesn't cover the viewport.
        val rr = lensHitRadiusPx(aim.radius, w, h, zoom)
        val chrome = MapLod.chromeAlpha(zoom)
        shadePath.rewind()
        shadePath.fillType = PathFillType.EvenOdd
        shadePath.addRect(Rect(0f, 0f, w, h))
        shadePath.addOval(Rect(lens.x - rr, lens.y - rr, lens.x + rr, lens.y + rr))
        drawPath(shadePath, Color(0x99060812).copy(alpha = 0.6f * chrome))
        drawCircle(Color(0xFFB8F4FF).copy(alpha = 0.10f * chrome), rr * 1.08f, lens)
        drawCircle(
            Brush.radialGradient(
                colors = listOf(Color(0x22E8FFFF).copy(alpha = 0.13f * chrome), Color.Transparent),
                center = lens,
                radius = rr,
            ),
            radius = rr,
            center = lens,
        )
        drawCircle(Color(0x66D7F6FF).copy(alpha = 0.4f * chrome), rr, lens, style = Stroke(14f))
        drawCircle(Color(0xCCF4FFFF).copy(alpha = chrome), rr, lens, style = Stroke(2.8f))
        drawCircle(Color.White.copy(alpha = 0.35f * chrome), rr * 0.78f, lens, style = Stroke(1.1f))
    }
}

private fun DrawScope.drawStarLabelAt(drawAt: Offset, title: String, paint: AndroidPaint) {
    drawContext.canvas.nativeCanvas.drawText(title.take(22), drawAt.x, drawAt.y, paint)
}

internal data class PlacedStarLabel(
    val starId: Int,
    val anchor: Offset,
    val drawAt: Offset,
    val title: String,
)

/**
 * Greedy collision placement: keep nearer-to-center titles, try a few offsets,
 * skip when every slot overlaps an already placed label.
 */
internal fun placeStarLabels(
    candidates: List<Pair<Offset, TrackRow>>,
    maxLabels: Int,
): List<PlacedStarLabel> {
    val placed = ArrayList<PlacedStarLabel>(min(maxLabels, candidates.size))
    val boxes = ArrayList<Rect>(min(maxLabels, candidates.size))
    for ((anchor, star) in candidates) {
        if (placed.size >= maxLabels) break
        val title = star.title.take(22).ifBlank { "·" }
        val tw = title.length * MapLod.LABEL_CHAR_W
        val th = MapLod.LABEL_LINE_H
        val slots = labelOffsetSlots(tw, th)
        var chosen: Offset? = null
        for (slot in slots) {
            val origin = Offset(anchor.x + slot.x, anchor.y + slot.y)
            val box = Rect(
                origin.x - MapLod.LABEL_PAD,
                origin.y - th,
                origin.x + tw + MapLod.LABEL_PAD,
                origin.y + MapLod.LABEL_PAD,
            )
            if (boxes.none { it.overlaps(box) }) {
                chosen = origin
                boxes += box
                break
            }
        }
        if (chosen != null) {
            placed += PlacedStarLabel(starId = star.id, anchor = anchor, drawAt = chosen, title = title)
        }
    }
    return placed
}

/** Text baselines relative to the star: right, below, left, above, then farther. */
internal fun labelOffsetSlots(textWidth: Float, textHeight: Float): List<Offset> {
    val right = 10f
    val above = -8f
    return listOf(
        Offset(right, above),
        Offset(right, textHeight + 4f),
        Offset(-textWidth - 6f, above),
        Offset(-textWidth - 6f, textHeight + 4f),
        Offset(right, above - textHeight - 4f),
        Offset(right + 6f, above + textHeight * 0.5f),
    )
}

internal fun moodToPx(
    valence: Float,
    energy: Float,
    w: Float,
    h: Float,
    pan: Offset = Offset.Zero,
    zoom: Float = 1f,
): Offset {
    val world = Offset(valence * w, (1f - energy) * h)
    val cx = w / 2f
    val cy = h / 2f
    return Offset(
        cx + (world.x - cx - pan.x) * zoom,
        cy + (world.y - cy - pan.y) * zoom,
    )
}

internal fun screenToMood(
    pos: Offset,
    w: Float,
    h: Float,
    pan: Offset,
    zoom: Float,
): Pair<Float, Float> {
    val cx = w / 2f
    val cy = h / 2f
    val worldX = cx + (pos.x - cx) / zoom + pan.x
    val worldY = cy + (pos.y - cy) / zoom + pan.y
    val v = (worldX / w).coerceIn(0f, 1f)
    val e = (1f - worldY / h).coerceIn(0f, 1f)
    return v to e
}

/** Keep the mood under [focus] fixed while dig-in zoom changes (pinch toward fingers). */
internal fun panAfterZoom(
    focus: Offset,
    w: Float,
    h: Float,
    pan: Offset,
    oldZoom: Float,
    newZoom: Float,
): Offset {
    if (oldZoom == newZoom || oldZoom == 0f || newZoom == 0f) return pan
    val (v, e) = screenToMood(focus, w, h, pan, oldZoom)
    val world = Offset(v * w, (1f - e) * h)
    val cx = w / 2f
    val cy = h / 2f
    return Offset(
        world.x - cx - (focus.x - cx) / newZoom,
        world.y - cy - (focus.y - cy) / newZoom,
    )
}

internal fun nearest(
    stars: List<TrackRow>,
    pos: Offset,
    w: Int,
    h: Int,
    maxPx: Float,
    pan: Offset = Offset.Zero,
    zoom: Float = 1f,
): TrackRow? {
    var best: TrackRow? = null
    var bestD = maxPx
    for (star in stars) {
        val p = moodToPx(star.valence, star.energy, w.toFloat(), h.toFloat(), pan, zoom)
        val d = hypot((p.x - pos.x).toDouble(), (p.y - pos.y).toDouble()).toFloat()
        if (d < bestD) {
            bestD = d
            best = star
        }
    }
    return best
}

internal fun shouldHitTestStars(aimingLens: Boolean, pinning: Boolean): Boolean {
    return !aimingLens && !pinning
}

/** Pin after a ~1s hold on a zoomed-in title — not a drag on the star itself. */
internal fun shouldLatchStarPin(holdArmed: Boolean): Boolean = holdArmed

/** Title under the finger wins; otherwise the lens disk/ring can still grab. */
internal fun lensGrabActive(onLens: Boolean, holdingTitle: Boolean): Boolean {
    return onLens && !holdingTitle
}

/** Tick when the hold takes so the finger knows the star can move. */
internal val PIN_HOLD_HAPTIC = HapticFeedbackType.LongPress

internal fun performPinHoldHaptic(haptic: HapticFeedback) {
    haptic.performHapticFeedback(PIN_HOLD_HAPTIC)
}

internal fun collectStarLabels(
    stars: List<TrackRow>,
    w: Float,
    h: Float,
    pan: Offset,
    zoom: Float,
    compact: Boolean,
): List<PlacedStarLabel> {
    if (compact || !MapLod.shouldLabel(zoom)) return emptyList()
    val candidates = ArrayList<Pair<Offset, TrackRow>>(32)
    for (star in stars) {
        val p = moodToPx(star.valence, star.energy, w, h, pan, zoom)
        if (MapLod.onScreen(p.x, p.y, w, h)) {
            candidates += p to star
        }
    }
    if (candidates.isEmpty()) return emptyList()
    val cx = w / 2f
    val cy = h / 2f
    candidates.sortBy { hypot((it.first.x - cx).toDouble(), (it.first.y - cy).toDouble()) }
    return placeStarLabels(candidates, MapLod.maxLabels(zoom))
}

internal fun starLabelBox(placed: PlacedStarLabel): Rect {
    val tw = placed.title.length * MapLod.LABEL_CHAR_W
    val th = MapLod.LABEL_LINE_H
    val origin = placed.drawAt
    return Rect(
        origin.x - MapLod.LABEL_PAD,
        origin.y - th,
        origin.x + tw + MapLod.LABEL_PAD,
        origin.y + MapLod.LABEL_PAD,
    )
}

internal fun hitStarLabel(pos: Offset, labels: List<PlacedStarLabel>): PlacedStarLabel? {
    return labels.asReversed().firstOrNull { starLabelBox(it).contains(pos) }
}

/**
 * Packed clusters drop some titles. Hold the unlabeled star itself once names
 * are in play — not a labeled star's body (that would steal pan again).
 */
internal fun unlabeledStarHoldTarget(
    pos: Offset,
    stars: List<TrackRow>,
    labels: List<PlacedStarLabel>,
    w: Float,
    h: Float,
    pan: Offset,
    zoom: Float,
    compact: Boolean,
    maxPx: Float = 44f,
): PlacedStarLabel? {
    if (compact || !MapLod.shouldLabel(zoom)) return null
    val star = nearest(stars, pos, w.toInt(), h.toInt(), maxPx, pan, zoom) ?: return null
    if (labels.any { it.starId == star.id }) return null
    val anchor = moodToPx(star.valence, star.energy, w, h, pan, zoom)
    val title = star.title.take(22).ifBlank { "·" }
    return PlacedStarLabel(starId = star.id, anchor = anchor, drawAt = anchor, title = title)
}

/** Drag from the star, not the title box, so the star does not jump to its label. */
internal fun pinMoodFromGrab(
    starAnchor: Offset,
    grab: Offset,
    current: Offset,
    w: Float,
    h: Float,
    pan: Offset,
    zoom: Float,
): Pair<Float, Float> {
    val dragged = Offset(
        starAnchor.x + (current.x - grab.x),
        starAnchor.y + (current.y - grab.y),
    )
    return screenToMood(dragged, w, h, pan, zoom)
}

/** Screen-px lens hit/draw radius — grows with zoom but capped so dig-in stays usable. */
internal fun lensHitRadiusPx(radius: Float, w: Float, h: Float, zoom: Float): Float {
    val minDim = min(w, h)
    val raw = radius.coerceIn(LENS_RADIUS_MIN, LENS_RADIUS_MAX) * minDim * zoom
    return min(raw, MapLod.LENS_HIT_CAP * minDim)
}

internal fun pointerOnLensRing(dist: Float, radiusPx: Float): Boolean {
    val inner = radiusPx * 0.70f
    val outer = radiusPx * 1.20f
    return dist in inner..outer
}

internal fun pointerInLensDisk(dist: Float, radiusPx: Float): Boolean {
    return dist <= radiusPx * 1.12f
}

/** Compact / 1×: whole disk. Dug-in: ring only, so the interior can pan and pinch-zoom. */
internal fun pointerMovesLens(dist: Float, radiusPx: Float, zoom: Float, compact: Boolean): Boolean {
    if (compact) return true
    return if (zoom >= MapLod.RING_GRAB_ZOOM) {
        pointerOnLensRing(dist, radiusPx)
    } else {
        pointerInLensDisk(dist, radiusPx)
    }
}

internal fun pinchResizesLens(dist: Float, radiusPx: Float, zoom: Float, compact: Boolean): Boolean {
    if (compact) return true
    return if (zoom >= MapLod.RING_GRAB_ZOOM) {
        pointerOnLensRing(dist, radiusPx)
    } else {
        pointerInLensDisk(dist, radiusPx)
    }
}

/** Keep some of the mood map on screen so 10× pan cannot lose the sky. */
internal fun clampPan(pan: Offset, w: Float, h: Float, zoom: Float): Offset {
    if (zoom <= 0f || w <= 0f || h <= 0f) return pan
    val pad = min(w, h) * 0.12f
    fun axis(panV: Float, center: Float, size: Float): Float {
        val minAllowed = pad - size * zoom
        val maxAllowed = size - pad
        val minScreen = center * (1f - zoom) - panV * zoom
        val clamped = minScreen.coerceIn(min(minAllowed, maxAllowed), max(minAllowed, maxAllowed))
        return (center * (1f - zoom) - clamped) / zoom
    }
    return Offset(axis(pan.x, w / 2f, w), axis(pan.y, h / 2f, h))
}

private enum class PinchMode { Resize, Zoom }
