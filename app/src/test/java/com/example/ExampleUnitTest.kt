package com.example

import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentEntity
import com.example.data.PaymentMode
import com.example.ui.KhataViewModel
import com.example.ui.components.FlatMakingUnit
import com.example.ui.components.MakingChargeType
import com.example.ui.components.calculateItemPrice
import com.example.util.BackupManager
import com.example.util.IndianFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun indianRupeeFormatting_matchesIndianNumberingSystem() {
        assertEquals("₹0", IndianFormatters.formatRupees(0.0))
        assertEquals("₹950", IndianFormatters.formatRupees(950.0))
        assertEquals("₹12,500", IndianFormatters.formatRupees(12500.0))
        assertEquals("₹1,25,000", IndianFormatters.formatRupees(125000.0))
        assertEquals("₹12,45,678.50", IndianFormatters.formatRupees(1245678.5))
    }

    @Test
    fun girviSimpleInterest_calculatesElapsedDaysAndInterestAccurately() {
        val start = IndianFormatters.parseDate("01/01/2026")!!
        val end = IndianFormatters.parseDate("02/03/2026")!! // 60 days = 2 months
        val calc = IndianFormatters.calculateGirviInterest(
            principal = 100000.0,
            monthlyRatePercent = 2.0,
            startMillis = start,
            endMillis = end
        )
        assertEquals(60, calc.elapsedDays)
        assertEquals(2, calc.fullMonths)
        assertEquals(0, calc.remainingDays)
        assertEquals(4000.0, calc.calculatedInterest, 0.01)
    }

    @Test
    fun itemRateCalculator_percentageMakingWastageAndGst_computesExactTotals() {
        // 10g * 7500 = 75,000; 2% wastage = 1,500; 10% making = 7,500; subtotal = 84,000; 3% GST = 2,520; total = 86,520
        val calc = calculateItemPrice(
            netWeightGrams = 10.0,
            ratePerGram = 7500.0,
            wastagePercent = 2.0,
            makingType = MakingChargeType.PERCENTAGE,
            flatUnit = FlatMakingUnit.PER_GRAM,
            makingValue = 10.0,
            includeGst = true
        )
        assertEquals(75000.0, calc.metalPrice, 0.01)
        assertEquals(1500.0, calc.wastageCharge, 0.01)
        assertEquals(7500.0, calc.makingCharge, 0.01)
        assertEquals(84000.0, calc.subtotal, 0.01)
        assertEquals(2520.0, calc.gstAmount, 0.01)
        assertEquals(86520.0, calc.finalTotal, 0.01)
    }

    @Test
    fun customerFolders_groupByMobileNumber_keepsSameNamesSeparate() {
        val e1 = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 1L,
                customerName = "Rajesh Verma",
                phone = "9839124567",
                itemName = "Gold Ring",
                totalAmount = 50000.0
            ),
            payments = listOf(PaymentEntity(id = 1L, entryId = 1L, amount = 20000.0))
        )
        val e2 = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 2L,
                customerName = "Rajesh Verma",
                phone = "+91 9839124567",
                itemName = "Gold Chain",
                totalAmount = 30000.0
            ),
            payments = emptyList()
        )
        val e3 = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 3L,
                customerName = "Rajesh Verma",
                phone = "9451001122",
                itemName = "Silver Payal",
                totalAmount = 10000.0
            ),
            payments = emptyList()
        )

        val folders = KhataViewModel.buildCustomerFolders(listOf(e1, e2, e3))
        assertEquals(2, folders.size)
        val first = folders.first { it.phone.endsWith("4567") }
        assertEquals(2, first.entries.size)
        assertEquals(80000.0, first.totalPurchased, 0.01)
        assertEquals(20000.0, first.totalPaid, 0.01)
        assertEquals(60000.0, first.totalPendingDue, 0.01)
    }

    @Test
    fun backupExportCsv_containsHeadersAndEscapedValues() {
        val sample = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 10L,
                entryType = EntryType.UDHAAR.name,
                customerName = "Rajeshwar Verma",
                phone = "9839124567",
                address = "Sarafa Bazar, Chowk",
                itemName = "22K Gold Haar",
                purity = "22K",
                grossWeightGrams = 24.5,
                netWeightGrams = 24.5,
                dateMillis = IndianFormatters.parseDate("15/11/2026")!!,
                totalAmount = 185000.0
            ),
            payments = listOf(
                PaymentEntity(
                    id = 1L,
                    entryId = 10L,
                    amount = 85000.0,
                    dateMillis = IndianFormatters.parseDate("15/11/2026")!!,
                    mode = PaymentMode.CASH.label,
                    note = "Advance"
                )
            )
        )
        val csv = BackupManager.exportToCsv(listOf(sample))
        assertTrue(csv.contains("AJ-10"))
        assertTrue(csv.contains("\"Sarafa Bazar, Chowk\""))
        assertTrue(csv.contains("15/11/2026"))
        assertTrue(csv.contains("100000.0"))
    }
}
