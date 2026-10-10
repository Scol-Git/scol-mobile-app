@file:OptIn(ExperimentalTime::class)

package org.getscol.gscol.feature.consultant.domain.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * The consultants work Sat–Thu, 10:00–18:00 in Dhaka (GMT+6). Every case is
 * anchored to a UTC instant, so these hold wherever the test runs.
 */
class OfficeHoursTest {

    private val hours = OfficeHours.scolDefault()

    @Test
    fun open_duringWorkingHours() {
        // Monday 2026-10-12, 12:00 Dhaka.
        assertTrue(hours.isOpenNow(Instant.parse("2026-10-12T06:00:00Z")))
    }

    @Test
    fun closed_beforeOpening() {
        // Monday 09:59 Dhaka.
        assertFalse(hours.isOpenNow(Instant.parse("2026-10-12T03:59:00Z")))
    }

    @Test
    fun open_atOpeningHour() {
        // Monday 10:00 Dhaka.
        assertTrue(hours.isOpenNow(Instant.parse("2026-10-12T04:00:00Z")))
    }

    @Test
    fun closed_atClosingHour() {
        // Monday 18:00 Dhaka — the window is end-exclusive.
        assertFalse(hours.isOpenNow(Instant.parse("2026-10-12T12:00:00Z")))
    }

    @Test
    fun closed_onFriday() {
        // Friday 2026-10-16, 12:00 Dhaka — the one day off.
        assertFalse(hours.isOpenNow(Instant.parse("2026-10-16T06:00:00Z")))
    }

    @Test
    fun open_onSaturday() {
        // Saturday 2026-10-17, 12:00 Dhaka — the local week starts here.
        assertTrue(hours.isOpenNow(Instant.parse("2026-10-17T06:00:00Z")))
    }

    @Test
    fun open_whenUkMorningIsDhakaAfternoon() {
        // 10:00 London (BST) = 15:00 Dhaka: open, though the viewer's day has
        // barely started. A device-local check would have said closed.
        assertTrue(hours.isOpenNow(Instant.parse("2026-10-12T09:00:00Z")))
    }

    @Test
    fun closed_whenUkAfternoonIsDhakaEvening() {
        // 14:00 London (BST) = 19:00 Dhaka: shut, though the viewer is mid-day.
        assertFalse(hours.isOpenNow(Instant.parse("2026-10-12T13:00:00Z")))
    }

    @Test
    fun closed_whenUkEveningIsDhakaFriday() {
        // 20:00 Thursday London = 01:00 Friday Dhaka — the day rolls over on
        // the consultant's clock, not the viewer's.
        assertFalse(hours.isOpenNow(Instant.parse("2026-10-15T19:00:00Z")))
    }
}
