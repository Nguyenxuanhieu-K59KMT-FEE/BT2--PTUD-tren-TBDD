package com.example

import com.example.domain.AmountError
import com.example.domain.DescriptionError
import com.example.domain.Expense
import com.example.domain.ExpenseSplitter
import com.example.domain.InputValidators
import com.example.domain.Member
import com.example.domain.MemberNameError
import com.example.domain.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseSplitterTest {

    private val an = Member(id = 1L, name = "An")
    private val binh = Member(id = 2L, name = "Bình")
    private val chi = Member(id = 3L, name = "Chi")
    private val dung = Member(id = 4L, name = "Dũng")

    @Test
    fun `chia het cho 3 nguoi`() {
        val shares = ExpenseSplitter.splitAmountEqually(
            amount = 150_000L,
            participantIds = listOf(an.id, binh.id, chi.id),
        )
        assertEquals(50_000L, shares[an.id])
        assertEquals(50_000L, shares[binh.id])
        assertEquals(50_000L, shares[chi.id])
        assertEquals(150_000L, shares.values.sum())
    }

    @Test
    fun `chia le 100000 cho 3 nguoi cong 1 dong cho nguoi dau danh sach`() {
        val shares = ExpenseSplitter.splitAmountEqually(
            amount = 100_000L,
            participantIds = listOf(an.id, binh.id, chi.id),
        )
        assertEquals(33_334L, shares[an.id])
        assertEquals(33_333L, shares[binh.id])
        assertEquals(33_333L, shares[chi.id])
        assertEquals(100_000L, shares.values.sum())
    }

    @Test
    fun `chia le du 2 dong cong cho 2 nguoi dau danh sach`() {
        val shares = ExpenseSplitter.splitAmountEqually(
            amount = 100_001L,
            participantIds = listOf(an.id, binh.id, chi.id),
        )
        assertEquals(33_334L, shares[an.id])
        assertEquals(33_334L, shares[binh.id])
        assertEquals(33_333L, shares[chi.id])
        assertEquals(100_001L, shares.values.sum())
    }

    @Test
    fun `nguoi tra khong cung chia`() {
        val members = listOf(an, binh, chi, dung)
        val expenses = listOf(
            Expense(
                id = 1L,
                description = "Mua đồ giúp phòng",
                amount = 90_000L,
                payerId = an.id,
                participantIds = listOf(binh.id, chi.id, dung.id),
                dateEpochDay = 20_000L,
            ),
        )

        val result = ExpenseSplitter.calculateSettlement(members, expenses)
        val byId = result.balances.associateBy { it.member.id }

        assertEquals(90_000L, byId[an.id]?.totalPaid)
        assertEquals(0L, byId[an.id]?.totalOwed)
        assertEquals(90_000L, byId[an.id]?.netBalance)

        listOf(binh, chi, dung).forEach { member ->
            assertEquals(0L, byId[member.id]?.totalPaid)
            assertEquals(30_000L, byId[member.id]?.totalOwed)
            assertEquals(-30_000L, byId[member.id]?.netBalance)
        }
    }

    @Test
    fun `tong chenh lech luon bang 0 voi nhieu khoan chi le`() {
        val members = listOf(an, binh, chi, dung)
        val expenses = listOf(
            Expense(
                id = 1L,
                description = "Tiền điện",
                amount = 100_000L,
                payerId = an.id,
                participantIds = listOf(an.id, binh.id, chi.id),
                dateEpochDay = 20_000L,
            ),
            Expense(
                id = 2L,
                description = "Tiền nước",
                amount = 250_003L,
                payerId = binh.id,
                participantIds = listOf(an.id, binh.id, chi.id, dung.id),
                dateEpochDay = 20_001L,
            ),
            Expense(
                id = 3L,
                description = "Mua rau hộ Dũng và Chi",
                amount = 55_001L,
                payerId = an.id,
                participantIds = listOf(dung.id, chi.id),
                dateEpochDay = 20_002L,
            ),
        )

        val result = ExpenseSplitter.calculateSettlement(members, expenses)
        assertEquals(0L, result.totalNetBalance)
        assertEquals(405_004L, result.totalExpense)
        assertEquals(result.totalExpense, result.balances.sumOf { it.totalPaid })
        assertEquals(result.totalExpense, result.balances.sumOf { it.totalOwed })
    }

    @Test
    fun `khong con ai no sau khi thuc hien tat ca giao dich goi y`() {
        val members = listOf(an, binh, chi, dung)
        val expenses = listOf(
            Expense(
                id = 1L,
                description = "Tiền nhà",
                amount = 3_000_000L,
                payerId = an.id,
                participantIds = listOf(an.id, binh.id, chi.id, dung.id),
                dateEpochDay = 20_000L,
            ),
            Expense(
                id = 2L,
                description = "Tiền chợ",
                amount = 433_335L,
                payerId = binh.id,
                participantIds = listOf(an.id, binh.id, chi.id),
                dateEpochDay = 20_001L,
            ),
            Expense(
                id = 3L,
                description = "Mua nước uống",
                amount = 100_000L,
                payerId = chi.id,
                participantIds = listOf(binh.id, chi.id, dung.id),
                dateEpochDay = 20_002L,
            ),
            Expense(
                id = 4L,
                description = "Sửa bóng đèn",
                amount = 85_001L,
                payerId = dung.id,
                participantIds = listOf(an.id, binh.id, chi.id, dung.id),
                dateEpochDay = 20_003L,
            ),
        )

        val result = ExpenseSplitter.calculateSettlement(members, expenses)
        val remaining = result.balances.associate { it.member.id to it.netBalance }.toMutableMap()

        for (transfer in result.transfers) {
            assertTrue("Số tiền chuyển phải > 0", transfer.amount > 0L)
            remaining[transfer.fromMember.id] = (remaining[transfer.fromMember.id] ?: 0L) + transfer.amount
            remaining[transfer.toMember.id] = (remaining[transfer.toMember.id] ?: 0L) - transfer.amount
        }

        remaining.values.forEach { balanceAfter ->
            assertEquals("Mọi thành viên phải có số dư = 0 sau khi chuyển", 0L, balanceAfter)
        }
        assertTrue(result.transfers.size <= members.size - 1)
    }

    @Test
    fun `goi y chuyen tien ghep cap doi ung truoc de giam luot chuyen`() {
        val members = listOf(an, binh, chi, dung)
        val balances = listOf(
            com.example.domain.MemberBalance(an, 60_000L, 0L, 60_000L),
            com.example.domain.MemberBalance(binh, 40_000L, 0L, 40_000L),
            com.example.domain.MemberBalance(chi, 0L, 60_000L, -60_000L),
            com.example.domain.MemberBalance(dung, 0L, 40_000L, -40_000L),
        )

        val transfers = ExpenseSplitter.suggestTransfers(balances)
        assertEquals(2, transfers.size)
        assertTrue(transfers.any { it.fromMember == chi && it.toMember == an && it.amount == 60_000L })
        assertTrue(transfers.any { it.fromMember == dung && it.toMember == binh && it.amount == 40_000L })
    }

    @Test
    fun `dinh dang tien VND va chuyen doi ngay chinh xac`() {
        assertEquals("0 đ", MoneyFormatter.formatVnd(0L))
        assertEquals("150.000 đ", MoneyFormatter.formatVnd(150_000L))
        assertEquals("100.000.000 đ", MoneyFormatter.formatVnd(100_000_000L))
        assertEquals("-50.000 đ", MoneyFormatter.formatVnd(-50_000L))
        assertEquals(150_000L, MoneyFormatter.parseAmountInput("150.000"))
        assertNull(MoneyFormatter.parseAmountInput("150.5abc"))
    }

    @Test
    fun `kiem tra rang buoc ten thanh vien va khoan chi`() {
        val existing = listOf(an, binh)
        assertEquals(
            MemberNameError.REQUIRED,
            InputValidators.validateMemberName("   ", existing),
        )
        assertEquals(
            MemberNameError.TOO_LONG,
            InputValidators.validateMemberName("A".repeat(31), existing),
        )
        assertEquals(
            MemberNameError.DUPLICATE,
            InputValidators.validateMemberName("bình", existing),
        )
        assertNull(
            InputValidators.validateMemberName("BÌNH", existing, excludingMemberId = binh.id),
        )
        assertEquals(
            DescriptionError.REQUIRED,
            InputValidators.validateDescription(""),
        )
        assertEquals(
            DescriptionError.TOO_LONG,
            InputValidators.validateDescription("X".repeat(61)),
        )
        assertEquals(AmountError.OUT_OF_RANGE, InputValidators.validateAmount("999").second)
        assertEquals(AmountError.OUT_OF_RANGE, InputValidators.validateAmount("100000001").second)
        assertNull(InputValidators.validateAmount("1000").second)
        assertNull(InputValidators.validateAmount("100000000").second)
    }

    @Test
    fun `tao chuoi chia se day du tieng Viet`() {
        val settlement = ExpenseSplitter.calculateSettlement(
            members = listOf(an, binh),
            expenses = listOf(
                Expense(
                    id = 1L,
                    description = "Cơm tối",
                    amount = 100_000L,
                    payerId = an.id,
                    participantIds = listOf(an.id, binh.id),
                    dateEpochDay = 20_000L,
                ),
            ),
        )
        val text = ExpenseSplitter.buildShareText(settlement, expenseCount = 1, dateLabel = "27/12/2026")
        assertTrue(text.contains("KẾT QUẢ CHIA TIỀN PHÒNG"))
        assertTrue(text.contains("Được nhận 50.000 đ"))
        assertTrue(text.contains("Cần trả 50.000 đ"))
        assertTrue(text.contains("Bình trả An 50.000 đ"))
    }
}
