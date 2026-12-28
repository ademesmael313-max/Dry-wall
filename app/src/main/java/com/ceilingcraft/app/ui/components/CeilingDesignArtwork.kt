package com.ceilingcraft.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ceilingcraft.app.R
import com.ceilingcraft.app.domain.model.CeilingStyle

/**
 * Architectural placeholder artwork representing each drywall ceiling style.
 * Ensures the catalog looks premium and cohesive offline without copyrighted photos.
 */
@Composable
fun CeilingDesignArtwork(
    style: CeilingStyle,
    modifier: Modifier = Modifier,
    showSampleBadge: Boolean = true
) {
    val palette = stylePalette(style)

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(palette.first, palette.second)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val amber = Color(0xFFD4943A)
            val cream = Color(0xFFFAF8F4)
            val lineColor = cream.copy(alpha = 0.22f)

            when (style) {
                CeilingStyle.LED_COVE -> {
                    drawRoundRect(
                        color = amber.copy(alpha = 0.35f),
                        topLeft = Offset(w * 0.12f, h * 0.14f),
                        size = Size(w * 0.76f, h * 0.72f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 18f)
                    )
                    drawRoundRect(
                        color = amber.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.18f, h * 0.20f),
                        size = Size(w * 0.64f, h * 0.60f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 4f)
                    )
                }

                CeilingStyle.COFFERED -> {
                    val cols = 3
                    val rows = 2
                    val pad = w * 0.08f
                    val cellW = (w - pad * (cols + 1)) / cols
                    val cellH = (h - pad * (rows + 1)) / rows
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            drawRect(
                                color = lineColor,
                                topLeft = Offset(pad + c * (cellW + pad), pad + r * (cellH + pad)),
                                size = Size(cellW, cellH),
                                style = Stroke(width = 3f)
                            )
                            drawRect(
                                color = cream.copy(alpha = 0.08f),
                                topLeft = Offset(
                                    pad + c * (cellW + pad) + 10f,
                                    pad + r * (cellH + pad) + 10f
                                ),
                                size = Size((cellW - 20f).coerceAtLeast(4f), (cellH - 20f).coerceAtLeast(4f))
                            )
                        }
                    }
                }

                CeilingStyle.TRAY -> {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(w * 0.10f, h * 0.12f),
                        size = Size(w * 0.80f, h * 0.76f),
                        style = Stroke(width = 4f)
                    )
                    drawRect(
                        color = amber.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.22f, h * 0.24f),
                        size = Size(w * 0.56f, h * 0.52f),
                        style = Stroke(width = 6f)
                    )
                    drawRect(
                        color = cream.copy(alpha = 0.08f),
                        topLeft = Offset(w * 0.28f, h * 0.30f),
                        size = Size(w * 0.44f, h * 0.40f)
                    )
                }

                CeilingStyle.CURVED -> {
                    val path = Path().apply {
                        moveTo(0f, h * 0.62f)
                        cubicTo(w * 0.28f, h * 0.22f, w * 0.70f, h * 0.92f, w, h * 0.38f)
                    }
                    drawPath(path, color = amber.copy(alpha = 0.85f), style = Stroke(width = 6f))
                    val path2 = Path().apply {
                        moveTo(0f, h * 0.74f)
                        cubicTo(w * 0.30f, h * 0.38f, w * 0.72f, h * 1.02f, w, h * 0.52f)
                    }
                    drawPath(path2, color = cream.copy(alpha = 0.32f), style = Stroke(width = 3f))
                }

                CeilingStyle.MODERN -> {
                    drawLine(
                        color = amber.copy(alpha = 0.9f),
                        start = Offset(w * 0.14f, h * 0.32f),
                        end = Offset(w * 0.86f, h * 0.32f),
                        strokeWidth = 6f
                    )
                    drawLine(
                        color = cream.copy(alpha = 0.35f),
                        start = Offset(w * 0.14f, h * 0.56f),
                        end = Offset(w * 0.68f, h * 0.56f),
                        strokeWidth = 4f
                    )
                }

                CeilingStyle.CLASSIC -> {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(w * 0.08f, h * 0.10f),
                        size = Size(w * 0.84f, h * 0.80f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = amber.copy(alpha = 0.45f),
                        radius = minOf(w, h) * 0.18f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = 4f)
                    )
                }

                CeilingStyle.MINIMAL -> {
                    drawLine(
                        color = lineColor,
                        start = Offset(w * 0.08f, h * 0.14f),
                        end = Offset(w * 0.92f, h * 0.14f),
                        strokeWidth = 2f
                    )
                    drawCircle(
                        color = amber.copy(alpha = 0.65f),
                        radius = 6f,
                        center = Offset(w * 0.28f, h * 0.5f)
                    )
                    drawCircle(
                        color = amber.copy(alpha = 0.65f),
                        radius = 6f,
                        center = Offset(w * 0.50f, h * 0.5f)
                    )
                    drawCircle(
                        color = amber.copy(alpha = 0.65f),
                        radius = 6f,
                        center = Offset(w * 0.72f, h * 0.5f)
                    )
                }
            }
        }

        if (showSampleBadge) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xAA1C1B19),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.badge_placeholder),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFAF8F4),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun stylePalette(style: CeilingStyle): Pair<Color, Color> = when (style) {
    CeilingStyle.LED_COVE -> Color(0xFF1F1B17) to Color(0xFF3A2D1E)
    CeilingStyle.COFFERED -> Color(0xFF2B2824) to Color(0xFF474139)
    CeilingStyle.TRAY -> Color(0xFF252320) to Color(0xFF3D3831)
    CeilingStyle.CURVED -> Color(0xFF221D19) to Color(0xFF4A3520)
    CeilingStyle.MODERN -> Color(0xFF1C1B19) to Color(0xFF302E2B)
    CeilingStyle.CLASSIC -> Color(0xFF36312B) to Color(0xFF534B41)
    CeilingStyle.MINIMAL -> Color(0xFF2C2A27) to Color(0xFF423E39)
}
