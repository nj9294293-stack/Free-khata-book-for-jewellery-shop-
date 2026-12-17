package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentReminderItem
import com.example.data.ReminderUrgency
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.util.IndianFormatters

/**
 * Top notification strip shown on the Home Screen whenever there are Overdue or Due Today payments.
 */
@Composable
fun UrgentRemindersBanner(
    overdueCount: Int,
    dueTodayCount: Int,
    onOpenRemindersTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (overdueCount <= 0 && dueTodayCount <= 0) return

    val hasOverdue = overdueCount > 0
    val accentColor = if (hasOverdue) UdhaarCrimson else GirviAmber
    val bgColor = if (hasOverdue) UdhaarCrimsonBg else GirviAmberBg

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenRemindersTab)
            .testTag("urgent_reminders_banner"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasOverdue) Icons.Outlined.WarningAmber else Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    val titleParts = buildList {
                        if (overdueCount > 0) add("$overdueCount Overdue")
                        if (dueTodayCount > 0) add("$dueTodayCount Due Today")
                    }
                    Text(
                        text = "Payment Alerts: ${titleParts.joinToString(" • ")}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                    Text(
                        text = "Tap karein due list kholne aur jaldi jama record karne ke liye",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = accentColor,
                shape = RoundedCornerShape(99.dp)
            ) {
                Text(
                    text = "View Due",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun RemindersOverviewStrip(
    overdueCount: Int,
    dueTodayCount: Int,
    upcomingCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldenOutline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ReminderBucketStat(
                label = "Overdue",
                count = overdueCount,
                color = UdhaarCrimson,
                bg = UdhaarCrimsonBg,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            ReminderBucketStat(
                label = "Due Today",
                count = dueTodayCount,
                color = GirviAmber,
                bg = GirviAmberBg,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            ReminderBucketStat(
                label = "Upcoming",
                count = upcomingCount,
                color = RoyalMaroon,
                bg = RoyalMaroonContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReminderBucketStat(
    label: String,
    count: Int,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PaymentReminderCard(
    reminder: PaymentReminderItem,
    onOpenCustomerFolder: () -> Unit,
    onQuickJama: () -> Unit,
    onEditReminder: () -> Unit,
    onCallCustomer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val entry = reminder.entryWithPayments.entry
    val (accentColor, bgColor, urgencyLabel) = when (reminder.urgency) {
        ReminderUrgency.OVERDUE -> {
            val daysLate = -reminder.daysDiffFromToday
            Triple(
                UdhaarCrimson,
                UdhaarCrimsonBg,
                if (daysLate == 1) "Overdue • 1 day late" else "Overdue • $daysLate days late"
            )
        }
        ReminderUrgency.DUE_TODAY -> Triple(GirviAmber, GirviAmberBg, "Due Today")
        ReminderUrgency.UPCOMING -> {
            val daysLeft = reminder.daysDiffFromToday
            Triple(
                RoyalMaroon,
                HeritageGoldContainer,
                if (daysLeft == 1) "Tomorrow (1 day)" else "In $daysLeft days"
            )
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenCustomerFolder)
            .testTag("reminder_card_${entry.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        if (reminder.urgency == ReminderUrgency.UPCOMING) {
                            BrushedGoldHorizontalBrush
                        } else {
                            androidx.compose.ui.graphics.SolidColor(accentColor)
                        }
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.customerName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${entry.phone.ifBlank { "No Mobile" }} • ${entry.itemName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = urgencyLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (reminder.urgency == ReminderUrgency.UPCOMING) OnHeritageGoldContainer else accentColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                // Due Amount & Due Date Strip
                Surface(
                    color = ChampagneTint.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Due Balance",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = IndianFormatters.formatRupees(reminder.dueAmount),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = accentColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Due Date",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = IndianFormatters.formatDate(reminder.dueDateMillis),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentColor
                                )
                            }
                        }
                    }
                }

                if (reminder.note.isNotBlank()) {
                    Text(
                        text = "Note: ${reminder.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Quick Actions: Open Folder + Quick Jama + Call + Edit Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onQuickJama,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalMaroon,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("reminder_jama_btn_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = null,
                            tint = HeritageGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Jama Karein", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    OutlinedButton(
                        onClick = onOpenCustomerFolder,
                        border = BorderStroke(1.dp, HeritageGold),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("reminder_open_folder_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = null,
                            tint = RoyalMaroon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Open Folder", style = MaterialTheme.typography.labelMedium, color = RoyalMaroon)
                    }

                    IconButton(
                        onClick = onEditReminder,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventAvailable,
                            contentDescription = "Edit reminder date",
                            tint = HeritageGold
                        )
                    }

                    if (entry.phone.isNotBlank()) {
                        IconButton(
                            onClick = { onCallCustomer(entry.phone) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = stringResource(R.string.cd_call_customer),
                                tint = RoyalMaroon
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyRemindersState(
    hasSearchQuery: Boolean,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldenOutline),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(HeritageGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = if (hasSearchQuery) "Koi matching reminder nahi mila" else "Abhi koi Payment Reminder nahi hai",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = RoyalMaroon,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (hasSearchQuery) {
                        "Search text clear karke sabhi reminders dekhein."
                    } else {
                        "Bill banate samay ya kisi bhi Customer Folder ke andar 'Set Reminder' par tap karke due date set karein."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (hasSearchQuery) {
                    OutlinedButton(onClick = onClearSearch) {
                        Text("Clear Search")
                    }
                }
            }
        }
    }
}

/**
 * Dialog to set, edit, or clear a Payment Due Reminder inside a Customer Folder or Reminders tab.
 */
@Composable
fun SetReminderDialog(
    item: KhataEntryWithPayments,
    onDismiss: () -> Unit,
    onSaveReminder: (reminderDateMillis: Long?, reminderNote: String) -> Unit
) {
    val entry = item.entry
    val initialDate = entry.dueReminderDateMillis ?: IndianFormatters.daysAheadMillis(7)
    var selectedDateMillis by remember(entry.id) { mutableLongStateOf(initialDate) }
    var noteText by remember(entry.id) { mutableStateOf(entry.dueReminderNote) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = RoyalMaroon
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Set Payment Reminder", color = RoyalMaroon)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = ChampagneTint,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "${entry.customerName} (${entry.itemName})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon
                        )
                        Text(
                            text = "Pending Due: ${IndianFormatters.formatRupees(item.pendingDueAmount)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = UdhaarCrimson
                        )
                    }
                }

                DatePickerField(
                    label = "Next Payment / Due Date",
                    dateText = IndianFormatters.formatDate(selectedDateMillis),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Today" to 0,
                        "+3 Days" to 3,
                        "+7 Days" to 7,
                        "+15 Days" to 15,
                        "+1 Month" to 30
                    ).forEach { (label, days) ->
                        val target = IndianFormatters.daysAheadMillis(days)
                        FilterChip(
                            selected = IndianFormatters.formatDate(selectedDateMillis) == IndianFormatters.formatDate(target),
                            onClick = { selectedDateMillis = target },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Reminder Note (Optional)") },
                    placeholder = { Text("e.g., Agle mahine 10 tarikh ko denge") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_reminder_note")
                )

                if (entry.dueReminderDateMillis != null) {
                    TextButton(
                        onClick = {
                            onSaveReminder(null, "")
                            onDismiss()
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Clear Reminder", color = UdhaarCrimson)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveReminder(selectedDateMillis, noteText.trim())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = Color.White),
                modifier = Modifier.testTag("dialog_save_reminder_btn")
            ) {
                Text("Save Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        IndianDatePickerDialog(
            initialMillis = selectedDateMillis,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                selectedDateMillis = picked
                showDatePicker = false
            }
        )
    }
}
