package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.InputValidators
import com.example.domain.Member
import com.example.domain.MemberNameError
import com.example.ui.MainUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InlineErrorMessage
import com.example.ui.components.MemberAvatar

@Composable
fun MembersScreen(
    uiState: MainUiState,
    blockedDeleteMember: Pair<Member, Int>?,
    onDismissBlockedDelete: () -> Unit,
    onAddMemberClick: () -> Unit,
    onRenameMember: (Member) -> Unit,
    onDeleteMemberConfirmed: (Member) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteMember by remember { mutableStateOf<Member?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("members_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "members_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.members_subtitle_count,
                            uiState.members.size,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        if (uiState.members.isEmpty()) {
            item(key = "empty_members") {
                Spacer(modifier = Modifier.height(8.dp))
                EmptyStateCard(
                    icon = Icons.Outlined.GroupAdd,
                    title = stringResource(R.string.members_empty_title),
                    subtitle = stringResource(R.string.members_empty_subtitle),
                    actionLabel = stringResource(R.string.members_add_title),
                    actionTestTag = "empty_add_member_button",
                    onActionClick = onAddMemberClick,
                )
            }
        } else {
            items(
                items = uiState.members,
                key = { it.id },
            ) { member ->
                val usageCount = uiState.memberUsageCount[member.id] ?: 0
                MemberRowCard(
                    member = member,
                    usageCount = usageCount,
                    onRenameClick = { onRenameMember(member) },
                    onDeleteClick = {
                        if (usageCount > 0) {
                            onDeleteMemberConfirmed(member)
                        } else {
                            pendingDeleteMember = member
                        }
                    },
                )
            }
        }
    }

    pendingDeleteMember?.let { member ->
        ConfirmActionDialog(
            title = stringResource(R.string.members_delete_confirm_title),
            message = stringResource(R.string.members_delete_confirm_message, member.name),
            confirmText = stringResource(R.string.action_delete),
            dismissText = stringResource(R.string.action_cancel),
            isDestructive = true,
            confirmTestTag = "confirm_delete_member_button",
            onConfirm = {
                pendingDeleteMember = null
                onDeleteMemberConfirmed(member)
            },
            onDismiss = { pendingDeleteMember = null },
        )
    }

    blockedDeleteMember?.let { (member, count) ->
        AlertDialog(
            onDismissRequest = onDismissBlockedDelete,
            title = {
                Text(
                    text = stringResource(R.string.members_cannot_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.members_cannot_delete_message,
                        member.name,
                        count,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissBlockedDelete,
                    modifier = Modifier.testTag("blocked_delete_ok_button"),
                ) {
                    Text(text = stringResource(R.string.action_close))
                }
            },
        )
    }
}

@Composable
private fun MemberRowCard(
    member: Member,
    usageCount: Int,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_item_${member.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MemberAvatar(name = member.name, id = member.id)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (usageCount > 0) {
                        stringResource(R.string.members_expense_usage_format, usageCount)
                    } else {
                        stringResource(R.string.members_no_expenses_yet)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRenameClick,
                modifier = Modifier.testTag("rename_member_${member.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.members_rename_cd, member.name),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.testTag("delete_member_${member.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.members_delete_cd, member.name),
                    tint = if (usageCount > 0) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
        }
    }
}

@Composable
fun MemberNameDialog(
    title: String,
    initialName: String,
    confirmText: String,
    onValidateAndSave: (String) -> MemberNameError?,
    onDismiss: () -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<MemberNameError?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val errorMessage = when (error) {
        MemberNameError.REQUIRED -> stringResource(R.string.error_member_name_required)
        MemberNameError.TOO_LONG -> stringResource(R.string.error_member_name_too_long)
        MemberNameError.DUPLICATE -> stringResource(R.string.error_member_name_duplicate)
        null -> null
    }

    val trySave = {
        val resultError = onValidateAndSave(name)
        if (resultError != null) {
            error = resultError
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (error != null) error = null
                    },
                    label = { Text(stringResource(R.string.members_name_label)) },
                    placeholder = { Text(stringResource(R.string.members_name_hint)) },
                    singleLine = true,
                    isError = error != null,
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Text(
                                text = "${name.trim().length}/${InputValidators.MAX_MEMBER_NAME_LENGTH}",
                                color = if (name.trim().length > InputValidators.MAX_MEMBER_NAME_LENGTH) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { trySave() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("member_name_input"),
                )
                if (errorMessage != null) {
                    InlineErrorMessage(message = errorMessage)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = trySave,
                modifier = Modifier.testTag("member_dialog_save_button"),
            ) {
                Text(text = confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
