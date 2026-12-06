package com.uk04explore.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/*
 * Animated hero backdrops drawn on Canvas — same two scenes as the website:
 *  • MountainRoadScene: dawn sky, snow ranges, scrolling pines + road, white SUV with UK04 livery
 *  • TempleScene: mandir at dusk with fluttering flag, glowing doorway, diyas and twinkling stars
 * They are vector-drawn, so they look sharp on every screen and weigh nothing.
 */

private fun DrawScope.peaks(points: List<Pair<Float, Float>>, color: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h)
        points.forEach { (x, y) -> lineTo(x * w, y * h) }
        lineTo(w, h)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.snowCap(px: Float, py: Float, s: Float) {
    val w = size.width
    val h = size.height
    val x = px * w
    val y = py * h
    val cap = Path().apply {
        moveTo(x, y)
        lineTo(x - s * 0.9f, y + s * 0.9f)
        lineTo(x - s * 0.35f, y + s * 0.65f)
        lineTo(x - s * 0.1f, y + s * 0.85f)
        lineTo(x, y + s * 0.6f)
        close()
    }
    drawPath(cap, Color(0xFFF4F8FA))
    val shade = Path().apply {
        moveTo(x, y)
        lineTo(x, y + s * 0.6f)
        lineTo(x + s * 0.3f, y + s * 0.8f)
        lineTo(x + s * 0.7f, y + s * 0.6f)
        close()
    }
    drawPath(shade, Color(0xFFCFDDE3))
}

private fun DrawScope.pine(x: Float, baseY: Float, height: Float, color: Color) {
    val half = height * 0.42f
    val path = Path().apply {
        moveTo(x, baseY - height)
        lineTo(x - half * 0.55f, baseY - height * 0.5f)
        lineTo(x - half * 0.3f, baseY - height * 0.5f)
        lineTo(x - half, baseY)
        lineTo(x + half, baseY)
        lineTo(x + half * 0.3f, baseY - height * 0.5f)
        lineTo(x + half * 0.55f, baseY - height * 0.5f)
        close()
    }
    drawPath(path, color)
}

