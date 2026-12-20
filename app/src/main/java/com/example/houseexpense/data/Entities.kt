package com.example.houseexpense.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** An expense row. Dates are stored as epoch days, times as minute-of-day, so queries stay simple. */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serial: Int,
    val dateEpochDay: Long,
    val minuteOfDay: Int,
    val memberName: String,
    val purpose: String,
    val amount: Long
)

/** Money received for house expenses. Not numbered. */
@Entity(tableName = "received")
data class ReceivedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val minuteOfDay: Int,
    val fromName: String,
    val purpose: String,
    val amount: Long
)

/** Family member names used in the Name options. */
@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/** The app user's profile. Only one row exists (id = 1). */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String
)
