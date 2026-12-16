package com.example

import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentEntity
import com.example.data.PaymentMode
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
