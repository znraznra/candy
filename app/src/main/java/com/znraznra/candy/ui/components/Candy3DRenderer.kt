package com.znraznra.candy.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.znraznra.candy.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CandyFlavor(val id: Int, val label: String, val primaryColor: Color) {
    CHERRY_BEAN(1, "Cherry Bean", CandyCherry),
    TANGERINE_DROP(2, "Tangerine Drop", CandyTangerine),
    LEMON_DROP(3, "Lemon Drop", CandyLemon),
    MINT_PILLOW(4, "Mint Caramel", CandyMint),
    GRAPE_CLUSTER(5, "Grape Cluster", CandyGrape),
    BLUEBERRY_BONBON(6, "Blueberry Bonbon", CandyBlueberry),
    CANDY_CORN(7, "Candy Corn", CandyCornOrange),
    LICORICE_COIL(8, "Licorice Coil", CandyLicorice),
    PEACH_HEART(9, "Peach Heart", CandyPeach),
    SWIRL_TAFFY(10, "Swirl Taffy", CandyStrawberry);

    companion object {
        fun fromId(id: Int): CandyFlavor = entries.firstOrNull { it.id == id } ?: CHERRY_BEAN
    }
}

enum class SpecialPower {
    NONE,
    STRIPED_H,
    STRIPED_V,
    WRAPPED_BOMB,
    RAINBOW_TRUFFLE
}

fun DrawScope.draw3DCandyPiece(
    flavor: CandyFlavor,
    power: SpecialPower,
    cx: Float,
    cy: Float,
    cellSize: Float,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    zLift: Float = 0f,
    isSelected: Boolean = false,
    pulsePhase: Float = 0f,
    colorBlindMode: Boolean = false,
    highContrastOutlines: Boolean = false
) {
    val baseSize = cellSize * 0.80f
    val liftY = -zLift * cellSize * 0.10f
    val selectedScale = if (isSelected) 1.07f + sin(pulsePhase * 2f * PI.toFloat()) * 0.03f else 1f

    // Selection glow aura beneath candy
    if (isSelected) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(cx, cy + liftY),
                radius = baseSize * 0.72f
            ),
            radius = baseSize * 0.72f,
            center = Offset(cx, cy + liftY)
        )
    }

    withTransform({
        translate(cx, cy + liftY)
        scale(scaleX * selectedScale, scaleY * selectedScale, pivot = Offset.Zero)
    }) {
        if (highContrastOutlines) {
            drawCircle(
                color = Color.White.copy(alpha = 0.88f),
                radius = baseSize * 0.49f,
                center = Offset.Zero,
                style = Stroke(width = (baseSize * 0.06f).coerceAtLeast(2f))
            )
        }

        if (power == SpecialPower.RAINBOW_TRUFFLE) {
            drawRainbowSprinkleTruffle(baseSize, zLift)
            return@withTransform
        }

        // Wrapped bomb aura behind candy
        if (power == SpecialPower.WRAPPED_BOMB) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.75f), Color.Transparent),
                    center = Offset.Zero,
                    radius = baseSize * 0.75f
                ),
                radius = baseSize * 0.75f,
                center = Offset.Zero
            )
        }

        when (flavor) {
            CandyFlavor.CHERRY_BEAN -> draw3DJellyBean(baseSize, zLift)
            CandyFlavor.TANGERINE_DROP -> draw3DTangerineDrop(baseSize, zLift)
            CandyFlavor.LEMON_DROP -> draw3DLemonDrop(baseSize, zLift)
            CandyFlavor.MINT_PILLOW -> draw3DMintPillow(baseSize, zLift)
            CandyFlavor.GRAPE_CLUSTER -> draw3DGrapeCluster(baseSize, zLift)
            CandyFlavor.BLUEBERRY_BONBON -> draw3DBlueberryBonbon(baseSize, zLift)
            CandyFlavor.CANDY_CORN -> draw3DCandyCorn(baseSize, zLift)
            CandyFlavor.LICORICE_COIL -> draw3DLicoriceCoil(baseSize, zLift)
            CandyFlavor.PEACH_HEART -> draw3DPeachHeart(baseSize, zLift)
            CandyFlavor.SWIRL_TAFFY -> draw3DSwirlTaffy(baseSize, zLift)
        }

        when (power) {
            SpecialPower.STRIPED_H -> drawStripedOverlay(baseSize, horizontal = true)
            SpecialPower.STRIPED_V -> drawStripedOverlay(baseSize, horizontal = false)
            SpecialPower.WRAPPED_BOMB -> drawWrappedWrapperOverlay(baseSize)
            else -> Unit
        }

        if (colorBlindMode) {
            drawColorBlindMark(flavor, baseSize)
        }
    }
}

