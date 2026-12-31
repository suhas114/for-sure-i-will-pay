package com.suhas.forsureiwillpay.payment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TransactionRecordTest {
    @Test
    fun fromHandoffCreatesPendingRecordWithReviewedPaymentDetails() {
        val request = UpiPaymentRequest(
            payeeVpa = " merchant@bank ",
            payeeName = " Local Store ",
            amount = "125.50",
            note = "Order 42"
        )

        val record = TransactionRecord.fromHandoff(
            id = "attempt-1",
            request = request,
            createdAtEpochMillis = 1_798_600_000_000L
        )

        assertEquals("attempt-1", record.id)
        assertEquals("merchant@bank", record.payeeVpa)
        assertEquals("Local Store", record.payeeName)
        assertEquals("125.50", record.amount)
        assertEquals("INR", record.currency)
        assertEquals(1_798_600_000_000L, record.createdAtEpochMillis)
        assertEquals(TransactionStatus.PENDING, record.status)
    }

    @Test
    fun fromHandoffRejectsInvalidPaymentRequest() {
        val request = UpiPaymentRequest("invalid-vpa", "Store", "10", "")

        assertThrows(IllegalArgumentException::class.java) {
            TransactionRecord.fromHandoff("attempt-2", request, 1L)
        }
    }

    @Test
    fun fromHandoffRejectsBlankIdAndNegativeTimestamp() {
        val request = UpiPaymentRequest("merchant@bank", "Store", "10", "")

        assertThrows(IllegalArgumentException::class.java) {
            TransactionRecord.fromHandoff(" ", request, 1L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TransactionRecord.fromHandoff("attempt-3", request, -1L)
        }
    }

    @Test
    fun statusesKeepUnverifiedOutcomesDistinct() {
        assertEquals(
            setOf("PENDING", "UNKNOWN", "CANCELLED", "FAILED", "VERIFIED"),
            TransactionStatus.entries.map { it.name }.toSet()
        )
    }
}
