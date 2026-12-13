package com.iangachoki.plantspotscout.ui.measure

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iangachoki.plantspotscout.R
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme
import com.iangachoki.plantspotscout.ui.theme.containerColor
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val START_ANGLE = 180f
private const val SWEEP_ANGLE = 180f
private const val BAND_GAP = 3f
private val MAX_WIDTH = 280.dp
private val STROKE_WIDTH = 28.dp
private val BOTTOM_ROOM = 8.dp

/**
 * Arc gauge for a lux reading. Uses a square root scale so the dim bands are not squashed
 * into a sliver at the start of the arc. Bands are separated by small gaps; the needle pivots from the centre.
 */
@Composable
fun LightGauge(lux: Float?, modifier: Modifier = Modifier) {
    val target = lux?.let { gaugeFraction(it) } ?: 0f
    val fraction by animateFloatAsState(target, label = "gauge")
    val needleColor = MaterialTheme.colorScheme.onSurface
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val holeColor = MaterialTheme.colorScheme.background
    val description = lux?.let { stringResource(R.string.gauge_description, LightBand.fromLux(it).label, it.roundToInt()) }
        ?: stringResource(R.string.gauge_no_reading)

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val width = minOf(maxWidth, MAX_WIDTH)
        // Arc top sits stroke/2 below the canvas top, so height = radius + stroke + bottom room.
        val height = (width - STROKE_WIDTH) / 2 + STROKE_WIDTH + BOTTOM_ROOM
        Column(modifier = Modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(modifier = Modifier.fillMaxWidth().height(height).semantics { contentDescription = description }) {
                val strokeWidth = STROKE_WIDTH.toPx()
                val stroke = Stroke(width = strokeWidth)
                val radius = (this.size.width - strokeWidth) / 2f
                val pivot = Offset(this.size.width / 2f, strokeWidth / 2f + radius)
                val arcTopLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(radius * 2f, radius * 2f)
                LightBand.entries.forEachIndexed { i, band ->
                    val from = gaugeFraction(band.minLux)
                    val to = LightBand.entries.getOrNull(i + 1)?.let { gaugeFraction(it.minLux) } ?: 1f
                    // Small gap between neighbouring bands instead of tick marks.
                    val gapStart = if (i > 0) BAND_GAP / 2 else 0f
                    val gapEnd = if (i < LightBand.entries.lastIndex) BAND_GAP / 2 else 0f
                    drawArc(
                        band.containerColor(), START_ANGLE + SWEEP_ANGLE * from + gapStart,
                        SWEEP_ANGLE * (to - from) - gapStart - gapEnd,
                        useCenter = false, topLeft = arcTopLeft, size = arcSize, style = stroke
                    )
                }
                // With no reading yet the needle rests at the Low end.
                val angle = Math.toRadians((START_ANGLE + SWEEP_ANGLE * fraction).toDouble())
                val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                val tip = pivot + direction * (radius - strokeWidth / 2f - 4.dp.toPx())
                drawLine(needleColor, pivot, tip, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(needleColor, radius = 10.dp.toPx(), center = pivot)
                drawCircle(holeColor, radius = 4.dp.toPx(), center = pivot)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.gauge_min), style = MaterialTheme.typography.labelMedium, color = tickColor)
                Text(stringResource(R.string.gauge_max), style = MaterialTheme.typography.labelMedium, color = tickColor)
            }
        }
    }
}

/** Where [lux] sits along the arc, from 0 to 1. Each band gets an equal quarter, as in the design. */
private fun gaugeFraction(lux: Float): Float {
    val l = lux.coerceIn(0f, LightBand.MAX_LUX)
    val band = LightBand.fromLux(l)
    val top = LightBand.entries.getOrNull(band.ordinal + 1)?.minLux ?: LightBand.MAX_LUX
    return (band.ordinal + (l - band.minLux) / (top - band.minLux)) / LightBand.entries.size
}

@Preview(showBackground = true)
@Composable
private fun LightGaugePreview() {
    PlantSpotScoutTheme {
        LightGauge(lux = 3_200f)
    }
}