private fun DrawScope.drawColorBlindMark(flavor: CandyFlavor, s: Float) {
    val r = s * 0.17f
    val outlineColor = Color(0xFF1A1025)
    val fillColor = Color.White
    val strokeW = (s * 0.055f).coerceAtLeast(2f)

    // Backing disc for crisp symbol legibility on top of any candy shading
    drawCircle(
        color = outlineColor.copy(alpha = 0.65f),
        radius = r * 1.25f,
        center = Offset.Zero
    )

    when (flavor) {
        CandyFlavor.CHERRY_BEAN -> {
            // Triangle
            val p = Path().apply {
                moveTo(0f, -r)
                lineTo(r * 0.9f, r * 0.8f)
                lineTo(-r * 0.9f, r * 0.8f)
                close()
            }
            drawPath(p, fillColor)
        }
        CandyFlavor.TANGERINE_DROP -> {
            // Diamond
            val p = Path().apply {
                moveTo(0f, -r)
                lineTo(r, 0f)
                lineTo(0f, r)
                lineTo(-r, 0f)
                close()
            }
            drawPath(p, fillColor)
        }
        CandyFlavor.LEMON_DROP -> {
            // 4-point Star
            drawSugarStar(Offset.Zero, r * 1.15f, fillColor)
        }
        CandyFlavor.MINT_PILLOW -> {
            // Square
            drawRect(fillColor, topLeft = Offset(-r * 0.72f, -r * 0.72f), size = Size(r * 1.44f, r * 1.44f))
        }
        CandyFlavor.GRAPE_CLUSTER -> {
            // 3 Dots triangle
            drawCircle(fillColor, r * 0.34f, Offset(0f, -r * 0.52f))
            drawCircle(fillColor, r * 0.34f, Offset(-r * 0.52f, r * 0.42f))
            drawCircle(fillColor, r * 0.34f, Offset(r * 0.52f, r * 0.42f))
        }
        CandyFlavor.BLUEBERRY_BONBON -> {
            // Hollow Ring
            drawCircle(fillColor, r * 0.75f, Offset.Zero, style = Stroke(width = strokeW))
        }
        CandyFlavor.CANDY_CORN -> {
            // Chevron / V
            val p = Path().apply {
                moveTo(-r * 0.8f, -r * 0.4f)
                lineTo(0f, r * 0.65f)
                lineTo(r * 0.8f, -r * 0.4f)
            }
            drawPath(p, fillColor, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        CandyFlavor.LICORICE_COIL -> {
            // Horizontal Bars
            drawLine(fillColor, Offset(-r * 0.75f, -r * 0.35f), Offset(r * 0.75f, -r * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fillColor, Offset(-r * 0.75f, r * 0.35f), Offset(r * 0.75f, r * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
        CandyFlavor.PEACH_HEART -> {
            // Plus Sign
            drawLine(fillColor, Offset(-r * 0.75f, 0f), Offset(r * 0.75f, 0f), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fillColor, Offset(0f, -r * 0.75f), Offset(0f, r * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
        CandyFlavor.SWIRL_TAFFY -> {
            // X Cross
            drawLine(fillColor, Offset(-r * 0.65f, -r * 0.65f), Offset(r * 0.65f, r * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fillColor, Offset(r * 0.65f, -r * 0.65f), Offset(-r * 0.65f, r * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.draw3DJellyBean(s: Float, zLift: Float) {
    val r = s * 0.44f
    val shadowOffset = s * (0.08f + zLift * 0.06f)

    rotate(-32f, pivot = Offset.Zero) {
        val beanPath = Path().apply {
            moveTo(-r * 0.92f, -r * 0.10f)
            cubicTo(-r * 0.95f, -r * 0.68f, r * 0.12f, -r * 0.72f, r * 0.88f, -r * 0.18f)
            cubicTo(r * 1.06f, r * 0.14f, r * 0.76f, r * 0.54f, r * 0.28f, r * 0.42f)
            cubicTo(-r * 0.08f, r * 0.30f, -r * 0.30f, r * 0.38f, -r * 0.66f, r * 0.42f)
            cubicTo(-r * 0.95f, r * 0.44f, -r * 0.95f, r * 0.12f, -r * 0.92f, -r * 0.10f)
            close()
        }
        // Contact shadow
        withTransform({ translate(shadowOffset * 0.5f, shadowOffset) }) {
            drawPath(beanPath, color = Color.Black.copy(alpha = 0.32f))
        }
        // 3D thick syrup base extrusion
        withTransform({ translate(0f, s * 0.055f) }) {
            drawPath(beanPath, color = Color(0xFF7A0019))
        }
        // Volumetric jelly body
        drawPath(
            path = beanPath,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF6E8A), CandyCherry, Color(0xFF9B0020)),
                center = Offset(-r * 0.25f, -r * 0.22f),
                radius = r * 1.45f
            )
        )
        // Glossy top-left arc
        drawLine(
            color = Color.White.copy(alpha = 0.75f),
            start = Offset(-r * 0.52f, -r * 0.28f),
            end = Offset(r * 0.28f, -r * 0.30f),
            strokeWidth = s * 0.085f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = s * 0.045f,
            center = Offset(r * 0.48f, -r * 0.20f)
        )
    }
}

private fun DrawScope.draw3DTangerineDrop(s: Float, zLift: Float) {
    val w = s * 0.76f
    val h = s * 0.94f
    val shadowY = s * (0.08f + zLift * 0.06f)

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.30f),
        topLeft = Offset(-w / 2f + shadowY * 0.3f, -h / 2f + shadowY),
        size = Size(w, h)
    )
    // Extruded dark rim
    drawOval(
        color = Color(0xFFAC3E00),
        topLeft = Offset(-w / 2f, -h / 2f + s * 0.055f),
        size = Size(w, h)
    )
    // Outer translucent ring
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFCA62), CandyTangerine, Color(0xFFD84B00)),
            center = Offset(-w * 0.18f, -h * 0.22f),
            radius = h * 0.75f
        ),
        topLeft = Offset(-w / 2f, -h / 2f),
        size = Size(w, h)
    )
    // Inner recessed lozenge dish
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFD94A00), Color(0xFFFFAA33)),
            start = Offset(0f, -h * 0.3f),
            end = Offset(0f, h * 0.3f)
        ),
        topLeft = Offset(-w * 0.30f, -h * 0.30f),
        size = Size(w * 0.60f, h * 0.60f)
    )
    // Specular glare
    drawArc(
        color = Color.White.copy(alpha = 0.72f),
        startAngle = 200f,
        sweepAngle = 95f,
        useCenter = false,
        topLeft = Offset(-w * 0.38f, -h * 0.42f),
        size = Size(w * 0.76f, h * 0.55f),
        style = Stroke(width = s * 0.065f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.draw3DLemonDrop(s: Float, zLift: Float) {
    val r = s * 0.45f
    val shadowY = s * (0.08f + zLift * 0.06f)
    val dropPath = Path().apply {
        moveTo(0f, -r * 1.05f)
        cubicTo(r * 0.45f, -r * 0.55f, r * 0.96f, r * 0.10f, r * 0.85f, r * 0.52f)
        cubicTo(r * 0.70f, r * 0.98f, -r * 0.70f, r * 0.98f, -r * 0.85f, r * 0.52f)
        cubicTo(-r * 0.96f, r * 0.10f, -r * 0.45f, -r * 0.55f, 0f, -r * 1.05f)
        close()
    }
    withTransform({ translate(shadowY * 0.3f, shadowY) }) {
        drawPath(dropPath, color = Color.Black.copy(alpha = 0.30f))
    }
    withTransform({ translate(0f, s * 0.055f) }) {
        drawPath(dropPath, color = Color(0xFFB37A00))
    }
    drawPath(
        path = dropPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFB3), CandyLemon, Color(0xFFF5A600)),
            center = Offset(-r * 0.25f, -r * 0.15f),
            radius = r * 1.35f
        )
    )
    // Raised inner dome
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.6f), Color(0xFFFFEE58).copy(alpha = 0.1f)),
            center = Offset(-r * 0.2f, r * 0.05f),
            radius = r * 0.45f
        ),
        radius = r * 0.45f,
        center = Offset(-r * 0.08f, r * 0.20f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = s * 0.055f,
        center = Offset(-r * 0.22f, -r * 0.18f)
    )
}

