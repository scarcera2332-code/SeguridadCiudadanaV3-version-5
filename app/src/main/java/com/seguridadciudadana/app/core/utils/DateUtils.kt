package com.seguridadciudadana.app.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    fun formatDate(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

        return formatter.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        )

        return formatter.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        )

        return formatter.format(Date(timestamp))
    }
}