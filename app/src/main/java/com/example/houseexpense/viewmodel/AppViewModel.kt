package com.example.houseexpense.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.houseexpense.data.AppDatabase
import com.example.houseexpense.data.ExpenseEntity
import com.example.houseexpense.data.HouseRepository
import com.example.houseexpense.data.MemberEntity
import com.example.houseexpense.data.MemberTotal
import com.example.houseexpense.data.PurposeTotal
import com.example.houseexpense.data.ReceivedEntity
import com.example.houseexpense.util.Period
import com.example.houseexpense.util.rangeFor
import com.example.houseexpense.util.shiftAnchor
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** loaded = false until the first database read finishes; avoids a flash of the wrong screen. */
data class ProfileState(val loaded: Boolean = false, val name: String? = null)

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = HouseRepository(AppDatabase.get(application))

    val period = MutableStateFlow(Period.MONTH)
    val anchor = MutableStateFlow(LocalDate.now())

    private val range = combine(period, anchor) { p, a -> rangeFor(p, a) }

    val profile: StateFlow<ProfileState> = repo.profile()
        .map { ProfileState(loaded = true, name = it?.name) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfileState())

    val members: StateFlow<List<MemberEntity>> = repo.members()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Serial the next expense will get (001 when the sheet is empty). */
    val nextSerial: StateFlow<Int> = repo.lastSerial()
        .map { it + 1 }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 1)

    val expenses: StateFlow<List<ExpenseEntity>> = range
        .flatMapLatest { repo.expenses(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val receivedList: StateFlow<List<ReceivedEntity>> = range
        .flatMapLatest { repo.receivedEntries(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val spent: StateFlow<Long> = range
        .flatMapLatest { repo.spentTotal(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val receivedTotal: StateFlow<Long> = range
        .flatMapLatest { repo.receivedTotal(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val byPurpose: StateFlow<List<PurposeTotal>> = range
        .flatMapLatest { repo.byPurpose(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val byMember: StateFlow<List<MemberTotal>> = range
        .flatMapLatest { repo.byMember(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** The single largest expense in the selected period, used for "Where most money went". */
    val biggest: StateFlow<ExpenseEntity?> = range
        .flatMapLatest { repo.biggest(it) }
        .map { it.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setPeriod(p: Period) {
        period.value = p
    }

    fun shift(delta: Long) {
        anchor.value = shiftAnchor(period.value, anchor.value, delta)
    }

    fun saveProfile(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repo.saveProfile(name) }
    }

    fun addMember(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repo.addMember(name) }
    }

    /** Date is always today; time is whatever the user confirmed in the time picker. */
    fun addExpense(
        member: String,
        purpose: String,
        amount: Long,
        time: LocalTime,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repo.addExpense(member, purpose, amount, LocalDate.now(), time)
            onDone()
        }
    }

    fun addReceived(
        from: String,
        purpose: String,
        amount: Long,
        time: LocalTime,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repo.addReceived(from, purpose, amount, LocalDate.now(), time)
            onDone()
        }
    }
}
