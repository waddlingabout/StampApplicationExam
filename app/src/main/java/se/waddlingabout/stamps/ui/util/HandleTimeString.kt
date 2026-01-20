package se.waddlingabout.stamps.ui.util

import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.TimeZone

/**
 * Little function for converting a ISO-smth time [timestamp] string, like one from a database,
 * to a readable format
 */
fun handleTimeString(timestamp: String) : String {
    val instant = Instant.parse(timestamp)
    val localDateTime = instant.atZone(TimeZone.getDefault().toZoneId())
    val formatted = localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

    return formatted
}