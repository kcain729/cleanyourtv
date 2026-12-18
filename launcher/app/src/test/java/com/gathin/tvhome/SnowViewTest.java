package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SnowViewTest {
    @Test
    public void aFlakeFallsThenStartsOverFromTheTop() {
        assertEquals(0.25f, SnowView.fallen(0.25f, 0, 10f), 1e-4f);
        assertEquals(0.75f, SnowView.fallen(0.25f, 5, 10f), 1e-4f);
        assertEquals(0.05f, SnowView.fallen(0.25f, 8, 10f), 1e-4f);
    }

    /** The clock is uptime, so a TV that has been on for months must still move flakes smoothly. */
    @Test
    public void staysSmoothAfterAYearOfUptime() {
        double year = 365 * 86400.0;
        float step = SnowView.fallen(0f, year + 0.033, 11f) - SnowView.fallen(0f, year, 11f);
        assertTrue("step " + step, Math.abs(step - 0.003f) < 1e-4f);
    }
}
