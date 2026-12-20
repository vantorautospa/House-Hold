package com.example.houseexpense.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.houseexpense.ui.components.AddMemberDialog
import com.example.houseexpense.ui.components.Avatar
import com.example.houseexpense.ui.components.ChipFlow
import com.example.houseexpense.ui.components.NeonButton
import com.example.houseexpense.ui.components.SectionLabel
import com.example.houseexpense.ui.components.SelectChip
import com.example.houseexpense.ui.theme.TextMuted
import com.example.houseexpense.ui.theme.TextPrimary
import com.example.houseexpense.viewmodel.AppViewModel

@Composable
fun ProfileScreen(vm: AppViewModel, onDone: () -> Unit) {
    val members by vm.members.collectAsState()
    var name by remember { mutableStateOf("") }
    var showAddMember by remember { mutableStateOf(false) }
    val initial: String = name.trim().firstOrNull()?.uppercase() ?: "?"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Avatar(initial = initial, size = 88.dp)

        SectionLabel("Profile setup")
        Text(
            text = "Create your profile",
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Only your name is needed to start. It shows on the home screen.",
            color = TextMuted,
            fontSize = 14.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        SectionLabel("Family members (Name options)")
        ChipFlow {
            members.forEach { m ->
                SelectChip(label = m.name, selected = false, onClick = {})
            }
            SelectChip(label = "+ Add member", selected = false, onClick = { showAddMember = true })
        }

        NeonButton(
            text = "Continue to Home",
            onClick = {
                vm.saveProfile(name)
                onDone()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = name.isNotBlank()
        )
    }

    if (showAddMember) {
        AddMemberDialog(
            onAdd = { vm.addMember(it) },
            onDismiss = { showAddMember = false }
        )
    }
}
