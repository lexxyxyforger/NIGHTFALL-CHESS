package com.nightfall.chess.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.nightfall.chess.core.customization.BannerMotif
import com.nightfall.chess.core.customization.ProfileBannerDef
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BannerArtworkCanvas(
    banner: ProfileBannerDef,
    modifier: Modifier = Modifier,
) {
    val startCol = Color(banner.startHex)
    val midCol = Color(banner.midHex)
    val endCol = Color(banner.endHex)
    val accentCol = Color(banner.accentHex)

    Box(modifier.clipToBounds()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(startCol, midCol, endCol),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            // Ambient glow center shifted deterministically by seed
            val rng = Random(banner.seed)
            val gx = w * (0.28f + 0.56f * rng.nextFloat())
            val gy = h * (0.22f + 0.50f * rng.nextFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentCol.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(gx, gy),
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = Offset(gx, gy),
            )

            when (banner.motif) {
                BannerMotif.CHECKERED_PERSPECTIVE -> drawCheckeredPerspective(w, h, accentCol, banner.density)
                BannerMotif.KING_SILHOUETTE -> drawKingSilhouette(w, h, accentCol, banner.angleDeg.toFloat())
                BannerMotif.FACETED_SHARDS -> drawFacetedShards(w, h, accentCol, banner.density, rng)
                BannerMotif.HEX_TUNNEL -> drawHexTunnel(w, h, accentCol, banner.density)
                BannerMotif.ORIGAMI_FOLDS -> drawOrigamiFolds(w, h, accentCol, banner.angleDeg.toFloat(), banner.density)
                BannerMotif.ORBIT_RINGS -> drawOrbitRings(w, h, accentCol, banner.density, banner.angleDeg.toFloat())
                BannerMotif.HORIZON_MINIMAL -> drawHorizonMinimal(w, h, accentCol, banner.density, rng)
                BannerMotif.TOPOGRAPHY_LINES -> drawTopographyLines(w, h, accentCol, banner.density, rng)
                BannerMotif.QUILTED_LUXURY -> drawQuiltedLuxury(w, h, accentCol, banner.density)
                BannerMotif.ART_DECO_FAN -> drawArtDecoFan(w, h, accentCol, banner.density)
                BannerMotif.MARBLE_VEINS -> drawMarbleVeins(w, h, accentCol, banner.density, rng)
                BannerMotif.NEON_SYNTH_GRID -> drawNeonSynthGrid(w, h, accentCol, banner.density)
                BannerMotif.AURORA_CURTAINS -> drawAuroraCurtains(w, h, accentCol, banner.density, rng)
                BannerMotif.MOUNTAIN_RIDGE -> drawMountainRidge(w, h, accentCol, startCol, banner.density, rng)
                BannerMotif.OCEAN_MOONPATH -> drawOceanMoonpath(w, h, accentCol, startCol, banner.density)
                BannerMotif.GALAXY_NEBULA -> drawGalaxyNebula(w, h, accentCol, banner.density, rng)
                BannerMotif.CYBER_SKYLINE -> drawCyberSkyline(w, h, accentCol, startCol, banner.density, rng)
                BannerMotif.BRUSH_STAINED_GLASS -> drawBrushStainedGlass(w, h, accentCol, banner.density, rng)
            }
        }
    }
}

