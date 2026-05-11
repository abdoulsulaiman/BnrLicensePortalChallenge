package com.brn.licensing_portal.helpers.utils

import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor

object DateUtils {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun formatDate(date: TemporalAccessor?): String {
        return date?.let { formatter.format(it) } ?: ""
    }
}