private fun DrawScope.draw3DMintPillow(s: Float, zLift: Float) {
    val r = s * 0.43f
    val shadowY = s * (0.08f + zLift * 0.06f)
    val pillowPath = Path().apply {
        moveTo(-r * 0.92f, -r * 0.85f)
        quadraticTo(0f, -r * 0.72f, r * 0.92f, -r * 0.85f)
        quadraticTo(r * 0.78f, 0f, r * 0.92f, r * 0.85f)
        quadraticTo(0f, r * 0.72f, -r * 0.92f, r * 0.85f)
        quadraticTo(-r * 0.78f, 0f, -r * 0.92f, -r * 0.85f)
        close()
    }
    withTransform({ translate(shadowY * 0.3f, shadowY) }) {
        drawPath(pillowPath, color = Color.Black.copy(alpha = 0.30f))
    }
    withTransform({ translate(0f, s * 0.06f) }) {
        drawPath(pillowPath, color = Color(0xFF006E27))
    }
    drawPath(
        path = pillowPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF9BFFB8), CandyMint, Color(0xFF009B3A)),
            center = Offset(-r * 0.25f, -r * 0.25f),
            radius = r * 1.55f
        )
    )
    // Glossy pillow sheen
    drawRoundRect(
        color = Color.White.copy(alpha = 0.58f),
        topLeft = Offset(-r * 0.52f, -r * 0.52f),
        size = Size(r * 0.70f, r * 0.24f),
        cornerRadius = CornerRadius(r * 0.15f, r * 0.15f)
    )
}