private fun DrawScope.drawCheckeredPerspective(w: Float, h: Float, accent: Color, density: Int) {
    val rows = density.coerceIn(4, 10)
    val cols = 10
    val horizonY = h * 0.25f
    val vx = w * 0.55f
    for (r in 0 until rows) {
        val t0 = r.toFloat() / rows
        val t1 = (r + 1).toFloat() / rows
        val y0 = horizonY + (h - horizonY) * (t0 * t0)
        val y1 = horizonY + (h - horizonY) * (t1 * t1)
        val halfSpan0 = w * (0.28f + 0.72f * t0)
        val halfSpan1 = w * (0.28f + 0.72f * t1)
        for (c in 0 until cols) {
            if ((r + c) % 2 == 0) {
                val u0 = (c.toFloat() / cols) * 2f - 1f
                val u1 = ((c + 1).toFloat() / cols) * 2f - 1f
                val p = Path().apply {
                    moveTo(vx + u0 * halfSpan0, y0)
                    lineTo(vx + u1 * halfSpan0, y0)
                    lineTo(vx + u1 * halfSpan1, y1)
                    lineTo(vx + u0 * halfSpan1, y1)
                    close()
                }
                drawPath(p, accent.copy(alpha = 0.08f + 0.14f * t1))
            }
        }
    }
    drawLine(accent.copy(alpha = 0.45f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 1.6f)
}

private fun DrawScope.drawKingSilhouette(w: Float, h: Float, accent: Color, angle: Float) {
    rotate(angle, pivot = Offset(w * 0.78f, h * 0.56f)) {
        val cx = w * 0.78f
        val base = h * 0.92f
        val scale = h * 0.75f
        val crown = Path().apply {
            moveTo(cx - scale * 0.28f, base)
            lineTo(cx + scale * 0.28f, base)
            lineTo(cx + scale * 0.22f, base - scale * 0.16f)
            lineTo(cx + scale * 0.34f, base - scale * 0.52f)
            lineTo(cx + scale * 0.15f, base - scale * 0.38f)
            lineTo(cx, base - scale * 0.66f)
            lineTo(cx - scale * 0.15f, base - scale * 0.38f)
            lineTo(cx - scale * 0.34f, base - scale * 0.52f)
            lineTo(cx - scale * 0.22f, base - scale * 0.16f)
            close()
        }
        drawPath(crown, accent.copy(alpha = 0.18f))
        drawPath(crown, accent.copy(alpha = 0.52f), style = Stroke(width = 2.2f))
        drawLine(accent.copy(alpha = 0.45f), Offset(cx, base - scale * 0.78f), Offset(cx, base - scale * 0.66f), 2.5f)
        drawLine(accent.copy(alpha = 0.45f), Offset(cx - scale * 0.06f, base - scale * 0.73f), Offset(cx + scale * 0.06f, base - scale * 0.73f), 2.5f)
    }
    drawLine(accent.copy(alpha = 0.14f), Offset(w * 0.05f, h * 0.85f), Offset(w * 0.56f, h * 0.85f), 1.5f)
}

private fun DrawScope.drawFacetedShards(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val count = density.coerceIn(4, 12) + 4
    for (i in 0 until count) {
        val x1 = rng.nextFloat() * w
        val y1 = rng.nextFloat() * h
        val x2 = x1 + (rng.nextFloat() - 0.5f) * w * 0.42f
        val y2 = y1 + (rng.nextFloat() - 0.5f) * h * 0.75f
        val x3 = x1 + (rng.nextFloat() - 0.5f) * w * 0.45f
        val y3 = y1 + (rng.nextFloat() - 0.5f) * h * 0.75f
        val p = Path().apply {
            moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close()
        }
        drawPath(p, accent.copy(alpha = 0.05f + rng.nextFloat() * 0.12f))
        drawPath(p, accent.copy(alpha = 0.22f), style = Stroke(width = 1.2f))
    }
}

private fun DrawScope.drawHexTunnel(w: Float, h: Float, accent: Color, density: Int) {
    val rings = density.coerceIn(3, 10)
    val cx = w * 0.74f
    val cy = h * 0.5f
    for (ring in 1..rings) {
        val r = (h * 0.18f) * ring * (1.25f / (rings * 0.28f))
        val p = Path()
        for (i in 0 until 6) {
            val a = i * PI / 3.0 + PI / 6.0
            val px = cx + r * cos(a).toFloat()
            val py = cy + r * sin(a).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        drawPath(p, accent.copy(alpha = (0.36f - ring * 0.028f).coerceAtLeast(0.08f)), style = Stroke(width = 1.6f))
    }
}

private fun DrawScope.drawOrigamiFolds(w: Float, h: Float, accent: Color, angle: Float, density: Int) {
    val bands = density.coerceIn(3, 9)
    for (i in 0 until bands) {
        val shift = (i.toFloat() / bands) * w * 1.1f
        val skew = (angle / 45f) * h * 0.65f
        val p = Path().apply {
            moveTo(shift - w * 0.25f, 0f)
            lineTo(shift + w * 0.18f + skew, 0f)
            lineTo(shift + w * 0.35f - skew, h)
            lineTo(shift - w * 0.1f, h)
            close()
        }
        drawPath(p, accent.copy(alpha = if (i % 2 == 0) 0.07f else 0.13f))
        drawLine(accent.copy(alpha = 0.28f), Offset(shift + w * 0.18f + skew, 0f), Offset(shift + w * 0.35f - skew, h), 1.3f)
    }
}

private fun DrawScope.drawOrbitRings(w: Float, h: Float, accent: Color, density: Int, angle: Float) {
    val cx = w * 0.72f
    val cy = h * 0.48f
    val count = density.coerceIn(2, 9)
    rotate(angle, pivot = Offset(cx, cy)) {
        for (i in 1..count) {
            val rx = w * (0.12f + i * 0.085f)
            val ry = h * (0.18f + i * 0.095f)
            drawOval(
                color = accent.copy(alpha = (0.38f - i * 0.03f).coerceAtLeast(0.10f)),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = if (i % 2 == 0) 1.8f else 1.1f),
            )
            if (i <= 4) {
                val dotAngle = i * 1.1
                drawCircle(
                    accent.copy(alpha = 0.78f),
                    radius = 4.2f,
                    center = Offset(cx + rx * cos(dotAngle).toFloat(), cy + ry * sin(dotAngle).toFloat()),
                )
            }
        }
    }
}

private fun DrawScope.drawHorizonMinimal(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val y = h * 0.66f
    drawLine(accent.copy(alpha = 0.55f), Offset(w * 0.08f, y), Offset(w * 0.92f, y), 1.8f, StrokeCap.Round)
    val lines = density.coerceIn(2, 9)
    for (i in 1..lines) {
        val gap = i * h * 0.045f
        drawLine(accent.copy(alpha = (0.28f - i * 0.025f).coerceAtLeast(0.05f)), Offset(w * 0.14f, y - gap), Offset(w * 0.86f, y - gap), 1f)
    }
    repeat(6) {
        drawCircle(accent.copy(alpha = 0.35f), radius = 2.4f, center = Offset(w * (0.62f + rng.nextFloat() * 0.3f), h * (0.2f + rng.nextFloat() * 0.35f)))
    }
}

private fun DrawScope.drawTopographyLines(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val waves = density.coerceIn(4, 10)
    val phase = rng.nextFloat() * 4f
    for (row in 0 until waves) {
        val baseY = (row + 1).toFloat() / (waves + 1) * h
        val path = Path()
        val steps = 20
        for (s in 0..steps) {
            val x = (s.toFloat() / steps) * w
            val dy = sin(x / (w * 0.16f) + row * 0.7f + phase) * (h * 0.065f)
            if (s == 0) path.moveTo(x, baseY + dy) else path.lineTo(x, baseY + dy)
        }
        drawPath(path, accent.copy(alpha = 0.18f + (row % 3) * 0.07f), style = Stroke(width = 1.5f))
    }
}

private fun DrawScope.drawQuiltedLuxury(w: Float, h: Float, accent: Color, density: Int) {
    val cell = w / density.coerceIn(4, 10)
    var x = -cell
    while (x <= w + cell) {
        var y = -cell
        while (y <= h + cell) {
            drawLine(accent.copy(alpha = 0.2f), Offset(x, y), Offset(x + cell, y + cell), 1.2f)
            drawLine(accent.copy(alpha = 0.2f), Offset(x + cell, y), Offset(x, y + cell), 1.2f)
            drawCircle(accent.copy(alpha = 0.55f), radius = 2.5f, center = Offset(x + cell / 2f, y + cell / 2f))
            y += cell
        }
        x += cell
    }
}

private fun DrawScope.drawArtDecoFan(w: Float, h: Float, accent: Color, density: Int) {
    val cx = w * 0.72f
    val cy = h * 0.92f
    val rays = density.coerceIn(5, 11) * 2
    for (i in 0..rays) {
        val ang = PI + (i.toDouble() / rays) * PI
        val ex = cx + w * 0.75f * cos(ang).toFloat()
        val ey = cy + h * 1.1f * sin(ang).toFloat()
        drawLine(accent.copy(alpha = 0.24f), Offset(cx, cy), Offset(ex, ey), 1.5f)
    }
    for (rIdx in 1..4) {
        val rad = h * 0.24f * rIdx
        drawCircle(accent.copy(alpha = 0.28f), radius = rad, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    }
}

private fun DrawScope.drawMarbleVeins(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val veins = density.coerceIn(4, 10)
    for (i in 0 until veins) {
        val p = Path()
        val startY = rng.nextFloat() * h
        p.moveTo(0f, startY)
        p.cubicTo(
            w * 0.28f, startY + (rng.nextFloat() - 0.5f) * h * 0.8f,
            w * 0.65f, startY + (rng.nextFloat() - 0.5f) * h * 0.8f,
            w, rng.nextFloat() * h,
        )
        drawPath(p, accent.copy(alpha = 0.14f + (i % 3) * 0.08f), style = Stroke(width = if (i % 3 == 0) 2.4f else 1.1f))
    }
}

private fun DrawScope.drawNeonSynthGrid(w: Float, h: Float, accent: Color, density: Int) {
    val sunCenter = Offset(w * 0.72f, h * 0.44f)
    drawCircle(
        brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.65f), Color.Transparent)),
        radius = h * 0.34f,
        center = sunCenter,
    )
    val horizon = h * 0.55f
    drawLine(accent.copy(alpha = 0.8f), Offset(0f, horizon), Offset(w, horizon), 2f)
    val rays = density.coerceIn(5, 11)
    for (i in -rays..rays) {
        val bx = w * 0.55f + i * (w / rays) * 1.4f
        drawLine(accent.copy(alpha = 0.25f), Offset(w * 0.55f + i * (w * 0.03f), horizon), Offset(bx, h), 1.3f)
    }
    for (r in 1..4) {
        val ry = horizon + (r * r / 16f) * (h - horizon)
        drawLine(accent.copy(alpha = 0.28f), Offset(0f, ry), Offset(w, ry), 1.2f)
    }
}

