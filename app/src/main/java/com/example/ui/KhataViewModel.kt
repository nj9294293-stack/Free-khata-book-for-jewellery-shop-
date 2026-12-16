package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.EntryType
import com.example.data.KhataDatabase
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.KhataRepository
import com.example.data.LedgerFilter
import com.example.data.PaymentMode
import com.example.util.BackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val stats: KhataDashboardStats = KhataDashboardStats(),
    val searchQuery: String = "",
    val selectedFilter: LedgerFilter = LedgerFilter.ALL,
    val expandedEntryIds: Set<Long> = emptySet(),
    val snackbarMessage: String? = null
)

class KhataViewModel(
    private val repository: KhataRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(LedgerFilter.ALL)
    private val expandedEntryIds = MutableStateFlow<Set<Long>>(emptySet())
    private val snackbarMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureInitialSampleData()
        }
    }

    val uiState: StateFlow<KhataUiState> = combine(
        repository.allEntries,
        searchQuery,
        selectedFilter,
        expandedEntryIds,
        snackbarMessage
    ) { entries, query, filter, expandedIds, message ->
        val stats = computeStats(entries)
        val filtered = filterEntries(entries, query, filter)
        KhataUiState(
            allEntries = entries,
            filteredEntries = filtered,
            stats = stats,
            searchQuery = query,
            selectedFilter = filter,
            expandedEntryIds = expandedIds,
            snackbarMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KhataUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelect(filter: LedgerFilter) {
        selectedFilter.value = filter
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
        advanceMode: PaymentMode
    ) {
        viewModelScope.launch {
            val newId = repository.addEntry(entry, advanceAmount, advanceMode)
            expandedEntryIds.update { it + newId }
            val label = if (entry.typeEnum == EntryType.GIRVI) "Girvi Khata" else "Udhaar Khata"
            snackbarMessage.value = "$label save ho gaya (${entry.customerName})"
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

    private fun computeStats(entries: List<KhataEntryWithPayments>): KhataDashboardStats {
        var totalUdhaarBaaki = 0.0
        var totalJama = 0.0
        var activeGirviCount = 0
        var activeGirviPrincipal = 0.0
        var udhaarBaakiCount = 0
        var settledCount = 0
        var sampleCount = 0
        val uniqueCustomers = HashSet<String>()

        entries.forEach { item ->
            val e = item.entry
            if (e.isSample) sampleCount++
            totalJama += item.totalJama

            val normalizedPhone = e.phone.filter { it.isDigit() }
            val customerKey = if (normalizedPhone.length >= 8) {
                normalizedPhone.takeLast(10)
            } else {
                e.customerName.trim().lowercase()
            }
            if (customerKey.isNotBlank()) uniqueCustomers.add(customerKey)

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
            totalCustomers = uniqueCustomers.size,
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
            e.customerName.lowercase().contains(q) ||
                e.phone.lowercase().contains(q) ||
                e.itemName.lowercase().contains(q) ||
                e.address.lowercase().contains(q) ||
                e.purity.lowercase().contains(q)
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = KhataDatabase.getInstance(context)
                    val repo = KhataRepository(db.khataDao(), context)
                    return KhataViewModel(repo) as T
                }
            }
    }
}
