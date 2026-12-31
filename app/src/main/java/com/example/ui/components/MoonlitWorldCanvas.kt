package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class WorldHotspot(
    val id: String,
    val label: String,
    val normX: Float, // -1..1 relative to center
    val normY: Float, // 0..1 horizon-relative
    val depth: Float, // parallax multiplier
    val isSecret: Boolean = false
)

val defaultWorldHotspots = listOf(
    WorldHotspot("letters", "50 Letters", -0.52f, 0.50f, 1.0f),
    WorldHotspot("little_things", "Little Things", -0.18f, 0.55f, 0.85f),
    WorldHotspot("memories", "Memory Lane", 0.22f, 0.62f, 1.15f),
    WorldHotspot("reasons", "Reasons", 0.56f, 0.44f, 0.72f),
    WorldHotspot("quiz", "Quiz (50)", 0.0f, 0.39f, 0.62f),
    // Hidden drifting golden paper lantern boat on the far right lake water
    WorldHotspot("secret", "", 0.68f, 0.79f, 1.25f, isSecret = true)
)

private data class StarPoint(val x: Float, val y: Float, val radius: Float, val phase: Float, val depth: Float, val tint: Color)
private data class FireflyPoint(val x: Float, val y: Float, val speed: Float, val phase: Float, val depth: Float, val size: Float)
private data class HouseSpec(val x: Float, val width: Float, val height: Float, val roofHeight: Float, val windows: Int, val hasDome: Boolean = false)

