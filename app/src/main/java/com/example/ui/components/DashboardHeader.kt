package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LedgerFilter
import com.example.ui.KhataDashboardStats
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldLight
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.JamaEmeraldBg
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.RoyalMaroonDeepest
import com.example.ui.theme.RoyalVelvetGradientBrush
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.util.IndianFormatters

@Composable
fun RoyalShopHeader(
    stats: KhataDashboardStats,
    isWideScreen: Boolean,
    selectedFilter: LedgerFilter,
    onSelectFilter: (LedgerFilter) -> Unit,
    onOpenBackupTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayFormatted = IndianFormatters.formatDate(IndianFormatters.todayMillis())

    Box(modifier = modifier.fillMaxWidth()) {
        // Upper Royal Velvet Showcase Backdrop (extends partway behind the floating Treasury card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isWideScreen) 216.dp else 232.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(RoyalMaroonDeepest)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_royal_header_bg_1797340211885),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Deep velvet vignette + warm subtle gold radial showroom glow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(RoyalVelvetGradientBrush)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    HeritageGoldBright.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.42f),
                                radius = size.width * 0.45f
                            ),
                            radius = size.width * 0.45f,
                            center = Offset(size.width * 0.18f, size.height * 0.42f)
                        )
                    }
            )
            // Bottom antique gold rim accent along the velvet curve
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(BrushedGoldHorizontalBrush)
            )
        }

        // Foreground Content: Showroom Crest + Overlapping Floating Treasury Dashboard
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Top Brand Lockup Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Double-ringed golden crest medallion
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(BrushedGoldHorizontalBrush)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(RoyalMaroonDark)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_abhishek_logo),
                                contentDescription = stringResource(R.string.cd_brand_emblem),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = stringResource(R.string.shri_ganeshay),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = HeritageGoldBright,
                                letterSpacing = 1.1.sp
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlayfairDisplayFamily,
                                    fontSize = 25.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(0.6.dp, HeritageGoldBright.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarToday,
                                            contentDescription = null,
                                            tint = HeritageGoldBright,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = todayFormatted,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = HeritageGoldBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Golden Backup / Vault Action Button
                    Surface(
                        color = Color.White.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(15.dp),
                        border = BorderStroke(1.dp, HeritageGoldBright.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("backup_tools_button")
                    ) {
                        IconButton(
                            onClick = onOpenBackupTools,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Backup,
                                contentDescription = stringResource(R.string.cd_backup_menu),
                                tint = HeritageGoldBright
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Heritage Diamond Filigree Divider
                RoyalDiamondDivider(
                    lineColor = HeritageGoldLight,
                    diamondColor = HeritageGoldBright,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Floating Luxury KPI Treasury Showcase (overlaps velvet header edge!)
                if (isWideScreen) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, GoldenOutlineStrong),
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.5.dp)
                                    .background(BrushedGoldHorizontalBrush)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_udhaar_baaki),
                                    value = IndianFormatters.formatRupees(stats.totalUdhaarBaaki),
                                    subtitle = "${stats.udhaarBaakiCount} baaki khate",
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    accentColor = UdhaarCrimson,
                                    iconBg = UdhaarCrimsonBg,
                                    isSelected = selectedFilter == LedgerFilter.UDHAAR_BAAKI,
                                    onClick = { onSelectFilter(LedgerFilter.UDHAAR_BAAKI) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_udhaar_baaki")
                                )
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_total_jama),
                                    value = IndianFormatters.formatRupees(stats.totalJama),
                                    subtitle = stringResource(R.string.kpi_total_jama_sub),
                                    icon = Icons.Outlined.CheckCircle,
                                    accentColor = JamaEmerald,
                                    iconBg = JamaEmeraldBg,
                                    isSelected = selectedFilter == LedgerFilter.SETTLED,
                                    onClick = { onSelectFilter(LedgerFilter.SETTLED) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_total_jama")
                                )
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_active_girvi),
                                    value = IndianFormatters.formatRupees(stats.activeGirviPrincipal),
                                    subtitle = "${stats.activeGirviCount} items girvi",
                                    icon = Icons.Outlined.Diamond,
                                    accentColor = GirviAmber,
                                    iconBg = GirviAmberBg,
                                    isSelected = selectedFilter == LedgerFilter.GIRVI_ACTIVE,
                                    onClick = { onSelectFilter(LedgerFilter.GIRVI_ACTIVE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_active_girvi")
                                )
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_total_customers),
                                    value = stats.totalCustomers.toString(),
                                    subtitle = "${stats.totalEntries} kul entries",
                                    icon = Icons.Outlined.Groups,
                                    accentColor = RoyalMaroon,
                                    iconBg = RoyalMaroonContainer,
                                    isSelected = selectedFilter == LedgerFilter.ALL,
                                    onClick = { onSelectFilter(LedgerFilter.ALL) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_total_customers")
                                )
                            }
                        }
                    }
                } else {
                    // Phone Hero: Primary Treasury Pair floating over velvet edge + Secondary Jewel Pair
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, GoldenOutlineStrong),
                        shadowElevation = 7.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Metallic 22K Gold Top Trim Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.5.dp)
                                    .background(BrushedGoldHorizontalBrush)
                            )

                            // Row 1: Total Udhaar Baaki & Active Girvi (Primary Counter Focus)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_udhaar_baaki),
                                    value = IndianFormatters.formatRupees(stats.totalUdhaarBaaki),
                                    subtitle = "${stats.udhaarBaakiCount} baaki khate",
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    accentColor = UdhaarCrimson,
                                    iconBg = UdhaarCrimsonBg,
                                    isSelected = selectedFilter == LedgerFilter.UDHAAR_BAAKI,
                                    onClick = { onSelectFilter(LedgerFilter.UDHAAR_BAAKI) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_udhaar_baaki")
                                )
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_active_girvi),
                                    value = IndianFormatters.formatRupees(stats.activeGirviPrincipal),
                                    subtitle = "${stats.activeGirviCount} items girvi",
                                    icon = Icons.Outlined.Diamond,
                                    accentColor = GirviAmber,
                                    iconBg = GirviAmberBg,
                                    isSelected = selectedFilter == LedgerFilter.GIRVI_ACTIVE,
                                    onClick = { onSelectFilter(LedgerFilter.GIRVI_ACTIVE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_active_girvi")
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .height(1.dp)
                                    .background(SubtleDivider)
                            )

                            // Row 2: Total Jama & Total Customers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_total_jama),
                                    value = IndianFormatters.formatRupees(stats.totalJama),
                                    subtitle = stringResource(R.string.kpi_total_jama_sub),
                                    icon = Icons.Outlined.CheckCircle,
                                    accentColor = JamaEmerald,
                                    iconBg = JamaEmeraldBg,
                                    isSelected = selectedFilter == LedgerFilter.SETTLED,
                                    onClick = { onSelectFilter(LedgerFilter.SETTLED) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_total_jama")
                                )
                                LuxuryKpiTile(
                                    title = stringResource(R.string.kpi_total_customers),
                                    value = stats.totalCustomers.toString(),
                                    subtitle = "${stats.totalEntries} kul entries",
                                    icon = Icons.Outlined.Groups,
                                    accentColor = RoyalMaroon,
                                    iconBg = RoyalMaroonContainer,
                                    isSelected = selectedFilter == LedgerFilter.ALL,
                                    onClick = { onSelectFilter(LedgerFilter.ALL) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kpi_total_customers")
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
private fun LuxuryKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    iconBg: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) ChampagneTint else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 0.8.dp,
            color = if (isSelected) HeritageGold else GoldenOutline.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(iconBg)
                        .border(0.6.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
