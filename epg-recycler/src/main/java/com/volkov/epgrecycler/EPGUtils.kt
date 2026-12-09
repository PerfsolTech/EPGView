package com.volkov.epgrecycler

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.Hours
import org.joda.time.LocalDate
import org.joda.time.LocalTime
import org.joda.time.Minutes
import org.joda.time.Seconds


object EPGUtils {

    const val SHOW_TIME_PATTERN = "HH:mm"
    private const val MINUTE_TO_PIXEL = 5
    private const val TIME_LABEL_WIDTH = 40

    var dayShift = 0
    var startHour = 0
    var endHour = 0
    var timeZone = DateTimeZone.getDefault()

    var currentEpgTime: DateTime = startTime

    val minuteToPixel: Int
        get() = MINUTE_TO_PIXEL.dpToPx

    val timeLabelWidth: Int
        get() = TIME_LABEL_WIDTH.dpToPx

    val maxHour: Int
        get() = Hours.hoursBetween(startTime, endTime).hours

    fun getCellWidth(from: DateTime, to: DateTime): Int =
        Minutes.minutesBetween(from, to).minutes * minuteToPixel

    fun getCellWidthSeconds(from: DateTime, to: DateTime): Int =
        Seconds.secondsBetween(from, to).seconds / 60 * minuteToPixel

    fun getDayLength(): Int {
        return Minutes.minutesBetween(startTime, endTime).minutes
    }

    val startTime: DateTime
        get() = wallClock(LocalDate.now(timeZone).plusDays(dayShift), startHour)

    val endTime: DateTime
        get() = wallClock(LocalDate.now(timeZone).plusDays(dayShift + 1), endHour)

    /**
     * [hour]:00 on [date] in [timeZone]. On the day clocks spring forward that hour may not
     * exist, so the grid then starts one hour later instead of crashing.
     */
    private fun wallClock(date: LocalDate, hour: Int): DateTime {
        val local = date.toLocalDateTime(LocalTime(hour, 0))
        val existing = if (timeZone.isLocalDateTimeGap(local)) local.plusHours(1) else local
        return existing.toDateTime(timeZone)
    }
}