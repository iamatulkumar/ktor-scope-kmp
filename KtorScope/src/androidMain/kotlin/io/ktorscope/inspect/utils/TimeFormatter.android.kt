package io.ktorscope.inspect.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun formatTimestamp(millis: Long): String {
    val date = Date(millis)
    val format = SimpleDateFormat("h:mm:ss a", Locale.getDefault())
    return format.format(date)
}
