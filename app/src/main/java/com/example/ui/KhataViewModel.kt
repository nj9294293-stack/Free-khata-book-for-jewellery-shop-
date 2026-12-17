package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BillItemEntity
import com.example.data.CustomerFolder
import com.example.data.DailyMetalRates
import com.example.data.EntryType
import com.example.data.KhataDatabase
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.KhataRepository
import com.example.data.LedgerFilter
import com.example.data.MetalRatesStore
import com.example.data.PaymentMode
import com.example.data.PaymentReminderItem
import com.example.data.ReminderUrgency
import com.example.util.BackupManager
import com.example.util.IndianFormatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class LedgerViewMode(val label: String) {
    FOLDERS("Folders"),
    REMINDERS("Reminders"),
    ENTRIES("All Entries")
}

data class KhataDashboardStats(
    val totalUdhaarBaaki: Double = 0.0,
    val totalJama: Double = 0.0,
    val activeGirviCount: Int = 0,
    val activeGirviPrincipal: Double = 0.0,
    val totalCustomers: Int = 0,
    val totalEntries: Int = 0,
    val udhaarBaakiCount: Int = 0,
    val settledCount: Int = 0,
    val sampleEntriesCount: Int = 0
)

data class KhataUiState(
    val allEntries: List<KhataEntryWithPayments> = emptyList(),
    val filteredEntries: List<KhataEntryWithPayments> = emptyList(),
    val allFolders: List<CustomerFolder> = emptyList(),
    val filteredFolders: List<CustomerFolder> = emptyList(),
    val reminders: List<PaymentReminderItem> = emptyList(),
    val filteredReminders: List<PaymentReminderItem> = emptyList(),
    val overdueRemindersCount: Int = 0,
    val dueTodayRemindersCount: Int = 0,
    val stats: KhataDashboardStats = KhataDashboardStats(),
    val dailyRates: DailyMetalRates = DailyMetalRates(),
    val viewMode: LedgerViewMode = LedgerViewMode.FOLDERS,
    val searchQuery: String = "",
    val selectedFilter: LedgerFilter = LedgerFilter.ALL,
    val expandedEntryIds: Set<Long> = emptySet(),
    val snackbarMessage: String? = null
)

