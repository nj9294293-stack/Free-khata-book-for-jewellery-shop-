package com.example.data

import com.example.util.IndianFormatters

object SampleDataSeeder {

    fun buildSampleRecords(): List<Pair<KhataEntryEntity, List<PaymentEntity>>> {
        val now = System.currentTimeMillis()

        val entry1 = KhataEntryEntity(
            entryType = EntryType.UDHAAR.name,
            customerName = "Rajeshwar Prasad Verma",
            phone = "9839124567",
            address = "Sarafa Bazar, Chowk Road",
            itemName = "22K Gold Bridal Haar & Jhumka Set",
            purity = "22K",
            grossWeightGrams = 24.5,
            netWeightGrams = 24.5,
            dateMillis = IndianFormatters.daysAgoMillis(28),
            totalAmount = 185000.0,
            monthlyInterestRate = 0.0,
            notes = "Beti ki shaadi ke liye liya, baaki mahine ke ant mein denge",
            isSettled = false,
            isSample = true,
            createdAtMillis = now - 6000L,
            ratePerGram = 7150.0,
            makingChargeAmount = 9825.0,
            rateCalculationSummary = "22K @ ₹7,150/g • Making ₹9,825"
        )
        val payments1 = listOf(
            PaymentEntity(
                entryId = 0L,
                amount = 80000.0,
                dateMillis = IndianFormatters.daysAgoMillis(28),
                mode = PaymentMode.CASH.label,
                note = "Advance Jama (Counter par)"
            ),
            PaymentEntity(
                entryId = 0L,
                amount = 30000.0,
                dateMillis = IndianFormatters.daysAgoMillis(11),
                mode = PaymentMode.UPI.label,
                note = "Doosri Kist (PhonePe)"
            )
        )

        val entry2 = KhataEntryEntity(
            entryType = EntryType.GIRVI.name,
            customerName = "Sunita Devi Sharma",
            phone = "9451238790",
            address = "Civil Lines, Gali No. 4",
            itemName = "Sone ka Mangalsutra (1) & 2 Kangan",
            purity = "22K",
            grossWeightGrams = 18.4,
            netWeightGrams = 17.6,
            dateMillis = IndianFormatters.daysAgoMillis(78),
            totalAmount = 95000.0,
            monthlyInterestRate = 2.0,
            estimatedReturnDateMillis = IndianFormatters.daysAgoMillis(-45),
            notes = "Packet #G-104 | Safe Locker A2 mein rakha hai",
            isSettled = false,
            isSample = true,
            createdAtMillis = now - 5000L
        )

        val entry3 = KhataEntryEntity(
            entryType = EntryType.UDHAAR.name,
            customerName = "Manoj Kumar Gupta",
            phone = "9794561203",
            address = "Station Road, Near Hanuman Mandir",
            itemName = "Chandi ki Dulhan Payal & Bichhiya Pair",
            purity = "Silver",
            grossWeightGrams = 115.0,
            netWeightGrams = 115.0,
            dateMillis = IndianFormatters.daysAgoMillis(14),
            totalAmount = 14500.0,
            monthlyInterestRate = 0.0,
            notes = "Hallmark silver, balance agle hafte jama karenge",
            isSettled = false,
            isSample = true,
            createdAtMillis = now - 4000L,
            ratePerGram = 96.0,
            makingChargeAmount = 3460.0,
            rateCalculationSummary = "Silver @ ₹96/g • Making ₹3,460"
        )
        val payments3 = listOf(
            PaymentEntity(
                entryId = 0L,
                amount = 6000.0,
                dateMillis = IndianFormatters.daysAgoMillis(14),
                mode = PaymentMode.UPI.label,
                note = "Advance GPay"
            )
        )

        val entry4 = KhataEntryEntity(
            entryType = EntryType.GIRVI.name,
            customerName = "Kavita Agarwal",
            phone = "9918456721",
            address = "Naya Ganj, Tilak Nagar",
            itemName = "18K Gold Chain & Diamond Topps",
            purity = "18K",
            grossWeightGrams = 14.2,
            netWeightGrams = 13.8,
            dateMillis = IndianFormatters.daysAgoMillis(112),
            totalAmount = 60000.0,
            monthlyInterestRate = 1.5,
            estimatedReturnDateMillis = IndianFormatters.daysAgoMillis(-20),
            notes = "Packet #G-098 | Red velvet box ke saath",
            isSettled = false,
            isSample = true,
            createdAtMillis = now - 3000L
        )
        val payments4 = listOf(
            PaymentEntity(
                entryId = 0L,
                amount = 10000.0,
                dateMillis = IndianFormatters.daysAgoMillis(40),
                mode = PaymentMode.CASH.label,
                note = "Part Jama (Byaj/Mool par)"
            )
        )

        val entry5 = KhataEntryEntity(
            entryType = EntryType.UDHAAR.name,
            customerName = "Suresh Chandra Yadav",
            phone = "9838771234",
            address = "Patel Nagar, Sector 2",
            itemName = "22K Gents Gold Angoothi (Ring)",
            purity = "22K",
            grossWeightGrams = 6.2,
            netWeightGrams = 6.2,
            dateMillis = IndianFormatters.daysAgoMillis(42),
            totalAmount = 48000.0,
            monthlyInterestRate = 0.0,
            notes = "Pura hisaab chukta ho gaya",
            isSettled = true,
            settledDateMillis = IndianFormatters.daysAgoMillis(19),
            isSample = true,
            createdAtMillis = now - 2000L
        )
        val payments5 = listOf(
            PaymentEntity(
                entryId = 0L,
                amount = 25000.0,
                dateMillis = IndianFormatters.daysAgoMillis(42),
                mode = PaymentMode.CASH.label,
                note = "Advance Cash"
            ),
            PaymentEntity(
                entryId = 0L,
                amount = 23000.0,
                dateMillis = IndianFormatters.daysAgoMillis(19),
                mode = PaymentMode.UPI.label,
                note = "Final Jama — Khata Chhuta"
            )
        )

        val entry6 = KhataEntryEntity(
            entryType = EntryType.GIRVI.name,
            customerName = "Rameshwar Dayal Tiwari",
            phone = "9415660921",
            address = "Subhash Chowk, Main Market",
            itemName = "22K Gold Choodi Pair (4 Nag)",
            purity = "22K",
            grossWeightGrams = 28.0,
            netWeightGrams = 27.5,
            dateMillis = IndianFormatters.daysAgoMillis(95),
            totalAmount = 120000.0,
            monthlyInterestRate = 2.0,
            notes = "Packet #G-089 | Samaan surakshit wapas kiya gaya",
            isSettled = true,
            settledDateMillis = IndianFormatters.daysAgoMillis(35),
            settledInterestAmount = 4800.0,
            isSample = true,
            createdAtMillis = now - 1000L
        )
        val payments6 = listOf(
            PaymentEntity(
                entryId = 0L,
                amount = 124800.0,
                dateMillis = IndianFormatters.daysAgoMillis(35),
                mode = PaymentMode.BANK.label,
                note = "Girvi Chhudai (Mool ₹1,20,000 + Byaj ₹4,800)"
            )
        )

        return listOf(
            entry1 to payments1,
            entry2 to emptyList(),
            entry3 to payments3,
            entry4 to payments4,
            entry5 to payments5,
            entry6 to payments6
        )
    }
}
