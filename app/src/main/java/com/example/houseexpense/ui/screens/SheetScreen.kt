package com.example.houseexpense.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.data.ExpenseEntity
import com.example.houseexpense.ui.components.BarSpace
import com.example.houseexpense.ui.components.GlassCard
import com.example.houseexpense.ui.components.PeriodBar
import com.example.houseexpense.ui.components.ScreenHeader
import com.example.houseexpense.ui.components.StatBlock
import com.example.houseexpense.ui.theme.Cyan
import com.example.houseexpense.ui.theme.GlassBorder
import com.example.houseexpense.ui.theme.Green
import com.example.houseexpense.ui.theme.Red
import com.example.houseexpense.ui.theme.Surface2
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.ui.theme.TextPrimary
import com.example.houseexpense.util.formatPlain
import com.example.houseexpense.util.formatRs
import com.example.houseexpense.util.formatSerial
import com.example.houseexpense.util.formatShortDate
import com.example.houseexpense.util.formatTime
import com.example.houseexpense.util.periodLabel
import com.example.houseexpense.viewmodel.AppViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.houseexpense.ui.components.TintButton
import com.example.houseexpense.util.PdfExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val W_SERIAL = 0.7f
private const val W_DATE = 1.05f
private const val W_TIME = 1.25f
private const val W_NAME = 1.1f
private const val W_PURPOSE = 1.5f
private const val W_AMOUNT = 1.1f

@Composable
fun SheetScreen(vm: AppViewModel) {
    val period by vm.period.collectAsState()
    val anchor by vm.anchor.collectAsState()
    val expenses by vm.expenses.collectAsState()
    val received by vm.receivedTotal.collectAsState()
    val spent by vm.spent.collectAsState()
    val remaining = received - spent
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = BarSpace),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader(title = "Expense sheet") }

        item {
            TintButton(
                text = "Export PDF",
                color = Cyan,
                onClick = {
                    val label = periodLabel(period, anchor)
                    scope.launch {
                        val file = withContext(Dispatchers.IO) {
                            PdfExport.exportSheet(
                                context = context,
                                periodTitle = label,
                                expenses = expenses,
                                received = received,
                                spent = spent
                            )
                        }
                        PdfExport.share(context, file, "Expense sheet $label")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            PeriodBar(
                period = period,
                label = periodLabel(period, anchor),
                onPeriod = { vm.setPeriod(it) },
                onShift = { vm.shift(it) }
            )
        }

        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBlock(label = "Received", value = formatRs(received), color = Green)
                    StatBlock(label = "Spent", value = formatRs(spent), color = Red)
                    StatBlock(
                        label = "Remaining",
                        value = formatRs(remaining),
                        color = if (remaining >= 0L) Cyan else Red,
                        end = true
                    )
                }
            }
        }

        item { SheetHeaderRow() }

        if (expenses.isEmpty()) {
            item {
                Text(
                    text = "No expenses in this period yet.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        items(expenses, key = { it.id }) { e ->
            Column {
                SheetDataRow(e)
                HorizontalDivider(color = GlassBorder)
            }
        }

        item { SheetTotalRow(count = expenses.size, total = spent) }
    }
}

@Composable
private fun RowScope.Cell(
    text: String,
    weight: Float,
    header: Boolean,
    color: Color,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        color = color,
        fontSize = if (header) 9.sp else 11.sp,
        fontWeight = if (header) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = if (header) 0.8.sp else 0.sp,
        textAlign = align,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun SheetHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Surface2)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Cell("NO.", W_SERIAL, true, TextMuted)
        Cell("DATE", W_DATE, true, TextMuted)
        Cell("TIME", W_TIME, true, TextMuted)
        Cell("NAME", W_NAME, true, TextMuted)
        Cell("PURPOSE", W_PURPOSE, true, TextMuted)
        Cell("AMOUNT", W_AMOUNT, true, TextMuted, TextAlign.End)
    }
}

@Composable
private fun SheetDataRow(e: ExpenseEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Cell(formatSerial(e.serial), W_SERIAL, false, Cyan)
        Cell(formatShortDate(e.dateEpochDay), W_DATE, false, TextPrimary)
        Cell(formatTime(e.minuteOfDay), W_TIME, false, TextMuted)
        Cell(e.memberName, W_NAME, false, TextPrimary)
        Cell(e.purpose, W_PURPOSE, false, TextPrimary)
        Cell(formatPlain(e.amount), W_AMOUNT, false, Red, TextAlign.End)
    }
}

@Composable
private fun SheetTotalRow(count: Int, total: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Surface2)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Cell(
            text = "TOTAL · $count entries",
            weight = W_SERIAL + W_DATE + W_TIME + W_NAME + W_PURPOSE,
            header = false,
            color = TextPrimary
        )
        Cell(formatPlain(total), W_AMOUNT, false, Red, TextAlign.End)
    }
}