@Composable
fun MoonlitWorldCanvas(
    surpriseDiscovered: Boolean,
    onHotspotTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val transition = rememberInfiniteTransition(label = "moonlit_world")
    val timePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "world_time"
    )
    val shimmerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "water_shimmer"
    )

    val stars = remember {
        val rng = Random(42)
        val palette = listOf(Color(0xFFFFFFFF), Color(0xFFD9CFFF), Color(0xFFFFD8E6), Color(0xFFFFE7B8))
        List(130) {
            StarPoint(
                x = rng.nextFloat(),
                y = rng.nextFloat() * 0.57f,
                radius = 0.8f + rng.nextFloat() * 2.1f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                depth = 0.15f + rng.nextFloat() * 0.55f,
                tint = palette[rng.nextInt(palette.size)]
            )
        }
    }

    val fireflies = remember {
        val rng = Random(99)
        List(26) {
            FireflyPoint(
                x = rng.nextFloat(),
                y = 0.34f + rng.nextFloat() * 0.52f,
                speed = 0.5f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                depth = 0.6f + rng.nextFloat() * 0.7f,
                size = 2.0f + rng.nextFloat() * 3.0f
            )
        }
    }

    val houses = remember {
        listOf(
            HouseSpec(0.08f, 0.065f, 0.055f, 0.025f, 2),
            HouseSpec(0.16f, 0.075f, 0.072f, 0.032f, 3),
            HouseSpec(0.25f, 0.060f, 0.050f, 0.022f, 2),
            HouseSpec(0.34f, 0.085f, 0.064f, 0.028f, 4),
            HouseSpec(0.47f, 0.090f, 0.088f, 0.038f, 3, hasDome = true),
            HouseSpec(0.58f, 0.072f, 0.058f, 0.025f, 2),
            HouseSpec(0.67f, 0.080f, 0.070f, 0.030f, 3),
            HouseSpec(0.77f, 0.065f, 0.052f, 0.024f, 2),
            HouseSpec(0.86f, 0.078f, 0.066f, 0.029f, 3)
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    panX = (panX + dragAmount.x * 0.45f).coerceIn(-68f, 68f)
                    panY = (panY + dragAmount.y * 0.20f).coerceIn(-22f, 22f)
                }
            }
            .pointerInput(surpriseDiscovered) {
                detectTapGestures { tapOffset ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val camX = panX + sin(timePhase) * 14f
                    val camY = panY + cos(timePhase * 0.8f) * 5f

                    val hit = defaultWorldHotspots.firstOrNull { spot ->
                        val sx = w * 0.5f + spot.normX * w * 0.44f + camX * spot.depth
                        val sy = h * spot.normY + camY * spot.depth * 0.5f
                        val dx = tapOffset.x - sx
                        val dy = tapOffset.y - sy
                        val radius = if (spot.isSecret) 64f else 72f
                        (dx * dx + dy * dy) <= radius * radius
                    }
                    if (hit != null) {
                        onHotspotTap(hit.id)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.58f
        val camX = panX + sin(timePhase) * 14f
        val camY = panY + cos(timePhase * 0.8f) * 5f

        // 1. Deep night sky gradient with soft lavender & dusty rose horizon glow
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFF050817),
                    0.30f to Color(0xFF0D1433),
                    0.50f to Color(0xFF221F4B),
                    0.58f to Color(0xFF42325D),
                    0.60f to Color(0xFF191D40),
                    1.00f to Color(0xFF070A1B)
                )
            ),
            size = size
        )

        // 2. Soft drifting nebula / lavender clouds
        drawClouds(w, horizonY, camX, timePhase)

        // 3. Twinkling 3D-parallax stars
        stars.forEach { star ->
            val twinkle = 0.45f + 0.55f * (0.5f + 0.5f * sin(shimmerPhase + star.phase))
            val sx = ((star.x * w + camX * star.depth * 0.6f) % w + w) % w
            val sy = star.y * h + camY * star.depth * 0.4f
            drawCircle(
                color = star.tint.copy(alpha = twinkle * 0.9f),
                radius = star.radius,
                center = Offset(sx, sy)
            )
        }

        // 4. Crescent Moon with luminous halo
        val moonCenter = Offset(w * 0.72f + camX * 0.18f, h * 0.17f + camY * 0.15f)
        val moonRadius = (w.coerceAtMost(h) * 0.068f).coerceIn(28f, 46f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66F5C77E), Color(0x28B8A9E8), Color.Transparent),
                center = moonCenter,
                radius = moonRadius * 4.2f
            ),
            radius = moonRadius * 4.2f,
            center = moonCenter
        )
        drawCircle(
            color = Color(0xFFFBE7BA),
            radius = moonRadius,
            center = moonCenter
        )
        drawCircle(
            color = Color(0xFF0A102A),
            radius = moonRadius * 0.86f,
            center = Offset(moonCenter.x - moonRadius * 0.36f, moonCenter.y - moonRadius * 0.14f)
        )

        // 5. Distant Mountains (2 parallax ridges)
        drawMountainRidge(
            w = w,
            baseY = horizonY,
            peakHeight = h * 0.17f,
            offsetX = camX * 0.28f,
            color = Color(0xFF141838),
            seed = 0.0f
        )
        drawMountainRidge(
            w = w,
            baseY = horizonY + 4f,
            peakHeight = h * 0.11f,
            offsetX = camX * 0.48f,
            color = Color(0xFF11152F),
            seed = 1.9f
        )

        // 6. Small Town Shoreline Houses, Trees & Streetlights
        val townOffsetX = camX * 0.65f
        val townBaseY = horizonY + 2f
        drawSmallTown(w, townBaseY, townOffsetX, houses, shimmerPhase)

        // 7. Moonlit Lake with Mirror Reflections
        drawLakeAndReflections(w, h, horizonY, camX, moonCenter.x, houses, shimmerPhase)

        // 8. Foreground Wooden Pier on the left-center shoreline
        drawWoodenPier(w, h, horizonY, camX)

        // 9. Hidden Drifting Paper Lantern Boat (secret surprise!)
        val secretSpot = defaultWorldHotspots.last()
        val boatX = w * 0.5f + secretSpot.normX * w * 0.44f + camX * secretSpot.depth + sin(shimmerPhase * 0.7f) * 6f
        val boatY = h * secretSpot.normY + camY * secretSpot.depth * 0.5f + cos(shimmerPhase * 0.9f) * 3f
        drawSecretLanternBoat(boatX, boatY, shimmerPhase, surpriseDiscovered)

        // 10. Floating Golden Firefly Particles
        fireflies.forEach { fly ->
            val fx = ((fly.x * w + sin(timePhase * fly.speed + fly.phase) * 36f + camX * fly.depth) % w + w) % w
            val fy = fly.y * h + cos(timePhase * fly.speed * 0.8f + fly.phase) * 22f + camY * fly.depth * 0.5f
            val alpha = 0.30f + 0.65f * (0.5f + 0.5f * sin(shimmerPhase * 1.4f + fly.phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFBE5B8).copy(alpha = alpha), Color.Transparent),
                    center = Offset(fx, fy),
                    radius = fly.size * 3.8f
                ),
                radius = fly.size * 3.8f,
                center = Offset(fx, fy)
            )
            drawCircle(
                color = Color(0xFFFFF4D6).copy(alpha = alpha),
                radius = fly.size * 0.65f,
                center = Offset(fx, fy)
            )
        }

        // 11. Subtle Glowing Markers for Primary Interactive Landmarks
        defaultWorldHotspots.filter { !it.isSecret }.forEachIndexed { idx, spot ->
            val sx = w * 0.5f + spot.normX * w * 0.44f + camX * spot.depth
            val sy = h * spot.normY + camY * spot.depth * 0.5f
            val pulse = 0.5f + 0.5f * sin(shimmerPhase + idx * 1.1f)
            val accent = when (spot.id) {
                "letters" -> Color(0xFFF5C77E)
                "quiz" -> Color(0xFFE8A7BE)
                else -> Color(0xFFB8A9E8)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.38f + pulse * 0.2f), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = 28f + pulse * 14f
                ),
                radius = 28f + pulse * 14f,
                center = Offset(sx, sy)
            )
            drawCircle(
                color = accent.copy(alpha = 0.72f),
                radius = 12f + pulse * 4f,
                center = Offset(sx, sy),
                style = Stroke(width = 1.6f)
            )
            drawCircle(
                color = Color(0xFFFFF4DC),
                radius = 5.2f,
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawClouds(w: Float, horizonY: Float, camX: Float, timePhase: Float) {
    val drift = sin(timePhase * 0.5f) * 28f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x2EB8A9E8), Color.Transparent),
            center = Offset(w * 0.24f + camX * 0.12f + drift, horizonY * 0.74f),
            radius = w * 0.42f
        ),
        topLeft = Offset(w * -0.15f + camX * 0.12f + drift, horizonY * 0.55f),
        size = Size(w * 0.78f, horizonY * 0.36f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28E8A7BE), Color.Transparent),
            center = Offset(w * 0.78f + camX * 0.10f - drift, horizonY * 0.80f),
            radius = w * 0.40f
        ),
        topLeft = Offset(w * 0.38f + camX * 0.10f - drift, horizonY * 0.62f),
        size = Size(w * 0.80f, horizonY * 0.32f)
    )
}

