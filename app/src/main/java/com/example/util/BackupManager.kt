package com.example.util

import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentEntity
import com.example.data.PaymentMode
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    private const val BACKUP_VERSION = 1

    fun exportToJson(entries: List<KhataEntryWithPayments>): String {
        val root = JSONObject()
        root.put("app", "Abhishek Jewellers")
        root.put("schemaVersion", BACKUP_VERSION)
        root.put("exportedAt", IndianFormatters.formatDate(IndianFormatters.todayMillis()))
        root.put("exportedAtMillis", System.currentTimeMillis())

        val entriesArray = JSONArray()
        entries.forEach { item ->
            val e = item.entry
            val obj = JSONObject().apply {
                put("entryType", e.entryType)
                put("customerName", e.customerName)
                put("phone", e.phone)
                put("address", e.address)
                put("itemName", e.itemName)
                put("purity", e.purity)
                put("grossWeightGrams", e.grossWeightGrams)
                put("netWeightGrams", e.netWeightGrams)
                put("dateMillis", e.dateMillis)
                put("dateFormatted", IndianFormatters.formatDate(e.dateMillis))
                put("totalAmount", e.totalAmount)
                put("monthlyInterestRate", e.monthlyInterestRate)
                if (e.estimatedReturnDateMillis != null) {
                    put("estimatedReturnDateMillis", e.estimatedReturnDateMillis)
                }
                put("notes", e.notes)
                put("isSettled", e.isSettled)
                if (e.settledDateMillis != null) {
                    put("settledDateMillis", e.settledDateMillis)
                }
                put("settledInterestAmount", e.settledInterestAmount)
                put("isSample", e.isSample)
                put("createdAtMillis", e.createdAtMillis)
                put("ratePerGram", e.ratePerGram)
                put("makingChargeAmount", e.makingChargeAmount)
                put("wastageAmount", e.wastageAmount)
                put("gstAmount", e.gstAmount)
                put("gstIncluded", e.gstIncluded)
                put("rateCalculationSummary", e.rateCalculationSummary)

                val payArr = JSONArray()
                item.payments.forEach { p ->
                    payArr.put(
                        JSONObject().apply {
                            put("amount", p.amount)
                            put("dateMillis", p.dateMillis)
                            put("dateFormatted", IndianFormatters.formatDate(p.dateMillis))
                            put("mode", p.mode)
                            put("note", p.note)
                        }
                    )
                }
                put("payments", payArr)
            }
            entriesArray.put(obj)
        }
        root.put("entries", entriesArray)
        return root.toString(2)
    }

    fun parseJsonBackup(jsonText: String): Result<List<Pair<KhataEntryEntity, List<PaymentEntity>>>> {
        return try {
            val trimmed = jsonText.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Backup file khaali hai."))
            }

            val entriesArray: JSONArray = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                if (!root.has("entries")) {
                    return Result.failure(IllegalArgumentException("Valid Abhishek Jewellers backup format nahi mila."))
                }
                root.getJSONArray("entries")
            }

            val parsed = mutableListOf<Pair<KhataEntryEntity, List<PaymentEntity>>>()
            for (i in 0 until entriesArray.length()) {
                val obj = entriesArray.getJSONObject(i)
                val customerName = obj.optString("customerName", "").trim()
                val itemName = obj.optString("itemName", "").trim()
                if (customerName.isEmpty() || itemName.isEmpty()) continue

                val entryType = EntryType.fromString(obj.optString("entryType", EntryType.UDHAAR.name))
                val dateMillis = obj.optLong("dateMillis", 0L).takeIf { it > 0L }
                    ?: IndianFormatters.parseDate(obj.optString("dateFormatted", ""))
                    ?: IndianFormatters.todayMillis()

                val estReturnMillis = if (obj.has("estimatedReturnDateMillis") && !obj.isNull("estimatedReturnDateMillis")) {
                    obj.optLong("estimatedReturnDateMillis", 0L).takeIf { it > 0L }
                } else null

                val settledDateMillis = if (obj.has("settledDateMillis") && !obj.isNull("settledDateMillis")) {
                    obj.optLong("settledDateMillis", 0L).takeIf { it > 0L }
                } else null

                val totalAmount = obj.optDouble("totalAmount", 0.0).coerceAtLeast(0.0)
                val entry = KhataEntryEntity(
                    entryType = entryType.name,
                    customerName = customerName,
                    phone = obj.optString("phone", "").trim(),
                    address = obj.optString("address", "").trim(),
                    itemName = itemName,
                    purity = obj.optString("purity", "22K").ifBlank { "22K" },
                    grossWeightGrams = obj.optDouble("grossWeightGrams", 0.0).coerceAtLeast(0.0),
                    netWeightGrams = obj.optDouble("netWeightGrams", 0.0).coerceAtLeast(0.0),
                    dateMillis = dateMillis,
                    totalAmount = totalAmount,
                    monthlyInterestRate = obj.optDouble("monthlyInterestRate", 0.0).coerceAtLeast(0.0),
                    estimatedReturnDateMillis = estReturnMillis,
                    notes = obj.optString("notes", "").trim(),
                    isSettled = obj.optBoolean("isSettled", false),
                    settledDateMillis = settledDateMillis,
                    settledInterestAmount = obj.optDouble("settledInterestAmount", 0.0).coerceAtLeast(0.0),
                    isSample = obj.optBoolean("isSample", false),
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                    ratePerGram = obj.optDouble("ratePerGram", 0.0).coerceAtLeast(0.0),
                    makingChargeAmount = obj.optDouble("makingChargeAmount", 0.0).coerceAtLeast(0.0),
                    wastageAmount = obj.optDouble("wastageAmount", 0.0).coerceAtLeast(0.0),
                    gstAmount = obj.optDouble("gstAmount", 0.0).coerceAtLeast(0.0),
                    gstIncluded = obj.optBoolean("gstIncluded", false),
                    rateCalculationSummary = obj.optString("rateCalculationSummary", "").trim()
                )

                val paymentsList = mutableListOf<PaymentEntity>()
                val payArr = obj.optJSONArray("payments")
                if (payArr != null) {
                    for (j in 0 until payArr.length()) {
                        val pObj = payArr.getJSONObject(j)
                        val pAmount = pObj.optDouble("amount", 0.0)
                        if (pAmount <= 0.0) continue
                        val pDate = pObj.optLong("dateMillis", 0L).takeIf { it > 0L }
                            ?: IndianFormatters.parseDate(pObj.optString("dateFormatted", ""))
                            ?: dateMillis
                        val pMode = PaymentMode.fromString(pObj.optString("mode", PaymentMode.CASH.label)).label
                        paymentsList.add(
                            PaymentEntity(
                                entryId = 0L,
                                amount = pAmount,
                                dateMillis = pDate,
                                mode = pMode,
                                note = pObj.optString("note", "").trim()
                            )
                        )
                    }
                }
                parsed.add(entry to paymentsList)
            }

            if (parsed.isEmpty()) {
                Result.failure(IllegalArgumentException("Backup file mein koi valid khata entry nahi mili."))
            } else {
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("JSON padhne mein dikkat aayi: ${e.localizedMessage ?: "Invalid file"}"))
        }
    }

    fun exportToCsv(entries: List<KhataEntryWithPayments>): String {
        val sb = StringBuilder()
        // UTF-8 BOM for clean Excel compatibility with ₹ symbol and Hindi text
        sb.append('\uFEFF')
        sb.appendLine(
            listOf(
                "Parchi ID",
                "Khata Type",
                "Customer Name",
                "Mobile",
                "Address",
                "Samaan / Item",
                "Purity",
                "Gross Weight (g)",
                "Net Weight (g)",
                "Date (DD/MM/YYYY)",
                "Total / Principal (INR)",
                "Monthly Interest (%)",
                "Total Jama (INR)",
                "Pending Baaki / Est. Girvi Due (INR)",
                "Status",
                "Settled Date",
                "Settled Interest (INR)",
                "Notes"
            ).joinToString(",") { escapeCsv(it) }
        )

        entries.forEach { item ->
            val e = item.entry
            val status = when {
                item.isEffectivelySettled -> if (e.typeEnum == EntryType.GIRVI) "Released / Chhuda" else "Settled"
                e.typeEnum == EntryType.GIRVI -> "Girvi Active"
                else -> "Udhaar Baaki"
            }
            val pendingAmount = when {
                item.isEffectivelySettled -> 0.0
                e.typeEnum == EntryType.UDHAAR -> item.udhaarBaaki
                else -> item.effectiveGirviPayable
            }
            val row = listOf(
                "AJ-${e.id}",
                e.typeEnum.label,
                e.customerName,
                e.phone,
                e.address,
                e.itemName,
                e.purity,
                if (e.grossWeightGrams > 0) e.grossWeightGrams.toString() else "",
                if (e.netWeightGrams > 0) e.netWeightGrams.toString() else "",
                IndianFormatters.formatDate(e.dateMillis),
                e.totalAmount.toString(),
                if (e.typeEnum == EntryType.GIRVI) e.monthlyInterestRate.toString() else "",
                item.totalJama.toString(),
                pendingAmount.toString(),
                status,
                e.settledDateMillis?.let { IndianFormatters.formatDate(it) } ?: "",
                if (e.settledInterestAmount > 0) e.settledInterestAmount.toString() else "",
                e.notes
            )
            sb.appendLine(row.joinToString(",") { escapeCsv(it) })
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
