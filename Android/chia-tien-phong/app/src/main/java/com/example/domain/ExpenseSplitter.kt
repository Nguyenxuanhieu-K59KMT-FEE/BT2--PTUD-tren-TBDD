package com.example.domain

/**
 * Các hàm thuần tính toán chia tiền phòng và gợi ý chuyển tiền tối ưu.
 * Toàn bộ phép tính sử dụng số nguyên Long, tuyệt đối không dùng số thực.
 */
object ExpenseSplitter {

    /**
     * Chia đều [amount] cho danh sách [participantIds] (loại bỏ trùng lặp nhưng giữ nguyên thứ tự).
     * Phần tiền lẻ (amount % count) được cộng thêm 1 đồng lần lượt cho những người đầu danh sách
     * để tổng các phần luôn đúng bằng [amount].
     */
    fun splitAmountEqually(amount: Long, participantIds: List<Long>): Map<Long, Long> {
        require(amount >= 0L) { "Số tiền không được âm" }
        val uniqueOrderedIds = participantIds.distinct()
        require(uniqueOrderedIds.isNotEmpty()) { "Cần ít nhất 1 người cùng chia" }

        val count = uniqueOrderedIds.size.toLong()
        val baseShare = amount / count
        val remainder = (amount % count).toInt()

        val result = LinkedHashMap<Long, Long>(uniqueOrderedIds.size)
        uniqueOrderedIds.forEachIndexed { index, memberId ->
            val extra = if (index < remainder) 1L else 0L
            result[memberId] = baseShare + extra
        }
        return result
    }

    /**
     * Tính số tiền đã trả, phải chịu và chênh lệch của từng thành viên.
     * Chênh lệch = đã trả - phải chịu (dương: Được nhận, âm: Cần trả, 0: Hòa).
     */
    fun calculateMemberBalances(
        members: List<Member>,
        expenses: List<Expense>,
    ): List<MemberBalance> {
        val paidByMember = LinkedHashMap<Long, Long>(members.size)
        val owedByMember = LinkedHashMap<Long, Long>(members.size)
        members.forEach { member ->
            paidByMember[member.id] = 0L
            owedByMember[member.id] = 0L
        }

        val memberOrderIndex = members.withIndex().associate { (index, member) -> member.id to index }

        for (expense in expenses) {
            if (expense.amount <= 0L) continue

            // Cộng tiền đã trả cho người trả (nếu người trả có trong danh sách thành viên).
            if (paidByMember.containsKey(expense.payerId)) {
                paidByMember[expense.payerId] = (paidByMember[expense.payerId] ?: 0L) + expense.amount
            }

            // Sắp xếp người cùng chia theo đúng thứ tự được lưu (hoặc fallback theo thứ tự thành viên).
            val orderedParticipants = expense.participantIds
                .distinct()
                .filter { owedByMember.containsKey(it) }
                .ifEmpty { continue }

            val shares = splitAmountEqually(expense.amount, orderedParticipants)
            for ((memberId, share) in shares) {
                owedByMember[memberId] = (owedByMember[memberId] ?: 0L) + share
            }
        }

        return members
            .sortedBy { memberOrderIndex[it.id] ?: Int.MAX_VALUE }
            .map { member ->
                val paid = paidByMember[member.id] ?: 0L
                val owed = owedByMember[member.id] ?: 0L
                MemberBalance(
                    member = member,
                    totalPaid = paid,
                    totalOwed = owed,
                    netBalance = paid - owed,
                )
            }
    }

