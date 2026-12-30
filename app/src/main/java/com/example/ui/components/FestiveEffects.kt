package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Size as CoilSize
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.Cranberry
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.OrnamentPalette
import com.example.ui.theme.SprucePine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Helper to build a crisp, full-resolution HD Coil ImageRequest for nodpi raster assets.
 */
@Composable
fun rememberHdImageRequest(@DrawableRes resId: Int): ImageRequest {
    val context = LocalContext.current
    return remember(resId, context) {
        ImageRequest.Builder(context)
            .data(resId)
            .size(CoilSize.ORIGINAL)
            .precision(Precision.EXACT)
            .allowHardware(true)
            .crossfade(true)
            .build()
    }
}

private data class SnowFlake(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val swayAmplitude: Float,
    val swayFrequency: Float,
    val phase: Float,
    val alpha: Float,
    val isCrystal: Boolean,
    val spinSpeed: Float,
)

@Composable
fun SnowfallCanvas(
    flakeColor: Color,
    modifier: Modifier = Modifier,
    flakeCount: Int = 34,
) {
    val flakes = remember(flakeCount) {
        val rng = Random(2026)
        List(flakeCount) { idx ->
            SnowFlake(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radiusDp = if (idx % 4 == 0) 4.4f + rng.nextFloat() * 3.0f else 1.5f + rng.nextFloat() * 2.8f,
                speed = 0.018f + rng.nextFloat() * 0.038f,
                swayAmplitude = 0.014f + rng.nextFloat() * 0.024f,
                swayFrequency = 0.5f + rng.nextFloat() * 1.15f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = if (idx % 4 == 0) 0.34f + rng.nextFloat() * 0.32f else 0.16f + rng.nextFloat() * 0.34f,
                isCrystal = idx % 4 == 0,
                spinSpeed = (rng.nextFloat() - 0.5f) * 32f,
            )
        }
    }

    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        for (flake in flakes) {
            val yFrac = (flake.yOffset + elapsedSeconds * flake.speed) % 1f
            val sway = sin(elapsedSeconds * flake.swayFrequency + flake.phase) * flake.swayAmplitude
            val x = ((flake.xFraction + sway + 1f) % 1f) * w
            val y = yFrac * h
            val r = flake.radiusDp * density
            val twinkle = 0.78f + 0.22f * sin(elapsedSeconds * 2.1f + flake.phase)
            val color = flakeColor.copy(alpha = (flake.alpha * twinkle).coerceIn(0f, 1f))

            if (flake.isCrystal) {
                rotate(degrees = elapsedSeconds * flake.spinSpeed, pivot = Offset(x, y)) {
                    val stroke = (1.1f * density).coerceAtLeast(1f)
                    for (arm in 0 until 3) {
                        val angle = arm * (PI / 3.0)
                        val dx = (cos(angle) * r).toFloat()
                        val dy = (sin(angle) * r).toFloat()
                        drawLine(
                            color = color,
                            start = Offset(x - dx, y - dy),
                            end = Offset(x + dx, y + dy),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    }
                    drawCircle(
                        color = color.copy(alpha = color.alpha * 0.9f),
                        radius = r * 0.22f,
                        center = Offset(x, y),
                    )
                }
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = 0f)),
                        center = Offset(x, y),
                        radius = r * 1.45f,
                    ),
                    radius = r * 1.45f,
                    center = Offset(x, y),
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val spinSpeed: Float,
    val shapeType: Int, // 0 = ribbon, 1 = circle, 2 = star glint
)

