package com.example.houseexpense.data

import com.example.houseexpense.util.DateRange
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

/** Single entry point for the UI layer. All date/time values are converted here. */
class HouseRepository(private val db: AppDatabase) {

    private val expenseDao = db.expenseDao()
    private val receivedDao = db.receivedDao()
    private val memberDao = db.memberDao()
    private val profileDao = db.profileDao()

    // Profile

    fun profile(): Flow<ProfileEntity?> = profileDao.get()

    suspend fun saveProfile(name: String) {
        profileDao.save(ProfileEntity(name = name.trim()))
    }

    // Family members (Name options)

    fun members(): Flow<List<MemberEntity>> = memberDao.all()

    suspend fun addMember(name: String) {
        memberDao.insert(MemberEntity(name = name.trim()))
    }

    // Expenses

    /** Serial numbers continue from the highest existing one, starting at 001. */
    suspend fun addExpense(
        memberName: String,
        purpose: String,
        amount: Long,
        date: LocalDate,
        time: LocalTime
    ) {
        val serial = expenseDao.maxSerial() + 1
        expenseDao.insert(
            ExpenseEntity(
                serial = serial,
                dateEpochDay = date.toEpochDay(),
                minuteOfDay = time.hour * 60 + time.minute,
                memberName = memberName,
                purpose = purpose.trim(),
                amount = amount
            )
        )
    }

    /** Highest serial in use, across all periods. The next entry gets this + 1. */
    fun lastSerial(): Flow<Int> = expenseDao.maxSerialFlow()

    fun expenses(range: DateRange): Flow<List<ExpenseEntity>> =
        expenseDao.between(range.from, range.to)

    fun spentTotal(range: DateRange): Flow<Long> = expenseDao.total(range.from, range.to)

    fun byPurpose(range: DateRange): Flow<List<PurposeTotal>> =
        expenseDao.byPurpose(range.from, range.to)

    fun byMember(range: DateRange): Flow<List<MemberTotal>> =
        expenseDao.byMember(range.from, range.to)

    fun biggest(range: DateRange): Flow<List<ExpenseEntity>> =
        expenseDao.biggest(range.from, range.to)

    // Received money

    suspend fun addReceived(
        fromName: String,
        purpose: String,
        amount: Long,
        date: LocalDate,
        time: LocalTime
    ) {
        receivedDao.insert(
            ReceivedEntity(
                dateEpochDay = date.toEpochDay(),
                minuteOfDay = time.hour * 60 + time.minute,
                fromName = fromName,
                purpose = purpose.trim(),
                amount = amount
            )
        )
    }

    fun receivedEntries(range: DateRange): Flow<List<ReceivedEntity>> =
        receivedDao.between(range.from, range.to)

    fun receivedTotal(range: DateRange): Flow<Long> =
        receivedDao.total(range.from, range.to)
}