private fun DrawScope.drawMountainRidge(
    w: Float,
    baseY: Float,
    peakHeight: Float,
    offsetX: Float,
    color: Color,
    seed: Float
) {
    val path = Path()
    path.moveTo(-100f, baseY + 12f)
    val steps = 16
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val x = -80f + t * (w + 160f) + offsetX
        val ridge = sin(t * PI * 3.0 + seed).toFloat() * 0.45f +
            sin(t * PI * 7.0 + seed * 1.7f).toFloat() * 0.30f +
            0.55f
        val y = baseY - (ridge.coerceAtLeast(0.08f) * peakHeight)
        path.lineTo(x, y)
    }
    path.lineTo(w + 140f, baseY + 12f)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawSmallTown(
    w: Float,
    baseY: Float,
    offsetX: Float,
    houses: List<HouseSpec>,
    shimmer: Float
) {
    // Shoreline dark strip
    drawRect(
        color = Color(0xFF0A0D22),
        topLeft = Offset(-60f, baseY - 6f),
        size = Size(w + 120f, 12f)
    )

    // Pine trees scattered between cottages
    val treePositions = listOf(0.03f, 0.135f, 0.225f, 0.31f, 0.43f, 0.56f, 0.65f, 0.745f, 0.835f, 0.945f)
    treePositions.forEachIndexed { idx, px ->
        val tx = px * w + offsetX
        val th = (28f + (idx % 3) * 14f)
        val treePath = Path().apply {
            moveTo(tx, baseY - th)
            lineTo(tx - 12f, baseY)
            lineTo(tx + 12f, baseY)
            close()
        }
        drawPath(treePath, color = Color(0xFF0E142D))
    }

    // Cottages & subtle domed lantern pavilion
    houses.forEachIndexed { idx, h ->
        val hx = h.x * w + offsetX
        val hw = h.width * w
        val hh = h.height * size.height
        val rh = h.roofHeight * size.height

        drawRect(
            color = Color(0xFF151936),
            topLeft = Offset(hx, baseY - hh),
            size = Size(hw, hh)
        )

        if (h.hasDome) {
            // Respectful subtle crescent lantern dome pavilion
            drawArc(
                color = Color(0xFF1C2248),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(hx + hw * 0.1f, baseY - hh - rh * 1.15f),
                size = Size(hw * 0.8f, rh * 2.3f)
            )
            drawLine(
                color = Color(0xFFF5C77E),
                start = Offset(hx + hw * 0.5f, baseY - hh - rh * 1.15f),
                end = Offset(hx + hw * 0.5f, baseY - hh - rh * 1.55f),
                strokeWidth = 2f
            )
            drawCircle(
                color = Color(0xFFFBE5B8),
                radius = 3.2f,
                center = Offset(hx + hw * 0.5f, baseY - hh - rh * 1.58f)
            )
        } else {
            val roof = Path().apply {
                moveTo(hx - 4f, baseY - hh)
                lineTo(hx + hw * 0.5f, baseY - hh - rh)
                lineTo(hx + hw + 4f, baseY - hh)
                close()
            }
            drawPath(roof, color = Color(0xFF0D1128))
        }

        // Warm lit windows
        val winGap = hw / (h.windows + 1)
        val glow = 0.78f + 0.22f * sin(shimmer * 0.7f + idx * 0.9f)
        for (wi in 1..h.windows) {
            val wx = hx + winGap * wi - 4f
            val wy = baseY - hh * 0.58f
            drawRoundRect(
                color = Color(0xFFF5C77E).copy(alpha = glow),
                topLeft = Offset(wx, wy),
                size = Size(8f, 11f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }

    // Glowing Streetlights along shoreline promenade
    val lamps = listOf(0.19f, 0.41f, 0.62f, 0.82f)
    lamps.forEach { lp ->
        val lx = lp * w + offsetX
        drawLine(
            color = Color(0xFF282F59),
            start = Offset(lx, baseY),
            end = Offset(lx, baseY - 26f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x99F5C77E), Color.Transparent),
                center = Offset(lx, baseY - 27f),
                radius = 24f
            ),
            radius = 24f,
            center = Offset(lx, baseY - 27f)
        )
        drawCircle(
            color = Color(0xFFFFF0C8),
            radius = 3.2f,
            center = Offset(lx, baseY - 27f)
        )
    }
}

private fun DrawScope.drawLakeAndReflections(
    w: Float,
    h: Float,
    horizonY: Float,
    camX: Float,
    moonX: Float,
    houses: List<HouseSpec>,
    shimmer: Float
) {
    // Moonlight column shimmering down the water
    val lakeHeight = h - horizonY
    for (i in 0..22) {
        val t = i.toFloat() / 22f
        val ry = horizonY + 8f + t * lakeHeight * 0.90f
        val waveShift = sin(shimmer * 1.4f + i * 0.65f) * (8f + t * 18f)
        val halfW = (18f + t * 62f) * (0.75f + 0.25f * cos(shimmer + i))
        drawLine(
            color = Color(0xFFFBE5B8).copy(alpha = (0.30f * (1f - t * 0.6f))),
            start = Offset(moonX + waveShift - halfW, ry),
            end = Offset(moonX + waveShift + halfW, ry),
            strokeWidth = 2.4f + t * 2.5f,
            cap = StrokeCap.Round
        )
    }

    // Warm golden village window reflections rippling beneath the town
    val townOffsetX = camX * 0.65f
    houses.forEachIndexed { idx, house ->
        val hx = (house.x + house.width * 0.5f) * w + townOffsetX
        for (row in 0..5) {
            val rt = row.toFloat() / 5f
            val ry = horizonY + 14f + rt * 56f
            val shift = sin(shimmer + idx + row * 0.8f) * 6f
            drawLine(
                color = Color(0xFFF5C77E).copy(alpha = 0.24f * (1f - rt * 0.72f)),
                start = Offset(hx + shift - 14f, ry),
                end = Offset(hx + shift + 14f, ry),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
    }

    // Gentle lavender horizon ripple sheen
    for (r in 0..10) {
        val ry = horizonY + 26f + r * (lakeHeight / 12f)
        val rx = (r * 97f + sin(shimmer * 0.6f + r) * 32f) % w
        drawLine(
            color = Color(0xFFB8A9E8).copy(alpha = 0.08f),
            start = Offset(rx - 45f, ry),
            end = Offset(rx + 45f, ry),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawWoodenPier(w: Float, h: Float, horizonY: Float, camX: Float) {
    val px = w * 0.22f + camX * 0.9f
    val topY = horizonY + 4f
    val bottomY = h * 0.72f
    val deckPath = Path().apply {
        moveTo(px - 22f, topY)
        lineTo(px + 22f, topY)
        lineTo(px + 54f, bottomY)
        lineTo(px - 54f, bottomY)
        close()
    }
    drawPath(deckPath, color = Color(0xFF141226).copy(alpha = 0.88f))
    // Pier posts
    drawLine(Color(0xFF28223D), Offset(px - 42f, bottomY - 26f), Offset(px - 42f, bottomY + 12f), strokeWidth = 5f)
    drawLine(Color(0xFF28223D), Offset(px + 42f, bottomY - 26f), Offset(px + 42f, bottomY + 12f), strokeWidth = 5f)
    // Tiny warm pier lantern
    val lPos = Offset(px + 42f, bottomY - 28f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x88F5C77E), Color.Transparent), lPos, 28f),
        radius = 28f,
        center = lPos
    )
    drawCircle(Color(0xFFFFEDC4), 4.2f, lPos)
}

private fun DrawScope.drawSecretLanternBoat(x: Float, y: Float, shimmer: Float, discovered: Boolean) {
    val pulse = 0.5f + 0.5f * sin(shimmer * 1.5f)
    // Subtle concentric water ripple hinting at a hidden object
    drawOval(
        color = Color(0xFFF5C77E).copy(alpha = 0.16f + pulse * 0.20f),
        topLeft = Offset(x - 24f - pulse * 10f, y + 6f),
        size = Size(48f + pulse * 20f, 12f + pulse * 4f),
        style = Stroke(width = 1.4f)
    )
    // Glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                (if (discovered) Color(0xFFE8A7BE) else Color(0xFFF5C77E)).copy(alpha = 0.42f + pulse * 0.18f),
                Color.Transparent
            ),
            center = Offset(x, y),
            radius = 34f
        ),
        radius = 34f,
        center = Offset(x, y)
    )
    // Tiny floating paper lantern base
    drawRoundRect(
        color = Color(0xFF2C1E2E),
        topLeft = Offset(x - 10f, y + 4f),
        size = Size(20f, 5f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRoundRect(
        color = if (discovered) Color(0xFFF4C8D8) else Color(0xFFFBE5B8),
        topLeft = Offset(x - 7f, y - 9f),
        size = Size(14f, 13f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}