@Composable
fun ConfettiBurstCanvas(
    burstTrigger: Int,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(1f) }
    val pieces = remember(burstTrigger) {
        val colors = listOf(
            Cranberry,
            BurnishedGold,
            GoldShimmer,
            SprucePine,
            Color(0xFFFFF8EC),
            Color(0xFFD94A56),
        )
        val rng = Random(burstTrigger * 131 + 19)
        List(58) {
            ConfettiPiece(
                angleRad = rng.nextFloat() * 2f * PI.toFloat(),
                speed = 0.22f + rng.nextFloat() * 0.85f,
                sizeDp = 5.5f + rng.nextFloat() * 7.5f,
                color = colors[it % colors.size],
                spinSpeed = (rng.nextFloat() - 0.5f) * 620f,
                shapeType = it % 3,
            )
        }
    }

    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1400, easing = LinearEasing),
            )
        }
    }

    if (progress.value < 0.99f && burstTrigger > 0) {
        val t = progress.value
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            val maxDist = size.minDimension * 0.68f
            val alpha = (1f - (t * t)).coerceIn(0f, 1f)
            val gravity = t * t * size.height * 0.30f

            for (piece in pieces) {
                val easeOut = 1f - (1f - t) * (1f - t) * (1f - t)
                val dist = easeOut * maxDist * piece.speed
                val px = cx + cos(piece.angleRad) * dist
                val py = cy + sin(piece.angleRad) * dist + gravity
                val s = piece.sizeDp * density
                val col = piece.color.copy(alpha = alpha)

                when (piece.shapeType) {
                    1 -> drawCircle(color = col, radius = s * 0.42f, center = Offset(px, py))
                    2 -> {
                        val stroke = (1.5f * density).coerceAtLeast(1.2f)
                        rotate(degrees = t * piece.spinSpeed * 0.5f, pivot = Offset(px, py)) {
                            drawLine(col, Offset(px - s * 0.65f, py), Offset(px + s * 0.65f, py), stroke, StrokeCap.Round)
                            drawLine(col, Offset(px, py - s * 0.65f), Offset(px, py + s * 0.65f), stroke, StrokeCap.Round)
                        }
                    }
                    else -> rotate(degrees = t * piece.spinSpeed, pivot = Offset(px, py)) {
                        drawRoundRect(
                            color = col,
                            topLeft = Offset(px - s * 0.68f, py - s * 0.25f),
                            size = Size(s * 1.36f, s * 0.50f),
                            cornerRadius = CornerRadius(2f * density, 2f * density),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Glossy HD glass-bauble ornament monogram avatar with metallic hanging cap and specular sheen.
 */
@Composable
fun OrnamentAvatar(
    label: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    masked: Boolean = false,
) {
    val baseColor = OrnamentPalette[Math.floorMod(colorIndex, OrnamentPalette.size)]
    val initial = if (masked) "?" else label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.54f
            val radius = (minOf(w, h) * 0.45f)

            // Metallic hanging loop & cap
            val capW = radius * 0.52f
            val capH = radius * 0.22f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF9C7220), GoldShimmer, Color(0xFFB38424)),
                ),
                topLeft = Offset(cx - capW / 2f, cy - radius - capH * 0.65f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(2f * density, 2f * density),
            )

            // Sphere base radial lighting
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.85f).compositeOverWhite(0.26f),
                        baseColor,
                        baseColor.darken(0.32f),
                    ),
                    center = Offset(cx - radius * 0.30f, cy - radius * 0.32f),
                    radius = radius * 1.4f,
                ),
                radius = radius,
                center = Offset(cx, cy),
            )

            // Specular glass highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(cx - radius * 0.34f, cy - radius * 0.36f),
                    radius = radius * 0.52f,
                ),
                radius = radius * 0.46f,
                center = Offset(cx - radius * 0.32f, cy - radius * 0.34f),
            )

            // Delicate brass rim
            drawCircle(
                color = GoldShimmer.copy(alpha = 0.58f),
                radius = radius,
                center = Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()),
            )
        }
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(top = size * 0.08f),
        )
    }
}

private fun Color.compositeOverWhite(amount: Float): Color {
    return Color(
        red = red + (1f - red) * amount,
        green = green + (1f - green) * amount,
        blue = blue + (1f - blue) * amount,
        alpha = alpha,
    )
}

private fun Color.darken(amount: Float): Color {
    val factor = (1f - amount).coerceIn(0f, 1f)
    return Color(
        red = red * factor,
        green = green * factor,
        blue = blue * factor,
        alpha = alpha,
    )
}

@Composable
fun FestiveEmptyState(
    @DrawableRes imageRes: Int,
    imageContentDescription: String,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    val request = rememberHdImageRequest(imageRes)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(196.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = BurnishedGold.copy(alpha = 0.32f),
                    spotColor = Color.Black.copy(alpha = 0.25f),
                )
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFFFBF6EE))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            GoldShimmer.copy(alpha = 0.8f),
                            BurnishedGold.copy(alpha = 0.35f),
                            GoldShimmer.copy(alpha = 0.7f),
                        ),
                    ),
                    shape = RoundedCornerShape(30.dp),
                ),
        ) {
            AsyncImage(
                model = request,
                contentDescription = imageContentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentScale = ContentScale.Crop,
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }
}
