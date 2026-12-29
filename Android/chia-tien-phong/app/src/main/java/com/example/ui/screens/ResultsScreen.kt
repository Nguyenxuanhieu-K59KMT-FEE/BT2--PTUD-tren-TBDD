package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MemberBalance
import com.example.domain.MoneyFormatter
import com.example.domain.TransferSuggestion
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.LocalSemanticColors

@Composable
fun ResultsScreen(
    uiState: MainUiState,
    onShareClick: () -> Unit,
    onStartNewMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settlement = uiState.settlement
    val hasData = uiState.members.isNotEmpty() && uiState.expenses.isNotEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("results_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!hasData) {
            item(key = "empty_results") {
                EmptyStateCard(
                    icon = Icons.Outlined.Analytics,
                    title = stringResource(R.string.results_empty_title),
                    subtitle = stringResource(R.string.results_empty_subtitle),
                )
            }
            return@LazyColumn
        }

        item(key = "results_hero") {
            ResultsSummaryBanner(
                totalExpense = settlement.totalExpense,
                expenseCount = uiState.expenses.size,
                balanceZero = settlement.totalNetBalance == 0L,
            )
        }

        item(key = "results_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_results_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_share),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onStartNewMonthClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_month_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_new_month),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item(key = "balances_header") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.results_summary_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        items(
            items = settlement.balances,
            key = { "bal_${it.member.id}" },
        ) { balance ->
            MemberBalanceCard(balance = balance)
        }

        item(key = "transfers_header") {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.results_transfers_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (settlement.transfers.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.results_transfers_count_format,
                                settlement.transfers.size,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        if (settlement.transfers.isEmpty()) {
            item(key = "no_transfers") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.results_no_transfers),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        } else {
            items(
                items = settlement.transfers,
                key = { "tx_${it.fromMember.id}_${it.toMember.id}_${it.amount}" },
            ) { transfer ->
                TransferSuggestionCard(transfer = transfer)
            }
        }
    }
}

@Composable
private fun ResultsSummaryBanner(
    totalExpense: Long,
    expenseCount: Int,
    balanceZero: Boolean,
) {
    val semanticColors = LocalSemanticColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        shadowElevation = 3.dp,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(semanticColors.heroStart, semanticColors.heroEnd),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.results_total_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                    Text(
                        text = stringResource(R.string.expenses_count_format, expenseCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = MoneyFormatter.formatVnd(totalExpense),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                if (balanceZero) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.White,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.results_balance_check_ok),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberBalanceCard(balance: MemberBalance) {
    val semanticColors = LocalSemanticColors.current
    val isReceive = balance.netBalance > 0L
    val isPay = balance.netBalance < 0L

    val statusText = when {
        isReceive -> stringResource(R.string.results_status_receive)
        isPay -> stringResource(R.string.results_status_pay)
        else -> stringResource(R.string.results_status_settled)
    }
    val statusBg = when {
        isReceive -> semanticColors.positiveContainer
        isPay -> semanticColors.negativeContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val statusFg = when {
        isReceive -> semanticColors.positiveText
        isPay -> semanticColors.negativeText
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusIcon = when {
        isReceive -> Icons.Rounded.ArrowDownward
        isPay -> Icons.Rounded.ArrowUpward
        else -> Icons.Rounded.Check
    }
    val absDiff = if (isPay) -balance.netBalance else balance.netBalance

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("balance_card_${balance.member.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MemberAvatar(name = balance.member.name, id = balance.member.id, size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = balance.member.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = statusFg,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = statusFg,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                BalanceStatColumn(
                    label = stringResource(R.string.results_paid_label),
                    value = MoneyFormatter.formatVnd(balance.totalPaid),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                BalanceStatColumn(
                    label = stringResource(R.string.results_owed_label),
                    value = MoneyFormatter.formatVnd(balance.totalOwed),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                BalanceStatColumn(
                    label = stringResource(R.string.results_diff_label),
                    value = MoneyFormatter.formatVnd(absDiff),
                    valueColor = statusFg,
                    highlight = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BalanceStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = if (highlight) {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TransferSuggestionCard(transfer: TransferSuggestion) {
    val lineText = stringResource(
        R.string.results_transfer_line_format,
        transfer.fromMember.name,
        transfer.toMember.name,
        MoneyFormatter.formatVnd(transfer.amount),
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transfer_card_${transfer.fromMember.id}_${transfer.toMember.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MemberAvatar(name = transfer.fromMember.name, id = transfer.fromMember.id, size = 32.dp)
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                MemberAvatar(name = transfer.toMember.name, id = transfer.toMember.id, size = 32.dp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = lineText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
