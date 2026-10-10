@file:OptIn(ExperimentalTime::class)

package org.getscol.gscol.feature.consultant.domain.model

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class OfficeHours(
    val days: Set<DayOfWeek>,
    val openHour: Int,
    val closeHour: Int,
    val zoneId: String,
    val label: String,
) {
    companion object {
        fun scolDefault(): OfficeHours = OfficeHours(
            days = setOf(
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
            ),
            openHour = 10,
            closeHour = 18,
            zoneId = "Asia/Dhaka",
            label = "Sat–Thu, 10:00 AM – 6:00 PM (Bangladesh time)",
        )
    }
}


fun OfficeHours.isOpenNow(now: Instant = Clock.System.now()): Boolean {
    val local = now.toLocalDateTime(TimeZone.of(zoneId))
    return local.dayOfWeek in days && local.hour >= openHour && local.hour < closeHour
}
