package id.ac.uinantasari.kampuscare.ahmad.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val localeId = Locale("id", "ID")

    fun formatTimestamp(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
        return formatter.format(Date(millis))
    }
}
