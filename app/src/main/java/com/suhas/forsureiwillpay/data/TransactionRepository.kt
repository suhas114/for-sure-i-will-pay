package com.suhas.forsureiwillpay.data

import com.suhas.forsureiwillpay.data.local.TransactionDao
import com.suhas.forsureiwillpay.data.local.TransactionEntity
import com.suhas.forsureiwillpay.payment.TransactionRecord
import com.suhas.forsureiwillpay.payment.TransactionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Provides transaction-attempt data without exposing Room entities to the UI.
 *
 * Updating a record to VERIFIED must only be called after trusted backend
 * verification; a local UPI handoff or callback is not sufficient evidence.
 */
interface TransactionRepository {
    fun observeTransactions(): Flow<List<TransactionRecord>>
    suspend fun findById(id: String): TransactionRecord?
    suspend fun save(record: TransactionRecord)
    suspend fun updateStatus(id: String, status: TransactionStatus): Boolean
}

/** Room-backed implementation of [TransactionRepository]. */
class RoomTransactionRepository(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<TransactionRecord>> =
        transactionDao.observeAll().map { records -> records.map(TransactionEntity::toRecord) }

    override suspend fun findById(id: String): TransactionRecord? =
        transactionDao.findById(id)?.toRecord()

    override suspend fun save(record: TransactionRecord) {
        transactionDao.insert(TransactionEntity.fromRecord(record))
    }

    override suspend fun updateStatus(id: String, status: TransactionStatus): Boolean =
        transactionDao.updateStatus(id, status.name) > 0
}
