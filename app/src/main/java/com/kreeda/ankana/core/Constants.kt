package com.kreeda.ankana.core

object Constants {
    // Firestore collection names
    const val FIRESTORE_VILLAGES = "villages"
    const val FIRESTORE_TEAMS = "teams"
    const val FIRESTORE_BOOKINGS = "bookings"
    const val FIRESTORE_CHALLENGES = "challenges"
    const val FIRESTORE_MATCHES = "matches"
    const val FIRESTORE_USERS = "users"

    // Room Database
    const val DB_NAME = "kreeda_database"

    // DataStore Keys
    const val PREFS_VILLAGE_ID = "village_id"
    const val PREFS_TEAM_ID = "team_id"
    const val PREFS_USER_UID = "user_uid"

    // Default values
    const val DEFAULT_VILLAGE = "default_village"

    // Sports supported by the app
    val SPORTS_LIST = listOf(
        "Cricket", "Football", "Kabaddi", "Volleyball",
        "Kho-Kho", "Basketball", "Badminton", "Hockey"
    )

    // Booking time slots: 6 AM to 10 PM (1-hour slots)
    val TIME_SLOTS: List<Triple<Int, String, String>> = (6..21).map { hour ->
        val startLabel = formatHour(hour)
        val endLabel = formatHour(hour + 1)
        Triple(hour, startLabel, "$startLabel - $endLabel")
    }

    private fun formatHour(hour: Int): String = when {
        hour == 0 -> "12:00 AM"
        hour < 12 -> "$hour:00 AM"
        hour == 12 -> "12:00 PM"
        else -> "${hour - 12}:00 PM"
    }

    // Challenge statuses
    const val STATUS_PENDING = "PENDING"
    const val STATUS_ACCEPTED = "ACCEPTED"
    const val STATUS_DECLINED = "DECLINED"
    const val STATUS_COMPLETED = "COMPLETED"

    // Booking statuses
    const val BOOKING_ACTIVE = "ACTIVE"
    const val BOOKING_CANCELLED = "CANCELLED"
}
