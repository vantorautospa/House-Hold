package com.example.houseexpense.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.ui.components.BarLine
import com.example.houseexpense.ui.components.BarSpace
import com.example.houseexpense.ui.components.GlassCard
import com.example.houseexpense.ui.components.NeonProgressBar
import com.example.houseexpense.ui.components.PeriodBar
import com.example.houseexpense.ui.components.ScreenHeader
import com.example.houseexpense.ui.components.SectionLabel
import com.example.houseexpense.ui.components.StatBlock
import com.example.houseexpense.ui.theme.Green
import com.example.houseexpense.ui.theme.Red
import com.example.houseexpense.ui.theme.Cyan
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.ui.theme.TextPrimary
import com.example.houseexpense.util.formatRs
import com.example.houseexpense.util.formatShortDate
import com.example.houseexpense.util.percentOf
import com.example.houseexpense.util.periodLabel
import com.example.houseexpense.viewmodel.AppViewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.houseexpense.ui.components.TintButton
import com.example.houseexpense.util.PdfExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HisaabScreen(vm: AppViewModel) {
    val period by vm.period.collectAsState()
    val anchor by vm.anchor.collectAsState()
    val received by vm.receivedTotal.collectAsState()
    val spent by vm.spent.collectAsState()
    val byPurpose by vm.byPurpose.collectAsState()
    val byMember by vm.byMember.collectAsState()
    val biggest by vm.biggest.collectAsState()

    val remaining = received - spent
    val topPurpose = byPurpose.firstOrNull()
    val topMember = byMember.firstOrNull()
    val largest = biggest
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = BarSpace),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(title = "Hisaab")

        TintButton(
            text = "Export PDF",
            color = Cyan,
            onClick = {
                val label = periodLabel(period, anchor)
                scope.launch {
                    val file = withContext(Dispatchers.IO) {
                        PdfExport.exportHisaab(
                            context = context,
                            periodTitle = label,
                            received = received,
                            spent = spent,
                            byPurpose = byPurpose,
                            byMember = byMember,
                            biggest = largest
                        )
                    }
                    PdfExport.share(context, file, "Hisaab $label")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        PeriodBar(
            period = period,
            label = periodLabel(period, anchor),
            onPeriod = { vm.setPeriod(it) },
            onShift = { vm.shift(it) }
        )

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

        GlassCard {
            SectionLabel("Where most money went")
            if (topPurpose == null) {
                Text(
                    text = "No spending in this period yet.",
                    color = TextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                val share = percentOf(topPurpose.total, spent)
                Text(
                    text = topPurpose.purpose,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = "${formatRs(topPurpose.total)} · $share% of all spending",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )
                NeonProgressBar(fraction = share / 100f)
            }
        }

        GlassCard {
            SectionLabel("Biggest single entry")
            if (largest == null) {
                Text(
                    text = "No entries in this period yet.",
                    color = TextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                Text(
                    text = "${formatRs(largest.amount)} by ${largest.memberName} on ${formatShortDate(largest.dateEpochDay)}",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        GlassCard {
            SectionLabel("Top spender")
            if (topMember == null) {
                Text(
                    text = "No spending yet.",
                    color = TextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                val share = percentOf(topMember.total, spent)
                Text(
                    text = topMember.memberName,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = "${formatRs(topMember.total)} · $share% of all spending",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )
                NeonProgressBar(fraction = share / 100f)
            }
        }

        GlassCard {
            SectionLabel("By purpose")
            byPurpose.forEach { p ->
                BarLine(label = p.purpose, amount = p.total, percent = percentOf(p.total, spent))
            }
        }

        GlassCard {
            SectionLabel("By member (who spent)")
            byMember.forEach { m ->
                BarLine(label = m.memberName, amount = m.total, percent = percentOf(m.total, spent))
            }
        }
    }
}