private fun DrawScope.draw3DGrapeCluster(s: Float, zLift: Float) {
    val outerDist = s * 0.25f
    val lobeR = s * 0.205f
    val shadowY = s * (0.08f + zLift * 0.06f)

    // Cluster contact shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.30f),
        radius = s * 0.44f,
        center = Offset(shadowY * 0.3f, shadowY)
    )

    // 6 outer grape lobes + 1 center lobe
    for (i in 0 until 6) {
        val angle = (i * 60f - 90f) * (PI / 180f).toFloat()
        val lx = cos(angle) * outerDist
        val ly = sin(angle) * outerDist
        drawCircle(
            color = Color(0xFF56009E),
            radius = lobeR,
            center = Offset(lx, ly + s * 0.04f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE8A6FF), CandyGrape, Color(0xFF6E00B8)),
                center = Offset(lx - lobeR * 0.28f, ly - lobeR * 0.28f),
                radius = lobeR * 1.35f
            ),
            radius = lobeR,
            center = Offset(lx, ly)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = lobeR * 0.24f,
            center = Offset(lx - lobeR * 0.32f, ly - lobeR * 0.32f)
        )
    }

    // Center raised lobe
    val cR = lobeR * 1.08f
    drawCircle(color = Color(0xFF56009E), radius = cR, center = Offset(0f, s * 0.04f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF3C6FF), CandyGrape, Color(0xFF7B00CC)),
            center = Offset(-cR * 0.28f, -cR * 0.28f),
            radius = cR * 1.35f
        ),
        radius = cR,
        center = Offset.Zero
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = cR * 0.28f,
        center = Offset(-cR * 0.30f, -cR * 0.30f)
    )
}

