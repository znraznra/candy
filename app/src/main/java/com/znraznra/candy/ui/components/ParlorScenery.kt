package com.znraznra.candy.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.znraznra.candy.ui.theme.CupcakeWrapperDark
import com.znraznra.candy.ui.theme.CupcakeWrapperRim
import com.znraznra.candy.ui.theme.LocalCandyPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cozy Magical Fantasy Kingdom backdrop with Pastel Macaron rolling hills,
 * swirling cotton-candy clouds, giant lollipops, floating donuts, macarons,
 * and sparkling sugar stars.
 */
@Composable
fun MagicalCandyKingdomBackdrop(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val palette = LocalCandyPalette.current
    val drift = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "parlor_drift")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_phase"
        )
        animated
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Sky gradient
        drawRect(
            brush = Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)),
            size = size
        )

        // 2. Fluffy cotton-candy clouds
        val cloudY1 = h * 0.11f + drift * 8f
        val cloudY2 = h * 0.19f - drift * 6f
        drawCottonCandyCloud(Offset(w * 0.18f, cloudY1), w * 0.14f, palette.frostingTrim.copy(alpha = 0.85f))
        drawCottonCandyCloud(Offset(w * 0.82f, cloudY2), w * 0.16f, palette.frostingTrim.copy(alpha = 0.80f))

        // 3. Giant background lollipops peeking over hills
        draw3DGiantLollipop(
            center = Offset(w * 0.12f, h * 0.56f + drift * 5f),
            radius = w * 0.085f,
            stripeColor = palette.primaryAccent
        )
        draw3DGiantLollipop(
            center = Offset(w * 0.88f, h * 0.53f - drift * 5f),
            radius = w * 0.09f,
            stripeColor = palette.secondaryAccent
        )

        // 4. Rolling pastel macaron hills
        val backHill = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(w * 0.30f, h * 0.54f, w * 0.65f, h * 0.70f, w, h * 0.58f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = palette.hillBack)

        val midHill = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.38f, h * 0.66f, w * 0.68f, h * 0.82f, w, h * 0.70f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(midHill, color = palette.hillMid)

        val frontHill = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.35f, h * 0.78f, w * 0.70f, h * 0.92f, w, h * 0.83f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontHill, color = palette.hillFront)

        // Piped frosting rim along front hill
        val frostingEdge = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.35f, h * 0.78f, w * 0.70f, h * 0.92f, w, h * 0.83f)
        }
        drawPath(
            frostingEdge,
            color = palette.frostingTrim.copy(alpha = 0.75f),
            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
        )

        // 5. Tasty scenic 3D pastries & stars
        draw3DFrostedDonut(
            center = Offset(w * 0.14f, h * 0.88f - drift * 6f),
            radius = w * 0.07f,
            icingColor = palette.primaryAccent
        )
        draw3DPastelMacaron(
            center = Offset(w * 0.86f, h * 0.89f + drift * 6f),
            width = w * 0.14f,
            shellColor = palette.secondaryAccent,
            creamColor = palette.frostingTrim
        )
        drawSugarStar(Offset(w * 0.28f, h * 0.24f), w * 0.028f, palette.goldAccent)
        drawSugarStar(Offset(w * 0.76f, h * 0.12f), w * 0.022f, palette.goldAccent)
        drawSugarStar(Offset(w * 0.90f, h * 0.34f), w * 0.020f, Color.White)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCottonCandyCloud(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(color, radius * 0.72f, Offset(center.x - radius * 0.55f, center.y + radius * 0.12f))
    drawCircle(color, radius * 0.95f, center)
    drawCircle(color, radius * 0.68f, Offset(center.x + radius * 0.58f, center.y + radius * 0.14f))
}

/**
 * Tactile 3D gumdrop/taffy pill button with thick extruded bottom edge,
 * piped icing border, leading icon cue, crisp single-line 3D-shadowed typography,
 * and real press depression.
 */
