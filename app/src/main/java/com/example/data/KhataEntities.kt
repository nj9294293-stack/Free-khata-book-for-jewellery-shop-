package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.util.IndianFormatters
import kotlin.math.max

enum class EntryType(val label: String) {
    UDHAAR("Udhaar Khata"),
    GIRVI("Girvi Khata");

    companion object {
        fun fromString(value: String): EntryType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: UDHAAR
    }
}

enum class PaymentMode(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    BANK("Bank"),
    ADJUSTMENT("Adjustment");

    companion object {
        fun fromString(value: String): PaymentMode =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true)
            } ?: CASH
    }
}

enum class LedgerFilter(val label: String) {
    ALL("Sabhi"),
    UDHAAR_BAAKI("Udhaar Baaki"),
    GIRVI_ACTIVE("Girvi Active"),
    SETTLED("Settled / Chhuda")
}

@Entity(tableName = "khata_entries")
data class KhataEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryType: String = EntryType.UDHAAR.name,
    val customerName: String,
    val phone: String,
    val address: String = "",
    val itemName: String,
    val purity: String = "22K",
    val grossWeightGrams: Double = 0.0,
    val netWeightGrams: Double = 0.0,
    val dateMillis: Long = IndianFormatters.todayMillis(),
    val totalAmount: Double,
    val monthlyInterestRate: Double = 0.0,
    val estimatedReturnDateMillis: Long? = null,
    val notes: String = "",
    val isSettled: Boolean = false,
    val settledDateMillis: Long? = null,
    val settledInterestAmount: Double = 0.0,
    val isSample: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val ratePerGram: Double = 0.0,
    val makingChargeAmount: Double = 0.0,
    val wastageAmount: Double = 0.0,
    val gstAmount: Double = 0.0,
    val gstIncluded: Boolean = false,
    val rateCalculationSummary: String = ""
) {
    val typeEnum: EntryType get() = EntryType.fromString(entryType)
}

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = KhataEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["entryId"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryId: Long,
    val amount: Double,
    val dateMillis: Long = IndianFormatters.todayMillis(),
    val mode: String = PaymentMode.CASH.label,
    val note: String = ""
)

data class KhataEntryWithPayments(
    @Embedded val entry: KhataEntryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "entryId"
    )
    val payments: List<PaymentEntity>
) {
    val sortedPayments: List<PaymentEntity>
        get() = payments.sortedWith(compareByDescending<PaymentEntity> { it.dateMillis }.thenByDescending { it.id })

    val totalJama: Double
        get() = payments.sumOf { it.amount }

    val udhaarBaaki: Double
        get() = if (entry.typeEnum == EntryType.UDHAAR) {
            if (entry.isSettled) 0.0 else max(0.0, entry.totalAmount - totalJama)
        } else {
            0.0
        }

    val liveGirviInterest: IndianFormatters.GirviInterestCalculation
        get() = IndianFormatters.calculateGirviInterest(
            principal = entry.totalAmount,
            monthlyRatePercent = entry.monthlyInterestRate,
            startMillis = entry.dateMillis,
            endMillis = entry.settledDateMillis ?: IndianFormatters.todayMillis()
        )

    val effectiveGirviPayable: Double
        get() {
            if (entry.typeEnum != EntryType.GIRVI) return 0.0
            if (entry.isSettled) return 0.0
            val interest = liveGirviInterest.calculatedInterest
            return max(0.0, entry.totalAmount + interest - totalJama)
        }

    val isEffectivelySettled: Boolean
        get() = when (entry.typeEnum) {
            EntryType.UDHAAR -> entry.isSettled || udhaarBaaki <= 0.005
            EntryType.GIRVI -> entry.isSettled
        }
}

/**
 * Unique customer folder grouped strictly by normalized Mobile Number (last 10 digits)
 * so customers sharing the same name never mix.
 */
data class CustomerFolder(
    val folderId: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val entries: List<KhataEntryWithPayments>,
    val totalPurchased: Double,
    val totalPaid: Double,
    val totalPendingDue: Double,
    val activeGirviCount: Int,
    val activeGirviPrincipal: Double,
    val lastActivityMillis: Long
) {
    val chronologicalEntries: List<KhataEntryWithPayments>
        get() = entries.sortedWith(compareByDescending<KhataEntryWithPayments> { it.entry.dateMillis }.thenByDescending { it.entry.id })
}
