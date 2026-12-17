package com.example.data

import android.content.Context
import com.example.util.IndianFormatters
import kotlinx.coroutines.flow.Flow

class KhataRepository(
    private val dao: KhataDao,
    context: Context
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "abhishek_jewellers_prefs",
        Context.MODE_PRIVATE
    )

    val allEntries: Flow<List<KhataEntryWithPayments>> = dao.observeAllEntriesWithPayments()

    suspend fun ensureInitialSampleData() {
        val alreadySeeded = prefs.getBoolean(KEY_INITIAL_SEEDED, false)
        if (!alreadySeeded && dao.countEntries() == 0) {
            dao.importEntriesWithPayments(SampleDataSeeder.buildSampleRecords(), replaceExisting = false)
            prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
        }
    }

    suspend fun loadSampleData() {
        dao.deleteSampleEntries()
        dao.importEntriesWithPayments(SampleDataSeeder.buildSampleRecords(), replaceExisting = false)
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
    }

    suspend fun clearSampleData(): Int {
        val count = dao.countSampleEntries()
        dao.deleteSampleEntries()
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
        return count
    }

    suspend fun clearAllData() {
        dao.deleteAllEntries()
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
    }

    suspend fun addEntry(
        entry: KhataEntryEntity,
        initialAdvanceAmount: Double,
        initialPaymentMode: PaymentMode,
        billItems: List<BillItemEntity> = emptyList()
    ): Long {
        val isUdhaarFullyPaid = entry.typeEnum == EntryType.UDHAAR &&
            initialAdvanceAmount >= entry.totalAmount - 0.005
        val entryToSave = entry.copy(
            isSettled = isUdhaarFullyPaid,
            settledDateMillis = if (isUdhaarFullyPaid) entry.dateMillis else null,
            dueReminderDateMillis = if (isUdhaarFullyPaid) null else entry.dueReminderDateMillis,
            dueReminderNote = if (isUdhaarFullyPaid) "" else entry.dueReminderNote
        )
        val initialPayments = if (initialAdvanceAmount > 0.005) {
            listOf(
                PaymentEntity(
                    entryId = 0L,
                    amount = initialAdvanceAmount,
                    dateMillis = entry.dateMillis,
                    mode = initialPaymentMode.label,
                    note = if (isUdhaarFullyPaid) "Full Payment (Cash/Advance)" else "Advance Jama"
                )
            )
        } else {
            emptyList()
        }
        return dao.insertEntryWithPaymentsAndItems(entryToSave, initialPayments, billItems)
    }

    suspend fun updateEntry(updatedEntry: KhataEntryEntity) {
        val current = dao.getEntryWithPaymentsById(updatedEntry.id)
        val totalJama = current?.totalJama ?: 0.0
        val settled = when (updatedEntry.typeEnum) {
            EntryType.UDHAAR -> totalJama >= updatedEntry.totalAmount - 0.005
            EntryType.GIRVI -> updatedEntry.isSettled
        }
        val settledDate = if (settled) {
            updatedEntry.settledDateMillis ?: IndianFormatters.todayMillis()
        } else {
            null
        }
        dao.updateEntry(
            updatedEntry.copy(
                isSettled = settled,
                settledDateMillis = settledDate,
                dueReminderDateMillis = if (settled) null else updatedEntry.dueReminderDateMillis,
                isSample = false
            )
        )
    }

    suspend fun updateReminder(entryId: Long, reminderDateMillis: Long?, reminderNote: String) {
        dao.updateReminder(entryId, reminderDateMillis, reminderNote.trim())
    }

    suspend fun deleteEntry(entryId: Long) {
        dao.deleteEntryById(entryId)
    }

    suspend fun addPayment(
        entryId: Long,
        amount: Double,
        dateMillis: Long,
        mode: PaymentMode,
        note: String
    ) {
        val item = dao.getEntryWithPaymentsById(entryId) ?: return
        dao.insertPayment(
            PaymentEntity(
                entryId = entryId,
                amount = amount,
                dateMillis = dateMillis,
                mode = mode.label,
                note = note.ifBlank { "Jama" }
            )
        )
        if (item.entry.typeEnum == EntryType.UDHAAR) {
            val newTotalJama = item.totalJama + amount
            val settled = newTotalJama >= item.entry.totalAmount - 0.005
            if (settled != item.entry.isSettled) {
                dao.updateEntry(
                    item.entry.copy(
                        isSettled = settled,
                        settledDateMillis = if (settled) dateMillis else null,
                        dueReminderDateMillis = if (settled) null else item.entry.dueReminderDateMillis
                    )
                )
            }
        }
    }

    suspend fun deletePayment(entryId: Long, paymentId: Long) {
        dao.deletePaymentById(paymentId)
        val item = dao.getEntryWithPaymentsById(entryId) ?: return
        if (item.entry.typeEnum == EntryType.UDHAAR) {
            val settled = item.totalJama >= item.entry.totalAmount - 0.005
            if (settled != item.entry.isSettled) {
                dao.updateEntry(
                    item.entry.copy(
                        isSettled = settled,
                        settledDateMillis = if (settled) IndianFormatters.todayMillis() else null
                    )
                )
            }
        }
    }

    suspend fun settleGirvi(
        entryId: Long,
        finalInterestAmount: Double,
        settlementPaymentAmount: Double,
        settlementDateMillis: Long,
        mode: PaymentMode,
        note: String
    ) {
        val item = dao.getEntryWithPaymentsById(entryId) ?: return
        if (settlementPaymentAmount > 0.005) {
            val defaultNote = "Girvi Chhudai (Mool ${IndianFormatters.formatRupees(item.entry.totalAmount)} + Byaj ${IndianFormatters.formatRupees(finalInterestAmount)})"
            dao.insertPayment(
                PaymentEntity(
                    entryId = entryId,
                    amount = settlementPaymentAmount,
                    dateMillis = settlementDateMillis,
                    mode = mode.label,
                    note = note.ifBlank { defaultNote }
                )
            )
        }
        dao.updateEntry(
            item.entry.copy(
                isSettled = true,
                settledDateMillis = settlementDateMillis,
                settledInterestAmount = finalInterestAmount,
                dueReminderDateMillis = null
            )
        )
    }

    suspend fun getAllSnapshot(): List<KhataEntryWithPayments> = dao.getAllEntriesWithPaymentsOnce()

    suspend fun importRecords(
        records: List<Triple<KhataEntryEntity, List<PaymentEntity>, List<BillItemEntity>>>,
        replaceExisting: Boolean
    ) {
        dao.importEntriesWithPayments(records, replaceExisting)
        prefs.edit().putBoolean(KEY_INITIAL_SEEDED, true).apply()
    }

    companion object {
        private const val KEY_INITIAL_SEEDED = "has_seeded_initial_sample_v1"
    }
}
