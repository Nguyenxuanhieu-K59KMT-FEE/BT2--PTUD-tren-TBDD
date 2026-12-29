package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.domain.AmountError
import com.example.domain.DescriptionError
import com.example.domain.ExpenseSplitter
import com.example.domain.InputValidators
import com.example.domain.Member
import com.example.domain.MoneyFormatter
import com.example.domain.ParticipantsError
import com.example.domain.PayerError
import com.example.ui.ExpenseFormState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.InlineErrorMessage
import com.example.ui.components.MemberAvatar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseEditorDialog(
    initialForm: ExpenseFormState,
    members: List<Member>,
    onSave: (ExpenseFormState, onValidationFailed: (ExpenseFormState) -> Unit) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var form by remember(initialForm) { mutableStateOf(initialForm) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isEditing = form.editingExpenseId != null
    val orderedSelectedMembers = remember(members, form.selectedParticipantIds) {
        members.filter { it.id in form.selectedParticipantIds }
    }
    val parsedPreviewAmount = remember(form.amountInput) {
        MoneyFormatter.parseAmountInput(form.amountInput)
    }

    val descriptionErrorText = when (form.descriptionError) {
        DescriptionError.REQUIRED -> stringResource(R.string.error_description_required)
        DescriptionError.TOO_LONG -> stringResource(R.string.error_description_too_long)
        null -> null
    }
    val amountErrorText = when (form.amountError) {
        AmountError.REQUIRED -> stringResource(R.string.error_amount_required)
        AmountError.INVALID -> stringResource(R.string.error_amount_invalid)
        AmountError.OUT_OF_RANGE -> stringResource(R.string.error_amount_range)
        null -> null
    }
    val payerErrorText = when (form.payerError) {
        PayerError.REQUIRED -> stringResource(R.string.error_payer_required)
        null -> null
    }
    val participantsErrorText = when (form.participantsError) {
        ParticipantsError.EMPTY -> stringResource(R.string.error_participants_required)
        null -> null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
    ) {
        BackHandler(onBack = onDismiss)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isEditing) {
                                stringResource(R.string.expense_form_edit_title)
                            } else {
                                stringResource(R.string.expense_form_add_title)
                            },
                            style = MaterialTheme.typography.titleLarge,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("expense_editor_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.action_close),
                            )
                        }
                    },
                    actions = {
                        if (isEditing) {
                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.testTag("expense_editor_delete_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.expense_delete_cd),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                onSave(form) { updatedWithErrors ->
                                    form = updatedWithErrors
                                }
                            },
                            modifier = Modifier.testTag("expense_editor_save_top_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_save),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // 1. Nội dung khoản chi
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = form.description,
                            onValueChange = {
                                form = form.copy(description = it, descriptionError = null)
                            },
                            label = { Text(stringResource(R.string.expense_field_description)) },
                            placeholder = { Text(stringResource(R.string.expense_field_description_hint)) },
                            singleLine = true,
                            isError = form.descriptionError != null,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    Text(
                                        text = "${form.description.trim().length}/${InputValidators.MAX_EXPENSE_DESCRIPTION_LENGTH}",
                                        color = if (form.description.trim().length > InputValidators.MAX_EXPENSE_DESCRIPTION_LENGTH) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_description_input"),
                        )
                        if (descriptionErrorText != null) {
                            InlineErrorMessage(message = descriptionErrorText)
                        }
                    }

                    // 2. Số tiền
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = form.amountInput,
                            onValueChange = { raw ->
                                // Giữ lại ký tự người dùng nhập để validator bắt chính xác nếu gõ sai.
                                form = form.copy(amountInput = raw, amountError = null)
                            },
                            label = { Text(stringResource(R.string.expense_field_amount)) },
                            placeholder = { Text(stringResource(R.string.expense_field_amount_hint)) },
                            suffix = { Text(stringResource(R.string.currency_suffix)) },
                            singleLine = true,
                            isError = form.amountError != null,
                            supportingText = {
                                if (parsedPreviewAmount != null && parsedPreviewAmount > 0L && form.amountError == null) {
                                    Text(
                                        text = "= ${MoneyFormatter.formatVnd(parsedPreviewAmount)}",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                } else {
                                    Text(text = stringResource(R.string.expense_field_amount_hint))
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_amount_input"),
                        )
                        if (amountErrorText != null) {
                            InlineErrorMessage(message = amountErrorText)
                        }
                    }

                    // 3. Ngày chi
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.expense_field_date),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showDatePicker = true }
                                .testTag("expense_date_picker_field"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = stringResource(R.string.expense_field_date_cd),
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = MoneyFormatter.formatDate(form.dateEpochDay),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    // 4. Người trả
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.expense_field_payer),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            members.forEach { member ->
                                val selected = form.payerId == member.id
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        form = form.copy(payerId = member.id, payerError = null)
                                    },
                                    label = { Text(text = member.name) },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    modifier = Modifier.testTag("payer_chip_${member.id}"),
                                )
                            }
                        }
                        if (payerErrorText != null) {
                            InlineErrorMessage(message = payerErrorText)
                        }
                    }

                    // 5. Những người cùng chia
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.expense_field_participants),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row {
                                TextButton(
                                    onClick = {
                                        form = form.copy(
                                            selectedParticipantIds = members.map { it.id }.toSet(),
                                            participantsError = null,
                                        )
                                    },
                                    modifier = Modifier.testTag("select_all_participants_button"),
                                ) {
                                    Text(stringResource(R.string.action_select_all))
                                }
                                TextButton(
                                    onClick = {
                                        form = form.copy(
                                            selectedParticipantIds = emptySet(),
                                            participantsError = null,
                                        )
                                    },
                                    modifier = Modifier.testTag("clear_all_participants_button"),
                                ) {
                                    Text(stringResource(R.string.action_clear_all))
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                members.forEachIndexed { index, member ->
                                    val checked = member.id in form.selectedParticipantIds
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val updated = if (checked) {
                                                    form.selectedParticipantIds - member.id
                                                } else {
                                                    form.selectedParticipantIds + member.id
                                                }
                                                form = form.copy(
                                                    selectedParticipantIds = updated,
                                                    participantsError = null,
                                                )
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                            .testTag("participant_row_${member.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { isChecked ->
                                                val updated = if (isChecked) {
                                                    form.selectedParticipantIds + member.id
                                                } else {
                                                    form.selectedParticipantIds - member.id
                                                }
                                                form = form.copy(
                                                    selectedParticipantIds = updated,
                                                    participantsError = null,
                                                )
                                            },
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        MemberAvatar(
                                            name = member.name,
                                            id = member.id,
                                            size = 32.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (index < members.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        )
                                    }
                                }
                            }
                        }

                        if (participantsErrorText != null) {
                            InlineErrorMessage(message = participantsErrorText)
                        }
                    }

                    // 6. Xem trước cách chia khi đã nhập số tiền hợp lệ
                    if (parsedPreviewAmount != null &&
                        parsedPreviewAmount in InputValidators.MIN_EXPENSE_AMOUNT..InputValidators.MAX_EXPENSE_AMOUNT &&
                        orderedSelectedMembers.isNotEmpty()
                    ) {
                        val previewShares = ExpenseSplitter.splitAmountEqually(
                            amount = parsedPreviewAmount,
                            participantIds = orderedSelectedMembers.map { it.id },
                        )
                        val remainder = (parsedPreviewAmount % orderedSelectedMembers.size.toLong()).toInt()

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.expense_split_preview_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                orderedSelectedMembers.forEach { member ->
                                    val share = previewShares[member.id] ?: 0L
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = MoneyFormatter.formatVnd(share),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                if (remainder > 0) {
                                    Text(
                                        text = stringResource(
                                            R.string.expense_split_remainder_note,
                                            remainder,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onSave(form) { updatedWithErrors ->
                                form = updatedWithErrors
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("expense_editor_save_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_save),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = MoneyFormatter.epochDayToUtcMillis(form.dateEpochDay),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            form = form.copy(
                                dateEpochDay = MoneyFormatter.utcMillisToEpochDay(millis),
                            )
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && form.editingExpenseId != null) {
        val expenseAmount = MoneyFormatter.parseAmountInput(initialForm.amountInput) ?: 0L
        ConfirmActionDialog(
            title = stringResource(R.string.expense_delete_confirm_title),
            message = stringResource(
                R.string.expense_delete_confirm_message,
                initialForm.description,
                MoneyFormatter.formatVnd(expenseAmount),
            ),
            confirmText = stringResource(R.string.action_delete),
            dismissText = stringResource(R.string.action_cancel),
            isDestructive = true,
            confirmTestTag = "confirm_delete_expense_button",
            onConfirm = {
                showDeleteConfirm = false
                form.editingExpenseId?.let(onDelete)
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}
