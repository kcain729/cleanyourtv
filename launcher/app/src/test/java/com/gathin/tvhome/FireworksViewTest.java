package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FireworksViewTest {
    @Test
    public void countsDownOnlyTheLastHourAndGreetsOnlyTheFirst() {
        assertEquals(FireworksView.SHOW, FireworksView.stage(LocalDateTime.parse("2026-12-31T22:59:59")));
        assertEquals(FireworksView.COUNTDOWN, FireworksView.stage(LocalDateTime.parse("2026-12-31T23:00:00")));
        assertEquals(FireworksView.MIDNIGHT, FireworksView.stage(LocalDateTime.parse("2027-01-01T00:00:00")));
        assertEquals(FireworksView.SHOW, FireworksView.stage(LocalDateTime.parse("2027-01-01T01:00:00")));
    }

    @Test
    public void countdownRoundsUpToTheSecond() {
        assertEquals("01:00:00", FireworksView.left(LocalDateTime.parse("2026-12-31T23:00:00")));
        assertEquals("00:00:01", FireworksView.left(LocalDateTime.parse("2026-12-31T23:59:59.500")));
    }

    @Test
    public void aBadDateTurnsTheShowOff() {
        assertEquals(LocalDate.of(2027, 1, 1), FireworksView.until(" 2027-01-01 "));
        assertNull(FireworksView.until(""));
        assertNull(FireworksView.until("new year"));
    }

    @Test
    public void burstValuesStayInRange() {
        for (long n = 0; n < 5000; n++) {
            float v = FireworksView.random(n, 3);
            assertTrue(v >= 0f && v < 1f);
        }
    }
}
