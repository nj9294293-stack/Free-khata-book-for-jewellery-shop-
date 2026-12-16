package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KhataDao {

    @Transaction
    @Query("SELECT * FROM khata_entries ORDER BY isSettled ASC, dateMillis DESC, id DESC")
    fun observeAllEntriesWithPayments(): Flow<List<KhataEntryWithPayments>>

    @Transaction
    @Query("SELECT * FROM khata_entries ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllEntriesWithPaymentsOnce(): List<KhataEntryWithPayments>

    @Transaction
    @Query("SELECT * FROM khata_entries WHERE id = :entryId LIMIT 1")
    suspend fun getEntryWithPaymentsById(entryId: Long): KhataEntryWithPayments?

    @Query("SELECT COUNT(*) FROM khata_entries")
    suspend fun countEntries(): Int

    @Query("SELECT COUNT(*) FROM khata_entries WHERE isSample = 1")
    suspend fun countSampleEntries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: KhataEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: KhataEntryEntity)

    @Query("DELETE FROM khata_entries WHERE id = :entryId")
    suspend fun deleteEntryById(entryId: Long)

    @Query("DELETE FROM khata_entries WHERE isSample = 1")
    suspend fun deleteSampleEntries()

    @Query("DELETE FROM khata_entries")
    suspend fun deleteAllEntries()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<PaymentEntity>)

    @Query("DELETE FROM payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Transaction
    suspend fun insertEntryWithPayments(entry: KhataEntryEntity, payments: List<PaymentEntity>): Long {
        val newEntryId = insertEntry(entry.copy(id = 0L))
        if (payments.isNotEmpty()) {
            insertPayments(payments.map { it.copy(id = 0L, entryId = newEntryId) })
        }
        return newEntryId
    }

    @Transaction
    suspend fun importEntriesWithPayments(
        items: List<Pair<KhataEntryEntity, List<PaymentEntity>>>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            deleteAllEntries()
        }
        items.forEach { (entry, payments) ->
            insertEntryWithPayments(entry, payments)
        }
    }
}
