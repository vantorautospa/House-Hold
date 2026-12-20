package com.example.houseexpense.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.data.ExpenseEntity
import com.example.houseexpense.data.ReceivedEntity
import com.example.houseexpense.ui.components.Avatar
import com.example.houseexpense.ui.components.BarSpace
import com.example.houseexpense.ui.components.GlassCard
import com.example.houseexpense.ui.components.NeonProgressBar
import com.example.houseexpense.ui.components.PeriodBar
import com.example.houseexpense.ui.components.SectionLabel
import com.example.houseexpense.ui.components.StatBlock
import com.example.houseexpense.ui.components.TintButton
import com.example.houseexpense.ui.theme.Cyan
import com.example.houseexpense.ui.theme.GlassBorder
import com.example.houseexpense.ui.theme.Green
import com.example.houseexpense.ui.theme.Red
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.ui.theme.TextPrimary
import com.example.houseexpense.util.formatPlain
import com.example.houseexpense.util.formatRs
import com.example.houseexpense.util.formatSerial
import com.example.houseexpense.util.formatShortDate
import com.example.houseexpense.util.percentOf
import com.example.houseexpense.util.periodLabel
import com.example.houseexpense.viewmodel.AppViewModel

private data class RecentItem(
    val sortKey: Long,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val incoming: Boolean
)

private fun buildRecent(
    expenses: List<ExpenseEntity>,
    received: List<ReceivedEntity>
): List<RecentItem> {
    val outgoing = expenses.map {
        RecentItem(
            sortKey = it.dateEpochDay * 10_000L + it.minuteOfDay,
            title = "${formatSerial(it.serial)} · ${it.purpose}",
            subtitle = "${it.memberName} · ${formatShortDate(it.dateEpochDay)}",
            amount = it.amount,
            incoming = false
        )
    }
    val incoming = received.map {
        RecentItem(
            sortKey = it.dateEpochDay * 10_000L + it.minuteOfDay,
            title = it.purpose,
            subtitle = "From ${it.fromName} · ${formatShortDate(it.dateEpochDay)}",
            amount = it.amount,
            incoming = true
        )
    }
    return (outgoing + incoming).sortedByDescending { it.sortKey }.take(6)
}

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onAddExpense: () -> Unit,
    onAddReceived: () -> Unit,
    onOpenSheet: () -> Unit
) {
    val profile by vm.profile.collectAsState()
    val period by vm.period.collectAsState()
    val anchor by vm.anchor.collectAsState()
    val received by vm.receivedTotal.collectAsState()
    val spent by vm.spent.collectAsState()
    val byPurpose by vm.byPurpose.collectAsState()
    val expenses by vm.expenses.collectAsState()
    val receivedList by vm.receivedList.collectAsState()

    val name: String = profile.name.orEmpty()
    val remaining = received - spent
    val fraction = if (received > 0L) spent.toFloat() / received.toFloat() else 0f
    val top = byPurpose.firstOrNull()
    val recent = remember(expenses, receivedList) { buildRecent(expenses, receivedList) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = BarSpace),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                SectionLabel("House ledger")
                Text(
                    text = "Hi, ${name.ifBlank { "there" }}",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Avatar(initial = name.trim().firstOrNull()?.uppercase() ?: "?")
        }

        PeriodBar(
            period = period,
            label = periodLabel(period, anchor),
            onPeriod = { vm.setPeriod(it) },
            onShift = { vm.shift(it) }
        )

        GlassCard {
            SectionLabel("Remaining")
            Text(
                text = formatRs(remaining),
                color = if (remaining >= 0L) TextPrimary else Red,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBlock(label = "Received", value = formatRs(received), color = Green)
                StatBlock(label = "Spent", value = formatRs(spent), color = Red, end = true)
            }
            NeonProgressBar(fraction = fraction, modifier = Modifier.padding(top = 14.dp))
            Text(
                text = "${percentOf(spent, received)}% of received money spent",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (top != null) {
                Text(
                    text = "Top: ${top.purpose} ${formatRs(top.total)}",
                    color = Cyan,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TintButton(
                text = "+ Add Received",
                color = Green,
                onClick = onAddReceived,
                modifier = Modifier.weight(1f)
            )
            TintButton(
                text = "− Add Expense",
                color = Red,
                onClick = onAddExpense,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionLabel("Recent entries")
            Text(
                text = "Open sheet",
                color = Cyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onOpenSheet)
            )
        }

        GlassCard {
            if (recent.isEmpty()) {
                Text(
                    text = "No entries in this period yet.",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
            recent.forEachIndexed { index, item ->
                RecentLine(item)
                if (index < recent.lastIndex) {
                    HorizontalDivider(color = GlassBorder)
                }
            }
        }
    }
}

@Composable
private fun RecentLine(item: RecentItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                color = TextMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = (if (item.incoming) "+" else "−") + formatPlain(item.amount),
            color = if (item.incoming) Green else Red,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
