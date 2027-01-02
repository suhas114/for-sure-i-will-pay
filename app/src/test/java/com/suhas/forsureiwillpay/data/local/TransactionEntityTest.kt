package com.suhas.forsureiwillpay.data.local

import com.suhas.forsureiwillpay.payment.TransactionRecord
import com.suhas.forsureiwillpay.payment.TransactionStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionEntityTest {
    @Test
    fun recordRoundTripsWithoutChangingPaymentDetailsOrStatus() {
        val record = TransactionRecord(
            id = "attempt-42",
            payeeVpa = "merchant@bank",
            payeeName = "Local Store",
            amount = "125.50",
            currency = "INR",
            createdAtEpochMillis = 1_798_600_000_000L,
            status = TransactionStatus.PENDING
        )

        assertEquals(record, TransactionEntity.fromRecord(record).toRecord())
    }

    @Test
    fun entityPreservesUnknownStatus() {
        val entity = TransactionEntity(
            id = "attempt-43",
            payeeVpa = "merchant@bank",
            payeeName = "Local Store",
            amount = "10",
            currency = "INR",
            createdAtEpochMillis = 1_798_600_000_001L,
            status = TransactionStatus.UNKNOWN.name
        )

        assertEquals(TransactionStatus.UNKNOWN, entity.toRecord().status)
    }
}