private fun DrawScope.draw3DBlueberryBonbon(s: Float, zLift: Float) {
    val r = s * 0.44f
    val shadowY = s * (0.08f + zLift * 0.06f)

    drawCircle(
        color = Color.Black.copy(alpha = 0.32f),
        radius = r,
        center = Offset(shadowY * 0.3f, shadowY)
    )
    drawCircle(
        color = Color(0xFF003B8E),
        radius = r,
        center = Offset(0f, s * 0.055f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF8CD3FF), CandyBlueberry, Color(0xFF0047AB)),
            center = Offset(-r * 0.30f, -r * 0.30f),
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset.Zero
    )
    // Equatorial candy mold seam (like the blue spherical candy in reference!)
    drawLine(
        color = Color(0xFF90D5FF).copy(alpha = 0.55f),
        start = Offset(-r * 0.96f, r * 0.04f),
        end = Offset(r * 0.96f, r * 0.04f),
        strokeWidth = s * 0.055f,
        cap = StrokeCap.Round
    )
    // Glossy dome highlight
    drawOval(
        color = Color.White.copy(alpha = 0.78f),
        topLeft = Offset(-r * 0.50f, -r * 0.66f),
        size = Size(r * 0.62f, r * 0.32f)
    )
}

private fun DrawScope.draw3DCandyCorn(s: Float, zLift: Float) {
    val r = s * 0.46f
    val shadowY = s * (0.08f + zLift * 0.06f)

    rotate(16f, pivot = Offset.Zero) {
        val cornPath = Path().apply {
            moveTo(0f, -r * 0.98f)
            cubicTo(r * 0.24f, -r * 0.98f, r * 0.85f, r * 0.52f, r * 0.82f, r * 0.74f)
            cubicTo(r * 0.78f, r * 0.96f, -r * 0.78f, r * 0.96f, -r * 0.82f, r * 0.74f)
            cubicTo(-r * 0.85f, r * 0.52f, -r * 0.24f, -r * 0.98f, 0f, -r * 0.98f)
            close()
        }
        withTransform({ translate(shadowY * 0.3f, shadowY) }) {
            drawPath(cornPath, color = Color.Black.copy(alpha = 0.30f))
        }
        withTransform({ translate(0f, s * 0.055f) }) {
            drawPath(cornPath, color = Color(0xFFA64B00))
        }
        clipPath(cornPath) {
            // Golden yellow base
            drawRect(
                color = Color(0xFFFFD819),
                topLeft = Offset(-r, r * 0.28f),
                size = Size(r * 2f, r * 0.8f)
            )
            // Tangerine middle band
            drawRect(
                color = Color(0xFFFF7A00),
                topLeft = Offset(-r, -r * 0.34f),
                size = Size(r * 2f, r * 0.65f)
            )
            // Creamy white tip
            drawRect(
                color = Color(0xFFFFFBF2),
                topLeft = Offset(-r, -r * 1.1f),
                size = Size(r * 2f, r * 0.78f)
            )
            // 3D cylindrical side shading overlay
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.22f)
                    )
                ),
                topLeft = Offset(-r, -r),
                size = Size(r * 2f, r * 2f)
            )
        }
        // Specular highlight
        drawLine(
            color = Color.White.copy(alpha = 0.78f),
            start = Offset(-r * 0.22f, -r * 0.45f),
            end = Offset(-r * 0.42f, r * 0.48f),
            strokeWidth = s * 0.075f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.draw3DLicoriceCoil(s: Float, zLift: Float) {
    val r = s * 0.44f
    val shadowY = s * (0.08f + zLift * 0.06f)

    drawCircle(
        color = Color.Black.copy(alpha = 0.35f),
        radius = r,
        center = Offset(shadowY * 0.3f, shadowY)
    )
    drawCircle(color = Color(0xFF0C0D12), radius = r, center = Offset(0f, s * 0.055f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF454A5C), Color(0xFF21242E), Color(0xFF0E1017)),
            center = Offset(-r * 0.25f, -r * 0.25f),
            radius = r * 1.35f
        ),
        radius = r,
        center = Offset.Zero
    )
    // Coiled spiral ridges
    drawCircle(
        color = Color(0xFF0A0B10),
        radius = r * 0.70f,
        center = Offset.Zero,
        style = Stroke(width = s * 0.045f)
    )
    drawCircle(
        color = Color(0xFF0A0B10),
        radius = r * 0.40f,
        center = Offset.Zero,
        style = Stroke(width = s * 0.045f)
    )
    drawCircle(
        color = Color(0xFF5D6378).copy(alpha = 0.75f),
        radius = r * 0.16f,
        center = Offset.Zero
    )
    // Glossy licorice shine arc
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 195f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(-r * 0.78f, -r * 0.78f),
        size = Size(r * 1.56f, r * 1.56f),
        style = Stroke(width = s * 0.07f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.draw3DPeachHeart(s: Float, zLift: Float) {
    val r = s * 0.44f
    val shadowY = s * (0.08f + zLift * 0.06f)

    val heartPath = Path().apply {
        moveTo(0f, r * 0.90f)
        cubicTo(-r * 1.15f, r * 0.20f, -r * 1.05f, -r * 0.85f, 0f, -r * 0.35f)
        cubicTo(r * 1.05f, -r * 0.85f, r * 1.15f, r * 0.20f, 0f, r * 0.90f)
        close()
    }
    withTransform({ translate(shadowY * 0.3f, shadowY) }) {
        drawPath(heartPath, color = Color.Black.copy(alpha = 0.28f))
    }
    withTransform({ translate(0f, s * 0.055f) }) {
        drawPath(heartPath, color = Color(0xFFB33259))
    }
    drawPath(
        path = heartPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFC1D1), CandyPeach, Color(0xFFE04875)),
            center = Offset(-r * 0.25f, -r * 0.20f),
            radius = r * 1.4f
        )
    )
    // Sugar crystal dots + specular glint
    drawCircle(Color.White.copy(alpha = 0.82f), radius = s * 0.055f, center = Offset(-r * 0.38f, -r * 0.32f))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = s * 0.025f, center = Offset(r * 0.26f, -r * 0.12f))
    drawCircle(Color.White.copy(alpha = 0.60f), radius = s * 0.022f, center = Offset(-r * 0.10f, r * 0.22f))
}