@Composable
fun Candy3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = LocalCandyPalette.current.primaryAccent,
    bottomColor: Color = LocalCandyPalette.current.secondaryAccent,
    height: Dp = 54.dp,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingBadge: String? = null,
    fontSize: androidx.compose.ui.unit.TextUnit = 17.sp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val depression by animateDpAsState(if (isPressed) 4.dp else 0.dp, label = "btn_press")
    val corner = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .height(height + 6.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // 3D Extruded darker base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .shadow(6.dp, corner)
                .clip(corner)
                .background(bottomColor.copy(alpha = 0.85f).compositeOverDark(0.32f))
        )

        // Glossy top candy face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = depression)
                .clip(corner)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(2.5.dp, Color.White.copy(alpha = 0.90f), corner),
            contentAlignment = Alignment.Center
        ) {
            // Top glossy sheen stripe
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(10.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.34f))
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color.White.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Text(
                    text = text,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = fontSize,
                        letterSpacing = 0.4.sp,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.35f),
                            offset = Offset(1.5f, 2.5f),
                            blurRadius = 3f
                        )
                    )
                )

                if (!trailingBadge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = trailingBadge,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Striped pastel bakery card inspired by Candy Crush HUD panels.
 */
@Composable
fun BakeryStripedCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalCandyPalette.current
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .shadow(6.dp, shape)
            .clip(shape)
            .background(palette.hudPanelBg)
            .border(3.dp, palette.hudPanelBorder, shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stripeW = 14.dp.toPx()
            var x = -size.height
            while (x < size.width + size.height) {
                val p = Path().apply {
                    moveTo(x, 0f)
                    lineTo(x + stripeW, 0f)
                    lineTo(x + stripeW - size.height * 0.45f, size.height)
                    lineTo(x - size.height * 0.45f, size.height)
                    close()
                }
                drawPath(p, color = palette.hudPanelStripe.copy(alpha = 0.55f))
                x += stripeW * 2f
            }
        }
        Box(modifier = Modifier.padding(12.dp), content = content)
    }
}

/**
 * Fluted dark-chocolate cupcake paper-liner medallion (inspired by Super Candy Cruncher).
 */
@Composable
fun CupcakeMedallion(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = minOf(cx, cy)
            val innerR = outerR * 0.87f
            val flutes = 30
            val flutedPath = Path().apply {
                for (i in 0 until flutes * 2) {
                    val r = if (i % 2 == 0) outerR else outerR * 0.93f
                    val a = (i * PI / flutes).toFloat()
                    val px = cx + cos(a) * r
                    val py = cy + sin(a) * r
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(flutedPath, color = Color(0xFFEBE4EC))
            drawCircle(color = CupcakeWrapperDark, radius = innerR, center = Offset(cx, cy))
            drawCircle(
                color = CupcakeWrapperRim,
                radius = innerR * 0.90f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center, content = content)
    }
}

/**
 * 3-Star progress thermometer bar (inspired by Candy Crush score progress bar).
 */
@Composable
fun StarThermometerBar(
    score: Int,
    star1Target: Int,
    star2Target: Int,
    star3Target: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalCandyPalette.current
    val progress = (score.toFloat() / star3Target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.boardFrameInner)
            .border(2.dp, palette.frostingTrim, RoundedCornerShape(14.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillW = size.width * progress
            if (fillW > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(palette.primaryAccent, palette.goldAccent)
                    ),
                    topLeft = Offset(3f, 3f),
                    size = Size((fillW - 6f).coerceAtLeast(0f), size.height - 6f),
                    cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                )
            }
            val marks = listOf(
                star1Target.toFloat() / star3Target,
                star2Target.toFloat() / star3Target,
                0.96f
            )
            val achieved = listOf(score >= star1Target, score >= star2Target, score >= star3Target)
            marks.forEachIndexed { idx, frac ->
                val sx = (size.width * frac).coerceIn(14f, size.width - 14f)
                drawSugarStar(
                    center = Offset(sx, size.height / 2f),
                    radius = if (achieved[idx]) 10.dp.toPx() else 7.dp.toPx(),
                    color = if (achieved[idx]) palette.goldAccent else Color.White.copy(alpha = 0.45f)
                )
            }
        }
    }
}

private fun Color.compositeOverDark(factor: Float): Color {
    return Color(
        red = (red * (1f - factor)).coerceIn(0f, 1f),
        green = (green * (1f - factor)).coerceIn(0f, 1f),
        blue = (blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = alpha
    )
}