private fun DrawScope.drawAuroraCurtains(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val bands = density.coerceIn(3, 8)
    for (i in 0 until bands) {
        val y0 = h * (0.15f + i * 0.11f)
        val p = Path().apply {
            moveTo(0f, y0)
            cubicTo(w * 0.35f, y0 - h * 0.25f, w * 0.68f, y0 + h * 0.28f, w, y0 - h * 0.08f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            p,
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.14f), Color.Transparent), y0 - h * 0.2f, h),
        )
    }
    repeat(14) {
        drawCircle(Color.White.copy(alpha = 0.45f), radius = 1.4f + rng.nextFloat() * 1.2f, center = Offset(rng.nextFloat() * w, rng.nextFloat() * h * 0.55f))
    }
}

private fun DrawScope.drawMountainRidge(w: Float, h: Float, accent: Color, darkCol: Color, density: Int, rng: Random) {
    drawCircle(accent.copy(alpha = 0.72f), radius = h * 0.14f, center = Offset(w * 0.78f, h * 0.28f))
    repeat(12) {
        drawCircle(Color.White.copy(alpha = 0.45f), radius = 1.3f, center = Offset(rng.nextFloat() * w, rng.nextFloat() * h * 0.45f))
    }
    for (layer in 0 until 3) {
        val p = Path().apply { moveTo(0f, h) }
        val base = h * (0.45f + layer * 0.15f)
        val peaks = density.coerceIn(4, 9) + layer
        for (i in 0..peaks) {
            val px = (i.toFloat() / peaks) * w
            val py = base - (if (i % 2 == 1) rng.nextFloat() * h * 0.24f else rng.nextFloat() * h * 0.05f)
            p.lineTo(px, py)
        }
        p.lineTo(w, h); p.close()
        drawPath(p, if (layer == 2) darkCol.copy(alpha = 0.85f) else accent.copy(alpha = 0.12f + layer * 0.08f))
    }
}

