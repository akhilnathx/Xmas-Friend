package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DrawnPairEntity
import com.example.ui.DrawStage
import com.example.ui.KrisKringleUiState
import com.example.ui.components.ConfettiBurstCanvas
import com.example.ui.components.GiftRevealStage
import com.example.ui.components.SnowfallCanvas
import com.example.ui.components.rememberHdImageRequest
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepEvergreen
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.SprucePine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrawScreen(
    uiState: KrisKringleUiState,
    onDrawNext: (DrawnPairEntity?) -> Unit,
    onUnwrap: () -> Unit,
    onTogglePeekRealName: () -> Unit,
    onHideAndNext: () -> Unit,
    onStartNewRound: () -> Unit,
    onToggleAnonymousMode: (Boolean) -> Unit,
    onTogglePassPhoneMode: (Boolean) -> Unit,
    onToggleAvoidReverse: (Boolean) -> Unit,
    onNavigateToFriends: () -> Unit,
    onRequestResetHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_holiday_banner)
    } else {
        null
    }
    val bannerRequest = rememberHdImageRequest(R.drawable.img_holiday_banner)
    val anonymous = uiState.preferences.anonymousMode
    val passPhone = uiState.preferences.passPhoneMode
    val avoidReverse = uiState.preferences.avoidReversePairs
    val stage = uiState.revealState.stage

    Box(modifier = modifier.fillMaxSize()) {
        SnowfallCanvas(
            flakeColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
            flakeCount = 30,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // HD Editorial Holiday Hero Banner
            val bannerShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = bannerShape,
                        ambientColor = DeepEvergreen.copy(alpha = 0.4f),
                        spotColor = Color.Black.copy(alpha = 0.35f),
                    )
                    .clip(bannerShape)
                    .background(DeepEvergreen)
                    .border(
                        width = 1.25.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                GoldShimmer.copy(alpha = 0.72f),
                                BurnishedGold.copy(alpha = 0.25f),
                                GoldShimmer.copy(alpha = 0.65f),
                            ),
                        ),
                        shape = bannerShape,
                    ),
            ) {
                AsyncImage(
                    model = bannerRequest,
                    contentDescription = stringResource(R.string.cd_holiday_banner),
                    placeholder = bannerPreview,
                    error = bannerPreview,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.2f),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepEvergreen.copy(alpha = 0.30f),
                                    DeepEvergreen.copy(alpha = 0.68f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.draw_hero_eyebrow).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldShimmer,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.draw_hero_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color(0xFFFBF6EE),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val roundNum = uiState.activeRound?.round?.roundNumber ?: 1
                        HeroStatPill(
                            text = if (uiState.activeRound != null) {
                                "${stringResource(R.string.draw_round_label, roundNum)} • ${uiState.revealedCountInActiveRound}/${uiState.totalPairsInActiveRound}"
                            } else {
                                "${uiState.participants.size} friends"
                            },
                        )
                        if (uiState.usedUniquePairsCount > 0) {
                            HeroStatPill(
                                text = "${uiState.usedUniquePairsCount}/${uiState.maxPossiblePairsCount} unique",
                            )
                        }
                    }
                }
            }

            // Mode & Privacy Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = anonymous,
                    onClick = { onToggleAnonymousMode(!anonymous) },
                    label = { Text(stringResource(R.string.draw_anonymous_mode)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.testTag("toggle_anonymous_chip"),
                )
                FilterChip(
                    selected = passPhone,
                    onClick = { onTogglePassPhoneMode(!passPhone) },
                    label = { Text(stringResource(R.string.draw_privacy_pass_phone)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("toggle_pass_phone_chip"),
                )
                if (uiState.participants.size >= 4) {
                    FilterChip(
                        selected = avoidReverse,
                        onClick = { onToggleAvoidReverse(!avoidReverse) },
                        label = { Text(stringResource(R.string.draw_avoid_reverse)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                        modifier = Modifier.testTag("toggle_no_mutual_chip"),
                    )
                }
            }

            // Exhausted Pair History Warning Banner
            AnimatedVisibility(
                visible = uiState.exhaustedInfo != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.draw_exhausted_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Text(
                            text = stringResource(R.string.draw_exhausted_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Button(
                            onClick = onRequestResetHistory,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("reset_exhausted_history_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.draw_btn_reset_history))
                        }
                    }
                }
            }

            // Main HD Gift Reveal Stage
            GiftRevealStage(
                revealState = uiState.revealState,
                anonymousMode = anonymous,
                canDraw = uiState.canStartRound,
                isRoundComplete = uiState.isActiveRoundComplete,
                onDrawNext = { onDrawNext(null) },
                onUnwrap = onUnwrap,
                onTogglePeekRealName = onTogglePeekRealName,
                onHideAndNext = onHideAndNext,
            )

            // Primary Action Button under stage (when IDLE)
            if (stage == DrawStage.IDLE) {
                if (!uiState.canStartRound) {
                    Button(
                        onClick = onNavigateToFriends,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("go_add_friends_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GroupAdd,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.draw_btn_add_friends),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (uiState.isActiveRoundComplete) onStartNewRound() else onDrawNext(null)
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("draw_next_pair_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isActiveRoundComplete) Icons.Rounded.Refresh else Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isActiveRoundComplete) {
                                stringResource(R.string.draw_btn_new_round)
                            } else {
                                stringResource(R.string.draw_btn_draw_next)
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.isActiveRoundComplete && stage == DrawStage.IDLE,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SprucePine,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.draw_round_complete_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = stringResource(
                                    R.string.draw_round_complete_body,
                                    uiState.activeRound?.round?.roundNumber ?: 1,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            if (uiState.unrevealedPairs.isNotEmpty() && stage == DrawStage.IDLE) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.draw_pick_giver_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.unrevealedPairs.forEach { pair ->
                            val label = if (anonymous) pair.giverAlias else pair.giverName
                            OutlinedButton(
                                onClick = { onDrawNext(pair) },
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("pick_giver_chip_${pair.id}"),
                            ) {
                                Icon(
                                    imageVector = if (anonymous) Icons.Rounded.Shield else Icons.Rounded.People,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        ConfettiBurstCanvas(
            burstTrigger = uiState.revealState.burstTrigger,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun HeroStatPill(text: String) {
    Surface(
        color = Color(0xFF0E261E).copy(alpha = 0.65f),
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(0.9.dp, GoldShimmer.copy(alpha = 0.55f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFBF6EE),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}
