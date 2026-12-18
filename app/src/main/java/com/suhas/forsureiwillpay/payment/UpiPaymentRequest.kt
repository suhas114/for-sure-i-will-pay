package com.suhas.forsureiwillpay.payment

import android.net.Uri
import java.math.BigDecimal

/** Validated UPI handoff data. This class never handles credentials or confirms payment. */
data class UpiPaymentRequest(
    val payeeVpa: String,
    val payeeName: String,
    val amount: String,
    val note: String
) {
    fun validationError(): String? {
        if (!Regex("[A-Za-z0-9._-]{2,256}@[A-Za-z0-9.-]{2,64}").matches(payeeVpa.trim())) {
            return "Enter a valid UPI ID, such as name@bank"
        }
        if (payeeName.isBlank()) return "Enter the payee name"
        if (payeeName.trim().any(Char::isISOControl)) return "Payee name cannot contain control characters"
        if (payeeName.trim().length > 80) return "Payee name must be 80 characters or fewer"
        val normalizedAmount = amount.trim()
        if (normalizedAmount.length > MAX_AMOUNT_LENGTH) {
            return "Amount must be 18 characters or fewer"
        }
        if (!Regex("\\d+(?:\\.\\d{1,2})?").matches(normalizedAmount)) {
            return "Enter a valid amount with up to two decimal places"
        }
        val parsed = normalizedAmount.toBigDecimalOrNull() ?: return "Enter a valid amount"
        if (parsed <= BigDecimal.ZERO) return "Amount must be greater than zero"
        if (note.trim().any(Char::isISOControl)) return "Note cannot contain control characters"
        if (note.trim().length > 80) return "Note must be 80 characters or fewer"
        return null
    }

    fun toUri(): Uri {
        require(validationError() == null) { "Cannot create a UPI URI from an invalid request" }
        return Uri.Builder().scheme("upi").authority("pay")
            .appendQueryParameter("pa", payeeVpa.trim())
            .appendQueryParameter("pn", payeeName.trim())
            .appendQueryParameter("am", amount.trim())
            .appendQueryParameter("cu", "INR")
            .apply { if (note.isNotBlank()) appendQueryParameter("tn", note.trim()) }
            .build()
    }

    private companion object {
        const val MAX_AMOUNT_LENGTH = 18
    }
}
