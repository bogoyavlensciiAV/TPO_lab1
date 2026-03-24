package org.example.fibheap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FibonacciHeapTest {

    private String findLog(List<String> log, String prefix) {
        return log.stream()
                .filter(s -> s.startsWith(prefix))
                .findFirst()
                .orElse(null);
    }

    @Test
    void testInsertAndMinMarking() {
        FibonacciHeap heap = new FibonacciHeap();
        for (int i = 1; i <= 3; i++) heap.insert(i);

        List<String> log = heap.getLog();
        List<String> ops = log.stream() .filter(s -> s.startsWith("INSERT") || s.startsWith("REMOVE_MIN")) .toList();
        assertEquals("INSERT 1", ops.get(0));
        assertEquals("INSERT 2", ops.get(1));
        assertEquals("INSERT 3", ops.get(2));

        String lastStructure = log.get(log.size() - 1);
        assertNotNull(lastStructure);
        assertTrue(lastStructure.contains("B0<-min") && lastStructure.contains("1"),
                "Минимальный элемент должен быть помечен как <-min");
    }

    @Test
    void testRemoveMinAndConsolidation() {
        FibonacciHeap heap = new FibonacciHeap();
        int[] values = {5, 2, 8};
        for (int v : values) heap.insert(v);

        assertEquals(2, heap.removeMin());
        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);
        assertAll("After removeMin",
                () -> assertTrue(log.contains("REMOVE_MIN 2")),
                () -> assertTrue(structure.contains("B1")),
                () -> assertTrue(structure.contains("5 8"))
        );
    }

    @Test
    void testEmptyHeapThrows() {
        FibonacciHeap heap = new FibonacciHeap();
        assertThrows(IllegalStateException.class, heap::removeMin);
        assertTrue(heap.getLog().contains("REMOVE_MIN EMPTY"));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 10})
    void testExtractionOrder(int ignored) {
        FibonacciHeap heap = new FibonacciHeap();
        int[] vals = {10, 1, 3};
        for (int v : vals) heap.insert(v);

        int[] expectedOrder = {1, 3, 10};
        for (int exp : expectedOrder) {
            assertEquals(exp, heap.removeMin());
        }
    }

    @Test
    void testExtremeAndDuplicateValues() {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(Integer.MAX_VALUE);
        heap.insert(Integer.MIN_VALUE);
        heap.insert(0);
        assertEquals(Integer.MIN_VALUE, heap.removeMin());
        assertEquals(0, heap.removeMin());
        assertEquals(Integer.MAX_VALUE, heap.removeMin());

        heap.insert(5);
        heap.insert(5);
        heap.insert(5);
        for (int i = 0; i < 3; i++) assertEquals(5, heap.removeMin());
        assertThrows(IllegalStateException.class, heap::removeMin);
    }

    @Test
    void testNegativeValues() {
        FibonacciHeap heap = new FibonacciHeap();
        int[] vals = {-1, -100, -50, 0};
        for (int v : vals) heap.insert(v);

        int[] expected = {-100, -50, -1, 0};
        for (int exp : expected) assertEquals(exp, heap.removeMin());
    }

    @ParameterizedTest
    @ValueSource(ints = {64, 65})
    void testDeepTrees(int n) {
        FibonacciHeap heap = new FibonacciHeap();
        for (int i = n - 1; i >= 0; i--) heap.insert(i);
        heap.removeMin();

        List<String> log = heap.getLog();
        String structure = log.get(log.size() - 1);

        if (n == 64) {
            for (int i = 0; i <= 5; i++) assertTrue(structure.contains("B" + i));
        } else {
            assertTrue(structure.contains("B6<-min"));
            String header = structure.lines().filter(l -> l.startsWith("STRUCTURE:")).findFirst().orElse("");
            assertEquals("STRUCTURE: B6<-min", header.trim());
        }
    }

    @Test
    void testAllNodesReachable() {
        FibonacciHeap heap = new FibonacciHeap();
        int n = 65;
        for (int i = n; i >= 0; i--) heap.insert(i);

        for (int i = 0; i <= n; i++) assertEquals(i, heap.removeMin());
        assertThrows(IllegalStateException.class, heap::removeMin);
    }
}