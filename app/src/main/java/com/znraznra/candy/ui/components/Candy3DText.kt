package com.znraznra.candy.ui.components

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.znraznra.candy.R
import com.znraznra.candy.ui.theme.LocalCandyPalette
import kotlin.math.sin

/**
 * Custom 3D extruded, multi-stroke candy-shop lettering inspired by Magic Blast and
 * Super Candy Cruncher. Renders with a soft drop shadow, deep 3D extrusion bevel,
 * crisp white/cream icing halo, vertical glossy gradient fill, and specular highlight.
 */
@Composable
fun Candy3DText(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    fontSizeRatio: Float = 0.68f,
    topColor: Color = LocalCandyPalette.current.titleTopColor,
    bottomColor: Color = LocalCandyPalette.current.titleBottomColor,
    outerStrokeColor: Color = LocalCandyPalette.current.titleStrokeOuter,
    innerHaloColor: Color = Color.White,
    arched: Boolean = false
) {
    val context = LocalContext.current
    val typeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.fredoka) ?: Typeface.DEFAULT_BOLD
    }
    val paint = remember(typeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val pxHeight = size.height
        val pxWidth = size.width
        var targetTextSize = pxHeight * fontSizeRatio
        paint.textSize = targetTextSize
        val measured = paint.measureText(text)
        if (measured > pxWidth * 0.90f && measured > 0f) {
            targetTextSize *= (pxWidth * 0.90f) / measured
            paint.textSize = targetTextSize
        }

        val cx = pxWidth / 2f
        val baseline = pxHeight / 2f - (paint.descent() + paint.ascent()) / 2f

        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas

            if (arched && text.length > 1) {
                drawArched3DLetters(
                    nc = nc,
                    paint = paint,
                    text = text,
                    cx = cx,
                    baseline = baseline,
                    textSize = targetTextSize,
                    topColor = topColor,
                    bottomColor = bottomColor,
                    outerStrokeColor = outerStrokeColor,
                    innerHaloColor = innerHaloColor
                )
            } else {
                drawLayered3DString(
                    nc = nc,
                    paint = paint,
                    text = text,
                    x = cx,
                    y = baseline,
                    textSize = targetTextSize,
                    topColor = topColor,
                    bottomColor = bottomColor,
                    outerStrokeColor = outerStrokeColor,
                    innerHaloColor = innerHaloColor
                )
            }
        }
    }
}

private fun drawLayered3DString(
    nc: android.graphics.Canvas,
    paint: Paint,
    text: String,
    x: Float,
    y: Float,
    textSize: Float,
    topColor: Color,
    bottomColor: Color,
    outerStrokeColor: Color,
    innerHaloColor: Color
) {
    val dropOffset = (textSize * 0.08f).coerceAtLeast(3f)
    val outerWidth = (textSize * 0.20f).coerceAtLeast(6f)
    val haloWidth = (textSize * 0.10f).coerceAtLeast(3f)

    // 1. Soft drop shadow
    paint.shader = null
    paint.style = Paint.Style.FILL_AND_STROKE
    paint.strokeWidth = outerWidth
    paint.color = Color.Black.copy(alpha = 0.28f).toArgb()
    nc.drawText(text, x + dropOffset * 0.6f, y + dropOffset * 1.4f, paint)

    // 2. Deep 3D extrusion bevel
    paint.color = outerStrokeColor.toArgb()
    nc.drawText(text, x, y + dropOffset * 0.7f, paint)

    // 3. Outer dark plum/berry contour
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = outerWidth
    paint.color = outerStrokeColor.toArgb()
    nc.drawText(text, x, y, paint)

    // 4. Crisp white/cream frosting halo
    paint.strokeWidth = haloWidth
    paint.color = innerHaloColor.toArgb()
    nc.drawText(text, x, y, paint)

    // 5. Glossy gradient candy fill
    paint.style = Paint.Style.FILL
    paint.shader = LinearGradient(
        0f,
        y - textSize * 0.75f,
        0f,
        y + textSize * 0.15f,
        intArrayOf(topColor.toArgb(), bottomColor.toArgb()),
        floatArrayOf(0.1f, 0.92f),
        Shader.TileMode.CLAMP
    )
    nc.drawText(text, x, y, paint)
    paint.shader = null
}

private fun drawArched3DLetters(
    nc: android.graphics.Canvas,
    paint: Paint,
    text: String,
    cx: Float,
    baseline: Float,
    textSize: Float,
    topColor: Color,
    bottomColor: Color,
    outerStrokeColor: Color,
    innerHaloColor: Color
) {
    val widths = FloatArray(text.length)
    paint.getTextWidths(text, widths)
    val totalWidth = widths.sum() * 1.04f
    var cursorX = cx - totalWidth / 2f
    val n = text.length

    for (i in 0 until n) {
        val ch = text[i].toString()
        val charCenter = cursorX + widths[i] * 0.52f
        val norm = if (n > 1) (i.toFloat() / (n - 1)) * 2f - 1f else 0f
        val archLift = (1f - norm * norm) * (textSize * 0.14f)
        val angleDeg = norm * 9f + sin(i * 1.3f) * 2.5f

        nc.save()
        nc.rotate(angleDeg, charCenter, baseline - archLift)
        drawLayered3DString(
            nc = nc,
            paint = paint,
            text = ch,
            x = charCenter,
            y = baseline - archLift,
            textSize = textSize,
            topColor = topColor,
            bottomColor = bottomColor,
            outerStrokeColor = outerStrokeColor,
            innerHaloColor = innerHaloColor
        )
        nc.restore()
        cursorX += widths[i] * 1.04f
    }
}
