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
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ReceiptLong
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
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.CustomerFolder
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.data.LedgerFilter
import com.example.data.PaymentEntity
import com.example.data.ReminderUrgency
import com.example.ui.components.AddEditEntrySheet
import com.example.ui.components.BackupToolsSheet
import com.example.ui.components.CustomerFolderCard
import com.example.ui.components.CustomerFolderDetailSheet
import com.example.ui.components.EmptyRemindersState
import com.example.ui.components.GirviSettleDialog
import com.example.ui.components.ItemRateCalculatorSheet
import com.example.ui.components.JamaPaymentDialog
import com.example.ui.components.LedgerEntryCard
import com.example.ui.components.ParchiReceiptDialog
import com.example.ui.components.PaymentReminderCard
import com.example.ui.components.RemindersOverviewStrip
import com.example.ui.components.RoyalShopHeader
import com.example.ui.components.SetReminderDialog
import com.example.ui.components.TodayRatesDialog
import com.example.ui.components.TodayRatesStrip
import com.example.ui.components.UrgentRemindersBanner
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.WarmSurfaceVariant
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

    // Daily Rates, Item Rate Calculator, Customer Folder & Reminders states
    var showTodayRatesDialog by remember { mutableStateOf(false) }
    var showRateCalculatorSheet by remember { mutableStateOf(false) }
    var calculatorPrelinkedCustomer by remember { mutableStateOf<CustomerFolder?>(null) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var reminderTarget by remember { mutableStateOf<KhataEntryWithPayments?>(null) }

    // Keep open Customer Folder reactive when items/payments change inside it
    val activeCustomerFolder = remember(openFolderId, uiState.allFolders) {
        openFolderId?.let { id -> uiState.allFolders.firstOrNull { it.folderId == id } }
    }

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
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.navigationBarsPadding()
            ) {
                // Quick Rate Calculator mini FAB
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HeritageGold),
                    shadowElevation = 5.dp,
                    color = Color.Transparent
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            calculatorPrelinkedCustomer = null
                            showRateCalculatorSheet = true
                        },
                        containerColor = ChampagneTint,
                        contentColor = RoyalMaroon,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("fab_rate_calculator")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = "Open Item Rate Calculator",
                            tint = RoyalMaroon
                        )
                    }
                }

                // Primary Naya Khata FAB
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.25.dp, HeritageGoldBright),
                    shadowElevation = 8.dp,
                    color = Color.Transparent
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
                contentPadding = PaddingValues(bottom = 148.dp)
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

                // Today's Rates Bar + Quick Search + View Switcher + Filter Pills
                item(key = "rates_search_and_filters") {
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
                            // Urgent Payment Reminders Notification Banner (Overdue / Due Today)
                            if (uiState.overdueRemindersCount + uiState.dueTodayRemindersCount > 0 &&
                                uiState.viewMode != LedgerViewMode.REMINDERS
                            ) {
                                UrgentRemindersBanner(
                                    overdueCount = uiState.overdueRemindersCount,
                                    dueTodayCount = uiState.dueTodayRemindersCount,
                                    onOpenRemindersTab = { viewModel.onViewModeSelect(LedgerViewMode.REMINDERS) }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // Today's Metal Rates Strip (24K, 22K, 18K, Silver) + Quick Rate Calc
                            TodayRatesStrip(
                                rates = uiState.dailyRates,
                                onEditRatesClick = { showTodayRatesDialog = true },
                                onOpenCalculatorClick = {
                                    calculatorPrelinkedCustomer = null
                                    showRateCalculatorSheet = true
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Quick Search Bar (Name, Mobile, Last 4 Digits, Item)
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
                                            text = "Search customer by Name or Mobile (last 4 digits)...",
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

                            // 1-tap Returning Customer Folder Jump Pills when typing in Quick Search
                            if (uiState.searchQuery.isNotBlank() && uiState.filteredFolders.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    uiState.filteredFolders.take(5).forEach { folder ->
                                        Surface(
                                            onClick = { openFolderId = folder.folderId },
                                            color = ChampagneTint,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, HeritageGold)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.FolderOpen,
                                                    contentDescription = null,
                                                    tint = RoyalMaroon,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${folder.customerName} (${folder.phone.takeLast(4).ifBlank { "Folder" }})",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = RoyalMaroon
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // View Switcher: Folders vs Reminders vs All Entries
                            val urgentRemindersCount = uiState.overdueRemindersCount + uiState.dueTodayRemindersCount
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = WarmSurfaceVariant,
                                border = BorderStroke(1.dp, GoldenOutlineStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ViewModeTab(
                                        label = "Folders (${uiState.filteredFolders.size})",
                                        icon = Icons.Outlined.FolderOpen,
                                        selected = uiState.viewMode == LedgerViewMode.FOLDERS,
                                        onClick = { viewModel.onViewModeSelect(LedgerViewMode.FOLDERS) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("view_mode_folders")
                                    )
                                    ViewModeTab(
                                        label = "Due (${uiState.reminders.size})",
                                        icon = Icons.Outlined.NotificationsActive,
                                        selected = uiState.viewMode == LedgerViewMode.REMINDERS,
                                        alertCount = urgentRemindersCount,
                                        onClick = { viewModel.onViewModeSelect(LedgerViewMode.REMINDERS) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("view_mode_reminders")
                                    )
                                    ViewModeTab(
                                        label = "Entries (${uiState.filteredEntries.size})",
                                        icon = Icons.Outlined.ReceiptLong,
                                        selected = uiState.viewMode == LedgerViewMode.ENTRIES,
                                        onClick = { viewModel.onViewModeSelect(LedgerViewMode.ENTRIES) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("view_mode_entries")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (uiState.viewMode != LedgerViewMode.REMINDERS) {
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
                            }

                            // Heritage Register Section Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = when (uiState.viewMode) {
                                            LedgerViewMode.FOLDERS -> "Customer Folders"
                                            LedgerViewMode.REMINDERS -> "Payment Due Reminders"
                                            LedgerViewMode.ENTRIES -> "Bahi-Khata Register"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = RoyalMaroon
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = HeritageGoldContainer,
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(0.8.dp, HeritageGold.copy(alpha = 0.5f))
                                    ) {
                                        val badgeCount = when (uiState.viewMode) {
                                            LedgerViewMode.FOLDERS -> uiState.filteredFolders.size
                                            LedgerViewMode.REMINDERS -> uiState.filteredReminders.size
                                            LedgerViewMode.ENTRIES -> uiState.filteredEntries.size
                                        }
                                        Text(
                                            text = "$badgeCount",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = OnHeritageGoldContainer,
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

                // Content List: Customer Folders OR All Entries
                if (uiState.viewMode == LedgerViewMode.FOLDERS) {
                    if (uiState.filteredFolders.isEmpty()) {
                        item(key = "empty_folders") {
                            EmptyLedgerState(
                                hasAnyEntries = uiState.allEntries.isNotEmpty(),
                                onAddFirstEntry = {
                                    calculatorPrelinkedCustomer = null
                                    showRateCalculatorSheet = true
                                },
                                onClearFilters = {
                                    viewModel.onSearchQueryChange("")
                                    viewModel.onFilterSelect(LedgerFilter.ALL)
                                },
                                onReloadSample = viewModel::reloadSampleData
                            )
                        }
                    } else if (isWideScreen) {
                        val folderPairs = uiState.filteredFolders.chunked(2)
                        items(
                            items = folderPairs,
                            key = { pair -> "fp_" + pair.joinToString("_") { it.folderId } }
                        ) { rowFolders ->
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
                                    rowFolders.forEach { folder ->
                                        CustomerFolderCard(
                                            folder = folder,
                                            onOpenFolder = { openFolderId = folder.folderId },
                                            onCallCustomer = { phone -> dialCustomer(context, phone) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowFolders.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = uiState.filteredFolders,
                            key = { "f_${it.folderId}" }
                        ) { folder ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                CustomerFolderCard(
                                    folder = folder,
                                    onOpenFolder = { openFolderId = folder.folderId },
                                    onCallCustomer = { phone -> dialCustomer(context, phone) }
                                )
                            }
                        }
                    }
                } else if (uiState.viewMode == LedgerViewMode.REMINDERS) {
                    item(key = "reminders_overview") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            RemindersOverviewStrip(
                                overdueCount = uiState.overdueRemindersCount,
                                dueTodayCount = uiState.dueTodayRemindersCount,
                                upcomingCount = uiState.reminders.count { it.urgency == ReminderUrgency.UPCOMING },
                                modifier = Modifier
                                    .widthIn(max = 1080.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (uiState.filteredReminders.isEmpty()) {
                        item(key = "empty_reminders") {
                            EmptyRemindersState(
                                hasSearchQuery = uiState.searchQuery.isNotBlank(),
                                onClearSearch = { viewModel.onSearchQueryChange("") }
                            )
                        }
                    } else if (isWideScreen) {
                        val remPairs = uiState.filteredReminders.chunked(2)
                        items(
                            items = remPairs,
                            key = { pair -> "rp_" + pair.joinToString("_") { it.entryWithPayments.entry.id.toString() } }
                        ) { rowRems ->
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
                                    rowRems.forEach { reminder ->
                                        PaymentReminderCard(
                                            reminder = reminder,
                                            onOpenCustomerFolder = { openFolderId = reminder.folderId },
                                            onQuickJama = { jamaTarget = reminder.entryWithPayments },
                                            onEditReminder = { reminderTarget = reminder.entryWithPayments },
                                            onCallCustomer = { phone -> dialCustomer(context, phone) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowRems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = uiState.filteredReminders,
                            key = { "rem_${it.entryWithPayments.entry.id}" }
                        ) { reminder ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                PaymentReminderCard(
                                    reminder = reminder,
                                    onOpenCustomerFolder = { openFolderId = reminder.folderId },
                                    onQuickJama = { jamaTarget = reminder.entryWithPayments },
                                    onEditReminder = { reminderTarget = reminder.entryWithPayments },
                                    onCallCustomer = { phone -> dialCustomer(context, phone) }
                                )
                            }
                        }
                    }
                } else {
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
                                            onSetReminder = { reminderTarget = entryWithPayments },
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
                                    onSetReminder = { reminderTarget = entryWithPayments },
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
    }

    // Today's Metal Rates Modal
    if (showTodayRatesDialog) {
        TodayRatesDialog(
            currentRates = uiState.dailyRates,
            onDismiss = { showTodayRatesDialog = false },
            onSaveRates = viewModel::updateDailyRates
        )
    }

    // Item Rate Calculator / Multi-Item Billing Modal
    if (showRateCalculatorSheet) {
        ItemRateCalculatorSheet(
            dailyRates = uiState.dailyRates,
            existingFolders = uiState.allFolders,
            prelinkedCustomer = calculatorPrelinkedCustomer,
            onDismiss = {
                showRateCalculatorSheet = false
                calculatorPrelinkedCustomer = null
            },
            onSaveToCustomerFolder = { entry, advanceAmt, advanceMode, billItems ->
                viewModel.saveNewEntry(entry, advanceAmt, advanceMode, billItems)
                openFolderId = KhataViewModel.buildFolderId(entry.phone, entry.customerName)
            }
        )
    }

    // Customer Folder Detail Modal
    activeCustomerFolder?.let { folder ->
        CustomerFolderDetailSheet(
            folder = folder,
            onDismiss = { openFolderId = null },
            onCallCustomer = { phone -> dialCustomer(context, phone) },
            onAddNewEntryWithCalculator = {
                calculatorPrelinkedCustomer = folder
                showRateCalculatorSheet = true
            },
            onAddPayment = { item -> jamaTarget = item },
            onSettleGirvi = { item -> settleGirviTarget = item },
            onOpenParchi = { item -> parchiTarget = item },
            onSetReminder = { item -> reminderTarget = item },
            onEditEntry = { entry ->
                editingEntry = entry
                showAddEntrySheet = true
            },
            onDeleteEntry = { entry -> deleteEntryTarget = entry }
        )
    }

    // Set / Edit Payment Reminder Dialog
    reminderTarget?.let { target ->
        SetReminderDialog(
            item = target,
            onDismiss = { reminderTarget = null },
            onSaveReminder = { dateMillis, note ->
                viewModel.updateEntryReminder(target.entry.id, dateMillis, note)
            }
        )
    }

    // Add / Edit Entry Bottom Sheet (Udhaar & Girvi)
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
private fun ViewModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    alertCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        color = if (selected) RoyalMaroon else Color.Transparent,
        shape = RoundedCornerShape(11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) HeritageGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            if (alertCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    color = UdhaarCrimson,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "$alertCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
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
