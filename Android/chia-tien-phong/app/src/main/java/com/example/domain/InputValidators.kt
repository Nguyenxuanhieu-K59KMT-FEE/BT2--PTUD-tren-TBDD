package com.example.domain

import java.util.Locale

enum class MemberNameError {
    REQUIRED,
    TOO_LONG,
    DUPLICATE,
}

enum class DescriptionError {
    REQUIRED,
    TOO_LONG,
}

enum class AmountError {
    REQUIRED,
    INVALID,
    OUT_OF_RANGE,
}

enum class PayerError {
    REQUIRED,
}

enum class ParticipantsError {
    EMPTY,
}

object InputValidators {
    const val MAX_MEMBER_NAME_LENGTH = 30
    const val MAX_EXPENSE_DESCRIPTION_LENGTH = 60
    const val MIN_EXPENSE_AMOUNT = 1_000L
    const val MAX_EXPENSE_AMOUNT = 100_000_000L

    private val VIETNAMESE_LOCALE: Locale = Locale.forLanguageTag("vi")

    fun normalizeMemberNameForCompare(name: String): String =
        name.trim().lowercase(VIETNAMESE_LOCALE)

    fun validateMemberName(
        rawName: String,
        existingMembers: List<Member>,
        excludingMemberId: Long? = null,
    ): MemberNameError? {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return MemberNameError.REQUIRED
        if (trimmed.length > MAX_MEMBER_NAME_LENGTH) return MemberNameError.TOO_LONG

        val normalized = normalizeMemberNameForCompare(trimmed)
        val hasDuplicate = existingMembers.any { member ->
            member.id != excludingMemberId &&
                normalizeMemberNameForCompare(member.name) == normalized
        }
        return if (hasDuplicate) MemberNameError.DUPLICATE else null
    }

    fun validateDescription(rawDescription: String): DescriptionError? {
        val trimmed = rawDescription.trim()
        if (trimmed.isEmpty()) return DescriptionError.REQUIRED
        if (trimmed.length > MAX_EXPENSE_DESCRIPTION_LENGTH) return DescriptionError.TOO_LONG
        return null
    }

    fun validateAmount(rawAmount: String): Pair<Long?, AmountError?> {
        val trimmed = rawAmount.trim()
        if (trimmed.isEmpty()) return null to AmountError.REQUIRED
        val parsed = MoneyFormatter.parseAmountInput(trimmed)
            ?: return null to AmountError.INVALID
        if (parsed < MIN_EXPENSE_AMOUNT || parsed > MAX_EXPENSE_AMOUNT) {
            return null to AmountError.OUT_OF_RANGE
        }
        return parsed to null
    }
}