private fun DrawScope.drawOceanMoonpath(w: Float, h: Float, accent: Color, darkCol: Color, density: Int) {
    val mx = w * 0.72f
    val horizon = h * 0.52f
    drawCircle(accent.copy(alpha = 0.82f), radius = h * 0.15f, center = Offset(mx, h * 0.28f))
    drawRect(darkCol.copy(alpha = 0.55f), topLeft = Offset(0f, horizon), size = Size(w, h - horizon))
    drawLine(accent.copy(alpha = 0.45f), Offset(0f, horizon), Offset(w, horizon), 1.4f)
    val ripples = density.coerceIn(4, 10)
    for (i in 1..ripples) {
        val ry = horizon + (i.toFloat() / (ripples + 1)) * (h - horizon)
        val hw = w * (0.04f + i * 0.025f)
        drawLine(accent.copy(alpha = (0.65f - i * 0.04f).coerceAtLeast(0.15f)), Offset(mx - hw, ry), Offset(mx + hw, ry), 2.2f, StrokeCap.Round)
    }
}

private fun DrawScope.drawGalaxyNebula(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val cx = w * 0.70f
    val cy = h * 0.48f
    for (arm in 0..2) {
        val p = Path()
        for (step in 0..28) {
            val t = step / 28f
            val ang = arm * 2.1 + t * 5.2
            val rad = t * w * 0.42f
            val px = cx + rad * cos(ang).toFloat()
            val py = cy + rad * sin(ang).toFloat() * 0.58f
            if (step == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        drawPath(p, accent.copy(alpha = 0.24f), style = Stroke(width = 6f, cap = StrokeCap.Round))
    }
    repeat(density.coerceIn(4, 10) * 4) {
        drawCircle(
            Color.White.copy(alpha = 0.35f + rng.nextFloat() * 0.55f),
            radius = 1f + rng.nextFloat() * 1.8f,
            center = Offset(rng.nextFloat() * w, rng.nextFloat() * h),
        )
    }
}

private fun DrawScope.drawCyberSkyline(w: Float, h: Float, accent: Color, darkCol: Color, density: Int, rng: Random) {
    val buildings = density.coerceIn(6, 12) + 4
    val bw = w / buildings
    for (i in 0 until buildings) {
        val bh = h * (0.28f + rng.nextFloat() * 0.54f)
        val bx = i * bw
        val by = h - bh
        drawRect(darkCol.copy(alpha = 0.88f), Offset(bx + 2f, by), Size(bw - 4f, bh))
        drawLine(accent.copy(alpha = 0.42f), Offset(bx + 2f, by), Offset(bx + bw - 2f, by), 1.6f)
        var wy = by + 10f
        while (wy < h - 8f) {
            if (rng.nextFloat() > 0.38f) {
                drawRect(accent.copy(alpha = 0.45f), Offset(bx + bw * 0.28f, wy), Size(bw * 0.44f, 4f))
            }
            wy += 11f
        }
    }
}

private fun DrawScope.drawBrushStainedGlass(w: Float, h: Float, accent: Color, density: Int, rng: Random) {
    val strokes = density.coerceIn(4, 10)
    for (i in 0 until strokes) {
        val y = (i.toFloat() / strokes) * h + (rng.nextFloat() - 0.5f) * 16f
        drawLine(
            accent.copy(alpha = 0.14f + rng.nextFloat() * 0.16f),
            Offset(rng.nextFloat() * w * 0.4f, y),
            Offset(w * (0.55f + rng.nextFloat() * 0.45f), y + (rng.nextFloat() - 0.5f) * 30f),
            strokeWidth = 6f + rng.nextFloat() * 14f,
            cap = StrokeCap.Round,
        )
    }
}