class KhataViewModel(
    private val repository: KhataRepository,
    private val ratesStore: MetalRatesStore
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(LedgerFilter.ALL)
    private val viewMode = MutableStateFlow(LedgerViewMode.FOLDERS)
    private val expandedEntryIds = MutableStateFlow<Set<Long>>(emptySet())
    private val dailyRates = MutableStateFlow(ratesStore.loadRates())
    private val snackbarMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureInitialSampleData()
        }
    }

    private val filterParamsFlow = combine(
        searchQuery,
        selectedFilter,
        viewMode,
        expandedEntryIds,
        dailyRates
    ) { query, filter, mode, expandedIds, rates ->
        FilterParams(query, filter, mode, expandedIds, rates)
    }

    val uiState: StateFlow<KhataUiState> = combine(
        repository.allEntries,
        filterParamsFlow,
        snackbarMessage
    ) { entries, params, message ->
        val allFolders = buildCustomerFolders(entries)
        val allReminders = buildPaymentReminders(entries)
        val filteredReminders = filterReminders(allReminders, params.query)
        val overdueCount = allReminders.count { it.urgency == ReminderUrgency.OVERDUE }
        val dueTodayCount = allReminders.count { it.urgency == ReminderUrgency.DUE_TODAY }
        val stats = computeStats(entries, allFolders.size)
        val filteredEntries = filterEntries(entries, params.query, params.filter)
        val filteredFolders = filterFolders(allFolders, params.query, params.filter)
        KhataUiState(
            allEntries = entries,
            filteredEntries = filteredEntries,
            allFolders = allFolders,
            filteredFolders = filteredFolders,
            reminders = allReminders,
            filteredReminders = filteredReminders,
            overdueRemindersCount = overdueCount,
            dueTodayRemindersCount = dueTodayCount,
            stats = stats,
            dailyRates = params.rates,
            viewMode = params.viewMode,
            searchQuery = params.query,
            selectedFilter = params.filter,
            expandedEntryIds = params.expandedIds,
            snackbarMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KhataUiState(dailyRates = dailyRates.value)
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelect(filter: LedgerFilter) {
        selectedFilter.value = filter
    }

    fun onViewModeSelect(mode: LedgerViewMode) {
        viewMode.value = mode
    }

    fun updateDailyRates(newRates: DailyMetalRates) {
        val saved = ratesStore.saveRates(newRates)
        dailyRates.value = saved
        snackbarMessage.value = "Today's Gold & Silver rates save ho gaye!"
    }

    fun toggleExpand(entryId: Long) {
        expandedEntryIds.update { current ->
            if (current.contains(entryId)) current - entryId else current + entryId
        }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        snackbarMessage.value = msg
    }

    fun saveNewEntry(
        entry: KhataEntryEntity,
        advanceAmount: Double,
        advanceMode: PaymentMode,
        billItems: List<BillItemEntity> = emptyList()
    ) {
        viewModelScope.launch {
            val newId = repository.addEntry(entry, advanceAmount, advanceMode, billItems)
            expandedEntryIds.update { it + newId }
            val label = if (entry.typeEnum == EntryType.GIRVI) "Girvi Khata" else "Customer Folder"
            snackbarMessage.value = "$label mein entry save ho gayi (${entry.customerName})"
        }
    }

    fun updateEntryReminder(
        entryId: Long,
        reminderDateMillis: Long?,
        reminderNote: String
    ) {
        viewModelScope.launch {
            repository.updateReminder(entryId, reminderDateMillis, reminderNote)
            snackbarMessage.value = if (reminderDateMillis != null) {
                "Payment reminder set: ${IndianFormatters.formatDate(reminderDateMillis)}"
            } else {
                "Payment reminder hata diya gaya."
            }
        }
    }

    fun updateExistingEntry(entry: KhataEntryEntity) {
        viewModelScope.launch {
            repository.updateEntry(entry)
            snackbarMessage.value = "Khata update ho gaya (${entry.customerName})"
        }
    }

    fun deleteEntry(entry: KhataEntryEntity) {
        viewModelScope.launch {
            repository.deleteEntry(entry.id)
            expandedEntryIds.update { it - entry.id }
            snackbarMessage.value = "Entry delete ho gayi (${entry.customerName})"
        }
    }

    fun addPayment(
        entryId: Long,
        amount: Double,
        dateMillis: Long,
        mode: PaymentMode,
        note: String
    ) {
        viewModelScope.launch {
            repository.addPayment(entryId, amount, dateMillis, mode, note)
            snackbarMessage.value = "Jama entry add ho gayi!"
        }
    }

    fun deletePayment(entryId: Long, paymentId: Long) {
        viewModelScope.launch {
            repository.deletePayment(entryId, paymentId)
            snackbarMessage.value = "Payment entry hata di gayi."
        }
    }

    fun settleGirvi(
        entryId: Long,
        finalInterest: Double,
        finalPaymentAmount: Double,
        settlementDateMillis: Long,
        mode: PaymentMode,
        note: String
    ) {
        viewModelScope.launch {
            repository.settleGirvi(
                entryId = entryId,
                finalInterestAmount = finalInterest,
                settlementPaymentAmount = finalPaymentAmount,
                settlementDateMillis = settlementDateMillis,
                mode = mode,
                note = note
            )
            snackbarMessage.value = "Girvi chhuda kar khata settle kar diya gaya!"
        }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            val removed = repository.clearSampleData()
            snackbarMessage.value = if (removed > 0) {
                "$removed sample entries hata di gayi."
            } else {
                "Koi sample entry bachi nahi hai."
            }
        }
    }

    fun reloadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            snackbarMessage.value = "Sample Udhaar & Girvi entries load ho gayi."
        }
    }

    fun exportCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val snapshot = repository.getAllSnapshot()
                val csv = BackupManager.exportToCsv(snapshot)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("File kholne mein samasya aayi")
                }
                snackbarMessage.value = "CSV export safal (${snapshot.size} entries)!"
            } catch (e: Exception) {
                snackbarMessage.value = "CSV export fail: ${e.localizedMessage ?: "Error"}"
            }
        }
    }

    fun exportJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val snapshot = repository.getAllSnapshot()
                val json = BackupManager.exportToJson(snapshot)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("File kholne mein samasya aayi")
                }
                snackbarMessage.value = "JSON backup save ho gaya (${snapshot.size} entries)!"
            } catch (e: Exception) {
                snackbarMessage.value = "JSON export fail: ${e.localizedMessage ?: "Error"}"
            }
        }
    }

    fun importJsonFromUri(context: Context, uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Backup file read nahi ho saki")
                }
                val parsedResult = BackupManager.parseJsonBackup(text)
                parsedResult.fold(
                    onSuccess = { records ->
                        repository.importRecords(records, replaceExisting)
                        val modeLabel = if (replaceExisting) "restore" else "merge"
                        snackbarMessage.value = "${records.size} entries safaltapurvak $modeLabel ho gayi!"
                    },
                    onFailure = { err ->
                        snackbarMessage.value = err.message ?: "Invalid JSON backup file"
                    }
                )
            } catch (e: Exception) {
                snackbarMessage.value = "Import fail: ${e.localizedMessage ?: "Error"}"
            }
        }
    }

    private fun computeStats(entries: List<KhataEntryWithPayments>, uniqueFolderCount: Int): KhataDashboardStats {
        var totalUdhaarBaaki = 0.0
        var totalJama = 0.0
        var activeGirviCount = 0
        var activeGirviPrincipal = 0.0
        var udhaarBaakiCount = 0
        var settledCount = 0
        var sampleCount = 0

        entries.forEach { item ->
            val e = item.entry
            if (e.isSample) sampleCount++
            totalJama += item.totalJama

            when {
                item.isEffectivelySettled -> settledCount++
                e.typeEnum == EntryType.UDHAAR -> {
                    udhaarBaakiCount++
                    totalUdhaarBaaki += item.udhaarBaaki
                }
                e.typeEnum == EntryType.GIRVI -> {
                    activeGirviCount++
                    activeGirviPrincipal += e.totalAmount
                }
            }
        }

        return KhataDashboardStats(
            totalUdhaarBaaki = totalUdhaarBaaki,
            totalJama = totalJama,
            activeGirviCount = activeGirviCount,
            activeGirviPrincipal = activeGirviPrincipal,
            totalCustomers = uniqueFolderCount,
            totalEntries = entries.size,
            udhaarBaakiCount = udhaarBaakiCount,
            settledCount = settledCount,
            sampleEntriesCount = sampleCount
        )
    }

    private fun filterEntries(
        entries: List<KhataEntryWithPayments>,
        query: String,
        filter: LedgerFilter
    ): List<KhataEntryWithPayments> {
        val q = query.trim().lowercase()
        val qDigits = q.filter { it.isDigit() }
        return entries.filter { item ->
            val matchesFilter = when (filter) {
                LedgerFilter.ALL -> true
                LedgerFilter.UDHAAR_BAAKI -> item.entry.typeEnum == EntryType.UDHAAR && !item.isEffectivelySettled
                LedgerFilter.GIRVI_ACTIVE -> item.entry.typeEnum == EntryType.GIRVI && !item.isEffectivelySettled
                LedgerFilter.SETTLED -> item.isEffectivelySettled
            }
            if (!matchesFilter) return@filter false
            if (q.isEmpty()) return@filter true

            val e = item.entry
            val phoneDigits = e.phone.filter { it.isDigit() }
            e.customerName.lowercase().contains(q) ||
                e.phone.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && phoneDigits.contains(qDigits)) ||
                e.itemName.lowercase().contains(q) ||
                e.address.lowercase().contains(q) ||
                e.purity.lowercase().contains(q) ||
                item.billItems.any {
                    it.itemName.lowercase().contains(q) || it.purity.lowercase().contains(q)
                }
        }
    }

    private fun filterFolders(
        folders: List<CustomerFolder>,
        query: String,
        filter: LedgerFilter
    ): List<CustomerFolder> {
        val q = query.trim().lowercase()
        val qDigits = q.filter { it.isDigit() }
        return folders.filter { folder ->
            val matchesFilter = when (filter) {
                LedgerFilter.ALL -> true
                LedgerFilter.UDHAAR_BAAKI -> folder.entries.any {
                    it.entry.typeEnum == EntryType.UDHAAR && !it.isEffectivelySettled
                }
                LedgerFilter.GIRVI_ACTIVE -> folder.entries.any {
                    it.entry.typeEnum == EntryType.GIRVI && !it.isEffectivelySettled
                }
                LedgerFilter.SETTLED -> folder.entries.all { it.isEffectivelySettled }
            }
            if (!matchesFilter) return@filter false
            if (q.isEmpty()) return@filter true

            val phoneDigits = folder.phone.filter { it.isDigit() }
            folder.customerName.lowercase().contains(q) ||
                folder.phone.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && phoneDigits.contains(qDigits)) ||
                folder.address.lowercase().contains(q) ||
                folder.entries.any { entryItem ->
                    entryItem.entry.itemName.lowercase().contains(q) ||
                        entryItem.billItems.any { it.itemName.lowercase().contains(q) }
                }
        }
    }

    private fun filterReminders(
        reminders: List<PaymentReminderItem>,
        query: String
    ): List<PaymentReminderItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return reminders
        val qDigits = q.filter { it.isDigit() }
        return reminders.filter { rem ->
            val e = rem.entryWithPayments.entry
            val phoneDigits = e.phone.filter { it.isDigit() }
            e.customerName.lowercase().contains(q) ||
                e.phone.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && phoneDigits.contains(qDigits)) ||
                e.itemName.lowercase().contains(q) ||
                rem.note.lowercase().contains(q)
        }
    }

    private data class FilterParams(
        val query: String,
        val filter: LedgerFilter,
        val viewMode: LedgerViewMode,
        val expandedIds: Set<Long>,
        val rates: DailyMetalRates
    )

    companion object {
        fun buildFolderId(phone: String, fallbackName: String): String {
            val digits = phone.filter { it.isDigit() }
            return when {
                digits.length >= 10 -> "ph_${digits.takeLast(10)}"
                digits.isNotEmpty() -> "ph_$digits"
                else -> "nm_${fallbackName.trim().lowercase()}"
            }
        }

        fun buildPaymentReminders(entries: List<KhataEntryWithPayments>): List<PaymentReminderItem> {
            return entries.mapNotNull { item ->
                val dueDate = item.entry.dueReminderDateMillis ?: return@mapNotNull null
                val pending = item.pendingDueAmount
                if (item.isEffectivelySettled || pending <= 0.005) return@mapNotNull null
                val diff = IndianFormatters.daysDiffFromToday(dueDate)
                val urgency = when {
                    diff < 0 -> ReminderUrgency.OVERDUE
                    diff == 0 -> ReminderUrgency.DUE_TODAY
                    else -> ReminderUrgency.UPCOMING
                }
                PaymentReminderItem(
                    entryWithPayments = item,
                    folderId = buildFolderId(item.entry.phone, item.entry.customerName),
                    dueDateMillis = dueDate,
                    dueAmount = pending,
                    urgency = urgency,
                    daysDiffFromToday = diff,
                    note = item.entry.dueReminderNote
                )
            }.sortedWith(
                compareBy<PaymentReminderItem> { it.urgency.ordinal }
                    .thenBy { it.dueDateMillis }
            )
        }

        fun buildCustomerFolders(entries: List<KhataEntryWithPayments>): List<CustomerFolder> {
            val grouped = entries.groupBy { buildFolderId(it.entry.phone, it.entry.customerName) }
            return grouped.map { (folderId, folderEntries) ->
                val latestEntry = folderEntries.maxByOrNull { it.entry.dateMillis }?.entry ?: folderEntries.first().entry
                val bestPhone = folderEntries.firstOrNull { it.entry.phone.isNotBlank() }?.entry?.phone ?: ""
                val bestAddress = folderEntries.firstOrNull { it.entry.address.isNotBlank() }?.entry?.address ?: ""

                var totalPurchased = 0.0
                var totalPaid = 0.0
                var totalPendingDue = 0.0
                var activeGirviCount = 0
                var activeGirviPrincipal = 0.0
                var lastActivityMillis = 0L

                folderEntries.forEach { item ->
                    val e = item.entry
                    if (e.dateMillis > lastActivityMillis) lastActivityMillis = e.dateMillis
                    item.payments.forEach { p ->
                        if (p.dateMillis > lastActivityMillis) lastActivityMillis = p.dateMillis
                    }
                    if (e.typeEnum == EntryType.UDHAAR) {
                        totalPurchased += e.totalAmount
                        totalPaid += item.totalJama
                        totalPendingDue += item.udhaarBaaki
                    } else {
                        if (!item.isEffectivelySettled) {
                            activeGirviCount++
                            activeGirviPrincipal += e.totalAmount
                        }
                    }
                }

                CustomerFolder(
                    folderId = folderId,
                    customerName = latestEntry.customerName,
                    phone = bestPhone,
                    address = bestAddress,
                    entries = folderEntries,
                    totalPurchased = totalPurchased,
                    totalPaid = totalPaid,
                    totalPendingDue = totalPendingDue,
                    activeGirviCount = activeGirviCount,
                    activeGirviPrincipal = activeGirviPrincipal,
                    lastActivityMillis = lastActivityMillis
                )
            }.sortedWith(
                compareByDescending<CustomerFolder> { it.totalPendingDue > 0.005 }
                    .thenByDescending { it.lastActivityMillis }
            )
        }

        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = KhataDatabase.getInstance(context)
                    val repo = KhataRepository(db.khataDao(), context)
                    val ratesStore = MetalRatesStore(context)
                    return KhataViewModel(repo, ratesStore) as T
                }
            }
    }
}