private fun DrawScope.draw3DSwirlTaffy(s: Float, zLift: Float) {
    val r = s * 0.38f
    val shadowY = s * (0.08f + zLift * 0.06f)

    rotate(-20f, pivot = Offset.Zero) {
        // Twisted cellophane wrapper ears
        val leftEar = Path().apply {
            moveTo(-r * 0.72f, 0f)
            lineTo(-r * 1.24f, -r * 0.48f)
            lineTo(-r * 1.12f, 0f)
            lineTo(-r * 1.24f, r * 0.48f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(r * 0.72f, 0f)
            lineTo(r * 1.24f, -r * 0.48f)
            lineTo(r * 1.12f, 0f)
            lineTo(r * 1.24f, r * 0.48f)
            close()
        }
        drawPath(leftEar, color = Color(0xFFFFD8E6))
        drawPath(rightEar, color = Color(0xFFFFD8E6))

        // Shadow & extruded center disc
        drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = r, center = Offset(0f, shadowY))
        drawCircle(color = Color(0xFFA0113B), radius = r, center = Offset(0f, s * 0.055f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9DB8), CandyStrawberry, Color(0xFFC2185B)),
                center = Offset(-r * 0.25f, -r * 0.25f),
                radius = r * 1.35f
            ),
            radius = r,
            center = Offset.Zero
        )
        // Pinwheel swirl ribbons
        for (i in 0 until 3) {
            drawArc(
                color = Color.White.copy(alpha = 0.88f),
                startAngle = i * 120f,
                sweepAngle = 58f,
                useCenter = true,
                topLeft = Offset(-r * 0.85f, -r * 0.85f),
                size = Size(r * 1.7f, r * 1.7f)
            )
        }
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.25f, center = Offset.Zero)
    }
}

