package org.example.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SinClassTest {

    @Test
    void testZeroAndSignedZero() {
        assertEquals(0.0, SinClass.sin(0.0, 1e-6), 1e-6);
        assertEquals(0.0, SinClass.sin(-0.0, 1e-6), 1e-6);
    }

    @Test
    void testBasicValues() {
        assertEquals(Math.sin(0.3), SinClass.sin(0.3, 1e-6), 1e-6);
        assertEquals(1, SinClass.sin(Math.PI / 2, 1e-6), 1e-6);
        assertEquals(-1, SinClass.sin(-Math.PI / 2, 1e-6), 1e-6);
    }

    @Test
    void testNaN() {
        double result = SinClass.sin(Double.NaN, 1e-6);
        assertTrue(Double.isNaN(result));
    }

    @Test
    void testInfinity() {
        double posInf = SinClass.sin(Double.POSITIVE_INFINITY, 1e-6);
        double negInf = SinClass.sin(Double.NEGATIVE_INFINITY, 1e-6);

        assertTrue(Double.isNaN(posInf));
        assertTrue(Double.isNaN(negInf));
    }

    @Test
    void testNeighborhoodPiOver2() {
        double delta = 1e-4;

        double left = SinClass.sin(Math.PI / 2 - delta, 1e-6);
        double center = SinClass.sin(Math.PI / 2, 1e-6);
        double right = SinClass.sin(Math.PI / 2 + delta, 1e-6);

        // максимум в π/2
        assertTrue(left < center);
        assertTrue(right < center);
    }

    @Test
    void testNeighborhoodMinusPiOver2() {
        double delta = 1e-4;

        double left = SinClass.sin(-Math.PI / 2 - delta, 1e-6);
        double center = SinClass.sin(-Math.PI / 2, 1e-6);
        double right = SinClass.sin(-Math.PI / 2 + delta, 1e-6);

        // минимум в -π/2
        assertTrue(left > center);
        assertTrue(right > center);
    }

    @Test
    void testPeriodicity() {
        double x = 0.7;
        double period = 2 * Math.PI;

        double original = SinClass.sin(x, 1e-6);
        double shifted = SinClass.sin(x + period, 1e-6);

        assertEquals(original, shifted, 1e-6);
    }

    @Test
    void testMultiplePeriods() {
        double x = 1.2;

        double value1 = SinClass.sin(x, 1e-6);
        double value2 = SinClass.sin(x + 4 * Math.PI, 1e-6);

        assertEquals(value1, value2, 1e-6);
    }

    @Test
    void testOddFunction() {
        double[] values = {0.5, 1.0, Math.PI / 4, Math.PI / 3, 2.0};

        for (double x : values) {
            assertEquals(
                    SinClass.sin(-x, 1e-6),
                    -SinClass.sin(x, 1e-6),
                    1e-6
            );
        }
    }

    @Test
    void testDifferentEpsilon() {
        assertEquals(Math.sin(1.0), SinClass.sin(1.0, 1e-4), 1e-4);
        assertEquals(Math.sin(1.0), SinClass.sin(1.0, 1e-9), 1e-9);
    }
}