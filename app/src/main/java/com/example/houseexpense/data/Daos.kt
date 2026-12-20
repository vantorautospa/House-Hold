package com.example.houseexpense.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Projection used for "Where most money went" by purpose. */
data class PurposeTotal(val purpose: String, val total: Long)

/** Projection used for "By member (who spent)". */
data class MemberTotal(val memberName: String, val total: Long)

@Dao
interface ExpenseDao {

    @Query("SELECT COALESCE(MAX(serial), 0) FROM expenses")
    suspend fun maxSerial(): Int

    @Query("SELECT COALESCE(MAX(serial), 0) FROM expenses")
    fun maxSerialFlow(): Flow<Int>

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    /** Sheet order follows the serial number (001 first), not the time typed in. */
    @Query(
        "SELECT * FROM expenses WHERE dateEpochDay BETWEEN :from AND :to " +
            "ORDER BY serial ASC"
    )
    fun between(from: Long, to: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE dateEpochDay BETWEEN :from AND :to")
    fun total(from: Long, to: Long): Flow<Long>

    @Query(
        "SELECT purpose AS purpose, SUM(amount) AS total FROM expenses " +
            "WHERE dateEpochDay BETWEEN :from AND :to GROUP BY purpose ORDER BY total DESC"
    )
    fun byPurpose(from: Long, to: Long): Flow<List<PurposeTotal>>

    @Query(
        "SELECT memberName AS memberName, SUM(amount) AS total FROM expenses " +
            "WHERE dateEpochDay BETWEEN :from AND :to GROUP BY memberName ORDER BY total DESC"
    )
    fun byMember(from: Long, to: Long): Flow<List<MemberTotal>>

    @Query(
        "SELECT * FROM expenses WHERE dateEpochDay BETWEEN :from AND :to " +
            "ORDER BY amount DESC LIMIT 1"
    )
    fun biggest(from: Long, to: Long): Flow<List<ExpenseEntity>>
}

@Dao
interface ReceivedDao {

    @Insert
    suspend fun insert(received: ReceivedEntity): Long

    @Query(
        "SELECT * FROM received WHERE dateEpochDay BETWEEN :from AND :to " +
            "ORDER BY dateEpochDay DESC, minuteOfDay DESC"
    )
    fun between(from: Long, to: Long): Flow<List<ReceivedEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM received WHERE dateEpochDay BETWEEN :from AND :to")
    fun total(from: Long, to: Long): Flow<Long>
}

@Dao
interface MemberDao {

    @Query("SELECT * FROM members ORDER BY id ASC")
    fun all(): Flow<List<MemberEntity>>

    @Insert
    suspend fun insert(member: MemberEntity): Long
}

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profile WHERE id = 1")
    fun get(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: ProfileEntity)
}
