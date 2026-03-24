package org.example.math;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SinClassTest {

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.0})
    void testZeroAndSignedZero(double input) {
        assertEquals(0.0, SinClass.sin(input, 1e-6), 1e-6, "sin(" + input + ") должен быть 0");
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.3, Math.PI / 2, -Math.PI / 2})
    void testBasicValues(double input) {
        double expected = Math.sin(input);
        assertEquals(expected, SinClass.sin(input, 1e-6), 1e-6, "sin(" + input + ") неверен");
    }

    @Test
    void testNaN() {
        double result = SinClass.sin(Double.NaN, 1e-6);
        assertTrue(Double.isNaN(result), "sin(NaN) должен быть NaN");
    }

    @Test
    void testInfinity() {
        assertAll(
                () -> assertTrue(Double.isNaN(SinClass.sin(Double.POSITIVE_INFINITY, 1e-6)), "sin(+inf) должен быть NaN"),
                () -> assertTrue(Double.isNaN(SinClass.sin(Double.NEGATIVE_INFINITY, 1e-6)), "sin(-inf) должен быть NaN")
        );
    }

    @Test
    void testNeighborhoodPiOver2() {
        double delta = 1e-4;
        double left = SinClass.sin(Math.PI / 2 - delta, 1e-6);
        double center = SinClass.sin(Math.PI / 2, 1e-6);
        double right = SinClass.sin(Math.PI / 2 + delta, 1e-6);

        assertAll("Максимум в π/2",
                () -> assertTrue(left < center, "левее π/2 значение должно быть меньше максимума"),
                () -> assertTrue(right < center, "правее π/2 значение должно быть меньше максимума")
        );
    }

    @Test
    void testNeighborhoodMinusPiOver2() {
        double delta = 1e-4;
        double left = SinClass.sin(-Math.PI / 2 - delta, 1e-6);
        double center = SinClass.sin(-Math.PI / 2, 1e-6);
        double right = SinClass.sin(-Math.PI / 2 + delta, 1e-6);

        assertAll("Минимум в -π/2",
                () -> assertTrue(left > center, "левее -π/2 значение должно быть больше минимума"),
                () -> assertTrue(right > center, "правее -π/2 значение должно быть больше минимума")
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.7, 1.2})
    void testPeriodicity(double x) {
        double period = 2 * Math.PI;
        double original = SinClass.sin(x, 1e-6);
        double shifted1 = SinClass.sin(x + period, 1e-6);
        double shifted2 = SinClass.sin(x + 4 * Math.PI, 1e-6);

        assertAll("Проверка периодичности",
                () -> assertEquals(original, shifted1, 1e-6),
                () -> assertEquals(original, shifted2, 1e-6)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.5, 1.0, Math.PI / 4, Math.PI / 3, 2.0})
    void testOddFunction(double x) {
        double neg = SinClass.sin(-x, 1e-6);
        double pos = SinClass.sin(x, 1e-6);
        assertEquals(-pos, neg, 1e-6, "sin(-x) = -sin(x) для x=" + x);
    }

    @ParameterizedTest
    @ValueSource(doubles = {1e-4, 1e-6, 1e-9})
    void testDifferentEpsilon(double eps) {
        double expected = Math.sin(1.0);
        assertEquals(expected, SinClass.sin(1.0, eps), eps, "sin(1.0) с ε=" + eps + " неверен");
    }

    @Test
    void testResultNotNull() {
        assertNotNull(SinClass.sin(0.5, 1e-6), "Результат sin не должен быть null");
    }
}