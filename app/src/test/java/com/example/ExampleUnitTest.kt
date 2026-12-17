package com.example

import com.example.data.DiscountType
import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentEntity
import com.example.data.PaymentMode
import com.example.data.ReminderUrgency
import com.example.ui.KhataViewModel
import com.example.ui.components.FlatMakingUnit
import com.example.ui.components.MakingChargeType
import com.example.ui.components.calculateBillSummary
import com.example.ui.components.calculateItemLinePrice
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
    fun multiItemBilling_withFlatAndPercentageDiscountAndGst_computesExactTotals() {
        // Item 1: 10g * 7500 = 75,000; 2% wastage = 1,500; 10% making = 7,500; itemTotal = 84,000
        val line1 = calculateItemLinePrice(
            netWeightGrams = 10.0,
            ratePerGram = 7500.0,
            wastagePercent = 2.0,
            makingType = MakingChargeType.PERCENTAGE,
            flatUnit = FlatMakingUnit.PER_GRAM,
            makingValue = 10.0
        )
        // Item 2: 20g * 100 = 2,000; flat fixed making = 500; itemTotal = 2,500
        val line2 = calculateItemLinePrice(
            netWeightGrams = 20.0,
            ratePerGram = 100.0,
            wastagePercent = 0.0,
            makingType = MakingChargeType.FLAT,
            flatUnit = FlatMakingUnit.FIXED_RUPEES,
            makingValue = 500.0
        )
        assertEquals(84000.0, line1.itemTotal, 0.01)
        assertEquals(2500.0, line2.itemTotal, 0.01)

        // Combined subtotal = 86,500; flat discount = 1,500; taxable = 85,000; 3% GST = 2,550; grand = 87,550
        val flatSummary = calculateBillSummary(
            itemTotalsSum = line1.itemTotal + line2.itemTotal,
            discountType = DiscountType.FLAT,
            discountValue = 1500.0,
            includeGst = true
        )
        assertEquals(86500.0, flatSummary.combinedSubtotal, 0.01)
        assertEquals(1500.0, flatSummary.discountDeducted, 0.01)
        assertEquals(2550.0, flatSummary.gstAmount, 0.01)
        assertEquals(87550.0, flatSummary.grandTotal, 0.01)

        // 10% discount on 86,500 = 8,650; kaccha bill (no GST) => grand = 77,850
        val pctSummary = calculateBillSummary(
            itemTotalsSum = line1.itemTotal + line2.itemTotal,
            discountType = DiscountType.PERCENTAGE,
            discountValue = 10.0,
            includeGst = false
        )
        assertEquals(8650.0, pctSummary.discountDeducted, 0.01)
        assertEquals(0.0, pctSummary.gstAmount, 0.01)
        assertEquals(77850.0, pctSummary.grandTotal, 0.01)
    }

    @Test
    fun paymentReminders_classifyOverdueDueTodayUpcomingAndSortChronologically() {
        val overdueEntry = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 1L,
                customerName = "Overdue Customer",
                phone = "9800000001",
                itemName = "Ring",
                totalAmount = 10000.0,
                dueReminderDateMillis = IndianFormatters.daysAgoMillis(3),
                dueReminderNote = "Call tomorrow"
            ),
            payments = emptyList()
        )
        val todayEntry = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 2L,
                customerName = "Today Customer",
                phone = "9800000002",
                itemName = "Chain",
                totalAmount = 20000.0,
                dueReminderDateMillis = IndianFormatters.todayMillis()
            ),
            payments = emptyList()
        )
        val upcomingEntry = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 3L,
                customerName = "Upcoming Customer",
                phone = "9800000003",
                itemName = "Payal",
                totalAmount = 5000.0,
                dueReminderDateMillis = IndianFormatters.daysAheadMillis(5)
            ),
            payments = emptyList()
        )
        val settledEntry = KhataEntryWithPayments(
            entry = KhataEntryEntity(
                id = 4L,
                customerName = "Settled Customer",
                phone = "9800000004",
                itemName = "Kangan",
                totalAmount = 15000.0,
                dueReminderDateMillis = IndianFormatters.daysAgoMillis(1),
                isSettled = true
            ),
            payments = listOf(PaymentEntity(id = 1L, entryId = 4L, amount = 15000.0))
        )

        val reminders = KhataViewModel.buildPaymentReminders(
            listOf(upcomingEntry, settledEntry, overdueEntry, todayEntry)
        )
        assertEquals(3, reminders.size)
        assertEquals(ReminderUrgency.OVERDUE, reminders[0].urgency)
        assertEquals(ReminderUrgency.DUE_TODAY, reminders[1].urgency)
        assertEquals(ReminderUrgency.UPCOMING, reminders[2].urgency)
        assertEquals("Call tomorrow", reminders[0].note)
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
