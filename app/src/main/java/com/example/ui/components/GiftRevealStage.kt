package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.ActiveRevealState
import com.example.ui.DrawStage
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.Cranberry
import com.example.ui.theme.DeepEvergreen
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.SprucePine
import kotlin.math.abs

@Composable
fun GiftRevealStage(
    revealState: ActiveRevealState,
    anonymousMode: Boolean,
    canDraw: Boolean,
    isRoundComplete: Boolean,
    onDrawNext: () -> Unit,
    onUnwrap: () -> Unit,
    onTogglePeekRealName: () -> Unit,
    onHideAndNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    val infinite = rememberInfiniteTransition(label = "stage_idle")
    val idleFloatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )
    val shakeAngle by infinite.animateFloat(
        initialValue = -6.5f,
        targetValue = 6.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(92, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shake_angle",
    )
    val pulseScale by infinite.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_sweep",
    )

    val flipRotation by animateFloatAsState(
        targetValue = if (revealState.stage == DrawStage.REVEALED) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "card_flip",
    )

    // Subtle edge-on shading makes the 3D card flip feel physically solid and high-def
    val edgeShade = (1f - abs(flipRotation - 90f) / 90f).coerceIn(0f, 1f) * 0.28f

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val showBackFace = flipRotation > 90f

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationY = flipRotation
                    cameraDistance = 16f * density
                }
                .drawWithContent {
                    drawContent()
                    if (edgeShade > 0.01f) {
                        drawRect(color = Color.Black.copy(alpha = edgeShade))
                    }
                },
        ) {
            if (!showBackFace) {
                FrontStageCard(
                    revealState = revealState,
                    anonymousMode = anonymousMode,
                    canDraw = canDraw,
                    isRoundComplete = isRoundComplete,
                    idleFloatY = idleFloatY,
                    shakeAngle = shakeAngle,
                    pulseScale = pulseScale,
                    shimmerSweep = shimmerSweep,
                    onDrawNext = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDrawNext()
                    },
                    onUnwrap = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUnwrap()
                    },
                )
            } else {
                Box(
                    modifier = Modifier.graphicsLayer {
                        rotationY = 180f
                    },
                ) {
                    RevealedAssignmentCard(
                        revealState = revealState,
                        anonymousMode = anonymousMode,
                        onTogglePeekRealName = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePeekRealName()
                        },
                        onHideAndNext = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onHideAndNext()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FrontStageCard(
    revealState: ActiveRevealState,
    anonymousMode: Boolean,
    canDraw: Boolean,
    isRoundComplete: Boolean,
    idleFloatY: Float,
    shakeAngle: Float,
    pulseScale: Float,
    shimmerSweep: Float,
    onDrawNext: () -> Unit,
    onUnwrap: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_mystery_gift)
    } else {
        null
    }
    val giftRequest = rememberHdImageRequest(R.drawable.img_mystery_gift)

    val shape = RoundedCornerShape(30.dp)
    val cardBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A4638), DeepEvergreen, Color(0xFF0C221B)),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = DeepEvergreen.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.45f),
            )
            .clip(shape)
            .background(cardBrush)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        GoldShimmer.copy(alpha = 0.85f),
                        BurnishedGold.copy(alpha = 0.25f),
                        GoldShimmer.copy(alpha = 0.72f),
                    ),
                ),
                shape = shape,
            )
            .drawWithContent {
                drawContent()
                // Subtle sweeping satin gold sheen across the card face
                val startX = size.width * shimmerSweep - size.width * 0.25f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            GoldShimmer.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + size.width * 0.35f, size.height),
                    ),
                )
            }
            .clickable(
                enabled = when (revealState.stage) {
                    DrawStage.IDLE -> canDraw
                    DrawStage.PASS_TO_GIVER -> true
                    else -> false
                },
            ) {
                when (revealState.stage) {
                    DrawStage.IDLE -> onDrawNext()
                    DrawStage.PASS_TO_GIVER -> onUnwrap()
                    else -> Unit
                }
            }
            .padding(24.dp),
    ) {
        // Inner delicate filigree border
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 0.75.dp,
                    color = GoldShimmer.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (revealState.stage) {
                DrawStage.IDLE -> {
                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Warm radial golden spotlight halo behind gift box
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldShimmer.copy(alpha = 0.30f),
                                        GoldShimmer.copy(alpha = 0.08f),
                                        Color.Transparent,
                                    ),
                                    radius = size.minDimension * 0.54f,
                                ),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(172.dp)
                                .graphicsLayer {
                                    translationY = idleFloatY
                                }
                                .shadow(
                                    elevation = 12.dp,
                                    shape = RoundedCornerShape(26.dp),
                                    spotColor = Color.Black.copy(alpha = 0.5f),
                                )
                                .clip(RoundedCornerShape(26.dp))
                                .border(
                                    width = 1.dp,
                                    color = GoldShimmer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(26.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AsyncImage(
                                model = giftRequest,
                                contentDescription = stringResource(R.string.cd_mystery_gift),
                                placeholder = previewPainter,
                                error = previewPainter,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier
                                    .size(172.dp)
                                    .aspectRatio(1f),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (isRoundComplete) {
                            "Ready for a New Round"
                        } else if (canDraw) {
                            "Mystery Gift Awaits"
                        } else {
                            "Add Friends to Begin"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFBF6EE),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (canDraw) {
                            if (anonymousMode) {
                                "Pairs are drawn randomly with anonymous codenames & gift hints."
                            } else {
                                "Each pair is drawn at random and never repeats across rounds."
                            }
                        } else {
                            stringResource(R.string.draw_hero_subtitle_empty)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCFE0D7),
                        textAlign = TextAlign.Center,
                    )
                }

                DrawStage.SHUFFLING -> {
                    Box(
                        modifier = Modifier.size(170.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldShimmer.copy(alpha = 0.42f),
                                        Color.Transparent,
                                    ),
                                    radius = size.minDimension * 0.52f,
                                ),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(148.dp)
                                .graphicsLayer {
                                    rotationZ = shakeAngle
                                    scaleX = 1.05f
                                    scaleY = 1.05f
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.5.dp, GoldShimmer.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AsyncImage(
                                model = giftRequest,
                                contentDescription = stringResource(R.string.cd_mystery_gift),
                                placeholder = previewPainter,
                                error = previewPainter,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier
                                    .size(148.dp)
                                    .aspectRatio(1f),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.draw_spinning_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldShimmer,
                    )
                    Spacer(Modifier.height(6.dp))
                    AnimatedContent(
                        targetState = revealState.shufflingName,
                        transitionSpec = {
                            (fadeIn(tween(70)) + scaleIn(tween(70), initialScale = 0.86f)) togetherWith
                                fadeOut(tween(50))
                        },
                        label = "roulette_name",
                    ) { name ->
                        Text(
                            text = name.ifEmpty { "…" },
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFFBF6EE),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }

                DrawStage.PASS_TO_GIVER -> {
                    val pair = revealState.currentPair
                    val giverDisplay = if (pair != null) {
                        if (anonymousMode) pair.giverAlias else pair.giverName
                    } else ""

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(GoldShimmer.copy(alpha = 0.28f), GoldShimmer.copy(alpha = 0.08f)),
                                ),
                            )
                            .border(1.5.dp, GoldShimmer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Redeem,
                            contentDescription = null,
                            tint = GoldShimmer,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.draw_pass_prompt).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldShimmer,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = giverDisplay,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color(0xFFFBF6EE),
                        textAlign = TextAlign.Center,
                    )
                    if (anonymousMode && pair != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(99.dp),
                            border = BorderStroke(0.75.dp, GoldShimmer.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = stringResource(R.string.cd_privacy_shield),
                                    tint = GoldShimmer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Secret Giver • Real name hidden",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE7F0EA),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.draw_pass_subprompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCFE0D7),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onUnwrap,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldShimmer,
                            contentColor = Color(0xFF231802),
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("unwrap_gift_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.draw_btn_unwrap),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                DrawStage.REVEALED -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RevealedAssignmentCard(
    revealState: ActiveRevealState,
    anonymousMode: Boolean,
    onTogglePeekRealName: () -> Unit,
    onHideAndNext: () -> Unit,
) {
    val pair = revealState.currentPair ?: return
    val showRealName = !anonymousMode || revealState.isRealNamePeeked
    val giverText = if (showRealName) pair.giverName else pair.giverAlias
    val receiverText = if (showRealName) pair.receiverName else pair.receiverAlias
    val wishlistRaw = revealState.receiverLiveWishlist.trim()
    val wishlistChips = if (wishlistRaw.contains(",") || wishlistRaw.contains("\n")) {
        wishlistRaw.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
    } else {
        emptyList()
    }

    val shape = RoundedCornerShape(30.dp)
    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFDF8), Color(0xFFF6EDE0)),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = BurnishedGold.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.30f),
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(BurnishedGold, Cranberry, BurnishedGold)),
                shape = shape,
            )
            .padding(10.dp),
    ) {
        // Engraved letterpress inner frame
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = BurnishedGold.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                color = Cranberry.copy(alpha = 0.09f),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(0.75.dp, Cranberry.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = Cranberry,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${stringResource(R.string.draw_giver_label)}: $giverText",
                        style = MaterialTheme.typography.labelMedium,
                        color = Cranberry,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.draw_your_match_label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SprucePine,
            )
            Spacer(Modifier.height(10.dp))

            OrnamentAvatar(
                label = receiverText,
                colorIndex = revealState.receiverColorIndex,
                size = 64.dp,
                masked = !showRealName,
            )
            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = receiverText,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.92f)) togetherWith
                        fadeOut(tween(150))
                },
                label = "reveal_receiver_text",
            ) { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color(0xFF221814),
                    textAlign = TextAlign.Center,
                )
            }

            if (anonymousMode) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onTogglePeekRealName,
                    color = if (showRealName) SprucePine.copy(alpha = 0.12f) else Cranberry.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(
                        1.dp,
                        if (showRealName) SprucePine.copy(alpha = 0.3f) else Cranberry.copy(alpha = 0.25f),
                    ),
                    modifier = Modifier.testTag("peek_real_name_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (showRealName) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = stringResource(R.string.cd_toggle_visibility),
                            tint = if (showRealName) SprucePine else Cranberry,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showRealName) {
                                stringResource(R.string.draw_real_name_badge)
                            } else {
                                stringResource(R.string.draw_anonymous_badge)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showRealName) SprucePine else Cranberry,
                        )
                    }
                }
            }

            // Ornamental brass diamond divider
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .height(12.dp),
            ) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                drawLine(
                    color = BurnishedGold.copy(alpha = 0.45f),
                    start = Offset(0f, cy),
                    end = Offset(cx - 12.dp.toPx(), cy),
                    strokeWidth = 1.dp.toPx(),
                )
                drawLine(
                    color = BurnishedGold.copy(alpha = 0.45f),
                    start = Offset(cx + 12.dp.toPx(), cy),
                    end = Offset(size.width, cy),
                    strokeWidth = 1.dp.toPx(),
                )
                val d = 4.5.dp.toPx()
                val diamond = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(diamond, color = BurnishedGold)
            }

            // Wishlist & Gift Hints inset card
            AnimatedVisibility(visible = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEFE4D5).copy(alpha = 0.8f))
                        .border(
                            width = 1.dp,
                            color = BurnishedGold.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(18.dp),
                        )
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_wishlist_icon),
                            tint = BurnishedGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.draw_wishlist_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF3A2A1D),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (wishlistRaw.isEmpty()) {
                        Text(
                            text = stringResource(R.string.draw_wishlist_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B5A50),
                        )
                    } else if (wishlistChips.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            wishlistChips.forEach { hint ->
                                Surface(
                                    color = Color(0xFFFFFDF9),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        BurnishedGold.copy(alpha = 0.45f),
                                    ),
                                ) {
                                    Text(
                                        text = hint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF2D2018),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = wishlistRaw,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF2A1D16),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onHideAndNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SprucePine,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("hide_and_next_button"),
            ) {
                Text(
                    text = stringResource(R.string.draw_btn_hide_next),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
