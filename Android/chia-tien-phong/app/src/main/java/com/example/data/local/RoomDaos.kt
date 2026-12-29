package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY createdAtMillis ASC, id ASC")
    fun observeAll(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members ORDER BY createdAtMillis ASC, id ASC")
    suspend fun getAll(): List<MemberEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(member: MemberEntity): Long

    @Query("UPDATE members SET name = :newName WHERE id = :memberId")
    suspend fun rename(memberId: Long, newName: String)

    @Query("DELETE FROM members WHERE id = :memberId")
    suspend fun deleteById(memberId: Long)
}

@Dao
interface ExpenseDao {
    @Transaction
    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllWithParticipants(): Flow<List<ExpenseWithParticipants>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<ExpenseParticipantEntity>)

    @Query("DELETE FROM expense_participants WHERE expenseId = :expenseId")
    suspend fun deleteParticipantsForExpense(expenseId: Long)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpenseById(expenseId: Long)

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()

    @Query(
        "SELECT COUNT(DISTINCT id) FROM expenses " +
            "WHERE payerId = :memberId " +
            "OR id IN (SELECT expenseId FROM expense_participants WHERE memberId = :memberId)",
    )
    suspend fun countExpensesUsingMember(memberId: Long): Int

    @Transaction
    suspend fun insertExpenseWithParticipants(
        expense: ExpenseEntity,
        orderedParticipantIds: List<Long>,
    ): Long {
        val expenseId = insertExpense(expense)
        val rows = orderedParticipantIds.distinct().mapIndexed { index, memberId ->
            ExpenseParticipantEntity(
                expenseId = expenseId,
                memberId = memberId,
                orderIndex = index,
            )
        }
        insertParticipants(rows)
        return expenseId
    }

    @Transaction
    suspend fun updateExpenseWithParticipants(
        expense: ExpenseEntity,
        orderedParticipantIds: List<Long>,
    ) {
        updateExpense(expense)
        deleteParticipantsForExpense(expense.id)
        val rows = orderedParticipantIds.distinct().mapIndexed { index, memberId ->
            ExpenseParticipantEntity(
                expenseId = expense.id,
                memberId = memberId,
                orderIndex = index,
            )
        }
        insertParticipants(rows)
    }
}
