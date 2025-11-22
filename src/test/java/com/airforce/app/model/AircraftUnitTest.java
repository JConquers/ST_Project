package com.airforce.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AircraftUnitTest {
    @Test
    public void addFlightHours_positive_increasesHours() {
        Fighter f = new Fighter("IA1", 2, 1000, true);
        f.addFlightHours(10);
        assertEquals(10, f.getFlightHours());
    }

    @Test
    public void addFlightHours_zero_throws() {
        Fighter f = new Fighter("IA2", 2, 1000, true);
        assertThrows(IllegalArgumentException.class, () -> f.addFlightHours(0));
    }

    @Test
    public void needsOverhaul_exactBoundary_true() {
        Fighter f = new Fighter("IA3", 2, 1000, true);
        f.addFlightHours(1000);
        assertTrue(f.needsOverhaul());
    }

    @Test
    public void needsOverhaul_whenUnderMaintenance_false() throws Exception {
        Fighter f = new Fighter("IA4", 2, 1000, true);
        f.addFlightHours(2000);
        java.lang.reflect.Field fld = Aircraft.class.getDeclaredField("underMaintenance");
        fld.setAccessible(true);
        fld.setBoolean(f, true);
        assertFalse(f.needsOverhaul());
    }
}