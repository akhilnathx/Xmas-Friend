package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.DrawScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.HistoryScreen
import kotlinx.coroutines.launch

@Composable
fun KrisKringleApp(
    viewModel: KrisKringleViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(AppTab.DRAW) }
    var showResetHistoryDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Back handling: dismiss reveal overlay or navigate back to Draw tab
    BackHandler(enabled = currentTab != AppTab.DRAW || uiState.revealState.stage != DrawStage.IDLE) {
        if (currentTab == AppTab.DRAW && uiState.revealState.stage != DrawStage.IDLE) {
            viewModel.dismissReveal()
        } else {
            currentTab = AppTab.DRAW
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab)),
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(Modifier.height(16.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab)),
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 600.dp),
                    ) {
                        Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.DRAW -> DrawScreen(
                                    uiState = uiState,
                                    onDrawNext = { specific -> viewModel.drawNextPair(specific) },
                                    onUnwrap = { viewModel.unwrapCurrentPair() },
                                    onTogglePeekRealName = { viewModel.toggleRealNamePeek() },
                                    onHideAndNext = { viewModel.dismissReveal() },
                                    onStartNewRound = { viewModel.startNewRound() },
                                    onToggleAnonymousMode = { viewModel.setAnonymousMode(it) },
                                    onTogglePassPhoneMode = { viewModel.setPassPhoneMode(it) },
                                    onToggleAvoidReverse = { viewModel.setAvoidReversePairs(it) },
                                    onNavigateToFriends = { currentTab = AppTab.FRIENDS },
                                    onRequestResetHistory = { showResetHistoryDialog = true },
                                )

                                AppTab.FRIENDS -> FriendsScreen(
                                    uiState = uiState,
                                    onAddFriend = { name, wishlist, onSuccess ->
                                        viewModel.addParticipant(name, wishlist, onSuccess)
                                    },
                                    onUpdateFriend = { friend, name, wishlist, onSuccess ->
                                        viewModel.updateParticipant(friend, name, wishlist, onSuccess)
                                    },
                                    onDeleteFriend = { friend ->
                                        viewModel.deleteParticipant(friend)
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = context.getString(R.string.friends_deleted_snackbar, friend.name),
                                                actionLabel = context.getString(R.string.action_undo),
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.undoDeleteParticipant()
                                            }
                                        }
                                    },
                                    onClearAllFriends = { viewModel.clearAllParticipants() },
                                    onClearError = { viewModel.clearFormError() },
                                )

                                AppTab.HISTORY -> HistoryScreen(
                                    uiState = uiState,
                                    onClearHistory = { viewModel.clearHistory() },
                                    onBuildShareText = { round, anon ->
                                        viewModel.buildShareableRoundText(round, anon)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showResetHistoryDialog = false },
            title = { Text(stringResource(R.string.history_clear_dialog_title)) },
            text = { Text(stringResource(R.string.history_clear_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearHistory()
                        showResetHistoryDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_history_dialog_button"),
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetHistoryDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

private fun tabLabelRes(tab: AppTab): Int = when (tab) {
    AppTab.DRAW -> R.string.nav_draw
    AppTab.FRIENDS -> R.string.nav_friends
    AppTab.HISTORY -> R.string.nav_history
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.DRAW -> if (selected) Icons.Rounded.CardGiftcard else Icons.Outlined.CardGiftcard
    AppTab.FRIENDS -> if (selected) Icons.Rounded.People else Icons.Outlined.PeopleOutline
    AppTab.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
}
