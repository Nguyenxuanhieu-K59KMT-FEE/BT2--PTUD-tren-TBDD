package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DeleteMemberResult
import com.example.data.SplitRepository
import com.example.domain.AmountError
import com.example.domain.DescriptionError
import com.example.domain.Expense
import com.example.domain.ExpenseSplitter
import com.example.domain.InputValidators
import com.example.domain.Member
import com.example.domain.MemberNameError
import com.example.domain.MoneyFormatter
import com.example.domain.ParticipantsError
import com.example.domain.PayerError
import com.example.domain.SettlementResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    EXPENSES,
    MEMBERS,
    RESULTS,
}

data class MainUiState(
    val isLoading: Boolean = true,
    val members: List<Member> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val memberById: Map<Long, Member> = emptyMap(),
    val memberUsageCount: Map<Long, Int> = emptyMap(),
    val settlement: SettlementResult = SettlementResult(
        totalExpense = 0L,
        balances = emptyList(),
        transfers = emptyList(),
    ),
)

data class ExpenseFormState(
    val editingExpenseId: Long? = null,
    val originalCreatedAtMillis: Long = 0L,
    val description: String = "",
    val amountInput: String = "",
    val payerId: Long? = null,
    val selectedParticipantIds: Set<Long> = emptySet(),
    val dateEpochDay: Long = MoneyFormatter.todayEpochDay(),
    val descriptionError: DescriptionError? = null,
    val amountError: AmountError? = null,
    val payerError: PayerError? = null,
    val participantsError: ParticipantsError? = null,
)

class AppViewModel(
    private val repository: SplitRepository,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        repository.members,
        repository.expenses,
    ) { members, expenses ->
        val memberById = members.associateBy { it.id }
        val usageCounts = mutableMapOf<Long, Int>()
        members.forEach { usageCounts[it.id] = 0 }
        for (expense in expenses) {
            val involved = buildSet {
                add(expense.payerId)
                addAll(expense.participantIds)
            }
            for (memberId in involved) {
                usageCounts[memberId] = (usageCounts[memberId] ?: 0) + 1
            }
        }
        val settlement = ExpenseSplitter.calculateSettlement(members, expenses)
        MainUiState(
            isLoading = false,
            members = members,
            expenses = expenses,
            memberById = memberById,
            memberUsageCount = usageCounts,
            settlement = settlement,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MainUiState(isLoading = true),
    )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _blockedDeleteMember = MutableStateFlow<Pair<Member, Int>?>(null)
    val blockedDeleteMember: StateFlow<Pair<Member, Int>?> = _blockedDeleteMember

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun dismissBlockedDeleteDialog() {
        _blockedDeleteMember.value = null
    }

    fun validateMemberName(
        rawName: String,
        excludingMemberId: Long? = null,
    ): MemberNameError? = InputValidators.validateMemberName(
        rawName = rawName,
        existingMembers = uiState.value.members,
        excludingMemberId = excludingMemberId,
    )

    fun addMember(name: String, onSuccess: () -> Unit = {}): MemberNameError? {
        val error = validateMemberName(name)
        if (error != null) return error
        viewModelScope.launch {
            repository.addMember(name)
            onSuccess()
        }
        return null
    }

    fun renameMember(
        memberId: Long,
        newName: String,
        onSuccess: () -> Unit = {},
    ): MemberNameError? {
        val error = validateMemberName(newName, excludingMemberId = memberId)
        if (error != null) return error
        viewModelScope.launch {
            repository.renameMember(memberId, newName)
            onSuccess()
        }
        return null
    }

    fun requestDeleteMember(member: Member) {
        viewModelScope.launch {
            when (val result = repository.deleteMember(member.id)) {
                is DeleteMemberResult.Deleted -> {
                    _snackbarMessage.value = "Đã xóa thành viên “${member.name}”."
                }
                is DeleteMemberResult.BlockedInUse -> {
                    _blockedDeleteMember.value = member to result.expenseCount
                }
            }
        }
    }

    fun saveExpense(
        form: ExpenseFormState,
        onValidationFailed: (ExpenseFormState) -> Unit,
        onSaved: () -> Unit,
    ) {
        val currentMembers = uiState.value.members
        val validMemberIds = currentMembers.map { it.id }.toSet()

        val descriptionError = InputValidators.validateDescription(form.description)
        val (parsedAmount, amountError) = InputValidators.validateAmount(form.amountInput)
        val payerError = if (form.payerId == null || form.payerId !in validMemberIds) {
            PayerError.REQUIRED
        } else {
            null
        }
        // Bảo toàn đúng thứ tự danh sách thành viên để cộng tiền lẻ xác định.
        val orderedParticipants = currentMembers
            .map { it.id }
            .filter { it in form.selectedParticipantIds }
        val participantsError = if (orderedParticipants.isEmpty()) {
            ParticipantsError.EMPTY
        } else {
            null
        }

        if (descriptionError != null ||
            amountError != null ||
            payerError != null ||
            participantsError != null ||
            parsedAmount == null ||
            form.payerId == null
        ) {
            onValidationFailed(
                form.copy(
                    descriptionError = descriptionError,
                    amountError = amountError,
                    payerError = payerError,
                    participantsError = participantsError,
                ),
            )
            return
        }

        viewModelScope.launch {
            if (form.editingExpenseId == null) {
                repository.addExpense(
                    description = form.description,
                    amount = parsedAmount,
                    payerId = form.payerId,
                    orderedParticipantIds = orderedParticipants,
                    dateEpochDay = form.dateEpochDay,
                )
            } else {
                repository.updateExpense(
                    expenseId = form.editingExpenseId,
                    description = form.description,
                    amount = parsedAmount,
                    payerId = form.payerId,
                    orderedParticipantIds = orderedParticipants,
                    dateEpochDay = form.dateEpochDay,
                    createdAtMillis = form.originalCreatedAtMillis,
                )
            }
            onSaved()
        }
    }

    fun deleteExpense(expenseId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
            onDeleted()
        }
    }

    fun startNewMonth(doneMessage: String) {
        viewModelScope.launch {
            repository.clearAllExpenses()
            _snackbarMessage.value = doneMessage
        }
    }

    fun createNewExpenseFormState(): ExpenseFormState {
        val members = uiState.value.members
        return ExpenseFormState(
            payerId = members.firstOrNull()?.id,
            selectedParticipantIds = members.map { it.id }.toSet(),
            dateEpochDay = MoneyFormatter.todayEpochDay(),
        )
    }

    fun createEditExpenseFormState(expense: Expense): ExpenseFormState =
        ExpenseFormState(
            editingExpenseId = expense.id,
            originalCreatedAtMillis = expense.createdAtMillis,
            description = expense.description,
            amountInput = expense.amount.toString(),
            payerId = expense.payerId,
            selectedParticipantIds = expense.participantIds.toSet(),
            dateEpochDay = expense.dateEpochDay,
        )

    class Factory(private val repository: SplitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
                return AppViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
