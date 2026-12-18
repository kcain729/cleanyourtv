package com.gathin.tvhome;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SleighViewTest {
    /** The team spans 0.34 of the width: a flight must start and end with none of it on screen, so it never pops. */
    @Test
    public void startsAndEndsOffScreen() {
        assertTrue(SleighView.left(0f) + 0.34f < 0f);
        assertTrue(SleighView.left(1f) > 1f);
    }
}
