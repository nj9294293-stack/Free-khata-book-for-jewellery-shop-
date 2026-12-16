package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.EntryType
import com.example.data.KhataEntryWithPayments

object ReceiptHelper {

    fun buildWhatsAppSummary(item: KhataEntryWithPayments): String {
        val e = item.entry
        val isGirvi = e.typeEnum == EntryType.GIRVI
        val statusText = when {
            item.isEffectivelySettled && isGirvi -> "CHHUDA / RELEASED"
            item.isEffectivelySettled -> "SETTLED / CHUKTA"
            isGirvi -> "GIRVI ACTIVE"
            else -> "UDHAAR BAAKI"
        }

        val sb = StringBuilder()
        sb.appendLine("|| श्री गणेशाय नमः ||")
        sb.appendLine("*ABHISHEK JEWELLERS*")
        sb.appendLine("Parchi No.: AJ-${e.id}  |  Date: ${IndianFormatters.formatDate(e.dateMillis)}")
        sb.appendLine("Khata: ${if (isGirvi) "Girvi / Rehan Khata" else "Samaan / Udhaar Khata"}")
        sb.appendLine("--------------------------------")
        sb.appendLine("Grahak: *${e.customerName}*")
        if (e.phone.isNotBlank()) sb.appendLine("Mobile: ${e.phone}")
        if (e.address.isNotBlank()) sb.appendLine("Pata: ${e.address}")
        sb.appendLine("--------------------------------")
        sb.appendLine("Samaan: *${e.itemName}*")
        val weightDetail = buildString {
            append("Purity: ${e.purity}")
            if (e.grossWeightGrams > 0) {
                if (isGirvi && e.netWeightGrams > 0 && e.netWeightGrams != e.grossWeightGrams) {
                    append(" | Gross: ${IndianFormatters.formatWeight(e.grossWeightGrams)} | Net: ${IndianFormatters.formatWeight(e.netWeightGrams)}")
                } else {
                    append(" | Weight: ${IndianFormatters.formatWeight(e.grossWeightGrams)}")
                }
            }
        }
        sb.appendLine(weightDetail)
        sb.appendLine("--------------------------------")

        if (isGirvi) {
            val calc = item.liveGirviInterest
            sb.appendLine("Girvi Raashi (Mool): *${IndianFormatters.formatRupees(e.totalAmount)}*")
            sb.appendLine("Byaj Dar: ${e.monthlyInterestRate}% per month")
            if (e.isSettled) {
                sb.appendLine("Chhudai Date: ${e.settledDateMillis?.let { IndianFormatters.formatDate(it) } ?: "—"}")
                sb.appendLine("Final Byaj: ${IndianFormatters.formatRupees(e.settledInterestAmount)}")
                sb.appendLine("Kul Jama: ${IndianFormatters.formatRupees(item.totalJama)}")
            } else {
                sb.appendLine("Samay: ${calc.durationLabel}")
                sb.appendLine("Anumanit Byaj: ${IndianFormatters.formatRupees(calc.calculatedInterest)}")
                if (item.totalJama > 0) {
                    sb.appendLine("Abhi tak Jama: ${IndianFormatters.formatRupees(item.totalJama)}")
                }
                sb.appendLine("Anumanit Kul Deey: *${IndianFormatters.formatRupees(item.effectiveGirviPayable)}*")
            }
        } else {
            sb.appendLine("Kul Raashi: *${IndianFormatters.formatRupees(e.totalAmount)}*")
            sb.appendLine("Kul Jama: ${IndianFormatters.formatRupees(item.totalJama)}")
            sb.appendLine("Baaki Raashi: *${IndianFormatters.formatRupees(item.udhaarBaaki)}*")
        }

        if (item.sortedPayments.isNotEmpty()) {
            sb.appendLine("--------------------------------")
            sb.appendLine("*Jama Vivaran (Payments):*")
            item.sortedPayments.forEach { p ->
                val notePart = if (p.note.isNotBlank()) " - ${p.note}" else ""
                sb.appendLine("• ${IndianFormatters.formatDate(p.dateMillis)}: ${IndianFormatters.formatRupees(p.amount)} (${p.mode})$notePart")
            }
        }

        if (e.notes.isNotBlank()) {
            sb.appendLine("--------------------------------")
            sb.appendLine("Note: ${e.notes}")
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("Status: *$statusText*")
        sb.appendLine("Dhanyawad! — Abhishek Jewellers")
        return sb.toString().trim()
    }

    fun buildPrintableHtml(item: KhataEntryWithPayments): String {
        val e = item.entry
        val isGirvi = e.typeEnum == EntryType.GIRVI
        val esc = { raw: String -> TextUtils.htmlEncode(raw) }
        val statusText = when {
            item.isEffectivelySettled && isGirvi -> "CHHUDA / RELEASED"
            item.isEffectivelySettled -> "SETTLED / CHUKTA"
            isGirvi -> "GIRVI ACTIVE"
            else -> "UDHAAR BAAKI"
        }

        val weightText = if (e.grossWeightGrams > 0) {
            if (isGirvi && e.netWeightGrams > 0 && e.netWeightGrams != e.grossWeightGrams) {
                "Gross ${IndianFormatters.formatWeight(e.grossWeightGrams)} / Net ${IndianFormatters.formatWeight(e.netWeightGrams)}"
            } else {
                IndianFormatters.formatWeight(e.grossWeightGrams)
            }
        } else "—"

        val financialRows = buildString {
            if (isGirvi) {
                val calc = item.liveGirviInterest
                append("<tr><td>Girvi Principal (Mool Raashi)</td><td class='amt'>${esc(IndianFormatters.formatRupees(e.totalAmount))}</td></tr>")
                append("<tr><td>Monthly Interest Rate</td><td class='amt'>${e.monthlyInterestRate}% / month</td></tr>")
                if (e.isSettled) {
                    append("<tr><td>Chhudai Date</td><td class='amt'>${e.settledDateMillis?.let { IndianFormatters.formatDate(it) } ?: "—"}</td></tr>")
                    append("<tr><td>Settled Interest (Byaj)</td><td class='amt'>${esc(IndianFormatters.formatRupees(e.settledInterestAmount))}</td></tr>")
                    append("<tr class='total-row'><td>Total Jama Received</td><td class='amt'>${esc(IndianFormatters.formatRupees(item.totalJama))}</td></tr>")
                } else {
                    append("<tr><td>Elapsed Duration</td><td class='amt'>${esc(calc.durationLabel)}</td></tr>")
                    append("<tr><td>Estimated Simple Interest</td><td class='amt'>${esc(IndianFormatters.formatRupees(calc.calculatedInterest))}</td></tr>")
                    append("<tr><td>Already Jama</td><td class='amt'>${esc(IndianFormatters.formatRupees(item.totalJama))}</td></tr>")
                    append("<tr class='total-row'><td>Estimated Net Payable</td><td class='amt'>${esc(IndianFormatters.formatRupees(item.effectiveGirviPayable))}</td></tr>")
                }
            } else {
                append("<tr><td>Total Samaan Raashi</td><td class='amt'>${esc(IndianFormatters.formatRupees(e.totalAmount))}</td></tr>")
                append("<tr><td>Total Jama Received</td><td class='amt'>${esc(IndianFormatters.formatRupees(item.totalJama))}</td></tr>")
                append("<tr class='total-row'><td>Baaki Raashi (Pending)</td><td class='amt'>${esc(IndianFormatters.formatRupees(item.udhaarBaaki))}</td></tr>")
            }
        }

        val paymentRows = if (item.sortedPayments.isEmpty()) {
            "<tr><td colspan='4' style='text-align:center;color:#777;'>Koi jama entry nahi hai</td></tr>"
        } else {
            item.sortedPayments.joinToString("") { p ->
                "<tr><td>${IndianFormatters.formatDate(p.dateMillis)}</td><td>${esc(p.mode)}</td><td>${esc(p.note)}</td><td class='amt'>${esc(IndianFormatters.formatRupees(p.amount))}</td></tr>"
            }
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8"/>
            <style>
              body { font-family: sans-serif; color: #231618; background: #fff; margin: 20px; }
              .parchi { border: 2px solid #6B1224; border-radius: 10px; padding: 20px; max-width: 680px; margin: auto; }
              .header { text-align: center; border-bottom: 2px solid #C68E23; padding-bottom: 12px; margin-bottom: 16px; }
              .mantra { color: #966100; font-size: 12px; font-weight: bold; letter-spacing: 1px; }
              .brand { color: #6B1224; font-size: 26px; font-weight: bold; margin: 4px 0; font-family: Georgia, serif; }
              .subtitle { color: #6A5659; font-size: 13px; }
              .meta { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 14px; background: #FDF8F2; padding: 10px 12px; border-radius: 6px; border: 1px solid #E4D2BC; }
              .section-title { color: #6B1224; font-size: 13px; font-weight: bold; text-transform: uppercase; letter-spacing: 0.6px; margin: 14px 0 6px; }
              table { width: 100%; border-collapse: collapse; font-size: 13px; }
              th, td { border: 1px solid #E4D2BC; padding: 8px 10px; text-align: left; }
              th { background: #F6EDE2; color: #6B1224; }
              .amt { text-align: right; font-weight: bold; }
              .total-row { background: #FDF8F2; font-size: 15px; color: #6B1224; }
              .badge { display: inline-block; padding: 4px 10px; border-radius: 99px; font-size: 12px; font-weight: bold; background: #FFF4D8; color: #6B1224; border: 1px solid #C68E23; }
              .footer { margin-top: 22px; display: flex; justify-content: space-between; font-size: 12px; color: #6A5659; border-top: 1px dashed #C68E23; padding-top: 14px; }
            </style>
            </head>
            <body>
              <div class="parchi">
                <div class="header">
                  <div class="mantra">|| श्री गणेशाय नमः ||</div>
                  <div class="brand">ABHISHEK JEWELLERS</div>
                  <div class="subtitle">${if (isGirvi) "Girvi / Rehan Khata Parchi" else "Samaan / Udhaar Khata Parchi"}</div>
                </div>
                <div class="meta">
                  <div><b>Parchi No.:</b> AJ-${e.id}<br/><b>Date:</b> ${IndianFormatters.formatDate(e.dateMillis)}</div>
                  <div style="text-align:right;"><span class="badge">$statusText</span></div>
                </div>
                <div class="section-title">Grahak Vivaran (Customer)</div>
                <table>
                  <tr><th>Naam</th><td><b>${esc(e.customerName)}</b></td><th>Mobile</th><td>${esc(e.phone.ifBlank { "—" })}</td></tr>
                  <tr><th>Pata</th><td colspan="3">${esc(e.address.ifBlank { "—" })}</td></tr>
                </table>
                <div class="section-title">Samaan Vivaran (Ornament Details)</div>
                <table>
                  <tr><th>Samaan</th><td><b>${esc(e.itemName)}</b></td><th>Purity</th><td>${esc(e.purity)}</td></tr>
                  <tr><th>Weight</th><td>${esc(weightText)}</td><th>Notes</th><td>${esc(e.notes.ifBlank { "—" })}</td></tr>
                </table>
                <div class="section-title">Hisaab Vivaran (Summary)</div>
                <table>
                  $financialRows
                </table>
                <div class="section-title">Jama History (Payments)</div>
                <table>
                  <thead><tr><th>Date</th><th>Mode</th><th>Vivaran</th><th class="amt">Amount</th></tr></thead>
                  <tbody>$paymentRows</tbody>
                </table>
                <div class="footer">
                  <div>Grahak Signature: ____________________</div>
                  <div>For Abhishek Jewellers: ____________________</div>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Triggers Android system PrintManager (supports wireless printers and "Save as PDF").
     */
    fun printParchi(context: Context, item: KhataEntryWithPayments) {
        val webView = WebView(context)
        val html = buildPrintableHtml(item)
        val jobName = "Abhishek_Jewellers_Parchi_AJ_${item.entry.id}"

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val adapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