private fun DrawScope.drawStripedOverlay(s: Float, horizontal: Boolean) {
    val r = s * 0.40f
    val path = Path().apply {
        addOval(Rect(-r, -r, r, r))
    }
    clipPath(path) {
        if (horizontal) {
            for (i in -2..2 step 2) {
                drawRect(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(-r, i * r * 0.30f - r * 0.11f),
                    size = Size(r * 2f, r * 0.22f)
                )
            }
        } else {
            for (i in -2..2 step 2) {
                drawRect(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(i * r * 0.30f - r * 0.11f, -r),
                    size = Size(r * 0.22f, r * 2f)
                )
            }
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = r * 1.02f,
        center = Offset.Zero,
        style = Stroke(width = s * 0.045f)
    )
}

private fun DrawScope.drawWrappedWrapperOverlay(s: Float) {
    val half = s * 0.47f
    drawRoundRect(
        color = Color(0xFFFFF176).copy(alpha = 0.85f),
        topLeft = Offset(-half, -half),
        size = Size(half * 2f, half * 2f),
        cornerRadius = CornerRadius(s * 0.14f, s * 0.14f),
        style = Stroke(width = s * 0.06f)
    )
}

private fun DrawScope.drawRainbowSprinkleTruffle(s: Float, zLift: Float) {
    val r = s * 0.46f
    val shadowY = s * (0.09f + zLift * 0.06f)

    // Rainbow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFEB3B).copy(alpha = 0.65f), Color.Transparent),
            center = Offset.Zero,
            radius = r * 1.45f
        ),
        radius = r * 1.45f,
        center = Offset.Zero
    )
    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = r, center = Offset(0f, shadowY))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF7B4A32), Color(0xFF472515), Color(0xFF281208)),
            center = Offset(-r * 0.28f, -r * 0.28f),
            radius = r * 1.35f
        ),
        radius = r,
        center = Offset.Zero
    )
    val sprinkleColors = listOf(
        Color(0xFFFF4081), Color(0xFF00E5FF), Color(0xFFFFEA00),
        Color(0xFF69F0AE), Color(0xFFFF9100), Color.White
    )
    for (i in 0 until 12) {
        val angle = i * 30f * (PI / 180f).toFloat()
        val dist = if (i % 2 == 0) r * 0.56f else r * 0.30f
        drawCircle(
            color = sprinkleColors[i % sprinkleColors.size],
            radius = s * 0.052f,
            center = Offset(cos(angle) * dist, sin(angle) * dist)
        )
    }
}

// --- Scenic 3D Pastries for Cozy Candy Parlor Backdrop ---