@Composable
fun MountainRoadScene(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "road")
    val wheel by t.animateFloat(0f, 360f, infiniteRepeatable(tween(520, easing = LinearEasing)), label = "wheel")
    val scroll by t.animateFloat(0f, 1f, infiniteRepeatable(tween(7000, easing = LinearEasing)), label = "scroll")
    val bob by t.animateFloat(0f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "bob")
    val mist by t.animateFloat(0f, 1f, infiniteRepeatable(tween(9000), RepeatMode.Reverse), label = "mist")
    val carIn = remember { Animatable(0f) }
    LaunchedEffect(Unit) { carIn.animateTo(1f, tween(2200, easing = FastOutSlowInEasing)) }
    val measurer = rememberTextMeasurer()

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.verticalGradient(
                0f to Color(0xFF0A2533), 0.4f to Color(0xFF1C5560), 0.68f to Color(0xFFE9B98D), 0.82f to Color(0xFFFFD8A6),
            )
        )
        // sun
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFF7DC), Color(0x99FFE2A8), Color.Transparent), center = Offset(w * 0.72f, h * 0.5f), radius = w * 0.22f),
            radius = w * 0.22f, center = Offset(w * 0.72f, h * 0.5f),
        )
        drawCircle(Color(0xFFFFF4D0), radius = w * 0.06f, center = Offset(w * 0.72f, h * 0.5f))

        // far snow range
        val far = listOf(0f to .66f, .1f to .55f, .22f to .6f, .33f to .45f, .45f to .58f, .58f to .38f, .7f to .52f, .82f to .32f, .93f to .5f, 1f to .44f)
        peaks(far, Color(0xFF8FA8B3))
        snowCap(.33f, .45f, w * .06f)
        snowCap(.58f, .38f, w * .08f)
        snowCap(.82f, .32f, w * .09f)

        // mist band
        drawOval(Color.White.copy(alpha = 0.22f), topLeft = Offset(-w * 0.2f + mist * w * 0.15f, h * 0.6f), size = Size(w * 1.1f, h * 0.06f))

        // mid + near hills
        peaks(listOf(0f to .74f, .15f to .63f, .3f to .71f, .45f to .6f, .6f to .7f, .78f to .58f, .9f to .68f, 1f to .62f), Color(0xFF2A5A50))
        peaks(listOf(0f to .82f, .2f to .74f, .42f to .8f, .65f to .73f, .85f to .81f, 1f to .76f), Color(0xFF164A33))

        // scrolling pines
        val spacing = w / 7f
        val shift = scroll * spacing * 2
        for (i in -1..9) {
            val x = i * spacing - (shift % spacing)
            val hh = h * (0.12f + ((i * 37 + 11) % 5) * 0.012f)
            pine(x, h * 0.86f, hh, if (i % 2 == 0) Color(0xFF0F3A26) else Color(0xFF124330))
        }

        // road + moving dashes
        drawRect(Color(0xFF2B302E), topLeft = Offset(0f, h * 0.86f), size = Size(w, h * 0.14f))
        drawLine(Color(0xCCE9E2C4), Offset(0f, h * 0.865f), Offset(w, h * 0.865f), strokeWidth = h * 0.006f)
        val dash = w * 0.08f
        val dashShift = (scroll * 12f % 1f) * dash * 2
        var dx = -dashShift
        while (dx < w) {
            drawLine(Color(0xFFF6EFCF), Offset(dx, h * 0.935f), Offset(dx + dash, h * 0.935f), strokeWidth = h * 0.01f, cap = StrokeCap.Round)
            dx += dash * 2
        }

        // ── SUV (drawn in a 360x140 local box, then scaled) ──
        val carW = w * 0.56f
        val s = carW / 360f
        val carX = w * 0.40f - (1f - carIn.value) * w * 1.2f
        val carY = h * 0.995f - 140f * s
        withTransform({
            translate(carX, carY)
            scale(s, s, pivot = Offset.Zero)
        }) {
            drawOval(Color.Black.copy(alpha = 0.35f), topLeft = Offset(5f, 128f), size = Size(350f, 18f))
            translate(top = -2.5f * bob) {
                // roof rack + bags
                drawRoundRect(Color(0xFF1D2523), topLeft = Offset(150f, 4f), size = Size(128f, 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f))
                drawRoundRect(Color(0xFFFF8A1E), topLeft = Offset(162f, -16f), size = Size(44f, 20f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f))
                drawRoundRect(Color(0xFF9BE06F), topLeft = Offset(210f, -12f), size = Size(52f, 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f))
                val body = Path().apply {
                    moveTo(10f, 95f)
                    lineTo(10f, 70f)
                    quadraticBezierTo(12f, 58f, 30f, 55f)
                    lineTo(100f, 50f)
                    lineTo(138f, 18f)
                    quadraticBezierTo(145f, 12f, 158f, 12f)
                    lineTo(265f, 12f)
                    quadraticBezierTo(280f, 12f, 290f, 22f)
                    lineTo(325f, 52f)
                    quadraticBezierTo(350f, 56f, 356f, 68f)
                    lineTo(358f, 95f)
                    quadraticBezierTo(358f, 104f, 349f, 104f)
                    lineTo(320f, 104f)
                    arcTo(Rect(Offset(285f, 104f), 35f), 0f, -180f, false)
                    lineTo(112f, 104f)
                    arcTo(Rect(Offset(77f, 104f), 35f), 0f, -180f, false)
                    lineTo(18f, 104f)
                    quadraticBezierTo(10f, 104f, 10f, 95f)
                    close()
                }
                drawPath(body, Brush.verticalGradient(listOf(Color.White, Color(0xFFE9EEEB), Color(0xFFC7D0CC)), startY = 12f, endY = 104f))
                drawPath(body, Color(0xFF9AA7A2), style = Stroke(1.5f))
                val glass = Brush.linearGradient(listOf(Color(0xFF9FC3CF), Color(0xFF24363F), Color(0xFF101A1F)))
                drawPath(Path().apply { moveTo(145f, 52f); lineTo(160f, 22f); lineTo(212f, 22f); lineTo(212f, 52f); close() }, glass)
                drawPath(Path().apply { moveTo(220f, 22f); lineTo(266f, 22f); quadraticBezierTo(278f, 22f, 285f, 30f); lineTo(308f, 52f); lineTo(220f, 52f); close() }, glass)
                drawLine(Color(0xFFA7B3AE), Offset(216f, 54f), Offset(216f, 100f), strokeWidth = 1.5f)
                drawRect(Color(0xFF0E4728), topLeft = Offset(14f, 74f), size = Size(340f, 5f))
                drawRect(Color(0xFF9BE06F), topLeft = Offset(14f, 80f), size = Size(340f, 2.5f))
                drawText(measurer, "UK04", topLeft = Offset(62f, 52f), style = TextStyle(color = Color(0xFF0E4728), fontSize = 17f.toSp(), fontWeight = FontWeight.Black))
                drawText(measurer, "EXPLORE", topLeft = Offset(112f, 52f), style = TextStyle(color = Color(0xFF2B8A4B), fontSize = 17f.toSp(), fontWeight = FontWeight.Bold))
                drawOval(Color(0xFFFFF6C8), topLeft = Offset(343f, 65f), size = Size(14f, 10f))
                drawRect(Color(0xFFE5343A), topLeft = Offset(9f, 64f), size = Size(9f, 13f))
            }
            listOf(77f, 285f).forEach { cx ->
                val c = Offset(cx, 106f)
                drawCircle(Color(0xFF161A19), radius = 31f, center = c)
                drawCircle(Color(0xFFC8CFCD), radius = 18f, center = c)
                rotate(wheel, pivot = c) {
                    for (k in 0 until 5) {
                        rotate(k * 72f, pivot = c) {
                            drawLine(Color(0xFF6D7774), c, Offset(cx, 106f - 16f), strokeWidth = 4f, cap = StrokeCap.Round)
                        }
                    }
                }
                drawCircle(Color(0xFF3A4240), radius = 5f, center = c)
            }
        }
    }
}

