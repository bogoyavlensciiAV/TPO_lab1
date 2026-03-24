package org.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainTest {

    // МОДУЛЬНЫЕ ТЕСТЫ

    @Test
    void testWaveHeightAtZero() {
        Wave wave = new Wave(2, 0.1, 1, 1);

        double h = wave.height(0, 0);

        // sin(0) = 0
        assertEquals(0.0, h, 1e-6);
    }

    @Test
    void testWaveAmplitudeEffect() {
        Wave wave = new Wave(2, 0.0, 1, 0);

        double h1 = wave.height(Math.PI / 2, 0);

        wave.amplify(2);

        double h2 = wave.height(Math.PI / 2, 0);

        assertEquals(h1 * 2, h2, 1e-6);
    }

    @Test
    void testWaveDecay() {
        Wave wave = new Wave(1, 1.0, 1, 0);

        double near = wave.height(0.1, 0);
        double far = wave.height(5, 0);

        assertTrue(Math.abs(far) < Math.abs(near));
    }

    @Test
    void testWaveFieldSuperposition() {
        WaveField field = new WaveField();

        field.addWave(new Wave(1, 0, 1, 0));
        field.addWave(new Wave(1, 0, 1, 0));

        double h = field.totalHeight(Math.PI / 2, 0);

        // sin(pi/2) = 1 → 1 + 1 = 2
        assertEquals(2.0, h, 1e-6);
    }

    @Test
    void testWaveFieldDisturb() {
        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));

        double before = field.totalHeight(Math.PI / 2, 0);

        field.disturb(2);

        double after = field.totalHeight(Math.PI / 2, 0);

        assertEquals(before * 2, after, 1e-6);
    }

    @Test
    void testEngineLiftForce() {
        Engine engine = new Engine(5);

        assertEquals(50, engine.getLiftForce());
    }

    @Test
    void testTrajectoryMotion() {
        Trajectory t = new Trajectory();

        double pos1 = t.position(0);
        double pos2 = t.position(Math.PI / 2);

        assertNotEquals(pos1, pos2);
    }

    @Test
    void testWakeIntensity() {
        Wake wake = new Wake();

        double i1 = wake.intensity(2, 0.1);
        double i2 = wake.intensity(2, 1.0);

        assertTrue(i2 > i1);
    }

    @Test
    void testEventLog() {
        EventLog log = new EventLog();

        log.add("event");

        assertEquals(1, log.getEvents().size());
        assertTrue(log.getEvents().contains("event"));
    }

    @Test
    void testStabilizerEffectOnlyWhenLowered() {
        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));

        Stabilizer stabilizer = new Stabilizer();

        double before = field.totalHeight(Math.PI / 2, 0);

        stabilizer.affect(field);
        double noEffect = field.totalHeight(Math.PI / 2, 0);

        stabilizer.lower();
        stabilizer.affect(field);
        double after = field.totalHeight(Math.PI / 2, 0);

        assertEquals(before, noEffect, 1e-6);
        assertTrue(after > before);
    }

    @Test
    void testCrowdInitialState() {
        Crowd crowd = new Crowd();

        assertFalse(crowd.isAmazed());
    }

    // Интеграционные тесты

    @Test
    void testBoatMovementGeneratesLog() {
        EventLog log = new EventLog();

        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0.1, 1, 1));

        Bay bay = new Bay(field);
        Engine engine = new Engine(10);
        Boat boat = new Boat(engine, log);

        boat.move(bay, 1.0);

        assertFalse(log.getEvents().isEmpty());
    }

    @Test
    void testStabilizersIncreaseWaveEnergy() {
        EventLog log = new EventLog();

        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));

        Bay bay = new Bay(field);
        Boat boat = new Boat(new Engine(10), log);

        double before = field.totalHeight(Math.PI / 2, 0);

        boat.lowerStabilizers(bay);

        double after = field.totalHeight(Math.PI / 2, 0);

        assertTrue(after > before);
    }

    @Test
    void testCrowdReactsToFlyingBoat() {
        EventLog log = new EventLog();

        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));

        Bay bay = new Bay(field);
        Boat boat = new Boat(new Engine(10), log);
        Crowd crowd = new Crowd();

        boat.move(bay, 1.0);
        crowd.observe(log);

        assertTrue(crowd.isAmazed());
    }
}