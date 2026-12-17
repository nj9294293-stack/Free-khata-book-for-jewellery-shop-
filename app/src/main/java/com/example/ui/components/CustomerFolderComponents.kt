package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerFolder
import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.KhataEntryWithPayments
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.JamaEmeraldBg
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.RoyalVelvetGradientBrush
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.ui.theme.WarmSurfaceVariant
import com.example.util.IndianFormatters

/**
 * Customer Folder card displayed on the main Bahi-Khata screen & in Quick Search results.
 * Grouped uniquely by Mobile Number so customers with identical names stay separate.
 */
@Composable
fun CustomerFolderCard(
    folder: CustomerFolder,
    onOpenFolder: () -> Unit,
    onCallCustomer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPendingDue = folder.totalPendingDue > 0.005
    val statusColor = when {
        hasPendingDue -> UdhaarCrimson
        folder.activeGirviCount > 0 -> GirviAmber
        else -> JamaEmerald
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenFolder)
            .testTag("customer_folder_card_${folder.folderId}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldenOutline),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(BrushedGoldHorizontalBrush)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gold-rimmed Folder Icon Medallion
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RoyalMaroonContainer)
                            .border(1.2.dp, HeritageGold.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = folder.customerName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = folder.phone.ifBlank { "Mobile not set" },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = RoyalMaroon
                            )
                            if (folder.address.isNotBlank()) {
                                Text(
                                    text = "• ${folder.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (folder.phone.isNotBlank()) {
                        IconButton(
                            onClick = { onCallCustomer(folder.phone) },
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = stringResource(R.string.cd_call_customer),
                                tint = RoyalMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Open customer folder",
                        tint = HeritageGold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3 Folder Metrics Strip
                Surface(
                    color = ChampagneTint.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(0.8.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FolderMiniStat(
                            label = "Purchased",
                            value = IndianFormatters.formatRupees(folder.totalPurchased),
                            valueColor = RoyalMaroon,
                            modifier = Modifier.weight(1f)
                        )
                        FolderMiniStat(
                            label = "Paid",
                            value = IndianFormatters.formatRupees(folder.totalPaid),
                            valueColor = JamaEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        FolderMiniStat(
                            label = "Pending Due",
                            value = IndianFormatters.formatRupees(folder.totalPendingDue),
                            valueColor = statusColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${folder.entries.size} ${if (folder.entries.size == 1) "entry" else "entries"} • Last: ${IndianFormatters.formatDate(folder.lastActivityMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (folder.activeRemindersCount > 0) {
                            Surface(
                                color = UdhaarCrimsonBg,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "${folder.activeRemindersCount} Reminder${if (folder.activeRemindersCount > 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = UdhaarCrimson,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (folder.activeGirviCount > 0) {
                            Surface(
                                color = GirviAmberBg,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "${folder.activeGirviCount} Girvi (${IndianFormatters.formatRupees(folder.activeGirviPrincipal)})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GirviAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderMiniStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Full Customer Folder Detail Sheet showing Summary Cards, "+ Add New Entry" (linked to Rate Calculator),
 * and chronological date-wise transaction list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFolderDetailSheet(
    folder: CustomerFolder,
    onDismiss: () -> Unit,
    onCallCustomer: (String) -> Unit,
    onAddNewEntryWithCalculator: () -> Unit,
    onAddPayment: (KhataEntryWithPayments) -> Unit,
    onSettleGirvi: (KhataEntryWithPayments) -> Unit,
    onOpenParchi: (KhataEntryWithPayments) -> Unit,
    onSetReminder: (KhataEntryWithPayments) -> Unit,
    onEditEntry: (KhataEntryEntity) -> Unit,
    onDeleteEntry: (KhataEntryEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Royal Velvet Folder Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalVelvetGradientBrush)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.2.dp, HeritageGoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = HeritageGoldBright
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = folder.customerName,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlayfairDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = folder.phone.ifBlank { "No Mobile Number" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HeritageGoldBright
                                )
                                if (folder.address.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.78f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = folder.address,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.84f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Row {
                            if (folder.phone.isNotBlank()) {
                                IconButton(
                                    onClick = { onCallCustomer(folder.phone) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = stringResource(R.string.cd_call_customer),
                                        tint = HeritageGoldBright
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_close_dialog),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BrushedGoldHorizontalBrush)
            )

            // 3 Top Summary Cards: Total Purchased, Total Paid/Advance, Total Pending Due
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FolderSummaryCard(
                    title = "Total Purchased",
                    value = IndianFormatters.formatRupees(folder.totalPurchased),
                    valueColor = RoyalMaroon,
                    modifier = Modifier.weight(1f)
                )
                FolderSummaryCard(
                    title = "Total Paid",
                    value = IndianFormatters.formatRupees(folder.totalPaid),
                    valueColor = JamaEmerald,
                    modifier = Modifier.weight(1f)
                )
                FolderSummaryCard(
                    title = "Pending Due",
                    value = IndianFormatters.formatRupees(folder.totalPendingDue),
                    valueColor = if (folder.totalPendingDue > 0.005) UdhaarCrimson else JamaEmerald,
                    modifier = Modifier.weight(1f)
                )
            }

            // "+ Add New Entry" button inside the folder -> opens Item Rate Calculator pre-linked
            Button(
                onClick = onAddNewEntryWithCalculator,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, HeritageGoldBright.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("folder_add_new_entry_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = HeritageGoldBright
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+ Add New Entry (Rate Calculator)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chronological Date-Wise Transaction List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "chronological_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Date-wise History (${folder.chronologicalEntries.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon
                        )
                        if (folder.activeGirviCount > 0) {
                            Text(
                                text = "Active Girvi: ${IndianFormatters.formatRupees(folder.activeGirviPrincipal)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GirviAmber
                            )
                        }
                    }
                }

                items(
                    items = folder.chronologicalEntries,
                    key = { it.entry.id }
                ) { item ->
                    FolderChronologicalItemCard(
                        item = item,
                        onAddPayment = { onAddPayment(item) },
                        onSettleGirvi = { onSettleGirvi(item) },
                        onOpenParchi = { onOpenParchi(item) },
                        onSetReminder = { onSetReminder(item) },
                        onEdit = { onEditEntry(item.entry) },
                        onDelete = { onDeleteEntry(item.entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderSummaryCard(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldenOutlineStrong),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderChronologicalItemCard(
    item: KhataEntryWithPayments,
    onAddPayment: () -> Unit,
    onSettleGirvi: () -> Unit,
    onOpenParchi: () -> Unit,
    onSetReminder: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val e = item.entry
    val isGirvi = e.typeEnum == EntryType.GIRVI
    val isSettled = item.isEffectivelySettled
    val remaining = if (isGirvi) item.effectiveGirviPayable else item.udhaarBaaki

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldenOutline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = IndianFormatters.formatDate(e.dateMillis),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = HeritageGold
                    )
                    Text(
                        text = e.itemName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    color = when {
                        isSettled -> JamaEmeraldBg
                        isGirvi -> GirviAmberBg
                        else -> UdhaarCrimsonBg
                    },
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = when {
                            isSettled && isGirvi -> "Chhuda"
                            isSettled -> "Paid"
                            isGirvi -> "Girvi"
                            else -> "Baaki"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isSettled -> JamaEmerald
                            isGirvi -> GirviAmber
                            else -> UdhaarCrimson
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Multi-item breakdown when bill has structured BillItemEntity rows
            if (item.billItems.isNotEmpty()) {
                Surface(
                    color = WarmSurfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.7.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Bill Items (${item.billItems.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon
                        )
                        item.billItems.forEachIndexed { idx, line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${line.itemName} (${line.purity})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val rateLabel = if (line.ratePerGram > 0) " @ ${IndianFormatters.formatRupees(line.ratePerGram)}/g" else ""
                                    Text(
                                        text = "${IndianFormatters.formatWeight(line.netWeightGrams)}$rateLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = IndianFormatters.formatRupees(line.itemTotal),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon
                                )
                            }
                        }
                    }
                }
            }

            // Purity, Net Weight, Rate, Discount, and GST Status Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = HeritageGoldContainer,
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = e.purity,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = OnHeritageGoldContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (e.netWeightGrams > 0 || e.grossWeightGrams > 0) {
                    val netWt = if (e.netWeightGrams > 0) e.netWeightGrams else e.grossWeightGrams
                    Surface(
                        color = WarmSurfaceVariant,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = "Net Wt: ${IndianFormatters.formatWeight(netWt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (e.ratePerGram > 0 && item.billItems.size <= 1) {
                    Surface(
                        color = RoyalMaroonContainer,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = "Rate: ${IndianFormatters.formatRupees(e.ratePerGram)}/g",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (e.discountAmount > 0) {
                    Surface(
                        color = JamaEmeraldBg,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = "Discount: -${IndianFormatters.formatRupees(e.discountAmount)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = JamaEmerald,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (e.subtotalAmount > 0 || item.billItems.isNotEmpty() || e.gstIncluded) {
                    Surface(
                        color = if (e.gstIncluded) HeritageGoldContainer else WarmSurfaceVariant,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = if (e.gstIncluded) "3% GST (Pakka)" else "Kaccha (No GST)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (e.gstIncluded) OnHeritageGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (e.rateCalculationSummary.isNotBlank()) {
                Text(
                    text = e.rateCalculationSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Active Payment Reminder Pill inside Folder
            if (!isSettled && e.dueReminderDateMillis != null) {
                val diff = IndianFormatters.daysDiffFromToday(e.dueReminderDateMillis)
                val (remBg, remFg, remTag) = when {
                    diff < 0 -> Triple(UdhaarCrimsonBg, UdhaarCrimson, "Overdue")
                    diff == 0 -> Triple(GirviAmberBg, GirviAmber, "Due Today")
                    else -> Triple(HeritageGoldContainer, OnHeritageGoldContainer, "Reminder")
                }
                Surface(
                    color = remBg,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(0.8.dp, remFg.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = remFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "$remTag: ${IndianFormatters.formatDate(e.dueReminderDateMillis)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = remFg
                                )
                                if (e.dueReminderNote.isNotBlank()) {
                                    Text(
                                        text = e.dueReminderNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Final Price, Paid Amount, Remaining Balance
            Surface(
                color = ChampagneTint.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.7.dp, GoldenOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Final Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(IndianFormatters.formatRupees(e.totalAmount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoyalMaroon)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Paid", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(IndianFormatters.formatRupees(item.totalJama), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = JamaEmerald)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (isGirvi) "Est. Due" else "Balance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            IndianFormatters.formatRupees(if (isSettled) 0.0 else remaining),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSettled) JamaEmerald else UdhaarCrimson
                        )
                    }
                }
            }

            HorizontalDivider(color = SubtleDivider)

            // Compact Action Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isSettled) {
                    Button(
                        onClick = onAddPayment,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jama", style = MaterialTheme.typography.labelMedium)
                    }
                    if (isGirvi) {
                        Button(
                            onClick = onSettleGirvi,
                            colors = ButtonDefaults.buttonColors(containerColor = HeritageGold, contentColor = RoyalMaroonDark),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chhudayein", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (remaining > 0.005) {
                        OutlinedButton(
                            onClick = onSetReminder,
                            border = BorderStroke(1.dp, GirviAmber),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("folder_set_reminder_${e.id}")
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = GirviAmber, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (e.dueReminderDateMillis != null) "Edit Reminder" else "Set Reminder",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalMaroon
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = onOpenParchi,
                    border = BorderStroke(1.dp, HeritageGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Parchi", style = MaterialTheme.typography.labelMedium, color = RoyalMaroon)
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.action_edit), modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = UdhaarCrimson, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}
