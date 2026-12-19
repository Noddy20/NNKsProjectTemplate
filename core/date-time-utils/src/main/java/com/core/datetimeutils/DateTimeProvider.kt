package com.core.datetimeutils

import java.util.concurrent.TimeUnit
import kotlin.math.abs

interface DateTimeProvider {
    fun getCurrentTimeInMillis(): Long
    fun differenceInMinutes(firstTimestampMillis: Long, secondTimestampMillis: Long): Long
}

internal class DateTimeProviderImpl : DateTimeProvider {
    override fun getCurrentTimeInMillis(): Long = System.currentTimeMillis()

    override fun differenceInMinutes(firstTimestampMillis: Long, secondTimestampMillis: Long): Long {
        val differenceMillis = abs(firstTimestampMillis - secondTimestampMillis)
        return TimeUnit.MILLISECONDS.toMinutes(differenceMillis)
    }
}
