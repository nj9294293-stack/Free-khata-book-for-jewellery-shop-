package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.LedgerFilter
import com.example.data.PaymentEntity
import com.example.ui.components.AddEditEntrySheet
import com.example.ui.components.BackupToolsSheet
import com.example.ui.components.GirviSettleDialog
import com.example.ui.components.JamaPaymentDialog
import com.example.ui.components.LedgerEntryCard
import com.example.ui.components.ParchiReceiptDialog
import com.example.ui.components.RoyalShopHeader
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.UdhaarCrimson
import com.example.util.IndianFormatters
import com.example.util.ReceiptHelper

@Composable
fun AbhishekJewellersApp(
    viewModel: KhataViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Modal state holders
    var showAddEntrySheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<KhataEntryEntity?>(null) }
    var jamaTarget by remember { mutableStateOf<KhataEntryWithPayments?>(null) }
    var settleGirviTarget by remember { mutableStateOf<KhataEntryWithPayments?>(null) }
    var parchiTarget by remember { mutableStateOf<KhataEntryWithPayments?>(null) }
    var deleteEntryTarget by remember { mutableStateOf<KhataEntryEntity?>(null) }
    var deletePaymentTarget by remember { mutableStateOf<Pair<Long, PaymentEntity>?>(null) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var pendingImportReplaceMode by remember { mutableStateOf(false) }

    // SAF Launchers (Zero-permission Google Play compliant storage)
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.exportCsvToUri(context, it) }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportJsonToUri(context, it) }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importJsonFromUri(context, it, replaceExisting = pendingImportReplaceMode) }
    }

    // Observe transient feedback messages
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        floatingActionButton = {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.25.dp, HeritageGoldBright),
                shadowElevation = 8.dp,
                color = Color.Transparent,
                modifier = Modifier.navigationBarsPadding()
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingEntry = null
                        showAddEntrySheet = true
                    },
                    containerColor = RoyalMaroon,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("add_new_entry_fab")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = HeritageGoldBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_new_entry),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 680.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp)
            ) {
                // Royal Brand Banner + Overlapping Floating Treasury Dashboard
                item(key = "header") {
                    RoyalShopHeader(
                        stats = uiState.stats,
                        isWideScreen = isWideScreen,
                        selectedFilter = uiState.selectedFilter,
                        onSelectFilter = viewModel::onFilterSelect,
                        onOpenBackupTools = { showBackupSheet = true }
                    )
                }

                // Elevated Search Bar + Filter Pills + Heritage Register Heading
                item(key = "search_and_filters") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 1080.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = viewModel::onSearchQueryChange,
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.search_placeholder),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = HeritageGold
                                        )
                                    },
                                    trailingIcon = {
                                        if (uiState.searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = stringResource(R.string.cd_clear_search)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedBorderColor = HeritageGold,
                                        unfocusedBorderColor = GoldenOutline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ledger_search_input")
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Filter Chips with Live Counts
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterTabChip(
                                    label = "${stringResource(R.string.filter_all)} (${uiState.stats.totalEntries})",
                                    selected = uiState.selectedFilter == LedgerFilter.ALL,
                                    onClick = { viewModel.onFilterSelect(LedgerFilter.ALL) },
                                    testTag = "filter_chip_all"
                                )
                                FilterTabChip(
                                    label = "${stringResource(R.string.filter_udhaar_baaki)} (${uiState.stats.udhaarBaakiCount})",
                                    selected = uiState.selectedFilter == LedgerFilter.UDHAAR_BAAKI,
                                    onClick = { viewModel.onFilterSelect(LedgerFilter.UDHAAR_BAAKI) },
                                    testTag = "filter_chip_udhaar"
                                )
                                FilterTabChip(
                                    label = "${stringResource(R.string.filter_girvi_active)} (${uiState.stats.activeGirviCount})",
                                    selected = uiState.selectedFilter == LedgerFilter.GIRVI_ACTIVE,
                                    onClick = { viewModel.onFilterSelect(LedgerFilter.GIRVI_ACTIVE) },
                                    testTag = "filter_chip_girvi"
                                )
                                FilterTabChip(
                                    label = "${stringResource(R.string.filter_settled)} (${uiState.stats.settledCount})",
                                    selected = uiState.selectedFilter == LedgerFilter.SETTLED,
                                    onClick = { viewModel.onFilterSelect(LedgerFilter.SETTLED) },
                                    testTag = "filter_chip_settled"
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Heritage Register Section Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Bahi-Khata Register",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = RoyalMaroon
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = com.example.ui.theme.HeritageGoldContainer,
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(0.8.dp, HeritageGold.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "${uiState.filteredEntries.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = com.example.ui.theme.OnHeritageGoldContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (uiState.stats.sampleEntriesCount > 0) {
                                    TextButton(
                                        onClick = { showBackupSheet = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Sample Data (${uiState.stats.sampleEntriesCount})",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = HeritageGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Ledger Entries or Empty State
                if (uiState.filteredEntries.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyLedgerState(
                            hasAnyEntries = uiState.allEntries.isNotEmpty(),
                            onAddFirstEntry = {
                                editingEntry = null
                                showAddEntrySheet = true
                            },
                            onClearFilters = {
                                viewModel.onSearchQueryChange("")
                                viewModel.onFilterSelect(LedgerFilter.ALL)
                            },
                            onReloadSample = viewModel::reloadSampleData
                        )
                    }
                } else if (isWideScreen) {
                    // Responsive 2-column paired rows for tablets / wide screens
                    val pairs = uiState.filteredEntries.chunked(2)
                    items(
                        items = pairs,
                        key = { pair -> pair.joinToString("_") { it.entry.id.toString() } }
                    ) { rowItems ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 1080.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                rowItems.forEach { entryWithPayments ->
                                    LedgerEntryCard(
                                        item = entryWithPayments,
                                        isExpanded = uiState.expandedEntryIds.contains(entryWithPayments.entry.id),
                                        onToggleExpand = { viewModel.toggleExpand(entryWithPayments.entry.id) },
                                        onCallCustomer = { phone -> dialCustomer(context, phone) },
                                        onAddPayment = { jamaTarget = entryWithPayments },
                                        onSettleGirvi = { settleGirviTarget = entryWithPayments },
                                        onOpenParchi = { parchiTarget = entryWithPayments },
                                        onEdit = {
                                            editingEntry = entryWithPayments.entry
                                            showAddEntrySheet = true
                                        },
                                        onDelete = { deleteEntryTarget = entryWithPayments.entry },
                                        onDeletePayment = { payment ->
                                            deletePaymentTarget = entryWithPayments.entry.id to payment
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.filteredEntries,
                        key = { it.entry.id }
                    ) { entryWithPayments ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            LedgerEntryCard(
                                item = entryWithPayments,
                                isExpanded = uiState.expandedEntryIds.contains(entryWithPayments.entry.id),
                                onToggleExpand = { viewModel.toggleExpand(entryWithPayments.entry.id) },
                                onCallCustomer = { phone -> dialCustomer(context, phone) },
                                onAddPayment = { jamaTarget = entryWithPayments },
                                onSettleGirvi = { settleGirviTarget = entryWithPayments },
                                onOpenParchi = { parchiTarget = entryWithPayments },
                                onEdit = {
                                    editingEntry = entryWithPayments.entry
                                    showAddEntrySheet = true
                                },
                                onDelete = { deleteEntryTarget = entryWithPayments.entry },
                                onDeletePayment = { payment ->
                                    deletePaymentTarget = entryWithPayments.entry.id to payment
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Entry Bottom Sheet
    if (showAddEntrySheet) {
        AddEditEntrySheet(
            editingEntry = editingEntry,
            onDismiss = {
                showAddEntrySheet = false
                editingEntry = null
            },
            onSaveNew = { entry, advance, mode ->
                viewModel.saveNewEntry(entry, advance, mode)
            },
            onUpdateExisting = { updated ->
                viewModel.updateExistingEntry(updated)
            }
        )
    }

    // Jama Karein Modal
    jamaTarget?.let { target ->
        JamaPaymentDialog(
            item = target,
            onDismiss = { jamaTarget = null },
            onConfirmPayment = { amount, dateMillis, mode, note ->
                viewModel.addPayment(target.entry.id, amount, dateMillis, mode, note)
            }
        )
    }

    // Girvi Chhudayein / Settle Modal
    settleGirviTarget?.let { target ->
        GirviSettleDialog(
            item = target,
            onDismiss = { settleGirviTarget = null },
            onConfirmSettle = { finalInterest, netPayable, dateMillis, mode, note ->
                viewModel.settleGirvi(target.entry.id, finalInterest, netPayable, dateMillis, mode, note)
            }
        )
    }

    // Parchi / Receipt Modal
    parchiTarget?.let { target ->
        ParchiReceiptDialog(
            item = target,
            onDismiss = { parchiTarget = null },
            onCopyWhatsApp = {
                val summary = ReceiptHelper.buildWhatsAppSummary(target)
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Abhishek Jewellers Parchi", summary))
                viewModel.showMessage("WhatsApp Parchi copy ho gayi!")
            },
            onShareWhatsApp = {
                val summary = ReceiptHelper.buildWhatsAppSummary(target)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Abhishek Jewellers Parchi - ${target.entry.customerName}")
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Parchi Share Karein"))
            },
            onPrintParchi = {
                ReceiptHelper.printParchi(context, target)
            }
        )
    }

    // Backup & Sample Data Sheet
    if (showBackupSheet) {
        val dateStamp = IndianFormatters.formatDate(IndianFormatters.todayMillis()).replace("/", "-")
        BackupToolsSheet(
            sampleCount = uiState.stats.sampleEntriesCount,
            totalCount = uiState.stats.totalEntries,
            onDismiss = { showBackupSheet = false },
            onExportCsv = {
                exportCsvLauncher.launch("Abhishek_Jewellers_Khata_$dateStamp.csv")
            },
            onExportJson = {
                exportJsonLauncher.launch("Abhishek_Jewellers_Backup_$dateStamp.json")
            },
            onImportJsonMerge = {
                pendingImportReplaceMode = false
                importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onImportJsonReplace = {
                pendingImportReplaceMode = true
                importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onClearSampleData = viewModel::clearSampleData,
            onReloadSampleData = viewModel::reloadSampleData
        )
    }

    // Safe Delete Entry Confirmation
    deleteEntryTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteEntryTarget = null },
            title = { Text("Khata Delete Karein?", color = UdhaarCrimson) },
            text = {
                Text("Kya aap '${target.customerName}' (${target.itemName}) ka poora khata aur uska jama log delete karna chahte hain?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEntry(target)
                        deleteEntryTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdhaarCrimson, contentColor = Color.White)
                ) {
                    Text("Delete Karein")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteEntryTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Safe Delete Payment Confirmation
    deletePaymentTarget?.let { (entryId, payment) ->
        AlertDialog(
            onDismissRequest = { deletePaymentTarget = null },
            title = { Text("Jama Entry Hatayein?", color = RoyalMaroon) },
            text = {
                Text("${IndianFormatters.formatRupees(payment.amount)} (${payment.mode}, ${IndianFormatters.formatDate(payment.dateMillis)}) ki payment entry hatayein?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePayment(entryId, payment.id)
                        deletePaymentTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdhaarCrimson, contentColor = Color.White)
                ) {
                    Text("Hatayein")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletePaymentTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun FilterTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = RoyalMaroon,
            selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = GoldenOutline,
            selectedBorderColor = RoyalMaroon
        ),
        modifier = Modifier
            .height(40.dp)
            .testTag(testTag)
    )
}

@Composable
private fun EmptyLedgerState(
    hasAnyEntries: Boolean,
    onAddFirstEntry: () -> Unit,
    onClearFilters: () -> Unit,
    onReloadSample: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, GoldenOutline),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_khata_1797340216959),
                    contentDescription = stringResource(R.string.cd_empty_khata),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (hasAnyEntries) "Koi milta-julta khata nahi mila" else "Bahi-Khata abhi khaali hai",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoyalMaroon,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (hasAnyEntries) {
                        "Search ya filter badal kar dobara dekhein."
                    } else {
                        "Naya Udhaar ya Girvi khata jodein, ya testing ke liye sample entries load karein."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (hasAnyEntries) {
                    OutlinedButton(
                        onClick = onClearFilters,
                        border = BorderStroke(1.dp, RoyalMaroon),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMaroon),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Sabhi Khate Dikhayein")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onAddFirstEntry,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Naya Khata")
                        }
                        OutlinedButton(
                            onClick = onReloadSample,
                            border = BorderStroke(1.dp, HeritageGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMaroon),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Sample Load Karein")
                        }
                    }
                }
            }
        }
    }
}

private fun dialCustomer(context: Context, phone: String) {
    val cleanNumber = phone.filter { it.isDigit() || it == '+' }
    if (cleanNumber.isNotEmpty()) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
        context.startActivity(intent)
    }
}
