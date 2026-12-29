package com.example.domain

/**
 * Thành viên trong phòng trọ.
 */
data class Member(
    val id: Long,
    val name: String,
    val createdAtMillis: Long = 0L,
)

/**
 * Khoản chi tiêu chung.
 *
 * @property amount Số tiền nguyên (VNĐ, dùng Long để tránh sai số số thực).
 * @property payerId ID của thành viên đã trả tiền.
 * @property participantIds Danh sách ID những người cùng chia, giữ đúng thứ tự để cộng tiền lẻ xác định.
 * @property dateEpochDay Ngày chi tính theo epoch day (LocalDate.toEpochDay()).
 */
data class Expense(
    val id: Long,
    val description: String,
    val amount: Long,
    val payerId: Long,
    val participantIds: List<Long>,
    val dateEpochDay: Long,
    val createdAtMillis: Long = 0L,
)

/**
 * Tổng kết tài chính của một thành viên.
 *
 * @property netBalance = totalPaid - totalOwed.
 *   > 0: Được nhận tiền.
 *   < 0: Cần trả tiền.
 *   == 0: Hòa.
 */
data class MemberBalance(
    val member: Member,
    val totalPaid: Long,
    val totalOwed: Long,
    val netBalance: Long,
)

/**
 * Một gợi ý chuyển tiền: [fromMember] trả [toMember] số tiền [amount] (VNĐ).
 */
data class TransferSuggestion(
    val fromMember: Member,
    val toMember: Member,
    val amount: Long,
)

/**
 * Kết quả tổng hợp toàn bộ khoản chi trong tháng.
 */
data class SettlementResult(
    val totalExpense: Long,
    val balances: List<MemberBalance>,
    val transfers: List<TransferSuggestion>,
) {
    val totalNetBalance: Long
        get() = balances.sumOf { it.netBalance }
}
