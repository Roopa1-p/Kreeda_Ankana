package com.kreeda.ankana.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Date.toDisplayDate(): String {
    val formatter = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return formatter.format(this)
}

fun Date.toShortDate(): String {
    val formatter = SimpleDateFormat("dd MMM", Locale.getDefault())
    return formatter.format(this)
}

fun Date.toFirestoreDate(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(this)
}

fun Long.toDisplayDateTime(): String {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return formatter.format(Date(this))
}

fun String.toSportEmoji(): String = when (this) {
    "Cricket" -> "🏏"
    "Football" -> "⚽"
    "Kabaddi" -> "🤼"
    "Volleyball" -> "🏐"
    "Kho-Kho" -> "🏃"
    "Basketball" -> "🏀"
    "Badminton" -> "🏸"
    "Hockey" -> "🏑"
    else -> "🎯"
}

fun getNext14Days(): List<Date> {
    val calendar = Calendar.getInstance()
    return (0..13).map {
        val date = calendar.time
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        date
    }
}

fun Date.isSameDay(other: Date): Boolean {
    val cal1 = Calendar.getInstance().apply { time = this@isSameDay }
    val cal2 = Calendar.getInstance().apply { time = other }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

fun Date.dayOfWeekShort(): String =
    SimpleDateFormat("EEE", Locale.getDefault()).format(this)

fun Date.dayOfMonth(): String =
    SimpleDateFormat("dd", Locale.getDefault()).format(this)