fun DrawScope.draw3DFrostedDonut(center: Offset, radius: Float, icingColor: Color) {
    withTransform({ translate(center.x, center.y) }) {
        drawCircle(color = Color.Black.copy(alpha = 0.16f), radius = radius, center = Offset(4f, 8f))
        // Golden baked dough ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD599), Color(0xFFD98A3C)),
                center = Offset(-radius * 0.2f, -radius * 0.2f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = Offset.Zero
        )
        // Glossy frosting coat
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), icingColor),
                center = Offset(-radius * 0.25f, -radius * 0.25f),
                radius = radius * 1.1f
            ),
            radius = radius * 0.86f,
            center = Offset(0f, -radius * 0.05f)
        )
        // Sprinkles
        val spr = listOf(Color.White, Color(0xFFFFF176), Color(0xFF80DEEA), Color(0xFFFF8A80))
        for (i in 0 until 6) {
            val a = i * 60f * (PI / 180f).toFloat()
            drawCircle(spr[i % spr.size], radius * 0.09f, Offset(cos(a) * radius * 0.58f, sin(a) * radius * 0.58f))
        }
        // Center hole
        drawCircle(color = Color(0xFFD8A0D8).copy(alpha = 0.35f), radius = radius * 0.30f, center = Offset.Zero)
    }
}

fun DrawScope.draw3DPastelMacaron(center: Offset, width: Float, shellColor: Color, creamColor: Color) {
    val h = width * 0.64f
    withTransform({
        translate(center.x, center.y)
        rotate(-12f)
    }) {
        drawOval(Color.Black.copy(alpha = 0.15f), Offset(-width / 2f + 4f, -h / 2f + 8f), Size(width, h))
        // Bottom shell
        drawRoundRect(
            color = shellColor.copy(alpha = 0.9f),
            topLeft = Offset(-width * 0.48f, h * 0.08f),
            size = Size(width * 0.96f, h * 0.38f),
            cornerRadius = CornerRadius(h * 0.25f, h * 0.25f)
        )
        // Creamy filling
        drawRoundRect(
            color = creamColor,
            topLeft = Offset(-width * 0.50f, -h * 0.06f),
            size = Size(width, h * 0.22f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
        )
        // Top domed shell
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), shellColor)),
            topLeft = Offset(-width * 0.48f, -h * 0.46f),
            size = Size(width * 0.96f, h * 0.44f),
            cornerRadius = CornerRadius(h * 0.35f, h * 0.35f)
        )
    }
}

fun DrawScope.draw3DGiantLollipop(center: Offset, radius: Float, stripeColor: Color) {
    withTransform({ translate(center.x, center.y) }) {
        // White paper stick
        drawLine(
            color = Color(0xFFFFFBF7),
            start = Offset(0f, radius * 0.5f),
            end = Offset(0f, radius * 2.5f),
            strokeWidth = radius * 0.24f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.Black.copy(alpha = 0.15f), radius, Offset(3f, 6f))
        drawCircle(Color.White, radius, Offset.Zero)
        for (i in 0 until 4) {
            drawArc(
                color = stripeColor,
                startAngle = i * 90f,
                sweepAngle = 45f,
                useCenter = true,
                topLeft = Offset(-radius * 0.94f, -radius * 0.94f),
                size = Size(radius * 1.88f, radius * 1.88f)
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(-radius * 0.3f, -radius * 0.3f),
                radius = radius * 0.8f
            ),
            radius = radius,
            center = Offset.Zero
        )
    }
}

fun DrawScope.drawSugarStar(center: Offset, radius: Float, color: Color) {
    val star = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) radius else radius * 0.46f
            val angle = (i * 36f - 90f) * (PI / 180f).toFloat()
            val px = center.x + cos(angle) * r
            val py = center.y + sin(angle) * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(star, color = color)
    drawPath(star, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 2.5f, join = StrokeJoin.Round))
}
