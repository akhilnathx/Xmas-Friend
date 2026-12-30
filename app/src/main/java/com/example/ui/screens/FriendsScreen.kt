package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ParticipantEntity
import com.example.ui.KrisKringleUiState
import com.example.ui.components.FestiveEmptyState
import com.example.ui.components.OrnamentAvatar
import com.example.ui.theme.BurnishedGold

@Composable
fun FriendsScreen(
    uiState: KrisKringleUiState,
    onAddFriend: (name: String, wishlist: String, onSuccess: () -> Unit) -> Unit,
    onUpdateFriend: (ParticipantEntity, name: String, wishlist: String, onSuccess: () -> Unit) -> Unit,
    onDeleteFriend: (ParticipantEntity) -> Unit,
    onClearAllFriends: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameInput by remember { mutableStateOf("") }
    var wishlistInput by remember { mutableStateOf("") }
    var editingFriend by remember { mutableStateOf<ParticipantEntity?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }
    // When anonymous mode is on, mask alias badges & allow masking names in public
    var maskRoster by remember { mutableStateOf(false) }

    val errorText = when (uiState.friendFormError) {
        "EMPTY_NAME" -> stringResource(R.string.friends_error_empty)
        "DUPLICATE_NAME" -> stringResource(R.string.friends_error_duplicate)
        else -> null
    }

    val submitFriend = {
        onAddFriend(nameInput, wishlistInput) {
            nameInput = ""
            wishlistInput = ""
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.friends_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${stringResource(R.string.friends_subtitle)} • ${stringResource(R.string.friends_count, uiState.participants.size)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    if (uiState.participants.isNotEmpty()) {
                        IconButton(
                            onClick = { maskRoster = !maskRoster },
                            modifier = Modifier.testTag("mask_friends_button"),
                        ) {
                            Icon(
                                imageVector = if (maskRoster) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = stringResource(R.string.friends_hide_details),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("clear_all_friends_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_all),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }

        // Add Friend + Wishlist Input Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            if (uiState.friendFormError != null) onClearError()
                        },
                        label = { Text(stringResource(R.string.friends_name_label)) },
                        placeholder = { Text(stringResource(R.string.friends_name_placeholder)) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        isError = errorText != null,
                        supportingText = errorText?.let { msg -> { Text(msg) } },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_name_input"),
                    )

                    OutlinedTextField(
                        value = wishlistInput,
                        onValueChange = { wishlistInput = it },
                        label = { Text(stringResource(R.string.friends_wishlist_label)) },
                        placeholder = { Text(stringResource(R.string.friends_wishlist_placeholder)) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_wishlist_icon),
                                tint = BurnishedGold,
                            )
                        },
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitFriend() }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_wishlist_input"),
                    )

                    Button(
                        onClick = submitFriend,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("add_friend_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.friends_add_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        if (uiState.participants.isEmpty()) {
            item {
                FestiveEmptyState(
                    imageRes = R.drawable.img_empty_friends,
                    imageContentDescription = stringResource(R.string.cd_empty_friends),
                    title = stringResource(R.string.friends_empty_title),
                    body = stringResource(R.string.friends_empty_body),
                )
            }
        } else {
            itemsIndexed(
                items = uiState.participants,
                key = { _, friend -> friend.id },
            ) { index, friend ->
                FriendListItem(
                    friend = friend,
                    index = index,
                    anonymousMode = uiState.preferences.anonymousMode,
                    maskRoster = maskRoster,
                    onEdit = { editingFriend = friend },
                    onDelete = { onDeleteFriend(friend) },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    editingFriend?.let { friend ->
        EditFriendDialog(
            friend = friend,
            errorText = errorText,
            onDismiss = {
                editingFriend = null
                onClearError()
            },
            onSave = { newName, newWishlist ->
                onUpdateFriend(friend, newName, newWishlist) {
                    editingFriend = null
                }
            },
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.friends_clear_dialog_title)) },
            text = { Text(stringResource(R.string.friends_clear_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllFriends()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_friends_button"),
                ) {
                    Text(stringResource(R.string.action_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun FriendListItem(
    friend: ParticipantEntity,
    index: Int,
    anonymousMode: Boolean,
    maskRoster: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var revealAlias by remember(anonymousMode, maskRoster) { mutableStateOf(!anonymousMode && !maskRoster) }
    var expandWishlist by remember(maskRoster) { mutableStateOf(false) }

    val displayName = if (maskRoster) "Secret Friend #${index + 1}" else friend.name
    val hasWishlist = friend.wishlist.isNotBlank()

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("friend_item_card_${friend.id}"),
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OrnamentAvatar(
                    label = friend.name,
                    colorIndex = friend.colorIndex,
                    size = 44.dp,
                    masked = maskRoster,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Secret Alias chip (hidden behind tap when Anonymous Mode is ON to protect surprise!)
                        Surface(
                            onClick = { if (!maskRoster) revealAlias = !revealAlias },
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(99.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (revealAlias && !maskRoster) {
                                        friend.alias
                                    } else {
                                        stringResource(R.string.friends_alias_hidden)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }

                        if (hasWishlist) {
                            Surface(
                                onClick = { expandWishlist = !expandWishlist },
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(99.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.friends_wishlist_saved),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_friend_button_${friend.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_friend),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_friend_button_${friend.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_friend),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            AnimatedVisibility(visible = expandWishlist && hasWishlist && !maskRoster) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, end = 10.dp),
                ) {
                    Text(
                        text = friend.wishlist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditFriendDialog(
    friend: ParticipantEntity,
    errorText: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember(friend) { mutableStateOf(friend.name) }
    var wishlist by remember(friend) { mutableStateOf(friend.wishlist) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.friends_edit_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.friends_name_label)) },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_friend_name_input"),
                )
                OutlinedTextField(
                    value = wishlist,
                    onValueChange = { wishlist = it },
                    label = { Text(stringResource(R.string.friends_wishlist_label)) },
                    placeholder = { Text(stringResource(R.string.friends_wishlist_placeholder)) },
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_friend_wishlist_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, wishlist) },
                modifier = Modifier.testTag("save_edit_friend_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