    /**
     * Gợi ý danh sách chuyển tiền với ít lượt chuyển nhất có thể:
     * 1. Ghép trước các cặp có số tiền cần trả và được nhận bằng nhau chính xác.
     * 2. Sau đó ghép tham lam người cần trả nhiều nhất với người được nhận nhiều nhất.
     */
    fun suggestTransfers(balances: List<MemberBalance>): List<TransferSuggestion> {
        data class MutableBalance(val member: Member, var amount: Long)

        val debtors = balances
            .filter { it.netBalance < 0L }
            .map { MutableBalance(it.member, -it.netBalance) }
            .toMutableList()
        val creditors = balances
            .filter { it.netBalance > 0L }
            .map { MutableBalance(it.member, it.netBalance) }
            .toMutableList()

        val transfers = mutableListOf<TransferSuggestion>()

        // Bước 1: Ghép các cặp đối ứng chính xác để giảm số lượt chuyển.
        debtors.sortWith(compareByDescending<MutableBalance> { it.amount }.thenBy { it.member.id })
        creditors.sortWith(compareByDescending<MutableBalance> { it.amount }.thenBy { it.member.id })

        var dIdx = 0
        while (dIdx < debtors.size) {
            val debtor = debtors[dIdx]
            if (debtor.amount == 0L) {
                dIdx++
                continue
            }
            val exactCreditorIndex = creditors.indexOfFirst { it.amount == debtor.amount && it.amount > 0L }
            if (exactCreditorIndex != -1) {
                val creditor = creditors[exactCreditorIndex]
                transfers.add(
                    TransferSuggestion(
                        fromMember = debtor.member,
                        toMember = creditor.member,
                        amount = debtor.amount,
                    ),
                )
                debtor.amount = 0L
                creditor.amount = 0L
            }
            dIdx++
        }

        // Bước 2: Ghép tham lam người nợ lớn nhất với người nhận lớn nhất cho phần còn lại.
        while (true) {
            val remainingDebtors = debtors.filter { it.amount > 0L }
                .sortedWith(compareByDescending<MutableBalance> { it.amount }.thenBy { it.member.id })
            val remainingCreditors = creditors.filter { it.amount > 0L }
                .sortedWith(compareByDescending<MutableBalance> { it.amount }.thenBy { it.member.id })

            if (remainingDebtors.isEmpty() || remainingCreditors.isEmpty()) break

            val topDebtor = remainingDebtors.first()
            val topCreditor = remainingCreditors.first()
            val transferAmount = minOf(topDebtor.amount, topCreditor.amount)

            if (transferAmount <= 0L) break

            transfers.add(
                TransferSuggestion(
                    fromMember = topDebtor.member,
                    toMember = topCreditor.member,
                    amount = transferAmount,
                ),
            )
            topDebtor.amount -= transferAmount
            topCreditor.amount -= transferAmount
        }

        return transfers
    }

    /**
     * Tính toàn bộ kết quả chia tiền gồm tổng chi, bảng tổng kết từng người và gợi ý chuyển tiền.
     */
    fun calculateSettlement(
        members: List<Member>,
        expenses: List<Expense>,
    ): SettlementResult {
        val totalExpense = expenses.sumOf { it.amount }
        val balances = calculateMemberBalances(members, expenses)
        val transfers = suggestTransfers(balances)
        return SettlementResult(
            totalExpense = totalExpense,
            balances = balances,
            transfers = transfers,
        )
    }

    /**
     * Tạo nội dung chia sẻ dạng chữ thuần tiếng Việt để gửi qua Zalo, Messenger, SMS,...
     */
    fun buildShareText(
        settlement: SettlementResult,
        expenseCount: Int,
        dateLabel: String,
    ): String = buildString {
        appendLine("KẾT QUẢ CHIA TIỀN PHÒNG ($dateLabel)")
        appendLine("Tổng chi: ${MoneyFormatter.formatVnd(settlement.totalExpense)} ($expenseCount khoản chi)")
        appendLine()
        appendLine("1. Tổng kết từng người:")
        for (balance in settlement.balances) {
            val status = when {
                balance.netBalance > 0L -> "Được nhận ${MoneyFormatter.formatVnd(balance.netBalance)}"
                balance.netBalance < 0L -> "Cần trả ${MoneyFormatter.formatVnd(-balance.netBalance)}"
                else -> "Hòa 0 đ"
            }
            appendLine(
                "- ${balance.member.name}: đã trả ${MoneyFormatter.formatVnd(balance.totalPaid)}, " +
                    "phải chịu ${MoneyFormatter.formatVnd(balance.totalOwed)} -> $status",
            )
        }
        appendLine()
        appendLine("2. Gợi ý chuyển tiền:")
        if (settlement.transfers.isEmpty()) {
            appendLine("- Mọi người đã hòa tiền, không cần chuyển thêm.")
        } else {
            for (transfer in settlement.transfers) {
                appendLine(
                    "- ${transfer.fromMember.name} trả ${transfer.toMember.name} " +
                        MoneyFormatter.formatVnd(transfer.amount),
                )
            }
        }
    }.trimEnd()
}
