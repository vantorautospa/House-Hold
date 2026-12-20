package com.example.houseexpense.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Home and Hisaab period filter. */
enum class Period { DAY, MONTH, YEAR }

/** Inclusive range of epoch days. */
data class DateRange(val from: Long, val to: Long)

fun rangeFor(period: Period, anchor: LocalDate): DateRange = when (period) {
    Period.DAY -> DateRange(anchor.toEpochDay(), anchor.toEpochDay())
    Period.MONTH -> DateRange(
        anchor.withDayOfMonth(1).toEpochDay(),
        anchor.withDayOfMonth(anchor.lengthOfMonth()).toEpochDay()
    )
    Period.YEAR -> DateRange(
        anchor.withDayOfYear(1).toEpochDay(),
        anchor.withDayOfYear(anchor.lengthOfYear()).toEpochDay()
    )
}

/** Moves the anchor date one day, month or year, depending on the period. */
fun shiftAnchor(period: Period, anchor: LocalDate, delta: Long): LocalDate = when (period) {
    Period.DAY -> anchor.plusDays(delta)
    Period.MONTH -> anchor.plusMonths(delta)
    Period.YEAR -> anchor.plusYears(delta)
}

fun periodLabel(period: Period, anchor: LocalDate): String = when (period) {
    Period.DAY -> anchor.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
    Period.MONTH -> anchor.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
    Period.YEAR -> anchor.format(DateTimeFormatter.ofPattern("yyyy", Locale.ENGLISH))
}

/** Rs 1,234 style amount. */
fun formatRs(amount: Long): String = "Rs " + String.format(Locale.US, "%,d", amount)

/** Amount without the currency prefix, for table cells. */
fun formatPlain(amount: Long): String = String.format(Locale.US, "%,d", amount)

/** 01 Dec */
fun formatShortDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH))

/** 20 Dec 2026 */
fun formatFullDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))

/** 09:15 AM from minute-of-day. */
fun formatTime(minuteOfDay: Int): String =
    LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
        .format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))

/** 001, 002 ... */
fun formatSerial(serial: Int): String = String.format(Locale.US, "%03d", serial)

fun percentOf(part: Long, total: Long): Int =
    if (total <= 0L) 0 else ((part * 100) / total).toInt()
