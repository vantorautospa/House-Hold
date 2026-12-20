package com.example.houseexpense.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.ui.components.AddMemberDialog
import com.example.houseexpense.ui.components.AutoStampCard
import com.example.houseexpense.ui.components.ChipFlow
import com.example.houseexpense.ui.components.GlassCard
import com.example.houseexpense.ui.components.KeyValueLine
import com.example.houseexpense.ui.components.NeonButton
import com.example.houseexpense.ui.components.ScreenHeader
import com.example.houseexpense.ui.components.SectionLabel
import com.example.houseexpense.ui.components.SelectChip
import com.example.houseexpense.ui.components.TimePickerDialog
import com.example.houseexpense.ui.theme.Cyan
import com.example.houseexpense.ui.theme.Green
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.util.formatPlain
import com.example.houseexpense.util.formatRs
import com.example.houseexpense.viewmodel.AppViewModel
import java.time.LocalDate
import java.time.LocalTime

private val quickAmounts = listOf(5_000L, 10_000L, 50_000L)

@Composable
fun AddReceivedScreen(vm: AppViewModel, onBack: () -> Unit) {
    val members by vm.members.collectAsState()
    val received by vm.receivedTotal.collectAsState()
    val spent by vm.spent.collectAsState()

    var from by remember { mutableStateOf<String?>(null) }
    var purpose by remember { mutableStateOf("Monthly budget") }
    var amountText by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var showTime by remember { mutableStateOf(false) }
    var showAddMember by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val amount = amountText.toLongOrNull() ?: 0L
    val missing = from == null || amount <= 0L
    val canSave = !missing && !saving

    fun save() {
        val f = from ?: return
        if (amount <= 0L || saving) return
        saving = true
        vm.addReceived(
            from = f,
            purpose = purpose.trim().ifBlank { "Other" },
            amount = amount,
            time = time
        ) { onBack() }
    }

    // Form scrolls above; the Save button stays pinned above the nav bar and keyboard.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp)
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(title = "Add Received", onBack = onBack)

            AutoStampCard(
                leftLabel = "Type",
                leftValue = "Received",
                tint = Green,
                date = LocalDate.now(),
                time = time,
                onEditTime = { showTime = true }
            )

            SectionLabel("Received from")
            ChipFlow {
                members.forEach { m ->
                    SelectChip(
                        label = m.name,
                        selected = from == m.name,
                        onClick = { from = m.name }
                    )
                }
                SelectChip(label = "+ Add", selected = false, onClick = { showAddMember = true })
            }

            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text("Purpose") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionLabel("Amount (Rs)")
            OutlinedTextField(
                value = amountText,
                onValueChange = { v -> amountText = v.filter { it.isDigit() }.take(9) },
                label = { Text("Amount") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            ChipFlow {
                quickAmounts.forEach { q ->
                    SelectChip(
                        label = formatPlain(q),
                        selected = amount == q,
                        onClick = { amountText = q.toString() }
                    )
                }
            }

            if (amount > 0L) {
                GlassCard {
                    SectionLabel("After saving")
                    KeyValueLine("Received so far", formatRs(received))
                    KeyValueLine("This receipt", "+" + formatPlain(amount), Green)
                    KeyValueLine("Spent", formatRs(spent))
                    KeyValueLine("Remaining", formatRs(received + amount - spent), Cyan)
                }
            }
        }

        if (missing) {
            Text(
                text = "Pick who it came from and an amount to save.",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        NeonButton(
            text = "Save received",
            onClick = { save() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 12.dp),
            enabled = canSave
        )
    }

    if (showTime) {
        TimePickerDialog(
            initial = time,
            onConfirm = {
                time = it
                showTime = false
            },
            onDismiss = { showTime = false }
        )
    }

    if (showAddMember) {
        AddMemberDialog(
            onAdd = { vm.addMember(it) },
            onDismiss = { showAddMember = false }
        )
    }
}
