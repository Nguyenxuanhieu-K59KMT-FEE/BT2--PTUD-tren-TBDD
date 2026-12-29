package com.example.data

import com.example.data.local.ExpenseDao
import com.example.data.local.ExpenseEntity
import com.example.data.local.ExpenseWithParticipants
import com.example.data.local.MemberDao
import com.example.data.local.MemberEntity
import com.example.domain.Expense
import com.example.domain.Member
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed class DeleteMemberResult {
    data object Deleted : DeleteMemberResult()
    data class BlockedInUse(val expenseCount: Int) : DeleteMemberResult()
}

interface SplitRepository {
    val members: Flow<List<Member>>
    val expenses: Flow<List<Expense>>

    suspend fun addMember(name: String): Long
    suspend fun renameMember(memberId: Long, newName: String)
    suspend fun deleteMember(memberId: Long): DeleteMemberResult

    suspend fun addExpense(
        description: String,
        amount: Long,
        payerId: Long,
        orderedParticipantIds: List<Long>,
        dateEpochDay: Long,
    ): Long

    suspend fun updateExpense(
        expenseId: Long,
        description: String,
        amount: Long,
        payerId: Long,
        orderedParticipantIds: List<Long>,
        dateEpochDay: Long,
        createdAtMillis: Long,
    )

    suspend fun deleteExpense(expenseId: Long)
    suspend fun clearAllExpenses()
}

class RoomSplitRepository(
    private val memberDao: MemberDao,
    private val expenseDao: ExpenseDao,
) : SplitRepository {

    override val members: Flow<List<Member>> = memberDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    override val expenses: Flow<List<Expense>> = expenseDao.observeAllWithParticipants().map { list ->
        list.map { it.toDomain() }
    }

    override suspend fun addMember(name: String): Long =
        memberDao.insert(
            MemberEntity(
                name = name.trim(),
                createdAtMillis = System.currentTimeMillis(),
            ),
        )

    override suspend fun renameMember(memberId: Long, newName: String) {
        memberDao.rename(memberId, newName.trim())
    }

    override suspend fun deleteMember(memberId: Long): DeleteMemberResult {
        val usageCount = expenseDao.countExpensesUsingMember(memberId)
        if (usageCount > 0) {
            return DeleteMemberResult.BlockedInUse(usageCount)
        }
        memberDao.deleteById(memberId)
        return DeleteMemberResult.Deleted
    }

    override suspend fun addExpense(
        description: String,
        amount: Long,
        payerId: Long,
        orderedParticipantIds: List<Long>,
        dateEpochDay: Long,
    ): Long = expenseDao.insertExpenseWithParticipants(
        expense = ExpenseEntity(
            description = description.trim(),
            amount = amount,
            payerId = payerId,
            dateEpochDay = dateEpochDay,
            createdAtMillis = System.currentTimeMillis(),
        ),
        orderedParticipantIds = orderedParticipantIds,
    )

    override suspend fun updateExpense(
        expenseId: Long,
        description: String,
        amount: Long,
        payerId: Long,
        orderedParticipantIds: List<Long>,
        dateEpochDay: Long,
        createdAtMillis: Long,
    ) {
        expenseDao.updateExpenseWithParticipants(
            expense = ExpenseEntity(
                id = expenseId,
                description = description.trim(),
                amount = amount,
                payerId = payerId,
                dateEpochDay = dateEpochDay,
                createdAtMillis = createdAtMillis,
            ),
            orderedParticipantIds = orderedParticipantIds,
        )
    }

    override suspend fun deleteExpense(expenseId: Long) {
        expenseDao.deleteExpenseById(expenseId)
    }

    override suspend fun clearAllExpenses() {
        expenseDao.deleteAllExpenses()
    }

    private fun MemberEntity.toDomain(): Member = Member(
        id = id,
        name = name,
        createdAtMillis = createdAtMillis,
    )

    private fun ExpenseWithParticipants.toDomain(): Expense = Expense(
        id = expense.id,
        description = expense.description,
        amount = expense.amount,
        payerId = expense.payerId,
        participantIds = participants.sortedBy { it.orderIndex }.map { it.memberId },
        dateEpochDay = expense.dateEpochDay,
        createdAtMillis = expense.createdAtMillis,
    )
}
