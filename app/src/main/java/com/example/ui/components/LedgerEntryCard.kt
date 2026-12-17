package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.EntryType
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentEntity
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.JamaEmeraldBg
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.SubtleGoldWashBrush
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.ui.theme.WarmSurfaceVariant
import com.example.util.IndianFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LedgerEntryCard(
    item: KhataEntryWithPayments,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCallCustomer: (String) -> Unit,
    onAddPayment: () -> Unit,
    onSettleGirvi: () -> Unit,
    onOpenParchi: () -> Unit,
    onSetReminder: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val entry = item.entry
    val isGirvi = entry.typeEnum == EntryType.GIRVI
    val isSettled = item.isEffectivelySettled

    val statusColor: Color
    val statusBg: Color
    val statusLabel: String
    val monogramBg: Color
    val monogramFg: Color
    when {
        isSettled && isGirvi -> {
            statusColor = JamaEmerald
            statusBg = JamaEmeraldBg
            statusLabel = "Chhuda / Released"
            monogramBg = JamaEmeraldBg
            monogramFg = JamaEmerald
        }
        isSettled -> {
            statusColor = JamaEmerald
            statusBg = JamaEmeraldBg
            statusLabel = "Settled / Chukta"
            monogramBg = JamaEmeraldBg
            monogramFg = JamaEmerald
        }
        isGirvi -> {
            statusColor = GirviAmber
            statusBg = GirviAmberBg
            statusLabel = "Girvi Active"
            monogramBg = GirviAmberBg
            monogramFg = GirviAmber
        }
        else -> {
            statusColor = UdhaarCrimson
            statusBg = UdhaarCrimsonBg
            statusLabel = "Udhaar Baaki"
            monogramBg = RoyalMaroonContainer
            monogramFg = RoyalMaroon
        }
    }

    val initials = extractInitials(entry.customerName)
    val udhaarPaidFraction = if (!isGirvi && entry.totalAmount > 0.0) {
        (item.totalJama / entry.totalAmount).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = udhaarPaidFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "udhaar_progress"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ledger_card_${entry.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) HeritageGold else GoldenOutline
        ),
        shadowElevation = if (isExpanded) 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle top jewel ribbon when expanded or active Girvi
            if (isExpanded || (isGirvi && !isSettled)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isExpanded) 3.dp else 2.dp)
                        .background(BrushedGoldHorizontalBrush)
                )
            }

            // Main Tappable Card Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 15.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Gold-rimmed Customer Monogram Medallion
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(monogramBg)
                            .border(1.2.dp, HeritageGold.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = monogramFg
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = entry.customerName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (entry.isSample) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = WarmSurfaceVariant,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(0.6.dp, GoldenOutline)
                                    ) {
                                        Text(
                                            text = "Sample",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Jewel Status Pill
                            Surface(
                                color = statusBg,
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Samaan / Ornament Line
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isGirvi) Icons.Outlined.Diamond else Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = HeritageGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = entry.itemName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (isExpanded) 3 else 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        // Hallmark Purity + Weight + Date + Interest Rate Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            HallmarkPurityChip(purity = entry.purity)
                            if (entry.grossWeightGrams > 0) {
                                val wtText = if (isGirvi && entry.netWeightGrams > 0 && entry.netWeightGrams != entry.grossWeightGrams) {
                                    "G: ${IndianFormatters.formatWeight(entry.grossWeightGrams)} • N: ${IndianFormatters.formatWeight(entry.netWeightGrams)}"
                                } else {
                                    IndianFormatters.formatWeight(entry.grossWeightGrams)
                                }
                                MetaChip(text = wtText, bg = WarmSurfaceVariant, fg = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            MetaChip(
                                text = IndianFormatters.formatDate(entry.dateMillis),
                                bg = WarmSurfaceVariant,
                                fg = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (entry.ratePerGram > 0 && item.billItems.size <= 1) {
                                MetaChip(
                                    text = "${IndianFormatters.formatRupees(entry.ratePerGram)}/g",
                                    bg = RoyalMaroonContainer,
                                    fg = RoyalMaroon
                                )
                            }
                            if (entry.discountAmount > 0) {
                                MetaChip(
                                    text = "-${IndianFormatters.formatRupees(entry.discountAmount)} Disc",
                                    bg = JamaEmeraldBg,
                                    fg = JamaEmerald
                                )
                            }
                            if (isGirvi && entry.monthlyInterestRate > 0) {
                                MetaChip(
                                    text = "${entry.monthlyInterestRate}% / mo",
                                    bg = RoyalMaroonContainer,
                                    fg = RoyalMaroon
                                )
                            }
                        }
                        if (entry.rateCalculationSummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = entry.rateCalculationSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = if (isExpanded) 2 else 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Luxury Financial Summary Strip inside card
                Surface(
                    color = ChampagneTint.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, GoldenOutline.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (isGirvi) {
                                val calc = item.liveGirviInterest
                                Column {
                                    Text(
                                        text = if (isSettled) "Girvi Chhuda (Mool)" else "Girvi Raashi (Mool)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = IndianFormatters.formatRupees(entry.totalAmount),
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                                        color = if (isSettled) JamaEmerald else RoyalMaroon
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    if (isSettled) {
                                        Text(
                                            text = "Final Byaj: ${IndianFormatters.formatRupees(entry.settledInterestAmount)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = JamaEmerald
                                        )
                                        Text(
                                            text = "Chhuda: ${entry.settledDateMillis?.let { IndianFormatters.formatDate(it) } ?: "—"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = "Byaj ~${IndianFormatters.formatRupees(calc.calculatedInterest)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GirviAmber
                                        )
                                        Text(
                                            text = calc.durationLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Column {
                                    Text(
                                        text = if (isSettled) "Kul Raashi (Chukta)" else "Baaki Raashi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = IndianFormatters.formatRupees(if (isSettled) entry.totalAmount else item.udhaarBaaki),
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                                        color = if (isSettled) JamaEmerald else UdhaarCrimson
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Total: ${IndianFormatters.formatRupees(entry.totalAmount)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Jama: ${IndianFormatters.formatRupees(item.totalJama)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = JamaEmerald
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (entry.phone.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = CircleShape,
                                        border = BorderStroke(0.8.dp, GoldenOutline),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        IconButton(
                                            onClick = { onCallCustomer(entry.phone) },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Call,
                                                contentDescription = stringResource(R.string.cd_call_customer),
                                                tint = RoyalMaroon,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = stringResource(R.string.cd_expand_entry),
                                    tint = RoyalMaroon.copy(alpha = 0.7f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Sleek Udhaar Payment Completion Bar
                        if (!isGirvi && entry.totalAmount > 0.0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(GoldenOutline.copy(alpha = 0.55f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedProgress)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(if (isSettled) JamaEmerald else HeritageGold)
                                    )
                                }
                                Text(
                                    text = "${(udhaarPaidFraction * 100).toInt()}% jama",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (isSettled) JamaEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Luxury Detail & Payment Timeline Drawer
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
                        .padding(horizontal = 15.dp, vertical = 13.dp)
                ) {
                    HorizontalDivider(color = SubtleDivider)
                    Spacer(modifier = Modifier.height(10.dp))

                    if (entry.phone.isNotBlank() || entry.address.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = HeritageGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = listOfNotNull(
                                    entry.phone.takeIf { it.isNotBlank() },
                                    entry.address.takeIf { it.isNotBlank() }
                                ).joinToString("  •  "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (isGirvi && entry.estimatedReturnDateMillis != null && !isSettled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = GirviAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Anumanit Wapsi Date: ${IndianFormatters.formatDate(entry.estimatedReturnDateMillis)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GirviAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (item.billItems.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GoldenOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Bill Items (${item.billItems.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon
                                )
                                item.billItems.forEachIndexed { idx, line ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${line.itemName} (${line.purity}, ${IndianFormatters.formatWeight(line.netWeightGrams)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = IndianFormatters.formatRupees(line.itemTotal),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = RoyalMaroon
                                        )
                                    }
                                }
                                if (entry.discountAmount > 0 || entry.gstIncluded) {
                                    HorizontalDivider(color = SubtleDivider)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = buildString {
                                                if (entry.discountAmount > 0) append("Discount: -${IndianFormatters.formatRupees(entry.discountAmount)}")
                                                if (entry.discountAmount > 0) append(" • ")
                                                append(if (entry.gstIncluded) "3% GST: ${IndianFormatters.formatRupees(entry.gstAmount)}" else "Kaccha Bill")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (!isSettled && entry.dueReminderDateMillis != null) {
                        val diff = IndianFormatters.daysDiffFromToday(entry.dueReminderDateMillis)
                        val remFg = when {
                            diff < 0 -> UdhaarCrimson
                            diff == 0 -> GirviAmber
                            else -> RoyalMaroon
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = remFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Due Reminder: ${IndianFormatters.formatDate(entry.dueReminderDateMillis)}" +
                                    if (entry.dueReminderNote.isNotBlank()) " (${entry.dueReminderNote})" else "",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = remFg
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (entry.notes.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GoldenOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Note: ${entry.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Jama / Payment Timeline Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jama / Payment History (${item.sortedPayments.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon
                        )
                        if (item.totalJama > 0) {
                            Text(
                                text = "Kul Jama: ${IndianFormatters.formatRupees(item.totalJama)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = JamaEmerald
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (item.sortedPayments.isEmpty()) {
                        Text(
                            text = "Abhi tak koi jama entry record nahi hui hai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            item.sortedPayments.forEach { payment ->
                                PaymentHistoryRow(
                                    payment = payment,
                                    onDelete = { onDeletePayment(payment) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = SubtleDivider)
                    Spacer(modifier = Modifier.height(11.dp))

                    // Royal Counter Action Buttons (>= 48dp touch targets)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isSettled) {
                            Button(
                                onClick = onAddPayment,
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalMaroon,
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(0.8.dp, HeritageGoldBright.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("jama_btn_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Payments,
                                    contentDescription = null,
                                    tint = HeritageGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_jama_karein))
                            }

                            if (isGirvi) {
                                Button(
                                    onClick = onSettleGirvi,
                                    shape = RoundedCornerShape(13.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HeritageGold,
                                        contentColor = RoyalMaroonDark
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("chhudayein_btn_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Key,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_girvi_chhudayein),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (!isSettled && item.pendingDueAmount > 0.005) {
                            OutlinedButton(
                                onClick = onSetReminder,
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, GirviAmber),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = GirviAmberBg.copy(alpha = 0.45f),
                                    contentColor = RoyalMaroon
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reminder_btn_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = GirviAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (entry.dueReminderDateMillis != null) "Edit Reminder" else "Reminder",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenParchi,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.1.dp, HeritageGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ChampagneTint,
                                contentColor = RoyalMaroon
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("parchi_btn_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = HeritageGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_parchi),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = onEdit,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, GoldenOutlineStrong),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("edit_btn_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, UdhaarCrimson.copy(alpha = 0.42f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = UdhaarCrimson
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("delete_btn_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HallmarkPurityChip(purity: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SubtleGoldWashBrush)
            .border(0.8.dp, HeritageGold.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(HeritageGold)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = purity,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = OnHeritageGoldContainer
        )
    }
}

@Composable
private fun MetaChip(text: String, bg: Color, fg: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun PaymentHistoryRow(
    payment: PaymentEntity,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, GoldenOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(JamaEmerald)
            )
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = IndianFormatters.formatDate(payment.dateMillis),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = JamaEmeraldBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = payment.mode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = JamaEmerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                if (payment.note.isNotBlank()) {
                    Text(
                        text = payment.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "+${IndianFormatters.formatRupees(payment.amount)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = JamaEmerald
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete payment",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

private fun extractInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "AJ"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}
