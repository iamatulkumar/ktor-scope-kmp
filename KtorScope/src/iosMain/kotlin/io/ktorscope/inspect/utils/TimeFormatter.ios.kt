package io.ktorscope.inspect.utils

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSTimeInterval
import platform.Foundation.dateWithTimeIntervalSince1970

actual fun formatTimestamp(millis: Long): String {
    val date = NSDate.dateWithTimeIntervalSince1970(millis / 1000.0)
    val formatter = NSDateFormatter()
    formatter.dateFormat = "h:mm:ss a"
    return formatter.stringFromDate(date)
}
