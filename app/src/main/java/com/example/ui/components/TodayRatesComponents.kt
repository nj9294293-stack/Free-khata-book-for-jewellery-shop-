package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyMetalRates
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.UdhaarCrimson
import com.example.util.IndianFormatters

/**
 * Compact "Today's Rates" bar with quick rate editing and 1-tap Item Rate Calculator launch.
 */
@Composable
fun TodayRatesStrip(
    rates: DailyMetalRates,
    onEditRatesClick: () -> Unit,
    onOpenCalculatorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldenOutlineStrong),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEditRatesClick)
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                        .testTag("today_rates_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CurrencyRupee,
                        contentDescription = null,
                        tint = HeritageGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Today's Rates (per g)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RoyalMaroon
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = HeritageGoldContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Update Today's Rates",
                                tint = OnHeritageGoldContainer,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Update",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = OnHeritageGoldContainer
                            )
                        }
                    }
                }

                // Quick Item Rate Calculator Launch Pill
                Surface(
                    onClick = onOpenCalculatorClick,
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalMaroon,
                    border = BorderStroke(0.8.dp, HeritageGoldBright),
                    modifier = Modifier.testTag("open_rate_calculator_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = null,
                            tint = HeritageGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Rate Calc",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Horizontally scrollable 4-metal rate pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditRatesClick)
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RateTickerPill(label = "24K Gold", rate = rates.gold24kPerGram, highlight = true)
                RateTickerPill(label = "22K Gold", rate = rates.gold22kPerGram, highlight = true)
                RateTickerPill(label = "18K Gold", rate = rates.gold18kPerGram, highlight = false)
                RateTickerPill(label = "Silver", rate = rates.silverPerGram, highlight = false)
            }
        }
    }
}

@Composable
private fun RateTickerPill(
    label: String,
    rate: Double,
    highlight: Boolean
) {
    Surface(
        color = if (highlight) ChampagneTint else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (highlight) HeritageGold.copy(alpha = 0.65f) else GoldenOutline
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "${IndianFormatters.formatRupees(rate)}/g",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) RoyalMaroonDark else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun TodayRatesDialog(
    currentRates: DailyMetalRates,
    onDismiss: () -> Unit,
    onSaveRates: (DailyMetalRates) -> Unit
) {
    var rate24k by remember { mutableStateOf(formatEditableRate(currentRates.gold24kPerGram)) }
    var rate22k by remember { mutableStateOf(formatEditableRate(currentRates.gold22kPerGram)) }
    var rate18k by remember { mutableStateOf(formatEditableRate(currentRates.gold18kPerGram)) }
    var rateSilver by remember { mutableStateOf(formatEditableRate(currentRates.silverPerGram)) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column {
                Text(
                    text = "Today's Metal Rates",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoyalMaroon
                )
                Text(
                    text = "Per gram (₹/g) rates save karein — calculator me auto-fill hoga",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(BrushedGoldHorizontalBrush)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = rate24k,
                    onValueChange = { rate24k = filterDecimal(it); errorMessage = null },
                    label = { Text("Gold 24K Rate (₹ / gram)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    suffix = { Text("/g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_input_24k")
                )
                OutlinedTextField(
                    value = rate22k,
                    onValueChange = { rate22k = filterDecimal(it); errorMessage = null },
                    label = { Text("Gold 22K Rate (₹ / gram)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    suffix = { Text("/g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_input_22k")
                )
                OutlinedTextField(
                    value = rate18k,
                    onValueChange = { rate18k = filterDecimal(it); errorMessage = null },
                    label = { Text("Gold 18K Rate (₹ / gram)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    suffix = { Text("/g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_input_18k")
                )
                OutlinedTextField(
                    value = rateSilver,
                    onValueChange = { rateSilver = filterDecimal(it); errorMessage = null },
                    label = { Text("Silver Rate (₹ / gram)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    suffix = { Text("/g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_input_silver")
                )

                Text(
                    text = "Last updated: ${IndianFormatters.formatDate(currentRates.updatedDateMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = UdhaarCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v24 = rate24k.toDoubleOrNull()
                    val v22 = rate22k.toDoubleOrNull()
                    val v18 = rate18k.toDoubleOrNull()
                    val vSilver = rateSilver.toDoubleOrNull()
                    if (v24 == null || v24 <= 0 || v22 == null || v22 <= 0 ||
                        v18 == null || v18 <= 0 || vSilver == null || vSilver <= 0
                    ) {
                        errorMessage = "Kripya sabhi 4 rates 0 se adhik darj karein."
                    } else {
                        onSaveRates(
                            DailyMetalRates(
                                gold24kPerGram = v24,
                                gold22kPerGram = v22,
                                gold18kPerGram = v18,
                                silverPerGram = vSilver
                            )
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_today_rates_button")
            ) {
                Text("Save Rates")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

private fun formatEditableRate(value: Double): String {
    return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