@Composable
fun TempleScene(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "temple")
    val wave by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "flag")
    val glow by t.animateFloat(0.75f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "glow")
    val flicker by t.animateFloat(0.85f, 1.2f, infiniteRepeatable(tween(320), RepeatMode.Reverse), label = "flicker")
    val twinkle by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "twinkle")

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(0f to Color(0xFF0D1538), 0.42f to Color(0xFF35295E), 0.68f to Color(0xFFB5604F), 0.85f to Color(0xFFF0A25A)))
        for (i in 0 until 36) {
            val x = ((i * 211) % 1000) / 1000f * w
            val y = ((i * 97) % 380) / 1000f * h
            val a = 0.35f + 0.65f * ((sin((twinkle + i * 0.13f) * 2 * PI).toFloat() + 1f) / 2f)
            drawCircle(Color.White.copy(alpha = a), radius = 1.2f + (i % 3), center = Offset(x, y))
        }
        drawCircle(Color(0xFFFFF6DC), radius = w * 0.045f, center = Offset(w * 0.86f, h * 0.14f))
        drawCircle(Color(0xFF1A1D45), radius = w * 0.04f, center = Offset(w * 0.875f, h * 0.13f))

        peaks(listOf(0f to .7f, .12f to .52f, .3f to .62f, .48f to .34f, .62f to .5f, .8f to .3f, 1f to .55f), Color(0xFF4B4F7D))
        // alpenglow faces
        drawPath(Path().apply { moveTo(w * .8f, h * .3f); lineTo(w * .66f, h * .72f); lineTo(w * .8f, h * .72f); close() }, Color(0xFFF3C7C0))
        drawPath(Path().apply { moveTo(w * .8f, h * .3f); lineTo(w * .8f, h * .72f); lineTo(w * .94f, h * .72f); close() }, Color(0xFF8D8FB3))
        peaks(listOf(0f to .8f, .25f to .74f, .5f to .79f, .75f to .73f, 1f to .78f), Color(0xFF28233F))
        drawRect(Color(0xFF2B2522), topLeft = Offset(0f, h * .86f), size = Size(w, h * .14f))

        // temple — local 0..300 x 0..420, base at y=420
        val s = (h * 0.62f) / 420f
        val tx = w * 0.62f - 150f * s
        val ty = h * 0.88f - 420f * s
        withTransform({
            translate(tx, ty)
            scale(s, s, pivot = Offset.Zero)
        }) {
            drawCircle(Brush.radialGradient(listOf(Color(0x66FFB347), Color.Transparent), center = Offset(150f, 250f), radius = 260f), radius = 260f, center = Offset(150f, 250f))
            drawRect(Color(0xFF5B5550), topLeft = Offset(-30f, 395f), size = Size(360f, 25f))
            drawRect(Color(0xFF6D665F), topLeft = Offset(0f, 375f), size = Size(300f, 22f))
            val stone = Brush.horizontalGradient(listOf(Color(0xFFA39D92), Color(0xFF8A857B), Color(0xFF5F5B54)), startX = 30f, endX = 270f)
            drawRect(stone, topLeft = Offset(30f, 200f), size = Size(240f, 176f))
            drawRect(Color(0xFF7A756C), topLeft = Offset(18f, 182f), size = Size(264f, 20f))
            drawPath(Path().apply { moveTo(40f, 182f); lineTo(150f, 20f); lineTo(260f, 182f); close() }, stone)
            for (k in 0 until 5) {
                val y = 160f - k * 26f
                val inset = 30f + k * 18f
                drawLine(Color(0xFF5E5A52), Offset(inset + 10f, y), Offset(300f - inset - 10f, y), strokeWidth = 3f)
            }
            drawOval(Color(0xFF7A756C), topLeft = Offset(126f, 8f), size = Size(48f, 16f))
            drawCircle(Brush.linearGradient(listOf(Color(0xFFFFF0A8), Color(0xFFE5A823), Color(0xFF9A6512))), radius = 11f, center = Offset(150f, -2f))
            drawLine(Color(0xFF3B2A1C), Offset(152f, -10f), Offset(152f, -80f), strokeWidth = 3f)
            val flutter = sin(wave * 2 * PI).toFloat()
            drawPath(
                Path().apply {
                    moveTo(154f, -80f)
                    quadraticBezierTo(190f, -84f + flutter * 8f, 228f, -68f + flutter * 6f)
                    quadraticBezierTo(190f, -60f - flutter * 6f, 154f, -54f)
                    close()
                },
                Color(0xFFFF7A12),
            )
            // porch + glowing doorway
            drawRect(Color(0xFF9B958A), topLeft = Offset(66f, 256f), size = Size(168f, 120f))
            drawPath(Path().apply { moveTo(48f, 258f); lineTo(150f, 196f); lineTo(252f, 258f); close() }, Color(0xFF8F897F))
            val door = Path().apply {
                moveTo(120f, 376f); lineTo(120f, 316f)
                quadraticBezierTo(120f, 284f, 150f, 284f)
                quadraticBezierTo(180f, 284f, 180f, 316f)
                lineTo(180f, 376f); close()
            }
            drawPath(door, Brush.radialGradient(listOf(Color(0xFFFFF1B8), Color(0xFFFFB347), Color(0xFFB8460F)), center = Offset(150f, 350f), radius = 70f), alpha = glow)
            drawPath(door, Color(0xFFE5A823), style = Stroke(4f))
            // diyas
            listOf(-10f, 50f, 250f, 310f).forEach { x ->
                drawCircle(Color(0x33FFB347), radius = 22f, center = Offset(x, 410f))
                drawOval(Color(0xFFB5541A), topLeft = Offset(x - 12f, 410f), size = Size(24f, 8f))
                drawOval(Color(0xFFFFD36B), topLeft = Offset(x - 3.5f, 410f - 16f * flicker), size = Size(7f, 16f * flicker))
            }
        }
    }
}
