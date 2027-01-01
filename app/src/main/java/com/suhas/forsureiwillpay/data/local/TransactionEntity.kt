package com.suhas.forsureiwillpay.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.suhas.forsureiwillpay.payment.TransactionRecord
import com.suhas.forsureiwillpay.payment.TransactionStatus

/**
 * Persisted payment-attempt details. No credentials or raw QR payloads are stored.
 * Status is stored by enum name so schema data remains readable and explicit.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val payeeVpa: String,
    val payeeName: String,
    val amount: String,
    val currency: String,
    val createdAtEpochMillis: Long,
    val status: String
) {
    fun toRecord(): TransactionRecord = TransactionRecord(
        id = id,
        payeeVpa = payeeVpa,
        payeeName = payeeName,
        amount = amount,
        currency = currency,
        createdAtEpochMillis = createdAtEpochMillis,
        status = TransactionStatus.valueOf(status)
    )

    companion object {
        fun fromRecord(record: TransactionRecord): TransactionEntity = TransactionEntity(
            id = record.id,
            payeeVpa = record.payeeVpa,
            payeeName = record.payeeName,
            amount = record.amount,
            currency = record.currency,
            createdAtEpochMillis = record.createdAtEpochMillis,
            status = record.status.name
        )
    }
}
