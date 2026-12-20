package com.example.houseexpense.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.ui.theme.Bg
import com.example.houseexpense.ui.theme.Cyan
import com.example.houseexpense.ui.theme.Violet
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.ui.theme.TextPrimary
import com.example.houseexpense.util.formatFullDate
import com.example.houseexpense.util.formatRs
import com.example.houseexpense.util.formatTime
import java.time.LocalDate
import java.time.LocalTime

/** Round avatar with an initial, cyan-to-violet gradient. */
@Composable
fun Avatar(initial: String, size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Cyan, Violet)))
    ) {
        Text(
            text = initial,
            color = Bg,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Wrapping row of chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipFlow(content: @Composable FlowRowScope.() -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

/** Small label above a bigger value. */
@Composable
fun StatBlock(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    end: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (end) Alignment.End else Alignment.Start
    ) {
        Text(
            text = label.uppercase(),
            color = TextMuted,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = color,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Label on the left, value on the right. */
@Composable
fun KeyValueLine(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontSize = 13.sp)
        Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** One row of a "by purpose" or "by member" breakdown with its share of spending. */
@Composable
fun BarLine(label: String, amount: Long, percent: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "${formatRs(amount)} · $percent%", color = TextMuted, fontSize = 13.sp)
        }
        NeonProgressBar(fraction = percent / 100f)
    }
}

/** Shows the auto-filled date and an editable time on the add screens. */
@Composable
fun AutoStampCard(
    leftLabel: String,
    leftValue: String,
    tint: Color,
    date: LocalDate,
    time: LocalTime,
    onEditTime: () -> Unit
) {
    val pill = RoundedCornerShape(50)
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatBlock(label = leftLabel, value = leftValue, color = tint)
            StatBlock(label = "Date · auto", value = formatFullDate(date), color = TextPrimary, end = true)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatBlock(
                label = "Time · auto · edit",
                value = formatTime(time.hour * 60 + time.minute),
                color = TextPrimary
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(pill)
                    .border(1.dp, Cyan.copy(alpha = 0.5f), pill)
                    .clickable(onClick = onEditTime)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(text = "Edit time", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
