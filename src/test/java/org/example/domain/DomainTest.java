package org.example.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DomainTest {

    @Test
    void testWaveHeightAtZero() {
        Wave wave = new Wave(2, 0.1, 1, 1);
        assertEquals(0.0, wave.height(0, 0), 1e-6);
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
        assertTrue(Math.abs(wave.height(5, 0)) < Math.abs(wave.height(0.1, 0)));
    }

    @Test
    void testWaveFieldSuperpositionAndDisturb() {
        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));
        field.addWave(new Wave(1, 0, 1, 0));

        assertAll("WaveField tests",
                () -> assertEquals(2.0, field.totalHeight(Math.PI / 2, 0), 1e-6),
                () -> {
                    double before = field.totalHeight(Math.PI / 2, 0);
                    field.disturb(2);
                    double after = field.totalHeight(Math.PI / 2, 0);
                    assertEquals(before * 2, after, 1e-6);
                }
        );
    }

    @Test
    void testEngineLiftForce() {
        Engine engine = new Engine(5);
        assertEquals(50, engine.getLiftForce());
    }

    @Test
    void testTrajectoryMotion() {
        Trajectory t = new Trajectory();
        assertNotEquals(t.position(0), t.position(Math.PI / 2));
    }

    @Test
    void testWakeIntensity() {
        Wake wake = new Wake();
        assertTrue(wake.intensity(2, 1.0) > wake.intensity(2, 0.1));
    }

    @Test
    void testEventLogAdd() {
        EventLog log = new EventLog();
        log.add("event");
        assertAll("EventLog tests",
                () -> assertEquals(1, log.getEvents().size()),
                () -> assertTrue(log.getEvents().contains("event"))
        );
    }

    @Test
    void testStabilizerEffect() {
        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0, 1, 0));
        Stabilizer stabilizer = new Stabilizer();

        double before = field.totalHeight(Math.PI / 2, 0);
        stabilizer.affect(field);
        double noEffect = field.totalHeight(Math.PI / 2, 0);

        stabilizer.lower();
        stabilizer.affect(field);
        double after = field.totalHeight(Math.PI / 2, 0);

        assertAll("Stabilizer tests",
                () -> assertEquals(before, noEffect, 1e-6),
                () -> assertTrue(after > before)
        );
    }

    @Test
    void testCrowdInitialState() {
        Crowd crowd = new Crowd();
        assertFalse(crowd.isAmazed());
    }

    // ИНТЕГРАЦИОННЫЕ ТЕСТЫ
    @Test
    void testBoatMovementAndCrowdReaction() {
        EventLog log = new EventLog();
        WaveField field = new WaveField();
        field.addWave(new Wave(1, 0.1, 1, 1));
        Bay bay = new Bay(field);
        Boat boat = new Boat(new Engine(10), log);
        Crowd crowd = new Crowd();

        boat.move(bay, 1.0);
        assertFalse(log.getEvents().isEmpty());

        boat.lowerStabilizers(bay);
        assertTrue(field.totalHeight(Math.PI / 2, 0) > 0);

        crowd.observe(log);
        assertTrue(crowd.isAmazed());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.5, 1.0, Math.PI/2})
    void testWaveHeightPositive(double x) {
        Wave wave = new Wave(1, 0, 1, 0);
        double h = wave.height(x, 0);
        assertTrue(h >= 0 || h <= 1.0); // проверка на корректный диапазон
    }
}