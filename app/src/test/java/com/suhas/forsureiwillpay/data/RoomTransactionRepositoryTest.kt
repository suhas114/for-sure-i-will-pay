package com.suhas.forsureiwillpay.data

import com.suhas.forsureiwillpay.data.local.TransactionDao
import com.suhas.forsureiwillpay.data.local.TransactionEntity
import com.suhas.forsureiwillpay.payment.TransactionRecord
import com.suhas.forsureiwillpay.payment.TransactionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTransactionRepositoryTest {

    @Test
    fun saveAndFindByIdRoundTripTheRecord() = runBlocking {
        val dao = FakeTransactionDao()
        val repository = RoomTransactionRepository(dao)
        val record = sampleRecord()

        repository.save(record)

        assertEquals(record, repository.findById(record.id))
    }

    @Test
    fun observeTransactionsMapsEntitiesToDomainRecords() = runBlocking {
        val record = sampleRecord()
        val repository = RoomTransactionRepository(
            FakeTransactionDao(mutableListOf(TransactionEntity.fromRecord(record)))
        )

        assertEquals(listOf(record), repository.observeTransactions().first())
    }

    @Test
    fun updateStatusReportsWhetherARecordWasFound() = runBlocking {
        val dao = FakeTransactionDao(mutableListOf(TransactionEntity.fromRecord(sampleRecord())))
        val repository = RoomTransactionRepository(dao)

        assertTrue(repository.updateStatus("attempt-1", TransactionStatus.UNKNOWN))
        assertEquals(TransactionStatus.UNKNOWN, repository.findById("attempt-1")?.status)
        assertFalse(repository.updateStatus("missing", TransactionStatus.FAILED))
    }

    private fun sampleRecord() = TransactionRecord(
        id = "attempt-1",
        payeeVpa = "merchant@bank",
        payeeName = "Local Store",
        amount = "125.50",
        currency = "INR",
        createdAtEpochMillis = 1_798_600_000_000L,
        status = TransactionStatus.PENDING
    )

    private class FakeTransactionDao(
        private val records: MutableList<TransactionEntity> = mutableListOf()
    ) : TransactionDao {
        override fun observeAll(): Flow<List<TransactionEntity>> = flowOf(
            records.sortedByDescending(TransactionEntity::createdAtEpochMillis)
        )

        override suspend fun findById(id: String): TransactionEntity? =
            records.firstOrNull { it.id == id }

        override suspend fun insert(record: TransactionEntity) {
            require(records.none { it.id == record.id }) { "Duplicate transaction ID" }
            records += record
        }

        override suspend fun updateStatus(id: String, status: String): Int {
            val index = records.indexOfFirst { it.id == id }
            if (index < 0) return 0
            records[index] = records[index].copy(status = status)
            return 1
        }
    }
}
