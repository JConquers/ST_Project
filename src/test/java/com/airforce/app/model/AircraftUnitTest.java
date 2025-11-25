package com.airforce.app.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;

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
        assertThrows(IllegalArgumentException.class,
                () -> f.addFlightHours(0));
    }

    @Test
    public void addFlightHours_negative_throws() {
        Fighter f = new Fighter("IA2X", 2, 1000, true);
        assertThrows(IllegalArgumentException.class,
                () -> f.addFlightHours(-5));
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

        // set underMaintenance = true
        Field fld = Aircraft.class.getDeclaredField("underMaintenance");
        fld.setAccessible(true);
        fld.setBoolean(f, true);

        assertFalse(f.needsOverhaul());
    }

    @Test
    public void needsOverhaul_hoursSinceLastOverhaul_trigger() throws Exception {
        Fighter f = new Fighter("IA5", 2, 2, true);

        // simulate last overhaul long ago
        Field fld = Aircraft.class.getDeclaredField("lastOverhaulAt");
        fld.setAccessible(true);
        fld.set(f, Instant.now().minus(Duration.ofHours(5)));

        assertTrue(f.needsOverhaul());
    }

    @Test
    public void performOverhaul_resetsHoursAndIncrementsCount() {
        Fighter f = new Fighter("IA6", 2, 1000, true);
        f.addFlightHours(500);

        f.performOverhaul();

        assertEquals(0, f.getFlightHours());
        assertEquals(1, f.getNumberOfOverhaulsDone());
        assertFalse(f.isUnderMaintenance()); // returns to false
    }

    @Test
    public void performOverhaul_twice_incrementsTwice() {
        Fighter f = new Fighter("IA7", 2, 1000, true);

        f.performOverhaul();
        f.performOverhaul();

        assertEquals(2, f.getNumberOfOverhaulsDone());
    }

    @Test
    public void performOverhaul_whenAlreadyUnderMaintenance_doesNothing() throws Exception {
        Fighter f = new Fighter("IA8", 2, 1000, true);

        // set underMaintenance=true
        Field fld = Aircraft.class.getDeclaredField("underMaintenance");
        fld.setAccessible(true);
        fld.setBoolean(f, true);

        f.performOverhaul();

        // Should NOT increment
        assertEquals(0, f.getNumberOfOverhaulsDone());
    }

    @Test
    public void getBaseCode_defaultsToNoBase() {
        Fighter f = new Fighter("IA9", 2, 1000, true);
        assertEquals(null, f.getBaseCode());
    }

    @Test
    public void setBaseCode_changesBase() {
        Fighter f = new Fighter("IA10", 2, 1000, true);
        f.setBaseCode("B99");
        assertEquals("B99", f.getBaseCode());
    }

    @Test
    public void equals_sameAid_true() {
        Fighter f1 = new Fighter("IA11", 2, 1000, true);
        Fighter f2 = new Fighter("IA11", 4, 2000, false);
        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
    }

    @Test
    public void equals_differentAid_false() {
        Fighter f1 = new Fighter("IA12", 2, 1000, true);
        Fighter f2 = new Fighter("IA13", 2, 1000, true);
        assertNotEquals(f1, f2);
    }

    @Test
    public void hoursSinceLastOverhaul_nonNegative() {
        Fighter f = new Fighter("IA14", 2, 1000, true);
        long hrs = f.hoursSinceLastOverhaul();
        assertTrue(hrs >= 0);
    }

    @Test
    public void subtypeConstruction_transportPayload() {
        Transport t = new Transport("TR1", 2, 500, 3000);
        assertEquals("Transport", t.getType());
        assertEquals(3000, t.getPayloadCapacityKg());
    }

    @Test
    public void subtypeConstruction_fighterAfterburner() {
        Fighter f = new Fighter("FG1", 2, 700, true);
        assertTrue(f.hasAfterburner());
    }

    @Test
    public void needsOverhaul_falseForNewAircraft() {
        Fighter f = new Fighter("NEW1", 2, 1000, true);
        assertFalse(f.needsOverhaul());
    }

    @Test
    public void addFlightHours_afterOverhaulStillTracked() {
        Fighter f = new Fighter("IA15", 2, 1000, true);

        f.addFlightHours(600);
        f.performOverhaul();
        assertEquals(0, f.getFlightHours());

        f.addFlightHours(300);
        assertEquals(300, f.getFlightHours());
    }
}
